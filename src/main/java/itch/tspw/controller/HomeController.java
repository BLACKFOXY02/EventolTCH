package itch.tspw.controller;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import itch.tspw.model.Evento;
import itch.tspw.model.Inscripcion;
import itch.tspw.model.Usuario;
import itch.tspw.repository.UsuarioRepository;
import itch.tspw.service.IEventoService;
import itch.tspw.service.IInscripcionService;

// Le indico a Spring que esta clase es un controlador web
@Controller
public class HomeController {

    // Inyecto el servicio de eventos para obtener la lista de eventos
    @Autowired
    private IEventoService eventoService;
    
    // Inyecto el servicio de inscripciones para saber en qué eventos está inscrito el usuario
    @Autowired
    private IInscripcionService inscripcionService;
    
    // Inyecto el repositorio de usuarios para buscar al usuario logueado
    @Autowired
    private UsuarioRepository repoUsuario;

    // Método auxiliar para verificar si el usuario está autenticado (no es anónimo)
    private boolean estaAutenticado(Authentication authentication) {
        return authentication != null
                && authentication.isAuthenticated()
                && !"anonymousUser".equals(authentication.getPrincipal());
    }

    // Ruta raíz: si el usuario está logueado, muestra el index; si no, lo redirige al host
    @GetMapping("/")
    public String inicio(Model model, Authentication authentication) {
        if (!estaAutenticado(authentication)) {
            return "redirect:/host";
        }
        cargarDatosHome(model, authentication);
        return "index";
    }

    // Ruta del host: muestra el index tanto para usuarios logueados como para invitados
    @GetMapping("/host")
    public String host(Model model, Authentication authentication) {
        cargarDatosHome(model, authentication);
        return "index";
    }

    // Método auxiliar para cargar los eventos y las inscripciones del usuario en el modelo
    private void cargarDatosHome(Model model, Authentication authentication) {
        // 1. Obtengo todos los eventos
        List<Evento> todosLosEventos = eventoService.buscarTodosEventos();

        // 2. Filtro los eventos: solo los que no han finalizado y no están cancelados
        List<Evento> eventosFiltrados = todosLosEventos.stream()
                // CORRECCIÓN: Evitamos NullPointerException si la fecha de fin es nula
                .filter(evt -> evt.getFechaFin() != null) 
                .filter(evt -> !evt.getFechaFin().isBefore(LocalDate.now(java.time.ZoneId.of("America/Mexico_City"))))
                .filter(evt -> !"CANCELADO".equals(evt.getEstado()) && !"FINALIZADO".equals(evt.getEstado()))
                .collect(Collectors.toList());

        model.addAttribute("listaEvento", eventosFiltrados);

        // 3. Si el usuario está logueado, busco sus inscripciones
        if (estaAutenticado(authentication)) {
            String username = authentication.getName();

            // Busco al usuario en la base de datos por su username
            Usuario usuarioLogueado = repoUsuario.findAll().stream()
                    .filter(u -> u.getAutenticacion() != null && username.equals(u.getAutenticacion().getUsername()))
                    .findFirst().orElse(null);

            if (usuarioLogueado != null) {
                // Armo el nombre completo igual que se guarda en las inscripciones
                String nombreCompleto = usuarioLogueado.getNombre() + " " + usuarioLogueado.getApellidos()
                        + " (" + usuarioLogueado.getNumeroControlOrfc() + ")";

                // Busco todas las inscripciones del usuario que no estén canceladas
                List<Inscripcion> misInscripciones = inscripcionService.buscarTodasInscripciones().stream()
                        .filter(i -> i.getEstudiante().equals(nombreCompleto) && !"CANCELADO".equals(i.getEstado()))
                        .collect(Collectors.toList());

                // Extraigo los IDs de los eventos y las inscripciones
                List<Integer> misEventosIds = misInscripciones.stream()
                        .map(i -> i.getEvento().getIdEvento())
                        .collect(Collectors.toList());

                List<Integer> misInscripcionesIds = misInscripciones.stream()
                        .map(i -> i.getIdInscripcion())
                        .collect(Collectors.toList());
                
                // Creo un mapa con el estado de cada inscripción (INSCRITO, PENDIENTE_APROBACION, etc.)
                Map<Integer, String> estadosInscripciones = misInscripciones.stream()
                        .collect(Collectors.toMap(
                            i -> i.getEvento().getIdEvento(), 
                            i -> i.getEstado()
                        ));

                // Envío estos datos a la vista para que sepa qué botones mostrar
                model.addAttribute("misEventosIds", misEventosIds);
                model.addAttribute("misInscripcionesIds", misInscripcionesIds);
                model.addAttribute("estadosInscripciones", estadosInscripciones);
            }
        }
    }
}