package itch.tspw.service;

import java.util.List;
import itch.tspw.model.Evento;

public interface IEventoService {
    
    // Método para obtener la lista de todos los eventos activos.
    // Lo uso para llenar la tabla de la vista principal de eventos.
    List<Evento> buscarTodosEventos();
    
    // Método para buscar un evento específico por su ID.
    // Lo uso para cargar los datos en el detalle y para el cambio de estado.
    Evento buscarEventoPorId(int idEvento);
    
    // Método para guardar o actualizar un evento en la base de datos.
    void guardarEvento(Evento evento);
    
    // Método para desactivar un evento (borrado lógico).
    // No borra el registro, solo cambia su estatus a 0.
    void eliminarEvento(int idEvento);
}