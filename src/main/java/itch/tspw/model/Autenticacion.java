package itch.tspw.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

// Le indico a JPA que esta clase es una entidad que se mapeará a una tabla
@Entity
// Defino el nombre exacto de la tabla en la base de datos
@Table(name = "autenticacion")
public class Autenticacion {
    
    // Defino la llave primaria con autoincremento
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer idAutenticacion;

    // Relación Uno a Uno con Usuario (cada autenticación pertenece a un solo usuario)
    @OneToOne
    @JoinColumn(name = "id_usuario")
    private Usuario usuario;

    // Atributos de autenticación
    private String username;
    private String passwordHash; // Aquí se guarda la contraseña encriptada con BCrypt
    private String rol; // ROLE_ADMIN, ROLE_ESTUDIANTE, ROLE_ORGANIZADOR, etc.
    private LocalDateTime ultimoAcceso;
    
    // Métodos Getters y Setters para acceder y modificar los atributos
	public Integer getIdAutenticacion() {
		return idAutenticacion;
	}
	public void setIdAutenticacion(Integer idAutenticacion) {
		this.idAutenticacion = idAutenticacion;
	}
	public Usuario getUsuario() {
		return usuario;
	}
	public void setUsuario(Usuario usuario) {
		this.usuario = usuario;
	}
	public String getUsername() {
		return username;
	}
	public void setUsername(String username) {
		this.username = username;
	}
	public String getPasswordHash() {
		return passwordHash;
	}
	public void setPasswordHash(String passwordHash) {
		this.passwordHash = passwordHash;
	}
	public String getRol() {
		return rol;
	}
	public void setRol(String rol) {
		this.rol = rol;
	}
	public LocalDateTime getUltimoAcceso() {
		return ultimoAcceso;
	}
	public void setUltimoAcceso(LocalDateTime ultimoAcceso) {
		this.ultimoAcceso = ultimoAcceso;
	}
}