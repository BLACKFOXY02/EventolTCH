package itch.tspw.service.jpa;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Service;

import itch.tspw.model.Autenticacion;
import itch.tspw.model.Usuario;
import itch.tspw.repository.AutenticacionRepository;
import itch.tspw.repository.UsuarioRepository;
import itch.tspw.service.IUsuarioService;

// Marco esta clase como el servicio principal para que Spring la inyecte por defecto
@Service
@Primary
public class UsuarioServiceJpa implements IUsuarioService {

    // Inyecto el repositorio de usuarios para comunicarme con la base de datos
    @Autowired
    private UsuarioRepository repoUsuario;
    
    // Inyecto el repositorio de autenticación para actualizar los roles
    @Autowired
    private AutenticacionRepository repoAuth;

    @Override
    public List<Usuario> buscarTodosUsuariosActivos() {
        // Retorno solo los usuarios con estado 1 (Activos)
        return repoUsuario.findByEstado(1);
    }

    @Override
    public Usuario buscarUsuarioPorId(int idUsuario) {
        // Uso Optional para manejar de forma segura si el ID no existe
        Optional<Usuario> optional = repoUsuario.findById(idUsuario);
        return optional.orElse(null);
    }

    @Override
    public void guardarUsuario(Usuario usuario, String nuevoRol) {
        // 1. Actualizo el tipoUsuario en la entidad Usuario
        if (nuevoRol != null && !nuevoRol.isEmpty()) {
            String tipoLimpio = nuevoRol.replace("ROLE_", "");
            usuario.setTipoUsuario(tipoLimpio);
        }
        repoUsuario.save(usuario);

        // 2. Actualizo el rol en la entidad Autenticacion
        if (nuevoRol != null && !nuevoRol.isEmpty()) {
            // Busco la autenticación por el ID del usuario (no confío en el objeto del formulario)
            Autenticacion authReal = repoAuth.findById(usuario.getIdUsuario()).orElse(null);
            
            // Si no la encuentra por ID de autenticación, la busco por ID de usuario
            if (authReal == null) {
                authReal = repoAuth.findAll().stream()
                        .filter(a -> a.getUsuario() != null && a.getUsuario().getIdUsuario().equals(usuario.getIdUsuario()))
                        .findFirst().orElse(null);
            }

            if (authReal != null) {
                // Le agrego el prefijo ROLE_ si no lo tiene
                if (!nuevoRol.startsWith("ROLE_")) {
                    nuevoRol = "ROLE_" + nuevoRol;
                }
                authReal.setRol(nuevoRol);
                repoAuth.save(authReal); // Guardo el cambio en la base de datos
            }
        }
    }

    @Override
    public void eliminarUsuario(int idUsuario) {
        // Aplico el borrado lógico: busco el usuario, lo cambio a estado 0 y lo guardo
        Usuario usuario = buscarUsuarioPorId(idUsuario);
        if (usuario != null) {
            usuario.setEstado(0);
            repoUsuario.save(usuario);
        }
    }
}