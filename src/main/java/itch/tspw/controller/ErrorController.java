package itch.tspw.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class ErrorController {

    @GetMapping("/error/403")
    public String accesoDenegado() {
        // Retorna el archivo templates/error/403.html
        return "error/403";
    }
}