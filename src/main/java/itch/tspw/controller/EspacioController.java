package itch.tspw.controller;

import java.io.File;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import itch.tspw.model.Espacio;
import itch.tspw.service.IEspacioService;
import itch.tspw.util.Utilerias;

// Indico que esta clase es un controlador de Spring
@Controller
// Todas las rutas de esta clase comenzarán con /espacio
@RequestMapping("/espacio")
public class EspacioController {

    // Inyecto la ruta física externa donde se guardarán las imágenes (desde file-upload.properties)
    @Value("${upload.path}")
    private String ruta;

    // Inyecto el servicio de espacios para usar su lógica
    @Autowired
    private IEspacioService espacioService;

    // Ruta para mostrar la tabla con todos los espacios
    @GetMapping("/listaespacio")
    public String mostrarListaEspacio(Model model) {
        // Busco solo los espacios activos (estatus = 1)
        List<Espacio> listaE = espacioService.buscarTodosEspacios();
        // Envío la lista a la vista
        model.addAttribute("listaEspacio", listaE);
        return "espacio/listaEspacio";
    }

    // Ruta para abrir el formulario de nuevo espacio
    @GetMapping("/nuevoespacio")
    public String registrarEspacio(Model model) {
        // Creo un objeto vacío para enlazarlo con el formulario de Thymeleaf
        model.addAttribute("espacio", new Espacio());
        return "espacio/formEspacio";
    }

    // --- Método para cargar el formulario con los datos del espacio a editar ---
    @GetMapping("/editar/{id}")
    public String editarEspacio(@PathVariable("id") int idEsp, Model model) {
        // Busco el espacio por su ID
        Espacio espacio = espacioService.buscarEspacioPorId(idEsp);
        // Lo envío al formulario para que se carguen sus datos
        model.addAttribute("espacio", espacio);
        return "espacio/formEspacio"; // Reutilizamos la misma vista
    }

    // Ruta que recibe los datos del formulario (sirve tanto para crear como para editar)
    @PostMapping("/guardar")
    public String guardarEspacio(Espacio espacio, BindingResult result, RedirectAttributes attributes,
            @RequestParam("archivoImagen") MultipartFile multiPart) {
        
        // 1. Verifico si el usuario subió una nueva imagen
        if (!multiPart.isEmpty()) {
            
            // Si el ID no es nulo, es porque el registro ya existe en la BD (ya sea que lo editemos o lo reactivemos)
            if (espacio.getIdEspacio() != null) {
                // Buscamos el espacio original en la BD para ver qué foto tenía guardada
                Espacio espacioOriginal = espacioService.buscarEspacioPorId(espacio.getIdEspacio());
                
                // Si el espacio original tenía una foto, la borramos del disco
                if (espacioOriginal != null && espacioOriginal.getFotoLugar() != null) {
                    String rutaFinal = ruta.endsWith("/") ? ruta : ruta + "/";
                    File imagenVieja = new File(rutaFinal + espacioOriginal.getFotoLugar());
                    if (imagenVieja.exists()) {
                        imagenVieja.delete(); // Borra el archivo físico
                    }
                }
            }

            // 2. Guardamos la nueva imagen en el disco
            String nombreImagen = Utilerias.guardarArchivo(multiPart, ruta);
            if (nombreImagen != null) {
                espacio.setFotoLugar(nombreImagen); // Asignamos el nuevo nombre
            }
        }

        // 3. Guardo o actualizo el espacio en la base de datos
        espacioService.guardarEspacio(espacio);
        attributes.addFlashAttribute("msg", "Espacio guardado/actualizado correctamente");
        return "redirect:/espacio/listaespacio";
    }

    // Ruta para ver el detalle de un espacio
    @GetMapping("/detalle/{idEspacio}")
    public String verDetalleEspacio(@PathVariable("idEspacio") int idEsp, Model model) {
        // Busco el espacio por su ID
        Espacio espacio = espacioService.buscarEspacioPorId(idEsp);
        // Lo envío a la vista de detalle
        model.addAttribute("espacio", espacio);
        return "espacio/detalleEspacio";
    }

    // Ruta para desactivar un espacio (borrado lógico)
    @GetMapping("/eliminar/{id}")
    public String eliminarEspacio(@PathVariable("id") int idEsp, RedirectAttributes attributes) {
        // El servicio cambia el estatus a 0 en lugar de borrar el registro
        espacioService.eliminarEspacio(idEsp);
        attributes.addFlashAttribute("msg", "Espacio desactivado correctamente");
        return "redirect:/espacio/listaespacio";
    }

    // --- MÉTODO ESPECIAL PARA EL JAVASCRIPT (AJAX) ---
    @GetMapping("/obtenerDatos/{id}")
    @ResponseBody // Le digo a Spring que devuelva un JSON en lugar de una vista HTML
    public Map<String, Object> obtenerDatosEspacio(@PathVariable("id") int idEsp) {
        // Busco el espacio
        Espacio espacio = espacioService.buscarEspacioPorId(idEsp);
        // Creo un mapa (que se convertirá en JSON) para devolver solo lo que necesita el JS
        Map<String, Object> respuesta = new HashMap<>();
        if (espacio != null) {
            respuesta.put("capacidad", espacio.getCapacidad());
            respuesta.put("esAlAireLibre", espacio.getEsAlAireLibre());
        }
        return respuesta;
    }
}