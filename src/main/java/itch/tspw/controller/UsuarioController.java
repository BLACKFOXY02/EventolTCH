package itch.tspw.controller;

import java.util.Arrays;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import itch.tspw.model.Usuario;
import itch.tspw.service.IUsuarioService;

@Controller
@RequestMapping("/usuario")
public class UsuarioController {

    @Autowired
    private IUsuarioService usuarioService;

    // 1. Mostrar la lista de usuarios
    @GetMapping("/lista")
    public String listaUsuarios(Model model) {
        List<Usuario> lista = usuarioService.buscarTodosUsuariosActivos();
        model.addAttribute("usuarios", lista);
        return "usuario/listaUsuarios"; // templates/usuario/listaUsuarios.html
    }

    // 2. Mostrar el formulario de edición
    @GetMapping("/editar/{id}")
    public String editarUsuario(@PathVariable("id") int id, Model model) {
        Usuario usuario = usuarioService.buscarUsuarioPorId(id);
        model.addAttribute("usuario", usuario);
        
        // Pasamos los roles disponibles para el select
        List<String> roles = Arrays.asList("ESTUDIANTE", "DOCENTE", "ORGANIZADOR", "ADMINISTRADOR");
        model.addAttribute("roles", roles);
        
        return "usuario/formUsuario"; // templates/usuario/formUsuario.html
    }

    // 3. Guardar los cambios
    @PostMapping("/guardar")
    public String guardarUsuario(Usuario usuario, 
                                 @RequestParam("nuevoRol") String nuevoRol,
                                 RedirectAttributes attributes) {
        usuarioService.guardarUsuario(usuario, nuevoRol);
        attributes.addFlashAttribute("msg", "Usuario actualizado correctamente.");
        return "redirect:/usuario/lista";
    }

    // 4. Eliminar (Borrado lógico)
    @GetMapping("/eliminar/{id}")
    public String eliminarUsuario(@PathVariable("id") int id, RedirectAttributes attributes) {
        usuarioService.eliminarUsuario(id);
        attributes.addFlashAttribute("msg", "Usuario desactivado correctamente.");
        return "redirect:/usuario/lista";
    }
}