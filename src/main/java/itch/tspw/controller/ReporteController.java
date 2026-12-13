package itch.tspw.controller;

import java.io.ByteArrayOutputStream;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartUtils;
import org.jfree.chart.JFreeChart;
import org.jfree.data.category.DefaultCategoryDataset;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import itch.tspw.model.Evento;
import itch.tspw.model.ReporteAsistenciaDTO;
import itch.tspw.repository.AsistenciaRepository;
import itch.tspw.service.IEventoService;
import itch.tspw.service.IInscripcionService;

import com.lowagie.text.Document;
import com.lowagie.text.Element;
import com.lowagie.text.Font;
import com.lowagie.text.FontFactory;
import com.lowagie.text.Image;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import jakarta.servlet.http.HttpServletResponse;

// Le indico a Spring que esta clase es un controlador web
@Controller
// Defino que todas las rutas de esta clase empezarán con /reporte
@RequestMapping("/reporte")
public class ReporteController {

    // Inyecto el servicio de eventos para obtener la lista de eventos
    @Autowired
    private IEventoService eventoService;
    
    // Inyecto el servicio de inscripciones para contar los inscritos
    @Autowired
    private IInscripcionService inscripcionService;
    
    // Inyecto el repositorio de asistencias para contar los asistentes
    @Autowired
    private AsistenciaRepository asistenciaRepo;

    // Ruta para mostrar el panel de reportes (con datos por defecto de hoy)
    @GetMapping("/lista")
    public String mostrarPanelReportes(Model model) {
        // Por defecto mostramos los reportes de hoy
        return buscarReportes(LocalDate.now(), LocalDate.now(), null, model);
    }

