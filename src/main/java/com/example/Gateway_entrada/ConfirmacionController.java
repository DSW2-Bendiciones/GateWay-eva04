package com.example.Gateway_entrada;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class ConfirmacionController {

    @GetMapping("/")
    public String health() {
        return "Gateway PROSALUD está corriendo satisfactoriamente ✓";
    }

}

