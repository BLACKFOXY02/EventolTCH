package itch.tspw.service;

import java.util.List;
import itch.tspw.model.Constancia;

// Defino la interfaz que establece los métodos que debe tener el servicio de Constancias
public interface IConstanciaService {
    
    // Genera el PDF y guarda la constancia en la BD
    void generarConstancia(String estudiante, int idEvento, String plantilla) throws Exception;
    
    // Busca las constancias de un evento
    List<Constancia> buscarConstanciasPorEvento(int idEvento);
    
    // Busca todas las constancias del sistema
    List<Constancia> buscarTodasConstancias();
}