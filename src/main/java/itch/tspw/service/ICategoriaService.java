package itch.tspw.service;

import java.util.List;
import itch.tspw.model.Categoria;

public interface ICategoriaService {

    // Muestra todas las categorias
    List<Categoria> buscarTodasCategoria();
    
    // Buscar categoria por ID
    Categoria buscarcategoriaPorId(int idCategoria);
    
    // Método Guardar
    void guardarCategoria(Categoria categoria);
    
    // Método para "eliminar" (cambiar estatus a 0)
    void eliminarCategoria(int idCategoria);
}