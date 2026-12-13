package itch.tspw.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

// Le indico a JPA que esta clase es una entidad que se mapeará a una tabla
@Entity
// Defino el nombre exacto de la tabla en la base de datos
@Table(name = "espacios")
public class Espacio {

    // Defino la llave primaria con autoincremento
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer idEspacio;

    // Atributos del espacio
    private String nombre; 
    private String fotoLugar; 
    private String tipo; 
    private Integer capacidad;
    private Boolean esAlAireLibre; 
    private String ubicacionFisica;
    private String estadoFisico; 
    
    // Uso el campo estatus para el borrado lógico (1 = Activo, 0 = Inactivo)
    private Integer estatus = 1;

    // Métodos Getters y Setters para acceder y modificar los atributos
	public Integer getIdEspacio() {
		return idEspacio;
	}
	public void setIdEspacio(Integer idEspacio) {
		this.idEspacio = idEspacio;
	}
	public String getNombre() {
		return nombre;
	}
	public void setNombre(String nombre) {
		this.nombre = nombre;
	}
	public String getFotoLugar() {
		return fotoLugar;
	}
	public void setFotoLugar(String fotoLugar) {
		this.fotoLugar = fotoLugar;
	}
	public String getTipo() {
		return tipo;
	}
	public void setTipo(String tipo) {
		this.tipo = tipo;
	}
	public Integer getCapacidad() {
		return capacidad;
	}
	public void setCapacidad(Integer capacidad) {
		this.capacidad = capacidad;
	}
	public Boolean getEsAlAireLibre() {
		return esAlAireLibre;
	}
	public void setEsAlAireLibre(Boolean esAlAireLibre) {
		this.esAlAireLibre = esAlAireLibre;
	}
	public String getUbicacionFisica() {
		return ubicacionFisica;
	}
	public void setUbicacionFisica(String ubicacionFisica) {
		this.ubicacionFisica = ubicacionFisica;
	}
	public String getEstadoFisico() {
		return estadoFisico;
	}
	public void setEstadoFisico(String estadoFisico) {
		this.estadoFisico = estadoFisico;
	}
	public Integer getEstatus() {
		return estatus;
	}
	public void setEstatus(Integer estatus) {
		this.estatus = estatus;
	}
	
    // Método toString para imprimir el objeto de forma legible en consola
	@Override
	public String toString() {
		return "Espacio [idEspacio=" + idEspacio + ", nombre=" + nombre + ", fotoLugar=" + fotoLugar + ", tipo=" + tipo
				+ ", capacidad=" + capacidad + ", esAlAireLibre=" + esAlAireLibre + ", ubicacionFisica="
				+ ubicacionFisica + ", estadoFisico=" + estadoFisico + ", estatus=" + estatus + "]";
	}   
}