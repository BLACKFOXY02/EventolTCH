package itch.tspw.service.jpa;

import java.time.LocalDateTime;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import itch.tspw.model.Clima;
import itch.tspw.model.Evento;
import itch.tspw.repository.ClimaRepository;
import itch.tspw.service.IClimaService;
import itch.tspw.service.IEventoService;

// Marco esta clase como el servicio principal para que Spring la inyecte por defecto
@Service
@Primary
public class ClimaServiceJpa implements IClimaService {

    // Inyecto el repositorio de clima para guardar y consultar los datos
    @Autowired
    private ClimaRepository repoClima;
    
    // Inyecto el servicio de eventos para actualizar su estado si hay riesgo
    @Autowired
    private IEventoService eventoService;
    
    // Uso RestTemplate para llamar a la API externa
    private final RestTemplate restTemplate = new RestTemplate();

    @Override
    public Clima consultarClimaParaEvento(int idEvento) throws Exception {
        // Busco el evento por su ID
        Evento evento = eventoService.buscarEventoPorId(idEvento);
        if (evento == null) throw new Exception("Evento no encontrado.");

        // Coordenadas de Chilpancingo
        double lat = 17.55;
        double lon = -99.50;
        String ciudad = "Chilpancingo";

        // URL de Open-Meteo (gratuita, sin API Key)
        // Pide temperatura, probabilidad de lluvia y viento
        String url = String.format(
            "https://api.open-meteo.com/v1/forecast?latitude=%.2f&longitude=%.2f&current=temperature_2m,precipitation_probability,wind_speed_10m&timezone=auto",
            lat, lon
        );

        // Hago la petición HTTP a la API
        Map<String, Object> response = restTemplate.getForObject(url, Map.class);
        
        if (response == null || !response.containsKey("current")) {
            throw new Exception("No se pudo obtener el clima.");
        }

        Map<String, Object> current = (Map<String, Object>) response.get("current");
        
        // Extraigo los datos del mapa que devuelve la API
        Double temp = ((Number) current.get("temperature_2m")).doubleValue();
        Double lluvia = ((Number) current.get("precipitation_probability")).doubleValue();
        Double viento = ((Number) current.get("wind_speed_10m")).doubleValue();
        
        // Determino si hay riesgo (si la probabilidad de lluvia > 50%)
        boolean alerta = lluvia > 50.0;

        // Guardo el registro en la base de datos
        Clima clima = new Clima();
        clima.setEvento(evento);
        clima.setCiudad(ciudad);
        clima.setLatitud(lat);
        clima.setLongitud(lon);
        clima.setTemperatura(temp);
        clima.setProbabilidadLluvia(lluvia);
        clima.setCondicionClimatica(lluvia > 50 ? "Lluvioso" : "Despejado");
        clima.setVelocidadViento(viento);
        clima.setFechaConsulta(LocalDateTime.now());
        clima.setAlertaRiesgo(alerta);
        
        repoClima.save(clima);
        
        // Si hay riesgo y el evento es al aire libre, cambio su estado a EN_RIESGO
        if (alerta && Boolean.TRUE.equals(evento.getEsAlAireLibre())) {
            evento.setEstado("EN_RIESGO");
            eventoService.guardarEvento(evento);
        }

        return clima;
    }

    @Override
    public Clima obtenerUltimoClima(int idEvento) {
        // Busco el último registro de clima guardado para este evento
        return repoClima.findTopByEventoIdEventoOrderByFechaConsultaDesc(idEvento).orElse(null);
    }
    
    @Override
    public Map<String, Object> obtenerClimaActual() throws Exception {
        // Coordenadas de Chilpancingo
        double lat = 17.55;
        double lon = -99.50;

        // URL de Open-Meteo (pide también el código del clima para la condición)
        String url = String.format(
            "https://api.open-meteo.com/v1/forecast?latitude=%.2f&longitude=%.2f&current=temperature_2m,precipitation_probability,wind_speed_10m,weather_code&timezone=auto",
            lat, lon
        );

        // Hago la petición HTTP
        Map<String, Object> response = restTemplate.getForObject(url, Map.class);
        if (response == null || !response.containsKey("current")) {
            throw new Exception("No se pudo obtener el clima actual.");
        }

        Map<String, Object> current = (Map<String, Object>) response.get("current");
        
        // Extraigo los datos actuales
        Double temp = ((Number) current.get("temperature_2m")).doubleValue();
        Double lluvia = ((Number) current.get("precipitation_probability")).doubleValue();
        Double viento = ((Number) current.get("wind_speed_10m")).doubleValue();
        Integer weatherCode = ((Number) current.get("weather_code")).intValue();

        // Determino la condición climática según el código de la API
        String condicion = "Despejado";
        if (weatherCode >= 1 && weatherCode <= 3) condicion = "Parcialmente Nublado";
        if (weatherCode >= 45 && weatherCode <= 48) condicion = "Niebla";
        if (weatherCode >= 51 && weatherCode <= 67) condicion = "Lluvia";
        if (weatherCode >= 71 && weatherCode <= 77) condicion = "Nieve";
        if (weatherCode >= 80 && weatherCode <= 82) condicion = "Chubascos";
        if (weatherCode >= 95) condicion = "Tormenta";

        // Retorno un mapa con los datos para que el controlador los use
        return Map.of(
            "temperatura", temp,
            "probabilidadLluvia", lluvia,
            "velocidadViento", viento,
            "condicion", condicion
        );
    }
}