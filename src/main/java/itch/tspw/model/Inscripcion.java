package itch.tspw.model;

import java.time.LocalDate;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

// Le indico a JPA que esta clase es una entidad que se mapeará a una tabla
@Entity
// Defino el nombre exacto de la tabla en la base de datos
@Table(name = "inscripciones")
public class Inscripcion {

    // Defino la llave primaria con autoincremento
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer idInscripcion;

    // Relación Muchos a Uno con Evento (varias inscripciones pertenecen al mismo evento)
    @ManyToOne
    @JoinColumn(name = "id_evento")
    private Evento evento;

    // Atributos de la inscripción
    private String estudiante; 
    private LocalDate fechaInscripcion;
    private String estado; 
    private Integer turno;
    
    // Atributo para distinguir el tipo de asistente (ALUMNO, DOCENTE, INVITADO)
    private String tipoAsistente; 

    // Métodos Getters y Setters para acceder y modificar los atributos
    public Integer getIdInscripcion() { return idInscripcion; }
    public void setIdInscripcion(Integer idInscripcion) { this.idInscripcion = idInscripcion; }
    public Evento getEvento() { return evento; }
    public void setEvento(Evento evento) { this.evento = evento; }
    public String getEstudiante() { return estudiante; }
    public void setEstudiante(String estudiante) { this.estudiante = estudiante; }
    public LocalDate getFechaInscripcion() { return fechaInscripcion; }
    public void setFechaInscripcion(LocalDate fechaInscripcion) { this.fechaInscripcion = fechaInscripcion; }
    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }
    public Integer getTurno() { return turno; }
    public void setTurno(Integer turno) { this.turno = turno; }
    
    // Getters y Setters para el tipo de asistente
    public String getTipoAsistente() { return tipoAsistente; }
    public void setTipoAsistente(String tipoAsistente) { this.tipoAsistente = tipoAsistente; }
}