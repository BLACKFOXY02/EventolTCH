package itch.tspw.service.jpa;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Service;

import itch.tspw.model.Agenda;
import itch.tspw.repository.AgendaRepository;
import itch.tspw.service.IAgendaService;

// Marco esta clase como el servicio principal para que Spring la inyecte por defecto
@Service
@Primary
public class AgendaServiceJpa implements IAgendaService {

    // Inyecto el repositorio para comunicarme con la base de datos
    @Autowired
    private AgendaRepository repoAgenda;

    @Override
    public boolean verificarDisponibilidad(Agenda agenda) {
        // Primero valido que el objeto no sea nulo y que tenga un espacio asignado
        if (agenda == null || agenda.getEspacio() == null || agenda.getEspacio().getIdEspacio() == null) {
            return false;
        }
        
        // Consulto al repositorio si hay traslapes para ese espacio en la fecha y horas indicadas
        List<Agenda> traslapes = repoAgenda.buscarTraslapes(
                agenda.getEspacio().getIdEspacio(),
                agenda.getFecha(),
                agenda.getHoraInicio(),
                agenda.getHoraFin()
        );
        // Si la lista de traslapes está vacía, el espacio está disponible
        return traslapes.isEmpty();
    }

    @Override
    public void guardarAgenda(Agenda agenda) {
        // Guardo o actualizo la agenda en la base de datos
        repoAgenda.save(agenda);
    }

    @Override
    public List<Agenda> buscarAgendaPorEvento(int idEvento) {
        // Busco todas las agendas asociadas a un evento específico
        return repoAgenda.findByEventoIdEvento(idEvento);
    }

    @Override
    public List<Agenda> buscarTodasAgendas() {
        // Traigo todas las agendas registradas (para la vista general)
        return repoAgenda.findAll();
    }

    @Override
    public void eliminarAgenda(int idAgenda) {
        // Elimino físicamente el registro de la agenda (esto se usa cuando se borra o edita un evento)
        repoAgenda.deleteById(idAgenda);
    }
}