package itch.tspw.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import itch.tspw.model.Evento;

// Le indico a Spring que esta interfaz es un repositorio de datos
@Repository
public interface EventoRepository extends JpaRepository<Evento, Integer> {
    
    // Método para buscar eventos según su estatus (1 = Activo, 0 = Inactivo).
    // Lo uso en el servicio para que la lista de eventos en el sistema solo muestre los que están vigentes,
    // ocultando los que han sido "desactivados" mediante el borrado lógico.
    List<Evento> findByEstatus(Integer estatus);
}