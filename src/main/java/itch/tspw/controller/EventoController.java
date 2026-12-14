package itch.tspw.controller;

import java.time.DayOfWeek; 
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import itch.tspw.model.Agenda;
import itch.tspw.model.Autenticacion;
import itch.tspw.model.Categoria;
import itch.tspw.model.CodigoQR; 
import itch.tspw.model.Espacio;
import itch.tspw.model.Evento;
import itch.tspw.model.Inscripcion; 
import itch.tspw.model.Usuario; 
import itch.tspw.repository.AutenticacionRepository;
import itch.tspw.repository.CodigoQRRepository; 
import itch.tspw.service.IAgendaService;
import itch.tspw.service.IAsistenciaService;
import itch.tspw.service.ICategoriaService;
import itch.tspw.service.IEspacioService;
import itch.tspw.service.IEventoService;
import itch.tspw.service.IInscripcionService; 
import itch.tspw.service.INotificacionService;
import itch.tspw.service.IUsuarioService; 

@Controller
@RequestMapping("/evento")
public class EventoController {

    @Autowired
    private IEventoService eventoService;
    @Autowired
    private IAgendaService agendaService;
    @Autowired
    private ICategoriaService categoriaService;
    @Autowired
    private IEspacioService espacioService;
    @Autowired
    private IInscripcionService inscripcionService;
    @Autowired
    private INotificacionService notificacionService; 
    @Autowired
    private CodigoQRRepository repoQr;
    @Autowired
    private IAsistenciaService asistenciaService;
    @Autowired
    private IUsuarioService usuarioService; 
    
    @Autowired
    private AutenticacionRepository authRepository;

    @GetMapping("/listaevento")
    public String mostrarListaEvento(Model model) {
        List<Evento> listaE = eventoService.buscarTodosEventos();
        model.addAttribute("listaEvento", listaE);
        return "evento/listaEvento";
    }

    private List<Usuario> obtenerOrganizadoresYAdmins() {
        return usuarioService.buscarTodosUsuariosActivos().stream()
                .filter(u -> u.getAutenticacion() != null && u.getAutenticacion().getRol() != null)
                .filter(u -> {
                    String rol = u.getAutenticacion().getRol().toUpperCase();
                    return rol.contains("ORGANIZADOR") || rol.contains("ADMIN");
                })
                .collect(Collectors.toList());
    }

    @GetMapping("/nuevoevento")
    public String registrarEvento(Model model) {
        model.addAttribute("evento", new Evento());
        model.addAttribute("categorias", categoriaService.buscarTodasCategoria());
        model.addAttribute("espacios", espacioService.buscarTodosEspacios());
        model.addAttribute("organizadores", obtenerOrganizadoresYAdmins());
        return "evento/formEvento";
    }

    @GetMapping("/editar/{id}")
    public String editarEvento(@PathVariable("id") int idEvt, Model model) {
        Evento evento = eventoService.buscarEventoPorId(idEvt);
        
        model.addAttribute("evento", evento);
        model.addAttribute("categorias", categoriaService.buscarTodasCategoria());
        model.addAttribute("espacios", espacioService.buscarTodosEspacios());
        model.addAttribute("organizadores", obtenerOrganizadoresYAdmins());
        
        List<Agenda> agendas = agendaService.buscarAgendaPorEvento(idEvt);
        if (agendas != null && !agendas.isEmpty()) {
            model.addAttribute("agenda", agendas.get(0));
            model.addAttribute("agendaFin", agendas.get(agendas.size() - 1));
        }
        
        return "evento/formEvento";
    }

