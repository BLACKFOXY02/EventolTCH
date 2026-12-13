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
@Table(name = "constancias")
public class Constancia {

    // Defino la llave primaria con autoincremento
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer idConstancia;

    // Relación Muchos a Uno con Evento (varias constancias pueden pertenecer al mismo evento)
    @ManyToOne
    @JoinColumn(name = "id_evento")
    private Evento evento;

    // Atributos de la constancia
    private String estudiante;
    private String folioUnico;
    private LocalDate fechaEmision;
    private String urlDocumentoPDF;
    private String plantillaUsada;

    // Métodos Getters y Setters para acceder y modificar los atributos
    public Integer getIdConstancia() { return idConstancia; }
    public void setIdConstancia(Integer idConstancia) { this.idConstancia = idConstancia; }
    public Evento getEvento() { return evento; }
    public void setEvento(Evento evento) { this.evento = evento; }
    public String getEstudiante() { return estudiante; }
    public void setEstudiante(String estudiante) { this.estudiante = estudiante; }
    public String getFolioUnico() { return folioUnico; }
    public void setFolioUnico(String folioUnico) { this.folioUnico = folioUnico; }
    public LocalDate getFechaEmision() { return fechaEmision; }
    public void setFechaEmision(LocalDate fechaEmision) { this.fechaEmision = fechaEmision; }
    public String getUrlDocumentoPDF() { return urlDocumentoPDF; }
    public void setUrlDocumentoPDF(String urlDocumentoPDF) { this.urlDocumentoPDF = urlDocumentoPDF; }
    public String getPlantillaUsada() { return plantillaUsada; }
    public void setPlantillaUsada(String plantillaUsada) { this.plantillaUsada = plantillaUsada; }
}