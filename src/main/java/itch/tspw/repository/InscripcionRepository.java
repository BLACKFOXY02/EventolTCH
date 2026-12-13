package itch.tspw.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import itch.tspw.model.Inscripcion;

// Le indico a Spring que esta interfaz es un repositorio de datos
@Repository
public interface InscripcionRepository extends JpaRepository<Inscripcion, Integer> {
    
    // Para saber cuántos ya están INSCRITOS y validar el cupo
    long countByEventoIdEventoAndEstado(Integer idEvento, String estado);
    
    // Para contar cuántos están activos (excluyendo a los cancelados) y asignar el turno
    long countByEventoIdEventoAndEstadoNot(Integer idEvento, String estado);
    
    // Para traer la lista de espera en orden de llegada (ID más bajo = llegó primero)
    List<Inscripcion> findByEventoIdEventoAndEstadoOrderByIdInscripcionAsc(Integer idEvento, String estado);
    
    // Para contar el total de inscripciones de un evento (opcional, útil para reportes)
    long countByEventoIdEvento(Integer idEvento);
    
    // Para validar si un estudiante ya está inscrito en un evento (evita duplicados)
    boolean existsByEstudianteAndEventoIdEventoAndEstadoNot(String estudiante, Integer idEvento, String estado);

    // Buscar inscripciones por nombre de estudiante y evento (para validar asistencia)
    List<Inscripcion> findByEstudianteAndEventoIdEvento(String estudiante, Integer idEvento);
}