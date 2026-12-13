package itch.tspw.service.jpa;

import java.io.File;
import java.io.FileOutputStream;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Service;

import com.lowagie.text.Document;
import com.lowagie.text.Element;
import com.lowagie.text.Font;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Rectangle;
import com.lowagie.text.pdf.PdfContentByte;
import com.lowagie.text.pdf.PdfWriter;

import itch.tspw.model.Constancia;
import itch.tspw.model.Evento;
import itch.tspw.repository.ConstanciaRepository;
import itch.tspw.service.IConstanciaService;
import itch.tspw.service.IEventoService;

// Marco esta clase como el servicio principal para que Spring la inyecte por defecto
@Service
@Primary
public class ConstanciaServiceJpa implements IConstanciaService {

    // Inyecto el repositorio de constancias y el servicio de eventos
    @Autowired
    private ConstanciaRepository repoConstancia;
    
    @Autowired
    private IEventoService eventoService;
    
    // Inyecto la ruta donde se guardarán los PDFs (desde file-upload.properties)
    @Value("${upload.path}")
    private String rutaUploads;

    @Override
    public void generarConstancia(String estudiante, int idEvento, String plantilla) throws Exception {
        
        // 1. Verifico que el evento exista
        Evento evento = eventoService.buscarEventoPorId(idEvento);
        if (evento == null) throw new Exception("Evento no encontrado.");

        // 2. Verifico que el estudiante no tenga ya una constancia para este evento
        if (repoConstancia.existsByEstudianteAndEventoIdEvento(estudiante, idEvento)) {
            throw new Exception("El estudiante ya tiene una constancia para este evento.");
        }

        // 3. Genero un folio único (8 caracteres aleatorios en mayúsculas)
        String folio = UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        String nombreArchivo = "Constancia_" + folio + ".pdf";
        
        // 4. Me aseguro de que la carpeta de uploads exista
        File carpeta = new File(rutaUploads);
        if (!carpeta.exists()) carpeta.mkdirs();

        String rutaCompleta = rutaUploads + nombreArchivo;

        // --- DISEÑO DEL PDF CON OPENPDF ---
        // Creo un documento en formato A4 horizontal
        Document document = new Document(PageSize.A4.rotate());
        PdfWriter writer = PdfWriter.getInstance(document, new FileOutputStream(rutaCompleta));
        document.open();

        // 1. Borde decorativo
        PdfContentByte canvas = writer.getDirectContent();
        Rectangle rect = new Rectangle(36, 36, 806, 559); // Márgenes
        rect.setBorder(Rectangle.BOX);
        rect.setBorderWidth(5);
        rect.setBorderColor(new java.awt.Color(0, 51, 153)); // Azul oscuro
        canvas.rectangle(rect);

        // 2. Título
        Font tituloFont = new Font(Font.HELVETICA, 36, Font.BOLD, new java.awt.Color(0, 51, 153));
        Paragraph titulo = new Paragraph("CONSTANCIA DE ASISTENCIA", tituloFont);
        titulo.setAlignment(Element.ALIGN_CENTER);
        titulo.setSpacingBefore(50);
        document.add(titulo);

        // 3. Subtítulo
        Font subtituloFont = new Font(Font.HELVETICA, 18, Font.ITALIC);
        Paragraph subtitulo = new Paragraph("El Instituto Tecnológico de Chilpancingo otorga la presente a:", subtituloFont);
        subtitulo.setAlignment(Element.ALIGN_CENTER);
        subtitulo.setSpacingBefore(20);
        document.add(subtitulo);

        // 4. Nombre del estudiante
        Font nombreFont = new Font(Font.HELVETICA, 28, Font.BOLD);
        Paragraph nombre = new Paragraph(estudiante, nombreFont);
        nombre.setAlignment(Element.ALIGN_CENTER);
        nombre.setSpacingBefore(30);
        document.add(nombre);

        // 5. Texto descriptivo
        Font textoFont = new Font(Font.HELVETICA, 16);
        Paragraph texto = new Paragraph("Por su participación y asistencia al evento:", textoFont);
        texto.setAlignment(Element.ALIGN_CENTER);
        texto.setSpacingBefore(20);
        document.add(texto);

        // 6. Nombre del evento
        Font eventoFont = new Font(Font.HELVETICA, 22, Font.BOLD, new java.awt.Color(0, 102, 204));
        Paragraph nombreEvento = new Paragraph("\"" + evento.getTitulo() + "\"", eventoFont);
        nombreEvento.setAlignment(Element.ALIGN_CENTER);
        nombreEvento.setSpacingBefore(10);
        document.add(nombreEvento);

        // 7. Fecha y Folio
        Font pieFont = new Font(Font.HELVETICA, 12);
        Paragraph pie = new Paragraph("Fecha de emisión: " + LocalDate.now() + "  |  Folio: " + folio, pieFont);
        pie.setAlignment(Element.ALIGN_CENTER);
        pie.setSpacingBefore(40);
        document.add(pie);

        document.close();

        // 5. Guardo el registro de la constancia en la base de datos
        Constancia constancia = new Constancia();
        constancia.setEvento(evento);
        constancia.setEstudiante(estudiante);
        constancia.setFolioUnico(folio);
        constancia.setFechaEmision(LocalDate.now());
        constancia.setUrlDocumentoPDF(nombreArchivo);
        constancia.setPlantillaUsada(plantilla);
        
        repoConstancia.save(constancia);
    }

    @Override
    public List<Constancia> buscarConstanciasPorEvento(int idEvento) {
        // Busco todas las constancias de un evento específico
        return repoConstancia.findByEventoIdEvento(idEvento);
    }
    
    @Override
    public List<Constancia> buscarTodasConstancias() {
        // Traigo todas las constancias del sistema
        return repoConstancia.findAll();
    }
}