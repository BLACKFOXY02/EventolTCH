package itch.tspw.service;

import java.util.List;
import itch.tspw.model.Usuario;

// Defino la interfaz que establece los métodos que debe tener el servicio de Usuarios
public interface IUsuarioService {
    
    // Método para obtener la lista de todos los usuarios activos.
    List<Usuario> buscarTodosUsuariosActivos();
    
    // Método para buscar un usuario específico por su ID.
    Usuario buscarUsuarioPorId(int idUsuario);
    
    // Método para guardar o actualizar un usuario, incluyendo el cambio de rol.
    void guardarUsuario(Usuario usuario, String nuevoRol);
    
    // Método para desactivar un usuario (borrado lógico).
    void eliminarUsuario(int idUsuario);
}