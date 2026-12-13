package itch.tspw.service;

import java.util.List;
import java.util.Map;

import itch.tspw.model.Asistencia;
import itch.tspw.model.CodigoQR;
import itch.tspw.model.Evento;

// Defino la interfaz que establece los métodos que debe tener el servicio de Asistencia
public interface IAsistenciaService {
    
    // Genera los QRs para todos los días del evento (si no existen)
    void generarQrsDelEvento(Evento evento);
    
    // Obtiene el QR del día de hoy para un evento
    CodigoQR obtenerQrDeHoy(int idEvento);
    
    // Genera la imagen del QR en Base64 (para mostrarla en el HTML)
    String generarImagenQrBase64(String texto);
    
    // Registrar la asistencia de un alumno a través del QR
    String registrarAsistenciaPorQr(String codigoHash, String nombreEstudiante);
    
    // Obtener el conteo de asistencias por evento (útil para reportes)
    Map<Integer, Long> obtenerConteoAsistencias(List<Evento> eventos);
    
    // Buscar todas las asistencias de un evento específico
    List<Asistencia> buscarAsistenciasPorEvento(int idEvento);
    
    // Verificar si un estudiante ya asistió a un evento (por nombre)
    boolean verificarAsistenciaPorNombreYEvento(String estudiante, int idEvento);
    
    // Eliminar las asistencias de un evento (cuando se modifica o cancela)
    void eliminarAsistenciasPorEvento(int idEvento);
}