package itch.tspw.controller;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import itch.tspw.model.Evento;
import itch.tspw.model.Inscripcion;
import itch.tspw.model.Usuario;
import itch.tspw.repository.UsuarioRepository; 
import itch.tspw.repository.InscripcionRepository; 
import itch.tspw.service.IEventoService;
import itch.tspw.service.IInscripcionService;
import itch.tspw.service.INotificacionService;

// Le indico a Spring que esta clase es un controlador web
@Controller
// Defino que todas las rutas de esta clase empezarán con /inscripcion
@RequestMapping("/inscripcion")
public class InscripcionController {

    // Inyecto los servicios y repositorios necesarios
    @Autowired
    private IInscripcionService inscripcionService;
    @Autowired
    private IEventoService eventoService;
    @Autowired
    private INotificacionService notificacionService;
    
    @Autowired
    private UsuarioRepository repoUsuario; 
    
    @Autowired
    private InscripcionRepository repoInscripcion;

    // Método auxiliar para verificar si un evento permite inscripciones
    // Permite PROGRAMADO, REPROGRAMADO, CAMBIO_UBICACION y MANTENIDO
    private boolean permiteInscripcion(Evento evento) {
        if (evento == null) return false;
        String estado = evento.getEstado();
        return "PROGRAMADO".equals(estado) 
            || "REPROGRAMADO".equals(estado) 
            || "CAMBIO_UBICACION".equals(estado)
            || "MANTENIDO".equals(estado);
    }

    // Ruta para ver la lista de inscripciones de un evento
    @GetMapping("/lista/{idEvento}")
    public String verLista(@PathVariable("idEvento") int idEvento, Model model) {
        Evento evento = eventoService.buscarEventoPorId(idEvento);
        List<Inscripcion> inscripciones = inscripcionService.buscarInscripcionesPorEvento(idEvento);
        
        model.addAttribute("evento", evento);
        model.addAttribute("inscripciones", inscripciones);
        return "inscripcion/listaInscripciones";
    }

    // Ruta para abrir el formulario de inscripción
    @GetMapping("/nueva/{idEvento}")
    public String mostrarFormulario(@PathVariable("idEvento") int idEvento, Model model, 
                                    Authentication authentication, RedirectAttributes attributes) {
        Evento evento = eventoService.buscarEventoPorId(idEvento);
        
        // Valido que el evento permita inscripciones (ya no solo PROGRAMADO)
        if (!permiteInscripcion(evento)) {
            attributes.addFlashAttribute("error", "No puedes inscribirte a un evento que está " + evento.getEstado());
            return "redirect:/evento/listaevento";
        }

        Inscripcion inscripcion = new Inscripcion();
        inscripcion.setEvento(evento);
        model.addAttribute("inscripcion", inscripcion);

        // Verifico si el usuario es Admin u Organizador para mostrarle el formulario manual
        if (authentication != null && authentication.isAuthenticated()) {
            boolean esAdmin = authentication.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
            boolean esOrganizador = authentication.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_ORGANIZADOR"));
            
            if (esAdmin || esOrganizador) {
                // Envío la lista de usuarios activos para el autocompletado del formulario
                List<Usuario> listaUsuarios = repoUsuario.findAll().stream()
                        .filter(u -> u.getEstado() == 1) 
                        .collect(Collectors.toList());
                model.addAttribute("listaUsuarios", listaUsuarios);
                
                return "inscripcion/formInscripcion"; 
            }
        }

        // Si es un alumno, lo redirijo a la auto-inscripción
        return "redirect:/inscripcion/auto-inscribir/" + idEvento;
    }

    // Ruta para la auto-inscripción de usuarios logueados
    @GetMapping("/auto-inscribir/{idEvento}")
    public String autoInscribir(@PathVariable("idEvento") int idEvento, Authentication authentication, RedirectAttributes attributes) {
        Evento evento = eventoService.buscarEventoPorId(idEvento);
        
        // Valido que el evento permita inscripciones
        if (!permiteInscripcion(evento)) {
            attributes.addFlashAttribute("error", "Este evento no acepta inscripciones en este momento.");
            return "redirect:/";
        }

        // Obtengo el usuario logueado
        String username = authentication.getName();
        Usuario usuarioLogueado = repoUsuario.findAll().stream()
                .filter(u -> u.getAutenticacion() != null && u.getAutenticacion().getUsername().equals(username))
                .findFirst().orElse(null);

        if (usuarioLogueado == null) {
            attributes.addFlashAttribute("error", "No se encontró tu perfil de usuario.");
            return "redirect:/";
        }

        // Creo la inscripción con el nombre formateado y el rol real
        Inscripcion inscripcion = new Inscripcion();
        inscripcion.setEvento(evento);
        inscripcion.setEstudiante(usuarioLogueado.getNombre() + " " + usuarioLogueado.getApellidos() + " (" + usuarioLogueado.getNumeroControlOrfc() + ")");
        String rolReal = authentication.getAuthorities().stream().findFirst().get().getAuthority().replace("ROLE_", "");
        inscripcion.setTipoAsistente(rolReal);

        try {
            inscripcionService.inscribirEstudiante(inscripcion);
            
            // Notifico al usuario
            notificacionService.enviarNotificacion(
                usuarioLogueado.getNombre() + " " + usuarioLogueado.getApellidos(), 
                "Inscripción exitosa", 
                "Te has inscrito al evento: " + evento.getTitulo(), 
                "SISTEMA"
            );
            
            attributes.addFlashAttribute("msg", "¡Te has inscrito correctamente!");
        } catch (Exception e) {
            attributes.addFlashAttribute("error", e.getMessage());
        }

        return "redirect:/";
    }
    
