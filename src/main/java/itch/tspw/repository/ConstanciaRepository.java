package itch.tspw.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import itch.tspw.model.Constancia;

// Le indico a Spring que esta interfaz es un repositorio de datos
@Repository
public interface ConstanciaRepository extends JpaRepository<Constancia, Integer> {
    
    // Buscar todas las constancias de un evento
    List<Constancia> findByEventoIdEvento(Integer idEvento);
    
    // Verificar si un alumno ya tiene una constancia en un evento (para no duplicar)
    boolean existsByEstudianteAndEventoIdEvento(String estudiante, Integer idEvento);
}