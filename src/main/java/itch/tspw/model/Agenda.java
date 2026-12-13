package itch.tspw.model;

import java.time.LocalDate;
import java.time.LocalTime;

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
@Table(name = "agenda")
public class Agenda {

    // Defino la llave primaria con autoincremento
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer idAgenda;

    // Relación Muchos a Uno con Evento (varias agendas pueden pertenecer al mismo evento, si dura varios días)
    @ManyToOne
    @JoinColumn(name = "id_evento")
    private Evento evento;

    // Relación Muchos a Uno con Espacio (varias agendas pueden ocupar el mismo espacio en diferentes fechas)
    @ManyToOne
    @JoinColumn(name = "id_espacio")
    private Espacio espacio;

    // Atributos de la agenda: fecha y rango de horas
    private LocalDate fecha;
    private LocalTime horaInicio;
    private LocalTime horaFin;
    
    // Estado de disponibilidad (ej. "RESERVADO")
    private String estadoDisponibilidad;

    // Métodos Getters y Setters para acceder y modificar los atributos
    public Integer getIdAgenda() {
        return idAgenda;
    }
    public void setIdAgenda(Integer idAgenda) {
        this.idAgenda = idAgenda;
    }
    public Evento getEvento() {
        return evento;
    }
    public void setEvento(Evento evento) {
        this.evento = evento;
    }
    public Espacio getEspacio() {
        return espacio;
    }
    public void setEspacio(Espacio espacio) {
        this.espacio = espacio;
    }
    public LocalDate getFecha() {
        return fecha;
    }
    public void setFecha(LocalDate fecha) {
        this.fecha = fecha;
    }
    public LocalTime getHoraInicio() {
        return horaInicio;
    }
    public void setHoraInicio(LocalTime horaInicio) {
        this.horaInicio = horaInicio;
    }
    public LocalTime getHoraFin() {
        return horaFin;
    }
    public void setHoraFin(LocalTime horaFin) {
        this.horaFin = horaFin;
    }
    public String getEstadoDisponibilidad() {
        return estadoDisponibilidad;
    }
    public void setEstadoDisponibilidad(String estadoDisponibilidad) {
        this.estadoDisponibilidad = estadoDisponibilidad;
    }

    // Método toString para imprimir el objeto de forma legible en consola
    @Override
    public String toString() {
        return "Agenda [idAgenda=" + idAgenda + ", fecha=" + fecha + ", horaInicio=" + horaInicio + ", horaFin="
                + horaFin + ", estadoDisponibilidad=" + estadoDisponibilidad + "]";
    }
}