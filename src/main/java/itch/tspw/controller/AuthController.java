package itch.tspw.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import itch.tspw.model.Autenticacion;
import itch.tspw.model.Usuario;
import itch.tspw.repository.AutenticacionRepository;
import itch.tspw.repository.UsuarioRepository;

@Controller
public class AuthController {

    @Autowired
    private UsuarioRepository repoUsuario;
    @Autowired
    private AutenticacionRepository repoAuth;
    @Autowired
    private PasswordEncoder passwordEncoder;

    @GetMapping("/login")
    public String login() {
        return "login"; 
    }

    @GetMapping("/registro")
    public String mostrarRegistro(Model model) {
        model.addAttribute("usuario", new Usuario()); 
        return "registro"; 
    }

    @PostMapping("/registro/guardar")
    public String guardarRegistro(
            @RequestParam("nombre") String nombre,
            @RequestParam("apellidos") String apellidos,
            @RequestParam("numeroControlOrfc") String numeroControlOrfc,
            @RequestParam("email") String email,
            @RequestParam("username") String username,
            @RequestParam("password") String password,
            RedirectAttributes attributes) {

        //Validar que el username no exista
        if (repoAuth.findByUsername(username) != null) {
            attributes.addFlashAttribute("error", "El nombre de usuario ya está en uso.");
            return "redirect:/registro";
        }

        //  Validar que el número de control / RFC no esté registrado
        if (repoUsuario.findByNumeroControlOrfc(numeroControlOrfc.toUpperCase()).isPresent()) {
            attributes.addFlashAttribute("error", "El número de control o RFC ya está registrado en el sistema.");
            return "redirect:/registro";
        }

        // Validar que el email no esté registrado
        boolean emailExiste = repoUsuario.findAll().stream()
                .anyMatch(u -> u.getEmail() != null && u.getEmail().equalsIgnoreCase(email));
        if (emailExiste) {
            attributes.addFlashAttribute("error", "El correo electrónico ya está registrado en el sistema.");
            return "redirect:/registro";
        }

        //VALIDACIÓN DE FORMATO DE NÚMERO DE CONTROL / RFC
        String regexControlOrfc = "^([0-9]{8,10}|[LC][0-9]{9,10}|[A-ZÑ&]{4}[0-9]{6}[A-Z0-9]{3})$";
        if (!numeroControlOrfc.toUpperCase().matches(regexControlOrfc)) {
            attributes.addFlashAttribute("error", "El número de control o RFC no tiene un formato válido.");
            return "redirect:/registro";
        }

        // VALIDACIÓN DE FORMATO DE EMAIL INSTITUCIONAL
        String regexEmail = "^[a-zA-Z0-9._%+-]+@chilpancingo\\.tecnm\\.mx$";
        if (!email.matches(regexEmail)) {
            attributes.addFlashAttribute("error", "El correo electrónico debe ser institucional (@chilpancingo.tecnm.mx).");
            return "redirect:/registro";
        }

        //  Crear el Usuario manualmente (como INVITADO por defecto)
        Usuario usuario = new Usuario();
        usuario.setNombre(nombre);
        usuario.setApellidos(apellidos);
        usuario.setNumeroControlOrfc(numeroControlOrfc.toUpperCase()); // Lo guardo en mayúsculas
        usuario.setEmail(email.toLowerCase()); // Lo guardo en minúsculas
        usuario.setEstado(1);
        usuario.setTipoUsuario("INVITADO"); 
        
        repoUsuario.save(usuario); 

        // Crear la Autenticación (con rol de INVITADO)
        Autenticacion auth = new Autenticacion();
        auth.setUsuario(usuario);
        auth.setUsername(username);
        auth.setPasswordHash(passwordEncoder.encode(password)); 
        auth.setRol("ROLE_INVITADO"); 
        repoAuth.save(auth);

        attributes.addFlashAttribute("msg", "Registro exitoso. Ahora puedes iniciar sesión como Invitado.");
        return "redirect:/login";
    }
}