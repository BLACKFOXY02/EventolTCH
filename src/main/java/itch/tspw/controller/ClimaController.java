package itch.tspw.controller;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import itch.tspw.model.Agenda;
import itch.tspw.model.Clima;
import itch.tspw.model.Evento;
import itch.tspw.service.IAgendaService; 
import itch.tspw.service.IClimaService;
import itch.tspw.service.IEventoService;

// Le indico a Spring que esta clase es un controlador web
@Controller
// Defino que todas las rutas de esta clase empezarán con /clima
@RequestMapping("/clima")
public class ClimaController {

    // Inyecto el servicio de clima para consumir la API externa
    @Autowired
    private IClimaService climaService;
    
    // Inyecto el servicio de eventos para obtener la lista de eventos
    @Autowired
    private IEventoService eventoService;
    
    // Inyecto el servicio de agenda para obtener las fechas y horas de los eventos
    @Autowired
    private IAgendaService agendaService; 

    // Ruta para mostrar el panel de clima
    @GetMapping("/panel")
    public String mostrarPanel(Model model) {
        try {
            // Obtengo el clima actual de Chilpancingo desde la API
            Map<String, Object> climaActual = climaService.obtenerClimaActual();
            model.addAttribute("climaActual", climaActual);
        } catch (Exception e) {
            model.addAttribute("errorClima", "No se pudo cargar el clima actual: " + e.getMessage());
        }

        // Traigo todos los eventos para mostrar sus tarjetas
        List<Evento> eventos = eventoService.buscarTodosEventos();
        List<Map<String, Object>> tarjetasClima = new ArrayList<>();
        
        for (Evento evt : eventos) {
            // Creo una tarjeta por cada evento (sin importar si es al aire libre o no)
            Map<String, Object> tarjeta = new HashMap<>();
            tarjeta.put("evento", evt);
            
            // Obtengo la agenda del evento para mostrar fecha y horas
            List<Agenda> agendas = agendaService.buscarAgendaPorEvento(evt.getIdEvento());
            if (agendas != null && !agendas.isEmpty()) {
                tarjeta.put("fecha", agendas.get(0).getFecha());
                tarjeta.put("horaInicio", agendas.get(0).getHoraInicio());
                tarjeta.put("horaFin", agendas.get(agendas.size() - 1).getHoraFin());
            } else {
                tarjeta.put("fecha", null);
                tarjeta.put("horaInicio", null);
                tarjeta.put("horaFin", null);
            }
            
            // Busco el último clima guardado para este evento
            Clima clima = climaService.obtenerUltimoClima(evt.getIdEvento());
            tarjeta.put("clima", clima); 
            
            tarjetasClima.add(tarjeta);
        }
        
        model.addAttribute("tarjetas", tarjetasClima);
        return "clima/panelClima";
    }

    // Ruta para consultar el clima de un evento específico y guardarlo
    @GetMapping("/consultar/{idEvento}")
    public String consultarClima(@PathVariable("idEvento") int idEvento, RedirectAttributes attributes) {
        try {
            // Llamo al servicio para que consulte la API y guarde el resultado
            climaService.consultarClimaParaEvento(idEvento);
            attributes.addFlashAttribute("msg", "Clima consultado correctamente para el evento.");
        } catch (Exception e) {
            attributes.addFlashAttribute("error", "Error al consultar clima: " + e.getMessage());
        }
        return "redirect:/clima/panel";
    }
}