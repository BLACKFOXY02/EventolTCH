package itch.tspw.service.jpa;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Service;

import itch.tspw.model.Categoria;
import itch.tspw.repository.CategoriaRepository;
import itch.tspw.service.ICategoriaService;

// Marco esta clase como el servicio principal para que Spring la inyecte por defecto
@Service
@Primary // Le digo a Spring que esta es la implementación principal a usar
public class CategoriaServiceJpa implements ICategoriaService {

    // Inyecto el repositorio para comunicarme con la base de datos
    @Autowired
    private CategoriaRepository repoCategoria;
    
    @Override
    public List<Categoria> buscarTodasCategoria() {
        // Busco solo las categorías con estado 1 (Activas) para que no se muestren las inactivas
        return repoCategoria.findByEstado(1); 
    }

    @Override
    public Categoria buscarcategoriaPorId(int idCategoria) {
        // Uso Optional para manejar el caso de que el ID no exista en la BD
        Optional<Categoria> optional = repoCategoria.findById(idCategoria);
        if(optional.isPresent()) 
            return optional.get();
        
        return null;
    }

    @Override
    public void guardarCategoria(Categoria categoria) {
        // Primero busco si ya existe una categoría INACTIVA con el mismo nombre y descripción
        List<Categoria> inactivas = repoCategoria.findByNombreAndDescripcionAndEstado(
                categoria.getNombre(), 
                categoria.getDescripcion(), 
                0);
        
        if (!inactivas.isEmpty()) {
            // Si la encuentro, tomo la primera y le cambio el estado a 1 (Reactivo)
            Categoria catEnBD = inactivas.get(0);
            catEnBD.setEstado(1);
            repoCategoria.save(catEnBD);
            System.out.println("Categoría reactivada (coincidencia de nombre y descripción).");
        } else {
            // Si no existe una inactiva, es una categoría nueva. Me aseguro de que nazca activa.
            if (categoria.getEstado() == null) {
                categoria.setEstado(1);
            }
            repoCategoria.save(categoria);
            System.out.println("Nueva categoría guardada.");
        }
    }

    @Override
    public void eliminarCategoria(int idCategoria) {
        // Lógica de borrado lógico: busco la categoría, le cambio el estado a 0 y la guardo
        Categoria categoria = buscarcategoriaPorId(idCategoria);
        if (categoria != null) {
            categoria.setEstado(0);
            repoCategoria.save(categoria);
        }
    }
}