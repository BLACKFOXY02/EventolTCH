package itch.tspw.repository;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import itch.tspw.model.Clima;

@Repository
public interface ClimaRepository extends JpaRepository<Clima, Integer> {
    // Buscar el clima más reciente de un evento
    Optional<Clima> findTopByEventoIdEventoOrderByFechaConsultaDesc(Integer idEvento);
}