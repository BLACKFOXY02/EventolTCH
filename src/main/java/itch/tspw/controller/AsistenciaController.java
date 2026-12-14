package itch.tspw.controller;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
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
import itch.tspw.model.Asistencia;
import itch.tspw.model.CodigoQR;
import itch.tspw.model.Evento;
import itch.tspw.model.Inscripcion;
import itch.tspw.model.Usuario;
import itch.tspw.repository.CodigoQRRepository;
import itch.tspw.repository.UsuarioRepository;
import itch.tspw.service.IAgendaService;
import itch.tspw.service.IAsistenciaService;
import itch.tspw.service.IEventoService;
import itch.tspw.service.IInscripcionService;

// Le indico a Spring que esta clase es un controlador web
@Controller
// Defino que todas las rutas de esta clase empezarán con /asistencia
@RequestMapping("/asistencia")
public class AsistenciaController {

    @Autowired
    private IAsistenciaService asistenciaService;
    
    @Autowired
    private IEventoService eventoService;
    
    @Autowired
    private CodigoQRRepository repoQr;
    
    @Autowired
    private IAgendaService agendaService; 

    @Autowired
    private IInscripcionService inscripcionService;

    @Autowired
    private UsuarioRepository repoUsuario;

    // Ruta principal del panel de asistencia
    @GetMapping("/panel")
    public String mostrarPanel(Model model, Authentication authentication,
                               @RequestParam(value = "anio", required = false) Integer anio,
                               @RequestParam(value = "mes", required = false) Integer mes) {
        
        // Verifico si el usuario es Admin, Organizador o Docente
        boolean esAdminUOrg = authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN") || 
                               a.getAuthority().equals("ROLE_ORGANIZADOR") || 
                               a.getAuthority().equals("ROLE_DOCENTE"));
        
