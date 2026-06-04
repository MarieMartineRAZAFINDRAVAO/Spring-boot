package com.example.GestionBibliotheque.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class ParametresController {
    @GetMapping("/parametres")
    public String afficherParametres() {
        return "parametres";
    }
}