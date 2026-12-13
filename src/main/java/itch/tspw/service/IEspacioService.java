package itch.tspw.service;

import java.util.List;
import itch.tspw.model.Espacio;

// Defino la interfaz que establece los métodos que debe tener el servicio de Espacios
public interface IEspacioService {
	
    // Método para obtener la lista de todos los espacios activos.
    // Lo uso para llenar la tabla de la vista y los select del formulario de eventos.
    List<Espacio> buscarTodosEspacios();
    
    // Método para buscar un espacio específico por su ID.
    // Lo uso para cargar los datos en el formulario de edición y para la vista de detalle.
    Espacio buscarEspacioPorId(int idEspacio);
    
    // Método para guardar o actualizar un espacio en la base de datos.
    void guardarEspacio(Espacio espacio);
    
    // Método para desactivar un espacio (borrado lógico).
    // No borra el registro, solo cambia su estatus a 0.
    void eliminarEspacio(int idEspacio);
}