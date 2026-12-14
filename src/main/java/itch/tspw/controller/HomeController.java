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

@Controller
public class HomeController {

    @Autowired
    private IEventoService eventoService;
    
    @Autowired
    private IInscripcionService inscripcionService;
    
    @Autowired
    private UsuarioRepository repoUsuario;

    private boolean estaAutenticado(Authentication authentication) {
        return authentication != null
                && authentication.isAuthenticated()
                && !"anonymousUser".equals(authentication.getPrincipal());
    }

    @GetMapping("/")
    public String inicio(Model model, Authentication authentication) {
        if (!estaAutenticado(authentication)) {
            return "redirect:/host";
        }
        cargarDatosHome(model, authentication);
        return "index";
    }

    @GetMapping("/host")
    public String host(Model model, Authentication authentication) {
        cargarDatosHome(model, authentication);
        return "index";
    }

    private void cargarDatosHome(Model model, Authentication authentication) {
        // 1. Obtengo todos los eventos
        List<Evento> todosLosEventos = eventoService.buscarTodosEventos();

        // 2. Filtro los eventos: solo los que no han finalizado y no están cancelados
        List<Evento> eventosFiltrados = todosLosEventos.stream()
                .filter(evt -> evt.getFechaFin() != null) 
                .filter(evt -> !evt.getFechaFin().isBefore(LocalDate.now(java.time.ZoneId.of("America/Mexico_City"))))
                .filter(evt -> !"CANCELADO".equals(evt.getEstado()) && !"FINALIZADO".equals(evt.getEstado()))
                .collect(Collectors.toList());

        model.addAttribute("listaEvento", eventosFiltrados);

        // 3. Si el usuario está logueado, busco sus inscripciones
        if (estaAutenticado(authentication)) {
            String username = authentication.getName();

            Usuario usuarioLogueado = repoUsuario.findAll().stream()
                    .filter(u -> u.getAutenticacion() != null && username.equals(u.getAutenticacion().getUsername()))
                    .findFirst().orElse(null);

            if (usuarioLogueado != null) {
                // Armo el nombre completo (con validación de nulos para evitar errores)
                String nom = usuarioLogueado.getNombre() != null ? usuarioLogueado.getNombre() : "";
                String ape = usuarioLogueado.getApellidos() != null ? usuarioLogueado.getApellidos() : "";
                String num = usuarioLogueado.getNumeroControlOrfc() != null ? usuarioLogueado.getNumeroControlOrfc() : "";
                String nombreCompleto = nom + " " + ape + " (" + num + ")";

                // Busco todas las inscripciones del usuario que no estén canceladas
                List<Inscripcion> misInscripciones = inscripcionService.buscarTodasInscripciones().stream()
                        .filter(i -> i.getEstudiante() != null && i.getEstudiante().equals(nombreCompleto) && !"CANCELADO".equals(i.getEstado()))
                        .collect(Collectors.toList());

                // 4. CREACIÓN DE MAPAS (La solución definitiva)
                // Mapa 1: idEvento -> idInscripcion (Para el botón de cancelar)
                Map<Integer, Integer> mapaInscripcionesIds = misInscripciones.stream()
                        .collect(Collectors.toMap(
                            i -> i.getEvento().getIdEvento(), 
                            i -> i.getIdInscripcion()
                        ));

                // Mapa 2: idEvento -> estado (Para saber si mostrar el botón o el mensaje)
                Map<Integer, String> estadosInscripciones = misInscripciones.stream()
                        .collect(Collectors.toMap(
                            i -> i.getEvento().getIdEvento(), 
                            i -> i.getEstado()
                        ));

                model.addAttribute("mapaInscripcionesIds", mapaInscripcionesIds);
                model.addAttribute("estadosInscripciones", estadosInscripciones);
            }
        }
    }
}