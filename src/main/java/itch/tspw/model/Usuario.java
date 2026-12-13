package itch.tspw.model;

import jakarta.persistence.*;
import java.util.List;

@Entity
@Table(name = "usuarios")
public class Usuario {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer idUsuario;

    private String nombre;
    private String apellidos;
    
    //unique = true para que no se repita en la BD
    @Column(unique = true)
    private String numeroControlOrfc;
    
    //unique = true para que no se repita en la BD
    @Column(unique = true)
    private String email;
    
    private String telefono;
    
    // Tipo: ESTUDIANTE, DOCENTE, ADMINISTRADOR, ORGANIZADOR, INVITADO
    private String tipoUsuario; 
    private Integer estado = 1; // 1 Activo, 0 Inactivo

    // Relación Uno a Uno con Autenticación
    @OneToOne(mappedBy = "usuario", cascade = CascadeType.ALL)
    private Autenticacion autenticacion;

	public Integer getIdUsuario() {
		return idUsuario;
	}
	public void setIdUsuario(Integer idUsuario) {
		this.idUsuario = idUsuario;
	}
	public String getNombre() {
		return nombre;
	}
	public void setNombre(String nombre) {
		this.nombre = nombre;
	}
	public String getApellidos() {
		return apellidos;
	}
	public void setApellidos(String apellidos) {
		this.apellidos = apellidos;
	}
	public String getNumeroControlOrfc() {
		return numeroControlOrfc;
	}
	public void setNumeroControlOrfc(String numeroControlOrfc) {
		this.numeroControlOrfc = numeroControlOrfc;
	}
	public String getEmail() {
		return email;
	}
	public void setEmail(String email) {
		this.email = email;
	}
	public String getTelefono() {
		return telefono;
	}
	public void setTelefono(String telefono) {
		this.telefono = telefono;
	}

	public String getTipoUsuario() {
		return tipoUsuario;
	}

	public void setTipoUsuario(String tipoUsuario) {
		this.tipoUsuario = tipoUsuario;
	}

	public Integer getEstado() {
		return estado;
	}

	public void setEstado(Integer estado) {
		this.estado = estado;
	}

	public Autenticacion getAutenticacion() {
		return autenticacion;
	}

	public void setAutenticacion(Autenticacion autenticacion) {
		this.autenticacion = autenticacion;
	}
}