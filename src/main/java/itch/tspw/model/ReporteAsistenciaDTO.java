package itch.tspw.model;

public class ReporteAsistenciaDTO {
    private String tituloEvento;
    private String fecha;
    private long totalInscritos;
    private long totalAsistieron;
    private long enCurso; // O "Faltaron"

    // Constructor
    public ReporteAsistenciaDTO(String tituloEvento, String fecha, long totalInscritos, long totalAsistieron) {
        this.tituloEvento = tituloEvento;
        this.fecha = fecha;
        this.totalInscritos = totalInscritos;
        this.totalAsistieron = totalAsistieron;
        this.enCurso = totalInscritos - totalAsistieron; 
    }

    // Getters
    public String getTituloEvento() { return tituloEvento; }
    public String getFecha() { return fecha; }
    public long getTotalInscritos() { return totalInscritos; }
    public long getTotalAsistieron() { return totalAsistieron; }
    public long getEnCurso() { return enCurso; }
}