package itch.tspw.service;

import java.util.List;
import itch.tspw.model.Agenda;

public interface IAgendaService {
    
    // Método para verificar si un espacio está disponible en una fecha y horario específico.
    // Devuelve true si está libre, o false si hay un traslape con otro evento.
    boolean verificarDisponibilidad(Agenda agenda);
    
    // Método para guardar un registro en la agenda (reservar el espacio).
    void guardarAgenda(Agenda agenda);

    // Método para buscar las agendas asociadas a un evento específico.
    // Ahora devuelve una LISTA porque un evento puede durar varios días y ocupar varios registros.
    List<Agenda> buscarAgendaPorEvento(int idEvento);
    
    // Método para traer todas las agendas registradas.
    // Lo uso para mostrar la tabla general de ocupación de espacios.
    List<Agenda> buscarTodasAgendas();
    
    void eliminarAgenda(int idAgenda);
}