package itch.tspw.model;

import java.time.LocalDate;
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
@Table(name = "codigos_qr")
public class CodigoQR {

    // Defino la llave primaria con autoincremento
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer idQr;

    // Relación Muchos a Uno con Evento (varios QRs pueden pertenecer al mismo evento, uno por día)
    @ManyToOne
    @JoinColumn(name = "id_evento")
    private Evento evento;

    // El texto único que irá dentro de la imagen del QR
    private String codigoHash; 
    
    // El día para el que es válido este QR
    private LocalDate fechaGeneracion; 
    
    // La fecha y hora exacta en que expira (ej. 23:59 del mismo día)
    private LocalDateTime fechaExpiracion; 
    
    // Para saber si ya se usó (por si acaso)
    private Boolean fueUsado = false;

    // Métodos Getters y Setters para acceder y modificar los atributos
    public Integer getIdQr() { return idQr; }
    public void setIdQr(Integer idQr) { this.idQr = idQr; }
    public Evento getEvento() { return evento; }
    public void setEvento(Evento evento) { this.evento = evento; }
    public String getCodigoHash() { return codigoHash; }
    public void setCodigoHash(String codigoHash) { this.codigoHash = codigoHash; }
    public LocalDate getFechaGeneracion() { return fechaGeneracion; }
    public void setFechaGeneracion(LocalDate fechaGeneracion) { this.fechaGeneracion = fechaGeneracion; }
    public LocalDateTime getFechaExpiracion() { return fechaExpiracion; }
    public void setFechaExpiracion(LocalDateTime fechaExpiracion) { this.fechaExpiracion = fechaExpiracion; }
    public Boolean getFueUsado() { return fueUsado; }
    public void setFueUsado(Boolean fueUsado) { this.fueUsado = fueUsado; }
}