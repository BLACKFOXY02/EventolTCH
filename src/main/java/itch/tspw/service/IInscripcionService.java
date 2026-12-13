package itch.tspw.service;

import java.util.List;
import itch.tspw.model.Inscripcion;

// Defino la interfaz que establece los métodos que debe tener el servicio de Inscripciones
public interface IInscripcionService {

    // Método para inscribir a un estudiante. 
    // Lanza una excepción si el estudiante ya está registrado en el evento.
    void inscribirEstudiante(Inscripcion inscripcion) throws Exception;
    
    // Método para cancelar una inscripción. 
    // Aquí es donde ocurre la magia: se libera el lugar y sube el de la lista de espera.
    void cancelarInscripcion(int idInscripcion);
    
    // Método para traer todas las inscripciones asociadas a un evento específico.
    // Lo uso para llenar las tablas de la vista de inscripciones.
    List<Inscripcion> buscarInscripcionesPorEvento(int idEvento);
    
    // Método para traer todas las inscripciones del sistema (útil para reportes o validaciones globales).
    List<Inscripcion> buscarTodasInscripciones();
}