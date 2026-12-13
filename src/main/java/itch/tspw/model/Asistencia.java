package itch.tspw.model;

import java.time.LocalDateTime;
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
@Table(name = "asistencias")
public class Asistencia {

    // Defino la llave primaria con autoincremento
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer idAsistencia;

    // Se conecta a la inscripción (que ya sabe el evento y el estudiante)
    @ManyToOne
    @JoinColumn(name = "id_inscripcion")
    private Inscripcion inscripcion;
    
    // Fecha y hora exacta en que se registró la entrada
    private LocalDateTime fechaHoraEntrada;
    
    // Método de validación: "QR" o "MANUAL"
    private String metodoValidacion; 
    
    // Booleano que indica si la persona asistió o no
    private Boolean asistio = false;

    // Métodos Getters y Setters para acceder y modificar los atributos
    public Integer getIdAsistencia() { return idAsistencia; }
    public void setIdAsistencia(Integer idAsistencia) { this.idAsistencia = idAsistencia; }
    public Inscripcion getInscripcion() { return inscripcion; }
    public void setInscripcion(Inscripcion inscripcion) { this.inscripcion = inscripcion; }
    public LocalDateTime getFechaHoraEntrada() { return fechaHoraEntrada; }
    public void setFechaHoraEntrada(LocalDateTime fechaHoraEntrada) { this.fechaHoraEntrada = fechaHoraEntrada; }
    public String getMetodoValidacion() { return metodoValidacion; }
    public void setMetodoValidacion(String metodoValidacion) { this.metodoValidacion = metodoValidacion; }
    public Boolean getAsistio() { return asistio; }
    public void setAsistio(Boolean asistio) { this.asistio = asistio; }
}