package itch.tspw.service;

import java.util.List;
import itch.tspw.model.Notificacion;

public interface INotificacionService {
    // Método para enviar/crear una notificación
    void enviarNotificacion(String usuario, String titulo, String mensaje, String tipo);
    
    // Método para traer las notificaciones de un usuario
    List<Notificacion> buscarNotificacionesPorUsuario(String usuario);
    
    // Método para contar las no leídas
    long contarNoLeidas(String usuario);
    
    // Método para marcar una notificación como leída
    void marcarComoLeida(int idNotificacion);
}