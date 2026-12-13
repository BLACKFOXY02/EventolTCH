package itch.tspw.service.jpa;

import java.io.ByteArrayOutputStream;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Base64;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Service;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;

import itch.tspw.model.Asistencia;
import itch.tspw.model.CodigoQR;
import itch.tspw.model.Evento;
import itch.tspw.model.Inscripcion;
import itch.tspw.repository.AsistenciaRepository;
import itch.tspw.repository.CodigoQRRepository;
import itch.tspw.repository.InscripcionRepository;
import itch.tspw.service.IAsistenciaService;
import itch.tspw.service.IConstanciaService;

// Marco esta clase como el servicio principal para que Spring la inyecte por defecto
@Service
@Primary
public class AsistenciaServiceJpa implements IAsistenciaService {

    // Inyecto los repositorios necesarios
    @Autowired
    private CodigoQRRepository repoQr;

    @Autowired
    private AsistenciaRepository repoAsistencia;

    @Autowired
    private InscripcionRepository repoInscripcion;

    // Inyecto el servicio de constancias con @Lazy para evitar dependencias circulares
    @Autowired
    @Lazy
    private IConstanciaService constanciaService;

    @Override
    public void generarQrsDelEvento(Evento evento) {
        // Si el evento no tiene fecha de inicio, no puedo generar QRs
        if (evento.getFechaInicio() == null) {
            System.out.println("El evento no tiene fecha de inicio asignada.");
            return;
        }

        // Verifico si ya existen QRs para este evento para no duplicarlos
        List<CodigoQR> existentes = repoQr.findByEventoIdEvento(evento.getIdEvento());
        if (!existentes.isEmpty()) {
            return;
        }

        // Genero un QR por cada día del evento
        LocalDate diaActual = evento.getFechaInicio();
        LocalDate fechaFin = evento.getFechaFin() != null ? evento.getFechaFin() : evento.getFechaInicio();

        while (!diaActual.isAfter(fechaFin)) {
            CodigoQR nuevoQr = new CodigoQR();
            nuevoQr.setEvento(evento);
            nuevoQr.setFechaGeneracion(diaActual);
            nuevoQr.setFechaExpiracion(LocalDateTime.of(diaActual, LocalTime.MAX));
            nuevoQr.setCodigoHash(UUID.randomUUID().toString());
            nuevoQr.setFueUsado(false);

            repoQr.save(nuevoQr);
            diaActual = diaActual.plusDays(1);
        }
    }

    @Override
    public CodigoQR obtenerQrDeHoy(int idEvento) {
        // Busco el QR generado para la fecha de hoy
        Optional<CodigoQR> qr = repoQr.findByEventoIdEventoAndFechaGeneracion(idEvento, LocalDate.now());
        return qr.orElse(null);
    }

    @Override
    public String generarImagenQrBase64(String texto) {
        try {
            // Genero la imagen del QR usando la librería ZXing
            QRCodeWriter qrCodeWriter = new QRCodeWriter();
            BitMatrix bitMatrix = qrCodeWriter.encode(texto, BarcodeFormat.QR_CODE, 250, 250);

            ByteArrayOutputStream pngOutputStream = new ByteArrayOutputStream();
            MatrixToImageWriter.writeToStream(bitMatrix, "PNG", pngOutputStream);
            byte[] pngData = pngOutputStream.toByteArray();

            // Codifico la imagen en Base64 para poder mostrarla en un <img> HTML
            return Base64.getEncoder().encodeToString(pngData);
        } catch (Exception e) {
            System.out.println("Error al generar QR: " + e.getMessage());
            return null;
        }
    }

