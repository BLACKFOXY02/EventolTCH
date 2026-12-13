package itch.tspw.service.jpa;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.context.annotation.Primary;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import itch.tspw.model.Evento;
import itch.tspw.model.Inscripcion;
import itch.tspw.model.Notificacion;
import itch.tspw.repository.NotificacionRepository;
import itch.tspw.service.IEventoService;
import itch.tspw.service.IInscripcionService;
import itch.tspw.service.INotificacionService;

@Service
@Primary // Indico que esta es la implementación principal de Spring
public class NotificacionServiceJpa implements INotificacionService {

    // Inyecto el repositorio para guardar y buscar notificaciones
    @Autowired
    private NotificacionRepository repoNotificacion;

    //Inyectar estos servicios para los recordatorios
    @Autowired
    private IEventoService eventoService;
    
    // @Lazy rompe el ciclo de dependencias entre InscripcionService y NotificacionService
    // Sin esto, Spring no sabría cuál crear primero y la app no arrancaría.
    @Autowired
    @Lazy 
    private IInscripcionService inscripcionService;

    @Override
    public void enviarNotificacion(String usuario, String titulo, String mensaje, String tipo) {
        // Creo una nueva notificación con los datos que recibo
        Notificacion n = new Notificacion();
        n.setUsuario(usuario);
        n.setTitulo(titulo);
        n.setMensaje(mensaje);
        n.setTipo(tipo);
        n.setFechaEnvio(LocalDateTime.now()); // La fecha es el momento exacto
        n.setLeido(false); // Nace sin leer, para que aparezca el badge rojo
        repoNotificacion.save(n); // La guardo en la base de datos
    }

    @Override
    public List<Notificacion> buscarNotificacionesPorUsuario(String usuario) {
        // Traigo todas las notificaciones de un usuario, ordenadas de la más nueva a la más vieja
        return repoNotificacion.findByUsuarioOrderByFechaEnvioDesc(usuario);
    }

    @Override
    public long contarNoLeidas(String usuario) {
        // Cuento cuántas notificaciones no ha leído el usuario (para el contador del menú)
        return repoNotificacion.countByUsuarioAndLeidoFalse(usuario);
    }

    @Override
    public void marcarComoLeida(int idNotificacion) {
        // Busco la notificación por su ID
        Notificacion n = repoNotificacion.findById(idNotificacion).orElse(null);
        if (n != null) {
            // Si existe, la marco como leída
            n.setLeido(true);
            repoNotificacion.save(n);
        }
    }

    //Método que se ejecuta automáticamente cada hora (3600000 ms) para enviar recordatorios
    @Scheduled(fixedRate = 3600000)
    public void enviarRecordatoriosAutomaticos() {
        System.out.println(">>> Ejecutando revisión de recordatorios automáticos...");
        
        // Traigo todos los eventos activos
        List<Evento> eventos = eventoService.buscarTodosEventos();
        LocalDateTime ahora = LocalDateTime.now();
        
        for (Evento evt : eventos) {
            // Solo revisamos eventos PROGRAMADOS que tengan fecha de inicio
            if ("PROGRAMADO".equals(evt.getEstado()) && evt.getFechaInicio() != null) {
                
                // Calculamos cuántas horas faltan para el evento
                LocalDateTime inicioEvento = evt.getFechaInicio().atStartOfDay();
                long horasFaltantes = Duration.between(ahora, inicioEvento).toHours();
                
                // Si el evento es en las próximas 24 horas, enviamos recordatorio
                if (horasFaltantes >= 0 && horasFaltantes <= 24) {
                    // Busco a todos los inscritos de ese evento
                    List<Inscripcion> inscritos = inscripcionService.buscarInscripcionesPorEvento(evt.getIdEvento());
                    for (Inscripcion ins : inscritos) {
                        // Solo a los que están activos (no cancelados)
                        if ("INSCRITO".equals(ins.getEstado())) {
                            enviarNotificacion(
                                ins.getEstudiante(),
                                "Recordatorio de evento",
                                "Recuerda que el evento '" + evt.getTitulo() + "' es muy pronto. ¡No faltes!",
                                "SISTEMA"
                            );
                        }
                    }
                }
            }
        }
    }
}