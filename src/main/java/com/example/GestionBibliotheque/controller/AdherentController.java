package com.example.GestionBibliotheque.controller;

import com.example.GestionBibliotheque.model.Adherent;
import com.example.GestionBibliotheque.repository.AdherentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/adherents")
public class AdherentController {

    @Autowired
    private AdherentRepository adherentRepository;

    @GetMapping
    public String lister(@RequestParam(value = "success", required = false) String success,
                         @RequestParam(value = "error", required = false) String error,
                         Model model) {
        model.addAttribute("adherents", adherentRepository.findAll());
        if (success != null) {
            if (success.equals("ajout")) model.addAttribute("message", "✅ Adhérent ajouté avec succès !");
            else if (success.equals("modif")) model.addAttribute("message", "✏️ Adhérent modifié avec succès !");
            else if (success.equals("suppr")) model.addAttribute("message", "🗑️ Adhérent supprimé avec succès !");
        } else if (error != null) {
            model.addAttribute("errorMsg", "❌ Une erreur est survenue.");
        }
        return "adherent/liste";
    }

    @GetMapping("/search")
    @ResponseBody
    public List<Adherent> rechercher(@RequestParam("keyword") String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) return adherentRepository.findAll();
        return adherentRepository.rechercher(keyword);
    }

    @GetMapping("/ajouter")
    public String formulaireAjout(Model model) {
        model.addAttribute("adherent", new Adherent());
        return "adherent/ajouter";
    }

    @PostMapping("/save")
    public String sauvegarder(@ModelAttribute Adherent adherent, RedirectAttributes redirectAttributes) {
        boolean isNew = (adherent.getIdadh() == null);
        adherentRepository.save(adherent);
        redirectAttributes.addAttribute("success", isNew ? "ajout" : "modif");
        return "redirect:/adherents";
    }

    @GetMapping("/edit/{id}")
    public String editer(@PathVariable Long id, Model model) {
        Adherent adherent = adherentRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("ID invalide : " + id));
        model.addAttribute("adherent", adherent);
        return "adherent/ajouter";
    }

    @GetMapping("/delete/{id}")
    public String supprimer(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        adherentRepository.deleteById(id);
        redirectAttributes.addAttribute("success", "suppr");
        return "redirect:/adherents";
    }
}