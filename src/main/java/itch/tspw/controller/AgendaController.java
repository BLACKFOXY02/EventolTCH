package itch.tspw.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import itch.tspw.model.Agenda;
import itch.tspw.service.IAgendaService;

// Le digo a Spring que esta clase es un controlador web
@Controller
// Defino que todas las rutas de esta clase empezarán con /agenda
@RequestMapping("/agenda")
public class AgendaController {

    // Inyecto el servicio de Agenda para poder usar su lógica
    @Autowired
    private IAgendaService agendaService;

    // Creo la ruta para ver la lista de la agenda
    @GetMapping("/listaagenda")
    public String mostrarListaAgenda(Model model) {
        // Llamo al servicio para que me traiga todas las agendas de la base de datos
        List<Agenda> listaA = agendaService.buscarTodasAgendas();
        
        // Guardo esa lista en el modelo para que la vista HTML pueda leerla
        model.addAttribute("listaAgenda", listaA);
        
        // Retorno el nombre del archivo HTML que se va a mostrar
        return "agenda/listaAgenda";
    }
}