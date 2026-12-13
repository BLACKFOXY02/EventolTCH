package itch.tspw.util;

import java.io.File;
import java.io.IOException;

import org.springframework.web.multipart.MultipartFile;

public class Utilerias {

    public static String guardarArchivo(MultipartFile multiPart, String ruta) {
        if (multiPart == null || multiPart.isEmpty()) {
            return null;
        }

        String nombreOriginal = multiPart.getOriginalFilename();
        if (nombreOriginal == null || nombreOriginal.trim().isEmpty()) {
            return null;
        }

        String contentType = multiPart.getContentType();
        if (contentType == null || !contentType.startsWith("image/")) {
            System.out.println("Error: El archivo no es una imagen válida.");
            return null;
        }

        nombreOriginal = nombreOriginal.replace(" ", "_");
        String nombreFinal = randomAlphaNumeric(10) + "_" + nombreOriginal;

        try {
            String rutaFinal = ruta.endsWith("/") ? ruta : ruta + "/";
            File imagenFile = new File(rutaFinal + nombreFinal);
            
            System.out.println("Archivo guardado en: " + imagenFile.getAbsolutePath());
            multiPart.transferTo(imagenFile);
            return nombreFinal;

        } catch (IOException e) {
            System.out.println("Error al guardar el archivo: " + e.getMessage());
            return null;
        }
    }

    public static String randomAlphaNumeric(int count) {
        String CARACTERES = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
        StringBuilder builder = new StringBuilder();
        while (count-- != 0) {
            int character = (int)(Math.random() * CARACTERES.length());
            builder.append(CARACTERES.charAt(character));
        }
        return builder.toString();
    }
}