    @Override
    public String registrarAsistenciaPorQr(String codigoHash, String nombreEstudiante) {
        // 1. Busco el QR por su hash
        Optional<CodigoQR> qrOpt = repoQr.findByCodigoHash(codigoHash);
        if (qrOpt.isEmpty()) {
            return "QR no válido.";
        }

        CodigoQR qr = qrOpt.get();
        int idEvento = qr.getEvento().getIdEvento();

        // 2. Busco la inscripción activa del asistente en el evento
        List<Inscripcion> inscripcionesEvento = repoInscripcion.findAll().stream()
                .filter(i -> i.getEvento() != null && i.getEvento().getIdEvento() == idEvento)
                .toList();

        String buscado = nombreEstudiante != null ? nombreEstudiante.trim().toLowerCase() : "";

        // Busco la inscripción que coincida con el nombre (o que lo contenga)
        Optional<Inscripcion> inscripcionActiva = inscripcionesEvento.stream()
                .filter(i -> i.getEstado() == null || !"CANCELADO".equalsIgnoreCase(i.getEstado().trim()))
                .filter(i -> {
                    String inscrito = i.getEstudiante() != null ? i.getEstudiante().trim().toLowerCase() : "";
                    if (inscrito.isEmpty() || buscado.isEmpty()) {
                        return false;
                    }
                    return inscrito.equals(buscado)
                            || inscrito.contains(buscado)
                            || buscado.contains(inscrito);
                })
                .findFirst();

        if (inscripcionActiva.isEmpty()) {
            return "No estás inscrito en este evento o tu inscripción no está activa.";
        }

        Inscripcion inscripcion = inscripcionActiva.get();

        // 3. Valido que no haya marcado asistencia hoy
        LocalDateTime inicioDia = LocalDateTime.of(LocalDate.now(), LocalTime.MIN);
        LocalDateTime finDia = LocalDateTime.of(LocalDate.now(), LocalTime.MAX);

        boolean yaAsistio = repoAsistencia.existsByInscripcionIdInscripcionAndFechaHoraEntradaBetween(
                inscripcion.getIdInscripcion(), inicioDia, finDia
        );

        if (yaAsistio) {
            return "Ya registraste tu asistencia para el día de hoy.";
        }

        // 4. Guardo la asistencia
        Asistencia asistencia = new Asistencia();
        asistencia.setInscripcion(inscripcion);
        asistencia.setFechaHoraEntrada(LocalDateTime.now());
        asistencia.setMetodoValidacion("QR");
        asistencia.setAsistio(true);
        repoAsistencia.save(asistencia);

        // 5. Valido el porcentaje antes de generar la constancia
        try {
            // Cuento cuántos días ha asistido el alumno a este evento
            long diasAsistidos = repoAsistencia.findByInscripcionEventoIdEvento(idEvento).stream()
                    .filter(a -> a.getInscripcion().getIdInscripcion().equals(inscripcion.getIdInscripcion()))
                    .count();
            
            // Cuento cuántos días dura el evento
            Evento evt = qr.getEvento();
            long totalDias = 1;
            if (evt.getFechaInicio() != null && evt.getFechaFin() != null) {
                totalDias = java.time.temporal.ChronoUnit.DAYS.between(evt.getFechaInicio(), evt.getFechaFin()) + 1;
            }
            
            // Calculo el porcentaje actual
            double porcentajeActual = (double) diasAsistidos / totalDias * 100;
            int porcentajeRequerido = evt.getPorcentajeAsistencia() != null ? evt.getPorcentajeAsistencia() : 100;
            
            System.out.println("Asistencias: " + diasAsistidos + "/" + totalDias + " (" + porcentajeActual + "%) - Requerido: " + porcentajeRequerido + "%");
            
            // Solo genero constancia si cumple el porcentaje
            if (porcentajeActual >= porcentajeRequerido) {
                constanciaService.generarConstancia(inscripcion.getEstudiante(), idEvento, "default");
                System.out.println("Constancia generada automáticamente para: " + inscripcion.getEstudiante());
            } else {
                System.out.println("Aún no cumple el porcentaje para constancia. Faltan asistencias.");
            }
        } catch (Exception e) {
            System.out.println("No se pudo generar la constancia automática: " + e.getMessage());
        }

        return "¡Asistencia registrada con éxito!";
    }

    @Override
    public Map<Integer, Long> obtenerConteoAsistencias(List<Evento> eventos) {
        // Creo un mapa con el conteo de asistencias por evento
        Map<Integer, Long> conteo = new HashMap<>();
        for (Evento evt : eventos) {
            long total = repoAsistencia.findByInscripcionEventoIdEvento(evt.getIdEvento()).size();
            conteo.put(evt.getIdEvento(), total);
        }
        return conteo;
    }

    @Override
    public List<Asistencia> buscarAsistenciasPorEvento(int idEvento) {
        // Busco todas las asistencias de un evento
        return repoAsistencia.findByInscripcionEventoIdEvento(idEvento);
    }

    @Override
    public boolean verificarAsistenciaPorNombreYEvento(String estudiante, int idEvento) {
        // Verifico si un estudiante ya asistió a un evento (comparando por nombre)
        return repoAsistencia.findByInscripcionEventoIdEvento(idEvento).stream()
                .anyMatch(a -> a.getInscripcion().getEstudiante().equalsIgnoreCase(estudiante));
    }

    @Override
    public void eliminarAsistenciasPorEvento(int idEvento) {
        // Elimino las asistencias de un evento (cuando se modifica o cancela)
        repoAsistencia.deleteByEventoId(idEvento);
    }
}