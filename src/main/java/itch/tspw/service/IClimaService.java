package itch.tspw.service;

import java.util.Map;
import itch.tspw.model.Clima;

public interface IClimaService {
    // Consulta el clima para un evento y lo guarda
    Clima consultarClimaParaEvento(int idEvento) throws Exception;
    
    // Obtiene el último clima guardado de un evento
    Clima obtenerUltimoClima(int idEvento);
    
    // NUEVO: Obtiene el clima actual de una ciudad (sin evento)
    Map<String, Object> obtenerClimaActual() throws Exception;
}