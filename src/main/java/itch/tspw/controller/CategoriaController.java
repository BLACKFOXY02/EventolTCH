package itch.tspw.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import itch.tspw.model.Categoria;
import itch.tspw.service.ICategoriaService;

// Le indico a Spring que esta clase es un controlador web
@Controller
// Defino la ruta base para todas las peticiones de este controlador
@RequestMapping("/categoria")
public class CategoriaController {
	
	// Inyecto el servicio de categorías para poder usar su lógica de negocio
	@Autowired
	private ICategoriaService categoriaService;
	
	// Ruta para mostrar la tabla con la lista de categorías activas
	@GetMapping("/listacategoria")
	public String mostrarListaCategoria(Model model) {
		// Llamo al servicio para que me traiga todas las categorías activas
		List<Categoria> listaC = categoriaService.buscarTodasCategoria();
		// Envío la lista a la vista para que se muestre en la tabla
		model.addAttribute("listaCategoria", listaC);
		return "categoria/listaCategoria";
	}
	
	// Ruta para abrir el formulario de registro de una nueva categoría
	@GetMapping("/nuevacategoria")
	public String registrarCategoria(Model model) {
		// Creo un objeto Categoría vacío y lo envío a la vista para enlazarlo al formulario
		model.addAttribute("categoria", new Categoria());
		return "categoria/formCategoria"; 
	}
	
	// Ruta que procesa el formulario cuando guardo una categoría (nueva o reactivada)
	@PostMapping("/guardar")
	public String guardarCategoria(Categoria cate, BindingResult result, RedirectAttributes attributes) {
		// Llamo al servicio para guardar o reactivar la categoría
		categoriaService.guardarCategoria(cate);
		// Agrego un mensaje de éxito para mostrarlo en la vista
		attributes.addFlashAttribute("msg", "Registro de categoría guardado correctamente");
		// Imprimo en consola para verificar qué objeto se guardó
		System.out.println("La categoría guardada es: " + cate);
		
		return "redirect:/categoria/listacategoria";
	}
	
	// Ruta para ver el detalle de una categoría específica
	@GetMapping("/detalle/{idCategoria}")
	public String verDetalleCategoria(@PathVariable("idCategoria") int idCat, Model model) {
		// Busco la categoría por su ID a través del servicio
		Categoria categoria = categoriaService.buscarcategoriaPorId(idCat);
		// La envío a la vista de detalle
		model.addAttribute("categoria", categoria);
		System.out.print("El objeto categoría es: " + categoria);
		return "categoria/detalleCategoria";
	}
	
	// Ruta para aplicar el borrado lógico de una categoría
	@GetMapping("/eliminar/{id}")
	public String eliminarCategoria(@PathVariable("id") int idCat, RedirectAttributes attributes) {
		// Llamo al servicio para cambiar el estatus a 0 (inactivo)
		categoriaService.eliminarCategoria(idCat);
		// Agrego el mensaje de confirmación
		attributes.addFlashAttribute("msg", "Categoría desactivada correctamente");
		System.out.println("La categoría desactivada es: " + idCat);
		return "redirect:/categoria/listacategoria";
	}
}