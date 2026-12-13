package itch.tspw.repository;

import java.time.LocalDateTime;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import itch.tspw.model.Asistencia;

// Le indico a Spring que esta interfaz es un repositorio de datos
@Repository
public interface AsistenciaRepository extends JpaRepository<Asistencia, Integer> {

    // Consulta personalizada para eliminar las asistencias de un evento.
    // Uso @Query para decirle a Spring cómo llegar al Evento a través de la Inscripción.
    // @Transactional y @Modifying son necesarios para operaciones de borrado.
    @Transactional
    @Modifying
    @Query("DELETE FROM Asistencia a WHERE a.inscripcion.evento.idEvento = :idEvento")
    void deleteByEventoId(@Param("idEvento") int idEvento);
    
    // Verificar si un alumno ya marcó asistencia en un evento en una fecha específica
    // (Para no marcarlo dos veces el mismo día)
    boolean existsByInscripcionIdInscripcionAndFechaHoraEntradaBetween(
            Integer idInscripcion, 
            LocalDateTime inicioDia, 
            LocalDateTime finDia
    );

    // Traer todas las asistencias de un evento (para contar cuántos llegaron)
    List<Asistencia> findByInscripcionEventoIdEvento(Integer idEvento);
    
    // Cuenta las asistencias de un evento específico (útil para reportes)
    long countByInscripcionEventoIdEvento(Integer idEvento);
}