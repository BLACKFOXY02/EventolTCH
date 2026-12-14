package itch.tspw.service.jpa;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Service;

import itch.tspw.model.Agenda;
import itch.tspw.model.Evento;
import itch.tspw.repository.EventoRepository;
import itch.tspw.service.IAgendaService;
import itch.tspw.service.IEventoService;

// Marco esta clase como el servicio principal para que Spring la inyecte por defecto
@Service
@Primary
public class EventoServiceJpa implements IEventoService {

    // Inyecto el repositorio para comunicarme con la base de datos
    @Autowired
    private EventoRepository repoEvento;
    
    // Inyecto el servicio de Agenda para poder consultar los horarios del evento
    @Autowired
    private IAgendaService agendaService;

    // Método auxiliar que verifica si el evento ya terminó y actualiza su estado
    private void verificarYActualizarEstado(Evento evento) {
        // Solo reviso eventos que estén PROGRAMADOS o EN_RIESGO
        if (evento != null && ("PROGRAMADO".equals(evento.getEstado()) || "EN_RIESGO".equals(evento.getEstado()))) {
            // Busco las agendas del evento para saber cuándo termina
            List<Agenda> agendas = agendaService.buscarAgendaPorEvento(evento.getIdEvento());
            if (agendas != null && !agendas.isEmpty()) {
                // Tomo la última agenda (el último día del evento)
                Agenda ultimaAgenda = agendas.get(agendas.size() - 1);
                // Combino la fecha y hora de fin de esa última agenda
                LocalDateTime finEvento = LocalDateTime.of(ultimaAgenda.getFecha(), ultimaAgenda.getHoraFin());
                
                // CORRECCIÓN: Obtengo la hora actual en la zona de México
                LocalDateTime ahoraEnMexico = LocalDateTime.now(ZoneId.of("America/Mexico_City"));

                // Si la hora actual (en México) ya pasó o es igual a la hora de fin, marco el evento como FINALIZADO
                if (ahoraEnMexico.isAfter(finEvento) || ahoraEnMexico.isEqual(finEvento)) {
                    evento.setEstado("FINALIZADO");
                    repoEvento.save(evento);
                }
            }
        }
    }

    // Método para traer todos los eventos activos (estatus 1)
    @Override
    public List<Evento> buscarTodosEventos() {
        // Busco los eventos activos
        List<Evento> eventos = repoEvento.findByEstatus(1);
        // A cada evento le verifico si ya terminó para actualizar su estado
        for (Evento evt : eventos) {
            verificarYActualizarEstado(evt);
        }
        return eventos;
    }

    // Método para buscar un evento por su ID
    @Override
    public Evento buscarEventoPorId(int idEvento) {
        Optional<Evento> optional = repoEvento.findById(idEvento);
        if (optional.isPresent()) {
            Evento evt = optional.get();
            // Verifico si este evento ya terminó para actualizar su estado
            verificarYActualizarEstado(evt);
            return evt;
        }
        return null;
    }

    // Método para guardar o actualizar un evento
    @Override
    public void guardarEvento(Evento evento) {
        // Si es un evento nuevo y no tiene estatus, lo marco como activo (1)
        if (evento.getEstatus() == null) {
            evento.setEstatus(1);
        }
        repoEvento.save(evento);
    }

    // Método para aplicar el borrado lógico
    @Override
    public void eliminarEvento(int idEvento) {
        Evento evento = buscarEventoPorId(idEvento);
        if (evento != null) {
            // En lugar de borrarlo de la base de datos, solo cambio su estatus a 0 (inactivo)
            evento.setEstatus(0);
            repoEvento.save(evento);
        }
    }
}