    // Ruta que procesa el formulario de inscripción manual (para organizadores/admins)
    @PostMapping("/guardar")
    public String guardarInscripcion(Inscripcion inscripcion, @RequestParam("idEvento") int idEvento, 
                                     Authentication authentication, RedirectAttributes attributes) {
        Evento evento = eventoService.buscarEventoPorId(idEvento);
        
        // Valido que el evento permita inscripciones
        if (!permiteInscripcion(evento)) {
            attributes.addFlashAttribute("error", "El evento ya no acepta inscripciones.");
            return "redirect:/evento/listaevento";
        }
        
        inscripcion.setEvento(evento);
        
        try {
            inscripcionService.inscribirEstudiante(inscripcion);
            
            // Busco al usuario inscrito de forma flexible
            String nombreInscrito = inscripcion.getEstudiante().trim().toLowerCase();
            
            Usuario usuarioInscrito = repoUsuario.findAll().stream()
                    .filter(u -> {
                        if (u.getNombre() == null || u.getApellidos() == null) return false;
                        String nombreCompleto = (u.getNombre() + " " + u.getApellidos()).trim().toLowerCase();
                        String nombreConMatricula = (nombreCompleto + " (" + u.getNumeroControlOrfc() + ")").trim().toLowerCase();
                        
                        // Coincidencia si el nombre escrito está dentro del nombre completo o viceversa
                        return nombreCompleto.contains(nombreInscrito) 
                            || nombreInscrito.contains(nombreCompleto)
                            || nombreConMatricula.contains(nombreInscrito)
                            || nombreInscrito.contains(nombreConMatricula);
                    })
                    .findFirst().orElse(null);

            if (usuarioInscrito != null) {
                // Si el usuario existe (alumno, docente o invitado), le notifico a él
                notificacionService.enviarNotificacion(
                    usuarioInscrito.getNombre() + " " + usuarioInscrito.getApellidos(), 
                    "Inscripción a evento", 
                    "Has sido inscrito al evento: " + evento.getTitulo() + " por un organizador.", 
                    "SISTEMA"
                );
            } else {
                // Si no se encuentra (raro, pero por si acaso), le notifico al organizador
                if (authentication != null && authentication.isAuthenticated()) {
                    Usuario organizador = repoUsuario.findAll().stream()
                            .filter(u -> u.getAutenticacion() != null && u.getAutenticacion().getUsername().equals(authentication.getName()))
                            .findFirst().orElse(null);
                    
                    if (organizador != null) {
                        notificacionService.enviarNotificacion(
                            organizador.getNombre() + " " + organizador.getApellidos(),
                            "Inscripción exitosa",
                            "Has inscrito a '" + inscripcion.getEstudiante() + "' al evento: " + evento.getTitulo(),
                            "SISTEMA"
                        );
                    }
                }
            }

            attributes.addFlashAttribute("msg", "Inscripción procesada correctamente.");
        } catch (Exception e) {
            attributes.addFlashAttribute("error", e.getMessage());
        }
        
        return "redirect:/inscripcion/lista/" + idEvento;
    }

    // Ruta para cancelar una inscripción (desde la lista)
    @GetMapping("/cancelar/{id}")
    public String cancelar(@PathVariable("id") int idInscripcion, @RequestParam("idEvento") int idEvento) {
        inscripcionService.cancelarInscripcion(idInscripcion);
        return "redirect:/inscripcion/lista/" + idEvento;
    }

    // Ruta para cancelar una inscripción (desde el index)
    @GetMapping("/cancelar-index/{id}")
    public String cancelarDesdeIndex(@PathVariable("id") int idInscripcion, RedirectAttributes attributes) {
        inscripcionService.cancelarInscripcion(idInscripcion);
        attributes.addFlashAttribute("msg", "Tu inscripción ha sido cancelada correctamente.");
        return "redirect:/";
    }

    // ==========================================
    // MÉTODOS PARA SOLICITUD DE INVITADO
    // ==========================================

