package itch.tspw.service.jpa;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Service;

import itch.tspw.model.Espacio;
import itch.tspw.repository.EspacioRepository;
import itch.tspw.service.IEspacioService;

// Marco esta clase como el servicio principal para que Spring la inyecte por defecto
@Service
@Primary // Indico que esta es la implementación principal que Spring debe inyectar
public class EspacioServiceJpa implements IEspacioService {

    // Inyecto el repositorio para comunicarme con la base de datos
    @Autowired
    private EspacioRepository repoEspacio;

    @Override
    public List<Espacio> buscarTodosEspacios() {
        // Retorno solo los espacios con estatus 1 (Activos) para las vistas
        return repoEspacio.findByEstatus(1);
    }

    @Override
    public Espacio buscarEspacioPorId(int idEspacio) {
        // Uso Optional para manejar de forma segura si el ID no existe
        Optional<Espacio> optional = repoEspacio.findById(idEspacio);
        if (optional.isPresent()) {
            return optional.get();
        }
        return null;
    }

    @Override
    public void guardarEspacio(Espacio espacio) {
        // Verifico si ya existe un espacio con ese nombre pero que esté inactivo (estatus 0)
        List<Espacio> inactivos = repoEspacio.findByNombreAndEstatus(espacio.getNombre(), 0);
        
        if (!inactivos.isEmpty()) {
            // Si existe, lo reactivo cambiando su estatus a 1
            Espacio espEnBD = inactivos.get(0);
            espEnBD.setEstatus(1);
            repoEspacio.save(espEnBD);
        } else {
            // Si no existe, es nuevo. Me aseguro de que se guarde como activo.
            if (espacio.getEstatus() == null) {
                espacio.setEstatus(1);
            }
            repoEspacio.save(espacio);
        }
    }

    @Override
    public void eliminarEspacio(int idEspacio) {
        // Aplico el borrado lógico: busco el espacio, lo cambio a estatus 0 y lo guardo
        Espacio espacio = buscarEspacioPorId(idEspacio);
        if (espacio != null) {
            espacio.setEstatus(0); 
            repoEspacio.save(espacio);
        }
    }
}