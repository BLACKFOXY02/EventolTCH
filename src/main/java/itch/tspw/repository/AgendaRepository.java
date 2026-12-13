package itch.tspw.repository;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import itch.tspw.model.Agenda;

// Le indico a Spring que esta interfaz es un repositorio de datos
@Repository
public interface AgendaRepository extends JpaRepository<Agenda, Integer> {

    // Consulta personalizada para buscar choques de horario
    // Utilizo JPQL (Java Persistence Query Language) para buscar agendas que se crucen en el mismo espacio, fecha y rango de horas.
    // La condición (a.horaInicio < :horaFin AND a.horaFin > :horaInicio) es la lógica estándar para detectar traslapes.
    @Query("SELECT a FROM Agenda a WHERE a.espacio.idEspacio = :idEspacio " +
           "AND a.fecha = :fecha " +
           "AND (a.horaInicio < :horaFin AND a.horaFin > :horaInicio)")
    List<Agenda> buscarTraslapes(
            @Param("idEspacio") Integer idEspacio,
            @Param("fecha") LocalDate fecha,
            @Param("horaInicio") LocalTime horaInicio,
            @Param("horaFin") LocalTime horaFin
    );

    // Método para buscar todas las agendas asociadas a un evento específico.
    // Devuelvo una LISTA porque un evento puede durar varios días y ocupar varios registros en la agenda.
    List<Agenda> findByEventoIdEvento(int idEvento);
}