    // Ruta para procesar la búsqueda de reportes con filtros
    @PostMapping("/buscar")
    public String buscarReportes(
            @RequestParam(value = "fechaInicio", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaInicio,
            @RequestParam(value = "fechaFin", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaFin,
            @RequestParam(value = "idEvento", required = false) Integer idEvento,
            Model model) {

        // Si no mandan fechas, usamos hoy por defecto
        if (fechaInicio == null) fechaInicio = LocalDate.now();
        if (fechaFin == null) fechaFin = LocalDate.now();

        // 1. Traigo todos los eventos
        List<Evento> eventos = eventoService.buscarTodosEventos();
        
        // 2. Filtro por rango de fechas y por evento (si se seleccionó uno)
        LocalDate finalInicio = fechaInicio;
        LocalDate finalFin = fechaFin;
        
        List<Evento> eventosFiltrados = eventos.stream()
                .filter(e -> !e.getFechaInicio().isBefore(finalInicio) && !e.getFechaInicio().isAfter(finalFin))
                .filter(e -> idEvento == null || e.getIdEvento().equals(idEvento))
                .collect(Collectors.toList());

        // 3. Armo los resultados con los conteos
        List<ReporteAsistenciaDTO> resultados = new ArrayList<>();
        for (Evento evt : eventosFiltrados) {
            // Total de inscritos (usando el servicio de inscripciones)
            long totalInscritos = inscripcionService.buscarInscripcionesPorEvento(evt.getIdEvento())
                    .stream().filter(i -> "INSCRITO".equals(i.getEstado())).count();
            
            // Total de asistencias (usando la consulta JPA del repositorio)
            long totalAsistieron = asistenciaRepo.countByInscripcionEventoIdEvento(evt.getIdEvento());
            
            resultados.add(new ReporteAsistenciaDTO(
                evt.getTitulo(),
                evt.getFechaInicio().toString(),
                totalInscritos,
                totalAsistieron
            ));
        }

        // 4. Envío los resultados a la vista
        model.addAttribute("resultados", resultados);
        model.addAttribute("eventos", eventos); // Para el select del filtro
        model.addAttribute("fechaInicio", fechaInicio);
        model.addAttribute("fechaFin", fechaFin);
        model.addAttribute("idEventoSeleccionado", idEvento);

        return "reporte/listaReportes";
    }
    
    // Ruta para descargar el PDF con logo y gráfica
    @PostMapping("/pdf")
    public void descargarPdf(
            @RequestParam(value = "fechaInicio", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaInicio,
            @RequestParam(value = "fechaFin", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaFin,
            @RequestParam(value = "idEvento", required = false) Integer idEvento,
            HttpServletResponse response) throws Exception {

        // 1. Obtenemos los mismos resultados que en la vista
        if (fechaInicio == null) fechaInicio = LocalDate.now();
        if (fechaFin == null) fechaFin = LocalDate.now();
        
        List<Evento> eventos = eventoService.buscarTodosEventos();
        LocalDate finalInicio = fechaInicio;
        LocalDate finalFin = fechaFin;
        
        List<Evento> eventosFiltrados = eventos.stream()
                .filter(e -> !e.getFechaInicio().isBefore(finalInicio) && !e.getFechaInicio().isAfter(finalFin))
                .filter(e -> idEvento == null || e.getIdEvento().equals(idEvento))
                .collect(Collectors.toList());

        List<ReporteAsistenciaDTO> resultados = new ArrayList<>();
        for (Evento evt : eventosFiltrados) {
            long totalInscritos = inscripcionService.buscarInscripcionesPorEvento(evt.getIdEvento())
                    .stream().filter(i -> "INSCRITO".equals(i.getEstado())).count();
            long totalAsistieron = asistenciaRepo.countByInscripcionEventoIdEvento(evt.getIdEvento());
            resultados.add(new ReporteAsistenciaDTO(evt.getTitulo(), evt.getFechaInicio().toString(), totalInscritos, totalAsistieron));
        }

        // 2. Configuro el PDF
        response.setContentType("application/pdf");
        response.setHeader("Content-Disposition", "attachment; filename=\"Reporte_Asistencia.pdf\"");

        Document document = new Document(PageSize.A4);
        PdfWriter.getInstance(document, response.getOutputStream());
        document.open();

        // 3. Inserto el Logo del Tec
        try {
            // Asumo que el logo está en static/imagen/LOGO.png
            String rutaLogo = "src/main/resources/static/imagen/LOGO.png"; 
            Image logo = Image.getInstance(rutaLogo);
            logo.scaleToFit(100, 100); 
            logo.setAlignment(Element.ALIGN_CENTER);
            document.add(logo);
        } catch (Exception e) {
            System.out.println("No se pudo cargar el logo: " + e.getMessage());
        }

        // Título del PDF
        Font fontTitulo = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 18);
        Paragraph titulo = new Paragraph("Reporte de Asistencia - EventoITCH", fontTitulo);
        titulo.setAlignment(Element.ALIGN_CENTER);
        document.add(titulo);
        document.add(new Paragraph(" ")); 

        // 4. Creo la Gráfica de Barras con JFreeChart
        try {
            DefaultCategoryDataset dataset = new DefaultCategoryDataset();
            for (ReporteAsistenciaDTO r : resultados) {
                dataset.addValue(r.getTotalInscritos(), "Inscritos", r.getTituloEvento());
                dataset.addValue(r.getTotalAsistieron(), "Asistieron", r.getTituloEvento());
            }

            JFreeChart chart = ChartFactory.createBarChart(
                    "Asistencia por Evento", 
                    "Evento", 
                    "Personas", 
                    dataset
            );

            // Convierto la gráfica a imagen PNG
            ByteArrayOutputStream chartOutputStream = new ByteArrayOutputStream();
            ChartUtils.writeChartAsPNG(chartOutputStream, chart, 500, 300);
            Image chartImage = Image.getInstance(chartOutputStream.toByteArray());
            chartImage.setAlignment(Element.ALIGN_CENTER);

            // Agrego la gráfica al PDF
            document.add(new Paragraph(" "));
            document.add(chartImage);
            document.add(new Paragraph(" "));
        } catch (Exception e) {
            System.out.println("No se pudo generar la gráfica: " + e.getMessage());
        }

        // 5. Creo la Tabla de Datos
        PdfPTable table = new PdfPTable(5);
        table.setWidthPercentage(100);
        table.addCell(new PdfPCell(new Paragraph("Evento", FontFactory.getFont(FontFactory.HELVETICA_BOLD))));
        table.addCell(new PdfPCell(new Paragraph("Fecha", FontFactory.getFont(FontFactory.HELVETICA_BOLD))));
        table.addCell(new PdfPCell(new Paragraph("Inscritos", FontFactory.getFont(FontFactory.HELVETICA_BOLD))));
        table.addCell(new PdfPCell(new Paragraph("Asistieron", FontFactory.getFont(FontFactory.HELVETICA_BOLD))));
        table.addCell(new PdfPCell(new Paragraph("No Asistieron", FontFactory.getFont(FontFactory.HELVETICA_BOLD))));

        for (ReporteAsistenciaDTO r : resultados) {
            table.addCell(r.getTituloEvento());
            table.addCell(r.getFecha());
            table.addCell(String.valueOf(r.getTotalInscritos()));
            table.addCell(String.valueOf(r.getTotalAsistieron()));
            table.addCell(String.valueOf(r.getEnCurso()));
        }
        document.add(table);
        document.close();
    }
}