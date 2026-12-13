package itch.tspw.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

// Le indico a JPA que esta clase es una entidad que se mapeará a una tabla
@Entity
// Defino el nombre exacto de la tabla en la base de datos
@Table(name = "categorias")
public class Categoria {

    // Defino la llave primaria con autoincremento
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer idCategoria;
    
    // Atributos de la categoría
    private String nombre; 
    private String descripcion;
    private String colorIdentificador;
    
    // Uso el campo estado para el borrado lógico (1 = Activo, 0 = Inactivo)
    private Integer estado = 1;

    // Métodos Getters y Setters para acceder y modificar los atributos
	public Integer getIdCategoria() {
		return idCategoria;
	}
	public void setIdCategoria(Integer idCategoria) {
		this.idCategoria = idCategoria;
	}
	public String getNombre() {
		return nombre;
	}
	public void setNombre(String nombre) {
		this.nombre = nombre;
	}
	public String getDescripcion() {
		return descripcion;
	}
	public void setDescripcion(String descripcion) {
		this.descripcion = descripcion;
	}
	public String getColorIdentificador() {
		return colorIdentificador;
	}
	public void setColorIdentificador(String colorIdentificador) {
		this.colorIdentificador = colorIdentificador;
	}
	public Integer getEstado() {
		return estado;
	}
	public void setEstado(Integer estado) {
		this.estado = estado;
	}

    // Método toString para imprimir el objeto de forma legible en consola
	@Override
	public String toString() {
		return "Categoria [idCategoria=" + idCategoria + ", nombre=" + nombre + ", descripcion=" + descripcion
				+ ", colorIdentificador=" + colorIdentificador + ", estado=" + estado + "]";
	} 
}