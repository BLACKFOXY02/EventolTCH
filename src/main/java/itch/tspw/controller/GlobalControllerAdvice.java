package itch.tspw.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

import itch.tspw.model.Usuario;
import itch.tspw.repository.UsuarioRepository;
import itch.tspw.service.INotificacionService;

@ControllerAdvice
public class GlobalControllerAdvice {

    @Autowired
    private INotificacionService notificacionService;

    @Autowired
    private UsuarioRepository repoUsuario;

    @ModelAttribute("notificacionesNoLeidas")
    public long cargarContadorNotificaciones(Authentication authentication) {
        // Si no hay usuario logueado, el contador es 0
        if (authentication == null || !authentication.isAuthenticated() || "anonymousUser".equals(authentication.getName())) {
            return 0;
        }

        // Busca al usuario logueado para obtener su nombre real
        String username = authentication.getName();
        Usuario usuarioLogueado = repoUsuario.findAll().stream()
                .filter(u -> u.getAutenticacion() != null && u.getAutenticacion().getUsername().equals(username))
                .findFirst().orElse(null);

        if (usuarioLogueado != null) {
            String nombreCompleto = usuarioLogueado.getNombre() + " " + usuarioLogueado.getApellidos();
            
            // Retorna SOLO las no leídas de este usuario
            return notificacionService.contarNoLeidas(nombreCompleto);
        }

        return 0;
    }
}