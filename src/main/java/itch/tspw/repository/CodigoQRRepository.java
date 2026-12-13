package itch.tspw.repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import itch.tspw.model.CodigoQR;

// Le indico a Spring que esta interfaz es un repositorio de datos
@Repository
public interface CodigoQRRepository extends JpaRepository<CodigoQR, Integer> {

    // Buscar el QR de un evento para una fecha específica (el día de hoy)
    Optional<CodigoQR> findByEventoIdEventoAndFechaGeneracion(Integer idEvento, LocalDate fechaGeneracion);

    // Buscar un QR por su hash (lo que viene dentro de la imagen al escanear)
    Optional<CodigoQR> findByCodigoHash(String codigoHash);

    // Para listar todos los QRs generados de un evento (útil para el panel y para saber cuántos días se generaron)
    List<CodigoQR> findByEventoIdEvento(Integer idEvento);
}