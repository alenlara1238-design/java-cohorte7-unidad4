package com.devsenior.gestion;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class PruebaController {

    @GetMapping("/api/prueba")
    public String probarAPI(){
        return "Nuestra API Backend está ok";
    }
}
