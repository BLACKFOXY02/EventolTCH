package itch.tspw.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import itch.tspw.model.Categoria;

// Le indico a Spring que esta interfaz es un repositorio de datos
@Repository
public interface CategoriaRepository extends JpaRepository<Categoria, Integer> {
    
    // Método para buscar categorías por su estado (1 = Activas, 0 = Inactivas).
    // Lo uso en el servicio para listar solo las categorías activas en la vista.
    List<Categoria> findByEstado(Integer estado);
    
    // Método para buscar si ya existe una categoría con el mismo nombre y descripción, 
    // y que además esté inactiva. Lo uso para reactivar registros en lugar de crear duplicados.
    List<Categoria> findByNombreAndDescripcionAndEstado(String nombre, String descripcion, Integer estado);
}