    @PostMapping("/guardar")
    public String guardarEvento(
            Evento evento,
            @RequestParam("idCategoria") Integer idCategoria,
            @RequestParam("idEspacio") Integer idEspacio,
            @RequestParam("idOrganizador") Integer idOrganizador, 
            @RequestParam("fechaInicio") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaInicio,
            @RequestParam("fechaFin") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaFin,
            @RequestParam("horaInicio") @DateTimeFormat(iso = DateTimeFormat.ISO.TIME) LocalTime horaInicio,
            @RequestParam("horaFin") @DateTimeFormat(iso = DateTimeFormat.ISO.TIME) LocalTime horaFin,
            @RequestParam(value = "estado", required = false) String estadoFormulario,
            Authentication authentication, 
            RedirectAttributes attributes) {

        // 1. Valido que las fechas y horas sean coherentes usando la zona de México
        LocalDate hoyEnMexico = LocalDate.now(ZoneId.of("America/Mexico_City"));
        
        if (fechaInicio.isBefore(hoyEnMexico)) {
            attributes.addFlashAttribute("error", "No puedes agendar un evento en una fecha pasada.");
            return "redirect:/evento/nuevoevento"; 
        }
        
        if (fechaFin.isBefore(fechaInicio)) {
            attributes.addFlashAttribute("error", "La fecha de fin no puede ser menor a la fecha de inicio.");
            return "redirect:/evento/nuevoevento"; 
        }

        if (fechaInicio.equals(fechaFin) && (horaInicio.isAfter(horaFin) || horaInicio.equals(horaFin))) {
            attributes.addFlashAttribute("error", "Para eventos de un solo día, la hora de fin debe ser mayor a la hora de inicio.");
            return "redirect:/evento/nuevoevento"; 
        }

        // 2. Valido que no sea fin de semana (excepto para el Admin)
        boolean esAdmin = authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));

        boolean esFinDeSemana = fechaInicio.getDayOfWeek() == DayOfWeek.SATURDAY || 
                                fechaInicio.getDayOfWeek() == DayOfWeek.SUNDAY ||
                                fechaFin.getDayOfWeek() == DayOfWeek.SATURDAY || 
                                fechaFin.getDayOfWeek() == DayOfWeek.SUNDAY;
                                
        if (esFinDeSemana && !esAdmin) {
            attributes.addFlashAttribute("error", "No se pueden agendar eventos en sábados o domingos. (Solo el Administrador puede hacerlo).");
            return "redirect:/evento/nuevoevento"; 
        }

        // 3. Asigno la categoría, espacio y organizador
        Categoria cat = categoriaService.buscarcategoriaPorId(idCategoria);
        Espacio esp = espacioService.buscarEspacioPorId(idEspacio);
        Usuario org = usuarioService.buscarUsuarioPorId(idOrganizador); 
        
        evento.setCategoria(cat);
        evento.setEspacio(esp);
        evento.setOrganizador(org); 

        // 4. BLOQUE DE EDICIÓN (Lógica automática de estados y notificaciones)
        if (evento.getIdEvento() != null) {
            Evento eventoOriginal = eventoService.buscarEventoPorId(evento.getIdEvento());
            evento.setEstatus(eventoOriginal.getEstatus());
            
            // Deduzco el estado automáticamente comparando los cambios
            boolean fechasCambiaron = !eventoOriginal.getFechaInicio().equals(fechaInicio) 
                                   || !eventoOriginal.getFechaFin().equals(fechaFin);
            
            boolean espacioCambio = !eventoOriginal.getEspacio().getIdEspacio().equals(idEspacio);
            
            if ("CANCELADO".equals(eventoOriginal.getEstado())) {
                evento.setEstado("PROGRAMADO");
            } else if (fechasCambiaron && espacioCambio) {
                evento.setEstado("REPROGRAMADO");
            } else if (fechasCambiaron) {
                evento.setEstado("REPROGRAMADO");
                if ("FINALIZADO".equals(eventoOriginal.getEstado()) && fechaInicio.isAfter(hoyEnMexico)) {
                    evento.setEstado("PROGRAMADO");
                }
            } else if (espacioCambio) {
                evento.setEstado("CAMBIO_UBICACION");
            } else {
                evento.setEstado(eventoOriginal.getEstado());
            }

            // Envío las notificaciones según el cambio que se haya hecho
            String tituloNotif = "";
            String mensajeNotif = "";
            
            if ("REPROGRAMADO".equals(evento.getEstado()) && !"REPROGRAMADO".equals(eventoOriginal.getEstado())) {
                tituloNotif = "Evento reprogramado";
                mensajeNotif = "El evento '" + evento.getTitulo() + "' ha cambiado de fecha. Revisa los nuevos horarios.";
            } else if ("CAMBIO_UBICACION".equals(evento.getEstado()) && !"CAMBIO_UBICACION".equals(eventoOriginal.getEstado())) {
                tituloNotif = "Cambio de ubicación";
                mensajeNotif = "El evento '" + evento.getTitulo() + "' ha cambiado de ubicación. Revisa el nuevo espacio.";
            } else if ("PROGRAMADO".equals(evento.getEstado()) && "CANCELADO".equals(eventoOriginal.getEstado())) {
                tituloNotif = "Evento reactivado";
                mensajeNotif = "El evento '" + evento.getTitulo() + "' ha sido reactivado.";
            }

            if (!mensajeNotif.isEmpty()) {
                List<Inscripcion> inscritos = inscripcionService.buscarInscripcionesPorEvento(evento.getIdEvento());
                for (Inscripcion ins : inscritos) {
                    if (!"CANCELADO".equals(ins.getEstado())) {
                        notificacionService.enviarNotificacion(
                            ins.getEstudiante(), 
                            tituloNotif, 
                            mensajeNotif, 
                            "SISTEMA"
                        );
                    }
                }
            }
            
            evento.setFechaInicio(fechaInicio);
            evento.setFechaFin(fechaFin);

            // Valido la disponibilidad del espacio día por día
            LocalDate diaValidacion = fechaInicio;
            while (!diaValidacion.isAfter(fechaFin)) {
                Agenda agendaTemporal = new Agenda();
                agendaTemporal.setEspacio(esp);
                agendaTemporal.setFecha(diaValidacion);
                agendaTemporal.setEvento(evento); 

                if (diaValidacion.equals(fechaInicio)) {
                    agendaTemporal.setHoraInicio(horaInicio);
                } else {
                    agendaTemporal.setHoraInicio(LocalTime.of(0, 0)); 
                }

                if (diaValidacion.equals(fechaFin)) {
                    agendaTemporal.setHoraFin(horaFin);
                } else {
                    agendaTemporal.setHoraFin(LocalTime.of(23, 59)); 
                }

                if (!agendaService.verificarDisponibilidad(agendaTemporal)) {
                    boolean esFalsoPositivo = false;
                    List<Agenda> agendasActuales = agendaService.buscarAgendaPorEvento(evento.getIdEvento());
                    for (Agenda agActual : agendasActuales) {
                        if (agActual.getFecha().equals(diaValidacion) && 
                            agActual.getEspacio().getIdEspacio().equals(esp.getIdEspacio()) &&
                            agActual.getHoraInicio().equals(agendaTemporal.getHoraInicio()) &&
                            agActual.getHoraFin().equals(agendaTemporal.getHoraFin())) {
                            esFalsoPositivo = true; 
                            break;
                        }
                    }

                    if (!esFalsoPositivo) {
                        attributes.addFlashAttribute("error", "El espacio está ocupado el día " + diaValidacion + " en el horario seleccionado.");
                        return "redirect:/evento/editar/" + evento.getIdEvento(); 
                    }
                }
                diaValidacion = diaValidacion.plusDays(1);
            }

            // Si cambiaron las fechas, borro los QRs viejos y las asistencias para generar todo de nuevo
            boolean fechasCambiaronParaQr = !eventoOriginal.getFechaInicio().equals(fechaInicio) 
                    || !eventoOriginal.getFechaFin().equals(fechaFin);
            
            if (fechasCambiaronParaQr) {
                List<CodigoQR> qrsViejos = repoQr.findByEventoIdEvento(evento.getIdEvento());
                for (CodigoQR qr : qrsViejos) {
                    repoQr.delete(qr);
                }
                asistenciaService.generarQrsDelEvento(evento);
                asistenciaService.eliminarAsistenciasPorEvento(evento.getIdEvento());
            }

            eventoService.guardarEvento(evento);

            // Borro la agenda anterior y genero la nueva
            List<Agenda> agendasAntiguas = agendaService.buscarAgendaPorEvento(evento.getIdEvento());
            if (agendasAntiguas != null) {
                for (Agenda ag : agendasAntiguas) {
                    agendaService.eliminarAgenda(ag.getIdAgenda()); 
                }
            }

            LocalDate diaActual = fechaInicio;
            while (!diaActual.isAfter(fechaFin)) {
                Agenda nuevaAgenda = new Agenda();
                nuevaAgenda.setEspacio(esp);
                nuevaAgenda.setFecha(diaActual);
                
                if (diaActual.equals(fechaInicio)) {
                    nuevaAgenda.setHoraInicio(horaInicio);
                } else {
                    nuevaAgenda.setHoraInicio(LocalTime.of(0, 0)); 
                }

                if (diaActual.equals(fechaFin)) {
                    nuevaAgenda.setHoraFin(horaFin);
                } else {
                    nuevaAgenda.setHoraFin(LocalTime.of(23, 59)); 
                }

                nuevaAgenda.setEvento(evento);
                nuevaAgenda.setEstadoDisponibilidad("RESERVADO");
                agendaService.guardarAgenda(nuevaAgenda);

                diaActual = diaActual.plusDays(1);
            }

            attributes.addFlashAttribute("msg", "Evento, agenda, QRs y asistencias actualizados correctamente.");
            return "redirect:/evento/listaevento";
        }

        // 5. BLOQUE DE NUEVO EVENTO (CORREGIDO)
        evento.setEstado("PROGRAMADO");
        evento.setFechaInicio(fechaInicio);
        evento.setFechaFin(fechaFin);
        eventoService.guardarEvento(evento);

        boolean hayConflicto = false; // Bandera para saber si falló la agenda

        LocalDate diaActual = fechaInicio;
        while (!diaActual.isAfter(fechaFin)) {
            Agenda nuevaAgenda = new Agenda();
            nuevaAgenda.setEspacio(esp);
            nuevaAgenda.setFecha(diaActual);
            
            if (diaActual.equals(fechaInicio)) {
                nuevaAgenda.setHoraInicio(horaInicio);
            } else {
                nuevaAgenda.setHoraInicio(LocalTime.of(0, 0)); 
            }

            if (diaActual.equals(fechaFin)) {
                nuevaAgenda.setHoraFin(horaFin);
            } else {
                nuevaAgenda.setHoraFin(LocalTime.of(23, 59)); 
            }

            if (!agendaService.verificarDisponibilidad(nuevaAgenda)) {
                hayConflicto = true;
                break; // Salimos del bucle si hay choque
            }

            nuevaAgenda.setEvento(evento);
            nuevaAgenda.setEstadoDisponibilidad("RESERVADO");
            agendaService.guardarAgenda(nuevaAgenda);

            diaActual = diaActual.plusDays(1);
        }

        // Si hubo choque, borramos el evento a medias y avisamos
        if (hayConflicto) {
            eventoService.eliminarEvento(evento.getIdEvento()); 
            attributes.addFlashAttribute("error", "El espacio está ocupado en el horario seleccionado.");
            return "redirect:/evento/nuevoevento"; 
        }

        // 🔥 GENERACIÓN AUTOMÁTICA DE QRs AL CREAR EL EVENTO 🔥
        try {
            asistenciaService.generarQrsDelEvento(evento);
        } catch (Exception e) {
            System.out.println("Error al generar QRs automáticos: " + e.getMessage());
        }

        attributes.addFlashAttribute("msg", "Evento registrado y agendado correctamente.");
        return "redirect:/evento/listaevento";
    }

    // Ruta para desactivar un evento (borrado lógico)
    @GetMapping("/eliminar/{id}")
    public String eliminarEvento(@PathVariable("id") int idEvt, RedirectAttributes attributes) {
        eventoService.eliminarEvento(idEvt);
        attributes.addFlashAttribute("msg", "Evento desactivado correctamente");
        return "redirect:/evento/listaevento";
    }

    // Ruta para cancelar un evento (cambia estado a CANCELADO)
    @GetMapping("/cancelar/{id}")
    public String cancelarEvento(@PathVariable("id") int idEvt, RedirectAttributes attributes) {
        Evento evento = eventoService.buscarEventoPorId(idEvt);
        if (evento != null) {
            evento.setEstado("CANCELADO");
            eventoService.guardarEvento(evento);
            
            // Notifico a los inscritos sobre la cancelación
            List<Inscripcion> inscritos = inscripcionService.buscarInscripcionesPorEvento(idEvt);
            for (Inscripcion ins : inscritos) {
                if (!"CANCELADO".equals(ins.getEstado())) {
                    notificacionService.enviarNotificacion(
                        ins.getEstudiante(),
                        "Evento cancelado",
                        "El evento '" + evento.getTitulo() + "' ha sido cancelado.",
                        "SISTEMA"
                    );
                }
            }
            
            attributes.addFlashAttribute("msg", "Evento cancelado correctamente. Se notificó a los inscritos.");
        }
        return "redirect:/evento/editar/" + idEvt;
    }

    // Ruta para reactivar un evento (cambia estado a PROGRAMADO)
    @GetMapping("/reactivar/{id}")
    public String reactivarEvento(@PathVariable("id") int idEvt, RedirectAttributes attributes) {
        Evento evento = eventoService.buscarEventoPorId(idEvt);
        if (evento != null) {
            evento.setEstado("PROGRAMADO");
            eventoService.guardarEvento(evento);

            // Notifico a los inscritos que el evento se reactivó
            List<Inscripcion> inscritos = inscripcionService.buscarInscripcionesPorEvento(idEvt);
            for (Inscripcion ins : inscritos) {
                if (!"CANCELADO".equals(ins.getEstado())) {
                    notificacionService.enviarNotificacion(
                        ins.getEstudiante(),
                        "Evento reactivado",
                        "El evento '" + evento.getTitulo() + "' ha sido reactivado y vuelve a estar disponible.",
                        "SISTEMA"
                    );
                }
            }

            attributes.addFlashAttribute("msg", "Evento reactivado correctamente. Ahora está PROGRAMADO.");
        }
        return "redirect:/evento/editar/" + idEvt;
    }

    @GetMapping("/editarEstado/{id}")
    public String editarEstadoEvento(@PathVariable("id") int idEvt, Model model) {
        Evento evento = eventoService.buscarEventoPorId(idEvt);
        model.addAttribute("evento", evento);
        List<String> estados = Arrays.asList("PROGRAMADO", "EN_RIESGO", "MANTENIDO", 
                                             "REPROGRAMADO", "CAMBIO_UBICACION", "CANCELADO", "FINALIZADO");
        model.addAttribute("estados", estados);
        return "evento/formEstado";
    }

    @PostMapping("/guardarEstado")
    public String guardarEstadoEvento(@RequestParam("idEvento") int idEvt, 
                                      @RequestParam("estado") String nuevoEstado, 
                                      RedirectAttributes attributes) {
        Evento evento = eventoService.buscarEventoPorId(idEvt);
        if (evento != null) {
            evento.setEstado(nuevoEstado);
            eventoService.guardarEvento(evento);
            
            if ("CANCELADO".equals(nuevoEstado)) {
                List<Inscripcion> inscritos = inscripcionService.buscarInscripcionesPorEvento(idEvt);
                for (Inscripcion ins : inscritos) {
                    if (!"CANCELADO".equals(ins.getEstado())) {
                        notificacionService.enviarNotificacion(
                            ins.getEstudiante(),
                            "Evento cancelado",
                            "El evento '" + evento.getTitulo() + "' ha sido cancelado.",
                            "SISTEMA"
                        );
                    }
                }
            }
            
            attributes.addFlashAttribute("msg", "Estado del evento actualizado a: " + nuevoEstado);
        }
        return "redirect:/evento/listaevento";
    }

    @GetMapping("/detalle/{id}")
    public String verDetalleEvento(@PathVariable("id") int idEvt, 
                                   @RequestParam(value = "origen", required = false, defaultValue = "lista") String origen, 
                                   Model model) {
        Evento evento = eventoService.buscarEventoPorId(idEvt);
        model.addAttribute("evento", evento);
        
        List<Agenda> agendas = agendaService.buscarAgendaPorEvento(idEvt);
        if (agendas != null && !agendas.isEmpty()) {
            model.addAttribute("agenda", agendas.get(0));
        } else {
            model.addAttribute("agenda", null);
        }

        List<Inscripcion> inscripciones = inscripcionService.buscarInscripcionesPorEvento(idEvt);
        long totalInscritos = inscripciones.stream()
                .filter(i -> "INSCRITO".equals(i.getEstado()))
                .count();
        model.addAttribute("totalInscritos", totalInscritos);
        model.addAttribute("origen", origen);
        
        return "evento/detalleEvento";
    }
}