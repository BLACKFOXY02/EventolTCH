package itch.tspw.service.jpa;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Service;

import itch.tspw.model.Agenda;
import itch.tspw.model.Evento;
import itch.tspw.model.Inscripcion;
import itch.tspw.repository.InscripcionRepository;
import itch.tspw.service.IAgendaService;
import itch.tspw.service.IInscripcionService;
import itch.tspw.service.INotificacionService;

// Marco esta clase como el servicio principal para que Spring la inyecte por defecto
@Service
@Primary
public class InscripcionServiceJpa implements IInscripcionService {

    // Inyecto los repositorios y servicios necesarios
    @Autowired
    private InscripcionRepository repoInscripcion;

    @Autowired
    private INotificacionService notificacionService;
    
    @Autowired
    private IAgendaService agendaService;

    @Override
    public void inscribirEstudiante(Inscripcion inscripcion) throws Exception {
        
        // 1. VALIDACIÓN DE DUPLICADOS: Verifico si el estudiante ya tiene una inscripción activa en este evento
        boolean yaInscrito = repoInscripcion.existsByEstudianteAndEventoIdEventoAndEstadoNot(
                inscripcion.getEstudiante(), 
                inscripcion.getEvento().getIdEvento(), 
                "CANCELADO"
        );
        
        if (yaInscrito) {
            throw new Exception("El estudiante '" + inscripcion.getEstudiante() + "' ya está registrado en este evento.");
        }

        // ==========================================
        // 2. VALIDACIÓN DE TRASLAPE DE HORARIOS
        // ==========================================
        // Busco todas las inscripciones activas del mismo estudiante (excluyendo la actual)
        List<Inscripcion> inscripcionesActivas = repoInscripcion.findAll().stream()
                .filter(i -> i.getEstudiante().equals(inscripcion.getEstudiante()) 
                        && !"CANCELADO".equals(i.getEstado())
                        && !i.getIdInscripcion().equals(inscripcion.getIdInscripcion()))
                .collect(Collectors.toList());

        for (Inscripcion insActiva : inscripcionesActivas) {
            Evento eventoActivo = insActiva.getEvento();
            Evento nuevoEvento = inscripcion.getEvento();

            // Verifico si las fechas de los eventos se cruzan
            boolean fechasSeCruzan = !eventoActivo.getFechaFin().isBefore(nuevoEvento.getFechaInicio()) 
                                  && !nuevoEvento.getFechaFin().isBefore(eventoActivo.getFechaInicio());

            if (fechasSeCruzan) {
                // Si las fechas se cruzan, comparo los horarios exactos usando las agendas
                List<Agenda> agendasActivas = agendaService.buscarAgendaPorEvento(eventoActivo.getIdEvento());
                List<Agenda> agendasNuevas = agendaService.buscarAgendaPorEvento(nuevoEvento.getIdEvento());

                for (Agenda agActiva : agendasActivas) {
                    for (Agenda agNueva : agendasNuevas) {
                        // Verifico si es el mismo día
                        if (agActiva.getFecha().equals(agNueva.getFecha())) {
                            // Verifico si las horas se cruzan
                            boolean horasSeCruzan = agActiva.getHoraInicio().isBefore(agNueva.getHoraFin()) 
                                                 && agNueva.getHoraInicio().isBefore(agActiva.getHoraFin());
                            
                            if (horasSeCruzan) {
                                throw new Exception("Ya estás inscrito en el evento '" + eventoActivo.getTitulo() 
                                    + "' que se cruza en horario (" + agActiva.getHoraInicio() + " - " + agActiva.getHoraFin() 
                                    + ") el día " + agActiva.getFecha() + ". No puedes inscribirte a dos eventos a la misma hora.");
                            }
                        }
                    }
                }
            }
        }

        // Le asigno la fecha actual al registro
        inscripcion.setFechaInscripcion(LocalDate.now());
        Evento evento = inscripcion.getEvento();
        
        // 3. VALIDACIÓN DE CUPO: Cuento cuántos ya están inscritos en este evento
        long inscritos = repoInscripcion.countByEventoIdEventoAndEstado(evento.getIdEvento(), "INSCRITO");
        
        // Si hay cupo disponible, lo inscribo; si no, lo mando a lista de espera
        if (inscritos < evento.getCupoMaximo()) {
            inscripcion.setEstado("INSCRITO");
        } else {
            inscripcion.setEstado("EN_LISTA_ESPERA");
        }
        
        // 4. ASIGNACIÓN DE TURNO: Le doy el siguiente número consecutivo
        long totalActivos = repoInscripcion.countByEventoIdEventoAndEstadoNot(evento.getIdEvento(), "CANCELADO");
        inscripcion.setTurno((int) totalActivos + 1);
        
        // Guardo la inscripción en la base de datos
        repoInscripcion.save(inscripcion);
    }

    @Override
    public void cancelarInscripcion(int idInscripcion) {
        Inscripcion inscripcion = repoInscripcion.findById(idInscripcion).orElse(null);
        
        if (inscripcion != null) {
            // Guardo el estado anterior para saber si libera lugar
            String estadoAnterior = inscripcion.getEstado();
            
            // Cambio el estado a CANCELADO y le quito el turno
            inscripcion.setEstado("CANCELADO");
            inscripcion.setTurno(null);
            repoInscripcion.save(inscripcion);
            
            // Si el que canceló estaba INSCRITO, libero un lugar y subo al primero de la lista de espera
            if ("INSCRITO".equals(estadoAnterior)) {
                List<Inscripcion> enEspera = repoInscripcion.findByEventoIdEventoAndEstadoOrderByIdInscripcionAsc(
                        inscripcion.getEvento().getIdEvento(), 
                        "EN_LISTA_ESPERA"
                );
                
                if (!enEspera.isEmpty()) {
                    Inscripcion primeroEnEspera = enEspera.get(0);
                    primeroEnEspera.setEstado("INSCRITO");
                    repoInscripcion.save(primeroEnEspera);
                    
                    // Notifico al alumno que subió de la lista de espera
                    notificacionService.enviarNotificacion(
                        primeroEnEspera.getEstudiante(),
                        "¡Lugar liberado!",
                        "Se ha liberado un lugar en el evento '" + inscripcion.getEvento().getTitulo() + "'. ¡Ahora estás inscrito!",
                        "SISTEMA"
                    );
                }
            }
            
            // Reacomodo los turnos para que no queden huecos
            recalcularTurnos(inscripcion.getEvento().getIdEvento());
        }
    }

    // Método auxiliar para reordenar los turnos visuales (1, 2, 3...)
    private void recalcularTurnos(int idEvento) {
        List<Inscripcion> activas = repoInscripcion.findAll().stream()
                .filter(i -> i.getEvento().getIdEvento() == idEvento && !"CANCELADO".equals(i.getEstado()))
                .sorted((a, b) -> a.getIdInscripcion().compareTo(b.getIdInscripcion()))
                .toList();
        
        int nuevoTurno = 1;
        for (Inscripcion ins : activas) {
            ins.setTurno(nuevoTurno++);
            repoInscripcion.save(ins);
        }
    }

    @Override
    public List<Inscripcion> buscarInscripcionesPorEvento(int idEvento) {
        return repoInscripcion.findAll().stream()
                .filter(i -> i.getEvento().getIdEvento() == idEvento)
                .toList();
    }
    
    @Override
    public List<Inscripcion> buscarTodasInscripciones() {
        return repoInscripcion.findAll();
    }
}