package com.example.GestionBibliotheque.controller;

import com.example.GestionBibliotheque.model.Categorie;
import com.example.GestionBibliotheque.repository.CategorieRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/categories")
public class CategorieController {

    @Autowired
    private CategorieRepository categorieRepository;

    @GetMapping
    public String lister(@RequestParam(required = false) String success,
                         @RequestParam(required = false) Long editId,
                         Model model) {
        model.addAttribute("categories", categorieRepository.findAll());

        // Raha misy catégorie à modifier, on la charge dans le formulaire
        if (editId != null) {
            Categorie aModifier = categorieRepository.findById(editId).orElse(null);
            model.addAttribute("categorie", aModifier);
        } else {
            model.addAttribute("categorie", new Categorie());
        }

        if (success != null) {
            switch (success) {
                case "ajout": model.addAttribute("message", "✅ Catégorie ajoutée !"); break;
                case "modif": model.addAttribute("message", "✏️ Catégorie modifiée !"); break;
                case "suppr": model.addAttribute("message", "🗑️ Catégorie supprimée !"); break;
            }
        }
        return "categorie/liste";
    }

    @PostMapping("/save")
    public String sauvegarder(@ModelAttribute Categorie categorie, RedirectAttributes ra) {
        boolean isNew = (categorie.getIdcat() == null);
        categorieRepository.save(categorie);
        ra.addAttribute("success", isNew ? "ajout" : "modif");
        return "redirect:/categories";
    }

    @GetMapping("/delete/{id}")
    public String supprimer(@PathVariable Long id, RedirectAttributes ra) {
        categorieRepository.deleteById(id);
        ra.addAttribute("success", "suppr");
        return "redirect:/categories";
    }
}