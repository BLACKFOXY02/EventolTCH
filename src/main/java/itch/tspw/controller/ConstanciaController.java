package itch.tspw.controller;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import itch.tspw.model.Constancia;
import itch.tspw.model.Evento;
import itch.tspw.model.Inscripcion;
import itch.tspw.model.Usuario;
import itch.tspw.repository.UsuarioRepository;
import itch.tspw.service.IConstanciaService;
import itch.tspw.service.IEventoService;
import itch.tspw.service.IInscripcionService;
import itch.tspw.service.IAsistenciaService;

// Le indico a Spring que esta clase es un controlador web
@Controller
// Defino que todas las rutas de esta clase empezarán con /constancia
@RequestMapping("/constancia")
public class ConstanciaController {

    // Inyecto los servicios y repositorios necesarios
    @Autowired
    private IConstanciaService constanciaService;
    @Autowired
    private IEventoService eventoService;
    @Autowired
    private IInscripcionService inscripcionService;
    @Autowired
    private IAsistenciaService asistenciaService;
    
    @Autowired
    private UsuarioRepository repoUsuario; // NUEVO

    // Ruta para ver la lista de constancias de un evento específico
    @GetMapping("/lista/{idEvento}")
    public String verLista(@PathVariable("idEvento") int idEvento, Model model) {
        Evento evento = eventoService.buscarEventoPorId(idEvento);
        List<Constancia> constancias = constanciaService.buscarConstanciasPorEvento(idEvento);
        List<Inscripcion> inscritos = inscripcionService.buscarInscripcionesPorEvento(idEvento);
        
        model.addAttribute("evento", evento);
        model.addAttribute("constancias", constancias);
        model.addAttribute("inscritos", inscritos);
        return "constancia/listaConstancias";
    }

    // Ruta para ver la lista general de constancias (con filtro de privacidad)
    @GetMapping("/listaGeneral")
    public String verListaGeneral(Model model, Authentication authentication) {
        // 1. Obtengo el username de la sesión
        String username = authentication.getName();
        
        // 2. Verifico si el usuario es Admin u Organizador
        boolean esAdminUOrg = authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN") || a.getAuthority().equals("ROLE_ORGANIZADOR"));
        
        List<Constancia> constancias;
        
        if (esAdminUOrg) {
            // Si es Admin u Organizador, ve TODAS las constancias
            constancias = constanciaService.buscarTodasConstancias();
        } else {
            // Si es Alumno/Docente/Invitado, SOLO ve las suyas
            // Busco su nombre real para que coincida con el guardado en la constancia
            Usuario usuarioLogueado = repoUsuario.findAll().stream()
                    .filter(u -> u.getAutenticacion() != null && u.getAutenticacion().getUsername().equals(username))
                    .findFirst().orElse(null);
            
            if (usuarioLogueado != null) {
                String nombreFormateado = usuarioLogueado.getNombre() + " " + usuarioLogueado.getApellidos() + " (" + usuarioLogueado.getNumeroControlOrfc() + ")";
                constancias = constanciaService.buscarTodasConstancias().stream()
                        .filter(c -> c.getEstudiante().equals(nombreFormateado))
                        .collect(Collectors.toList());
            } else {
                // Si no se encuentra el usuario, devuelvo una lista vacía
                constancias = List.of();
            }
        }
        
        model.addAttribute("constancias", constancias);
        return "constancia/listaGeneral";
    }

    // Ruta para generar una constancia manualmente
    @GetMapping("/generar/{idEvento}")
    public String generarConstancia(@PathVariable("idEvento") int idEvento, 
                                    @RequestParam("estudiante") String estudiante,
                                    RedirectAttributes attributes) {
        
        try {
            // Valido que el estudiante haya asistido al evento
            boolean asistio = asistenciaService.verificarAsistenciaPorNombreYEvento(estudiante, idEvento);
            
            if (!asistio) {
                attributes.addFlashAttribute("error", "No se puede generar la constancia: El estudiante no ha registrado asistencia a este evento.");
                return "redirect:/constancia/lista/" + idEvento;
            }

            // Genero la constancia
            constanciaService.generarConstancia(estudiante, idEvento, "default");
            attributes.addFlashAttribute("msg", "Constancia generada correctamente para: " + estudiante);
            
        } catch (Exception e) {
            attributes.addFlashAttribute("error", "Error al generar constancia: " + e.getMessage());
        }
        
        return "redirect:/constancia/lista/" + idEvento;
    }
}