        if (esAdminUOrg) {
            // ==========================================
            // LÓGICA PARA ADMIN / ORGANIZADOR / DOCENTE
            // ==========================================
            List<Evento> eventos = eventoService.buscarTodosEventos();
            
            if (anio != null) {
                eventos = eventos.stream()
                        .filter(evt -> evt.getFechaInicio().getYear() == anio)
                        .toList();
            }
            if (mes != null) {
                eventos = eventos.stream()
                        .filter(evt -> evt.getFechaInicio().getMonthValue() == mes)
                        .toList();
            }

            List<Map<String, Object>> tarjetasEventos = new ArrayList<>();
            String ipLocal = "192.168.0.6"; 
            String urlBase = "http://" + ipLocal + ":8080/asistencia/escanear/";
            
            for (Evento evt : eventos) {
                Map<String, Object> tarjeta = new HashMap<>();
                tarjeta.put("evento", evt);
                
                List<CodigoQR> qrs = repoQr.findByEventoIdEvento(evt.getIdEvento());
                
                if (qrs != null && !qrs.isEmpty()) {
                    CodigoQR qrMostrar = qrs.get(0);
                    tarjeta.put("tieneQr", true);
                    tarjeta.put("qr", qrMostrar);
                    
                    List<Agenda> agendas = agendaService.buscarAgendaPorEvento(evt.getIdEvento());
                    if (agendas != null) {
                        List<Agenda> agendasValidas = agendas.stream()
                                .filter(a -> a.getIdAgenda() != null && a.getHoraInicio() != null && a.getHoraFin() != null)
                                .toList();
                        
                        if (!agendasValidas.isEmpty()) {
                            tarjeta.put("fecha", agendasValidas.get(0).getFecha());
                            tarjeta.put("horaInicio", agendasValidas.get(0).getHoraInicio());
                            tarjeta.put("horaFin", agendasValidas.get(agendasValidas.size() - 1).getHoraFin());
                        } else {
                            tarjeta.put("fecha", evt.getFechaInicio());
                            tarjeta.put("horaInicio", null);
                            tarjeta.put("horaFin", null);
                        }
                    } else {
                        tarjeta.put("fecha", evt.getFechaInicio());
                        tarjeta.put("horaInicio", null);
                        tarjeta.put("horaFin", null);
                    }

                    String urlCompleta = urlBase + qrMostrar.getCodigoHash();
                    tarjeta.put("imagenBase64", asistenciaService.generarImagenQrBase64(urlCompleta));
                    
                    List<Asistencia> listaAsistencias = asistenciaService.buscarAsistenciasPorEvento(evt.getIdEvento());
                    tarjeta.put("listaAsistencias", listaAsistencias);
                    tarjeta.put("totalAsistentes", listaAsistencias.size());

                    // Verifico si el usuario logueado (Staff) está inscrito en este evento
                    boolean usuarioEstaInscrito = false;
                    String username = authentication.getName();
                    Usuario usuarioLogueado = repoUsuario.findAll().stream()
                            .filter(u -> u.getAutenticacion() != null && u.getAutenticacion().getUsername().equals(username))
                            .findFirst().orElse(null);
                    
                    if (usuarioLogueado != null) {
                        String nombreFormateado = usuarioLogueado.getNombre() + " " + usuarioLogueado.getApellidos() + " (" + usuarioLogueado.getNumeroControlOrfc() + ")";
                        usuarioEstaInscrito = inscripcionService.buscarInscripcionesPorEvento(evt.getIdEvento()).stream()
                                .anyMatch(i -> i.getEstudiante().equals(nombreFormateado) && !"CANCELADO".equals(i.getEstado()));
                    }
                    tarjeta.put("usuarioEstaInscrito", usuarioEstaInscrito);
                    
                } else {
                    tarjeta.put("tieneQr", false);
                    tarjeta.put("fecha", evt.getFechaInicio());
                    tarjeta.put("horaInicio", null);
                    tarjeta.put("horaFin", null);
                }
                
                tarjetasEventos.add(tarjeta);
            }
            
            model.addAttribute("esAdminUOrg", true); 
            model.addAttribute("tarjetas", tarjetasEventos);
            model.addAttribute("anioSeleccionado", anio);
            model.addAttribute("mesSeleccionado", mes);
            return "asistencia/panel";
            
        } else {
            // ==========================================
            // LÓGICA PARA ALUMNO / INVITADO CON FILTROS
            // ==========================================
            String username = authentication.getName();
            Usuario usuario = repoUsuario.findAll().stream()
                    .filter(u -> u.getAutenticacion() != null && u.getAutenticacion().getUsername().equals(username))
                    .findFirst().orElse(null);
            
            if (usuario == null) return "redirect:/";

            String nombreFormateado = usuario.getNombre() + " " + usuario.getApellidos() + " (" + usuario.getNumeroControlOrfc() + ")";
            
            List<Inscripcion> misInscripciones = inscripcionService.buscarTodasInscripciones().stream()
                    .filter(i -> i.getEstudiante().equals(nombreFormateado) && !"CANCELADO".equals(i.getEstado()))
                    .collect(Collectors.toList());
            
            if (anio != null) {
                misInscripciones = misInscripciones.stream()
                        .filter(i -> i.getFechaInscripcion().getYear() == anio)
                        .collect(Collectors.toList());
            }
            if (mes != null) {
                misInscripciones = misInscripciones.stream()
                        .filter(i -> i.getFechaInscripcion().getMonthValue() == mes)
                        .collect(Collectors.toList());
            }
            
            misInscripciones.sort((a, b) -> b.getEvento().getFechaInicio().compareTo(a.getEvento().getFechaInicio()));

            List<Map<String, Object>> filasTabla = new ArrayList<>();
            
            for (Inscripcion ins : misInscripciones) {
                Map<String, Object> fila = new HashMap<>();
                fila.put("evento", ins.getEvento());
                fila.put("inscripcion", ins);
                
                boolean yaAsistio = asistenciaService.buscarAsistenciasPorEvento(ins.getEvento().getIdEvento()).stream()
                        .anyMatch(a -> a.getInscripcion().getIdInscripcion().equals(ins.getIdInscripcion()));
                fila.put("yaAsistio", yaAsistio);
                
                List<Agenda> agendas = agendaService.buscarAgendaPorEvento(ins.getEvento().getIdEvento());
                boolean puedeVerQr = false;
                String imagenBase64 = null;
                
                fila.put("horaInicio", null);
                fila.put("horaFin", null);
                
                if (agendas != null && !agendas.isEmpty()) {
                    Agenda primeraAgenda = agendas.get(0);
                    LocalDateTime inicioEvento = LocalDateTime.of(primeraAgenda.getFecha(), primeraAgenda.getHoraInicio());
                    LocalDateTime ahora = LocalDateTime.now();
                    
                    Agenda ultimaAgenda = agendas.get(agendas.size() - 1);
                    LocalDateTime finEvento = LocalDateTime.of(ultimaAgenda.getFecha(), ultimaAgenda.getHoraFin());
                    
                    fila.put("horaInicio", primeraAgenda.getHoraInicio());
                    fila.put("horaFin", ultimaAgenda.getHoraFin());
                    
                    if (ahora.isAfter(inicioEvento.minusMinutes(30)) && ahora.isBefore(finEvento)) {
                        puedeVerQr = true;
                        
                        // CORRECCIÓN: Buscamos cualquier QR generado para el evento, sin importar la fecha
                        List<CodigoQR> qrsEvento = repoQr.findByEventoIdEvento(ins.getEvento().getIdEvento());
                        CodigoQR qrDelDia = null;
                        if (qrsEvento != null && !qrsEvento.isEmpty()) {
                            qrDelDia = qrsEvento.get(0);
                        }
                        
                        if (qrDelDia != null) {
                            String ipLocal = "192.168.0.6"; 
                            String urlCompleta = "http://" + ipLocal + ":8080/asistencia/escanear/" + qrDelDia.getCodigoHash();
                            imagenBase64 = asistenciaService.generarImagenQrBase64(urlCompleta);
                            fila.put("qr", qrDelDia);
                        }
                    }
                }
                
                fila.put("puedeVerQr", puedeVerQr);
                fila.put("imagenBase64", imagenBase64);
                filasTabla.add(fila);
            }
            
            model.addAttribute("filasTabla", filasTabla);
            model.addAttribute("anioSeleccionado", anio);
            model.addAttribute("mesSeleccionado", mes);
            return "asistencia/panelAlumno";
        }
    }

    // Ruta para generar los QRs de un evento
    @GetMapping("/generarQrs/{idEvento}")
    public String generarQrs(@PathVariable("idEvento") int idEvento, RedirectAttributes attributes) {
        Evento evento = eventoService.buscarEventoPorId(idEvento);
        if (evento != null) {
            asistenciaService.generarQrsDelEvento(evento);
            attributes.addFlashAttribute("msg", "Códigos QR generados correctamente.");
        }
        return "redirect:/asistencia/panel";
    }

    // Ruta para escanear un QR
    @GetMapping("/escanear/{codigoHash}")
    public String escanearQr(@PathVariable("codigoHash") String codigoHash, Model model, Authentication authentication) {
        model.addAttribute("codigoHash", codigoHash);
        
        boolean esAdminUOrg = authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN") || a.getAuthority().equals("ROLE_ORGANIZADOR") || a.getAuthority().equals("ROLE_DOCENTE"));
        
        if (esAdminUOrg) {
            CodigoQR qr = repoQr.findAll().stream().filter(q -> q.getCodigoHash().equals(codigoHash)).findFirst().orElse(null);
            if (qr != null) {
                List<Inscripcion> inscritos = inscripcionService.buscarInscripcionesPorEvento(qr.getEvento().getIdEvento());
                model.addAttribute("inscritos", inscritos);
                model.addAttribute("idEvento", qr.getEvento().getIdEvento());
                return "asistencia/asistenciaManual"; 
            }
        }
        
        String username = authentication.getName();
        Usuario usuarioLogueado = repoUsuario.findAll().stream()
                .filter(u -> u.getAutenticacion() != null && u.getAutenticacion().getUsername().equals(username))
                .findFirst().orElse(null);
                
        if (usuarioLogueado != null) {
            String nombreFormateado = usuarioLogueado.getNombre() + " " + usuarioLogueado.getApellidos() + " (" + usuarioLogueado.getNumeroControlOrfc() + ")";
            model.addAttribute("nombreAlumno", nombreFormateado); 
        }

        return "asistencia/registrarAsistencia";
    }

    // Ruta para que el Docente/Org/Admin se auto-registre su asistencia
    @GetMapping("/auto-registrar/{codigoHash}")
    public String autoRegistrarAsistencia(@PathVariable("codigoHash") String codigoHash, 
                                          Authentication authentication, 
                                          RedirectAttributes attributes) {
        
        CodigoQR qr = repoQr.findAll().stream()
                .filter(q -> q.getCodigoHash().equals(codigoHash))
                .findFirst().orElse(null);

        if (qr == null) {
            attributes.addFlashAttribute("error", "QR no válido.");
            return "redirect:/asistencia/panel";
        }

        String username = authentication.getName();
        Usuario usuarioLogueado = repoUsuario.findAll().stream()
                .filter(u -> u.getAutenticacion() != null && u.getAutenticacion().getUsername().equals(username))
                .findFirst().orElse(null);

        if (usuarioLogueado == null) {
            attributes.addFlashAttribute("error", "No se encontró tu perfil de usuario.");
            return "redirect:/asistencia/panel";
        }

        String nombreFormateado = usuarioLogueado.getNombre() + " " + usuarioLogueado.getApellidos() + " (" + usuarioLogueado.getNumeroControlOrfc() + ")";

        List<Inscripcion> inscripciones = inscripcionService.buscarInscripcionesPorEvento(qr.getEvento().getIdEvento());
        Inscripcion inscripcionActiva = inscripciones.stream()
                .filter(i -> i.getEstudiante().equals(nombreFormateado) && !"CANCELADO".equals(i.getEstado()))
                .findFirst().orElse(null);

        if (inscripcionActiva == null) {
            attributes.addFlashAttribute("error", "No estás inscrito en este evento. Pídele al organizador que te inscriba primero.");
            return "redirect:/asistencia/panel";
        }

        try {
            String mensaje = asistenciaService.registrarAsistenciaPorQr(codigoHash, nombreFormateado);
            attributes.addFlashAttribute("msg", mensaje);
        } catch (Exception e) {
            attributes.addFlashAttribute("error", "Error al registrar asistencia: " + e.getMessage());
        }

        return "redirect:/asistencia/panel";
    }

    // Ruta para registrar la asistencia
    @PostMapping("/registrar")
    public String registrarAsistencia(@RequestParam("codigoHash") String codigoHash, 
                                      @RequestParam("nombreEstudiante") String nombreEstudiante, 
                                      Model model) {
        String mensaje = asistenciaService.registrarAsistenciaPorQr(codigoHash, nombreEstudiante);
        model.addAttribute("mensaje", mensaje);
        model.addAttribute("nombreEstudiante", nombreEstudiante);
        return "asistencia/resultadoAsistencia";
    }
}