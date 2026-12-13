package itch.tspw.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import itch.tspw.model.Espacio;

// Le indico a Spring que esta interfaz es un repositorio de datos
@Repository
public interface EspacioRepository extends JpaRepository<Espacio, Integer> {
    
    // Método para buscar espacios según su estatus (1 = Activo, 0 = Inactivo).
    // Lo uso en el servicio para que la tabla solo muestre los espacios que están activos.
    List<Espacio> findByEstatus(Integer estatus);
    
    // Método para buscar un espacio por su nombre y estatus. 
    // Lo uso para verificar si el espacio ya existía pero estaba inactivo, y así reactivarlo en lugar de duplicarlo.
    List<Espacio> findByNombreAndEstatus(String nombre, Integer estatus);
}