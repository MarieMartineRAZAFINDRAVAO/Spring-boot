package com.example.GestionBibliotheque.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

@Controller
public class DeconnexionController {

    @GetMapping("/deconnexion")
    @ResponseBody
    public String deconnecter(@RequestParam(value = "confirm", defaultValue = "false") boolean confirm) {
        // Raha tsy misy confirmation dia miverina any dashboard (tsia)
        if (!confirm) {
            return "<script>window.location.href='/';</script>";
        }
        
        // Raha misy confirmation dia manakatona ny application
        new Thread(() -> {
            try { Thread.sleep(1000); } catch (InterruptedException e) {}
            System.exit(0);
        }).start();
        
        return "<html><body style='text-align:center;margin-top:50px;font-family:sans-serif'>" +
               "<h2>🔒 Déconnexion réussie</h2>" +
               "<p>L'application va se fermer dans quelques instants...</p>" +
               "</body></html>";
    }
}