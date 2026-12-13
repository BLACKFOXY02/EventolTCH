package itch.tspw.controller;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;

import itch.tspw.model.Notificacion;
import itch.tspw.model.Usuario;
import itch.tspw.repository.UsuarioRepository;
import itch.tspw.service.INotificacionService;

// Le indico a Spring que esta clase es un controlador web
@Controller
// Defino que todas las rutas de esta clase empezarán con /notificacion
@RequestMapping("/notificacion")
public class NotificacionController {

    // Inyecto el servicio de notificaciones para usar su lógica de negocio
    @Autowired
    private INotificacionService notificacionService;
    
    // Inyecto el repositorio de usuarios para buscar el nombre real del usuario logueado
    @Autowired
    private UsuarioRepository repoUsuario; 

    // Ruta para mostrar la bandeja de entrada de notificaciones
    @GetMapping("/lista")
    public String mostrarLista(Model model, Authentication authentication) {
        // 1. Obtengo el username de la sesión
        String username = authentication.getName();
        
        // 2. Busco al usuario en la BD para obtener su nombre completo
        Usuario usuarioLogueado = repoUsuario.findAll().stream()
                .filter(u -> u.getAutenticacion() != null && u.getAutenticacion().getUsername().equals(username))
                .findFirst().orElse(null);

        if (usuarioLogueado != null) {
            // Armo el nombre completo igual que como se guardó en la inscripción
            String nombreCompleto = usuarioLogueado.getNombre() + " " + usuarioLogueado.getApellidos();
            
            // 3. Traigo SOLO las notificaciones de este usuario
            List<Notificacion> lista = notificacionService.buscarNotificacionesPorUsuario(nombreCompleto);
            
            // 4. Cuento cuántas no ha leído para el badge de la campanita
            long noLeidas = notificacionService.contarNoLeidas(nombreCompleto);
            
            model.addAttribute("notificaciones", lista);
            model.addAttribute("noLeidas", noLeidas);
        } else {
            // Si por alguna razón no lo encuentra, mando una lista vacía
            model.addAttribute("notificaciones", List.of());
            model.addAttribute("noLeidas", 0);
        }
        
        return "notificacion/listaNotificaciones";
    }

    // Ruta para marcar una notificación como leída
    @GetMapping("/marcar/{id}")
    public String marcarLeida(@PathVariable("id") int id) {
        // Llamo al servicio para cambiar el estado de "leido" a true
        notificacionService.marcarComoLeida(id);
        return "redirect:/notificacion/lista";
    }
}