    // Ruta para que un invitado solicite entrar a un evento
    @GetMapping("/solicitar/{idEvento}")
    public String solicitarInvitado(@PathVariable("idEvento") int idEvento, Authentication authentication, RedirectAttributes attributes) {
        Evento evento = eventoService.buscarEventoPorId(idEvento);
        
        // Valido que el evento permita inscripciones
        if (!permiteInscripcion(evento)) {
            attributes.addFlashAttribute("error", "Este evento no acepta solicitudes en este momento.");
            return "redirect:/";
        }

        // Obtengo al usuario logueado
        String username = authentication.getName();
        Usuario usuarioLogueado = repoUsuario.findAll().stream()
                .filter(u -> u.getAutenticacion() != null && u.getAutenticacion().getUsername().equals(username))
                .findFirst().orElse(null);

        if (usuarioLogueado == null) {
            attributes.addFlashAttribute("error", "No se encontró tu perfil de usuario.");
            return "redirect:/";
        }

        // Creo el nombre formateado igual que en las inscripciones
        String nombreFormateado = usuarioLogueado.getNombre() + " " + usuarioLogueado.getApellidos() + " (" + usuarioLogueado.getNumeroControlOrfc() + ")";

        // Creo la solicitud en estado PENDIENTE_APROBACION
        Inscripcion inscripcion = new Inscripcion();
        inscripcion.setEvento(evento);
        inscripcion.setEstudiante(nombreFormateado);
        inscripcion.setTipoAsistente("INVITADO");
        inscripcion.setEstado("PENDIENTE_APROBACION");
        inscripcion.setFechaInscripcion(java.time.LocalDate.now());
        
        repoInscripcion.save(inscripcion);

        // Notifico al organizador del evento
        if (evento.getOrganizador() != null) {
            notificacionService.enviarNotificacion(
                evento.getOrganizador().getNombre() + " " + evento.getOrganizador().getApellidos(),
                "Nueva solicitud de invitado",
                "El invitado '" + nombreFormateado + "' solicita entrar al evento: " + evento.getTitulo(),
                "SISTEMA"
            );
        }

        attributes.addFlashAttribute("msg", "Solicitud enviada. El organizador revisará tu caso.");
        return "redirect:/";
    }

    // Ruta para que el organizador apruebe una solicitud
    @GetMapping("/aprobar/{id}")
    public String aprobarSolicitud(@PathVariable("id") int idInscripcion, RedirectAttributes attributes) {
        Inscripcion ins = repoInscripcion.findById(idInscripcion).orElse(null);
        if (ins != null && ins.getEvento() != null) {
            Evento evento = eventoService.buscarEventoPorId(ins.getEvento().getIdEvento());
            long inscritosActuales = repoInscripcion.countByEventoIdEventoAndEstado(evento.getIdEvento(), "INSCRITO");

            // Verifico si hay cupo disponible
            if (inscritosActuales < evento.getCupoMaximo()) {
                ins.setEstado("INSCRITO");
                attributes.addFlashAttribute("msg", "Invitado aprobado e inscrito correctamente.");
                notificacionService.enviarNotificacion(
                    ins.getEstudiante(),
                    "Solicitud aprobada",
                    "Tu solicitud para el evento '" + evento.getTitulo() + "' fue aprobada. ¡Ya estás inscrito!",
                    "SISTEMA"
                );
            } else {
                // Si no hay cupo, lo mando a lista de espera
                ins.setEstado("EN_LISTA_ESPERA");
                attributes.addFlashAttribute("msg", "El evento está lleno; el invitado fue aprobado y quedó en lista de espera.");
                notificacionService.enviarNotificacion(
                    ins.getEstudiante(),
                    "Solicitud aprobada (Lista de espera)",
                    "Tu solicitud para '" + evento.getTitulo() + "' fue aprobada, pero el cupo está lleno. Quedaste en lista de espera.",
                    "SISTEMA"
                );
            }

            // Asigno turno si no tiene
            if (ins.getTurno() == null) {
                long totalActivos = repoInscripcion.countByEventoIdEventoAndEstadoNot(evento.getIdEvento(), "CANCELADO");
                ins.setTurno((int) totalActivos + 1);
            }

            repoInscripcion.save(ins);
            return "redirect:/inscripcion/lista/" + evento.getIdEvento();
        }
        return "redirect:/";
    }

    // Ruta para que el organizador rechace una solicitud
    @GetMapping("/rechazar/{id}")
    public String rechazarSolicitud(@PathVariable("id") int idInscripcion, RedirectAttributes attributes) {
        Inscripcion ins = repoInscripcion.findById(idInscripcion).orElse(null);
        if (ins != null) {
            ins.setEstado("CANCELADO");
            repoInscripcion.save(ins);
            attributes.addFlashAttribute("msg", "Solicitud de invitado rechazada.");
            return "redirect:/inscripcion/lista/" + ins.getEvento().getIdEvento();
        }
        return "redirect:/";
    }
}