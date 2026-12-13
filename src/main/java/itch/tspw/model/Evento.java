package itch.tspw.model;

import java.time.LocalDate;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "eventos")
public class Evento {

    // Defino la llave primaria con autoincremento para que la base de datos gestione el ID
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer idEvento;

    // Atributos básicos del evento
    private String titulo;
    private String descripcion;
    private Integer cupoMaximo;
    private Boolean esAlAireLibre;
    private String estado; 
    
    // Uso el estatus para el borrado lógico (1 = Activo, 0 = Inactivo)
    private Integer estatus = 1;
    
    // Fechas del evento
    private LocalDate fechaInicio; 
    private LocalDate fechaFin; 

    // Atributo para definir el porcentaje de asistencia necesario para la constancia (por defecto 100%)
    private Integer porcentajeAsistencia = 100; 

    // Relación Muchos a Uno con Categoría (varias eventos pueden tener la misma categoría)
    @ManyToOne
    @JoinColumn(name = "id_categoria")
    private Categoria categoria;

    // Relación Muchos a Uno con Espacio (varios eventos pueden ocurrir en el mismo espacio)
    @ManyToOne
    @JoinColumn(name = "id_espacio")
    private Espacio espacio;

    // Relación Muchos a Uno con Usuario (el organizador del evento)
    @ManyToOne
    @JoinColumn(name = "id_organizador")
    private Usuario organizador;

    // Métodos Getters y Setters para acceder y modificar los atributos
    public Integer getIdEvento() { return idEvento; }
    public void setIdEvento(Integer idEvento) { this.idEvento = idEvento; }
    public String getTitulo() { return titulo; }
    public void setTitulo(String titulo) { this.titulo = titulo; }
    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }
    public Integer getCupoMaximo() { return cupoMaximo; }
    public void setCupoMaximo(Integer cupoMaximo) { this.cupoMaximo = cupoMaximo; }
    public Boolean getEsAlAireLibre() { return esAlAireLibre; }
    public void setEsAlAireLibre(Boolean esAlAireLibre) { this.esAlAireLibre = esAlAireLibre; }
    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }
    public Integer getEstatus() { return estatus; }
    public void setEstatus(Integer estatus) { this.estatus = estatus; }
    
    public LocalDate getFechaInicio() { return fechaInicio; }
    public void setFechaInicio(LocalDate fechaInicio) { this.fechaInicio = fechaInicio; }
    
    public LocalDate getFechaFin() { return fechaFin; }
    public void setFechaFin(LocalDate fechaFin) { this.fechaFin = fechaFin; }
    
    public Categoria getCategoria() { return categoria; }
    public void setCategoria(Categoria categoria) { this.categoria = categoria; }
    public Espacio getEspacio() { return espacio; }
    public void setEspacio(Espacio espacio) { this.espacio = espacio; }

    public Usuario getOrganizador() { return organizador; }
    public void setOrganizador(Usuario organizador) { this.organizador = organizador; }

    // Getters y Setters para el porcentaje de asistencia
    public Integer getPorcentajeAsistencia() { return porcentajeAsistencia; }
    public void setPorcentajeAsistencia(Integer porcentajeAsistencia) { this.porcentajeAsistencia = porcentajeAsistencia; }

    // Método toString para imprimir el objeto de forma legible en consola
    @Override
    public String toString() {
        return "Evento [idEvento=" + idEvento + ", titulo=" + titulo + ", fechaInicio=" + fechaInicio + ", fechaFin=" + fechaFin + ", estado=" + estado + "]";
    }
}