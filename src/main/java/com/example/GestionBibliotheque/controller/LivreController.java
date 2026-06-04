package com.example.GestionBibliotheque.controller;

import com.example.GestionBibliotheque.model.Categorie;
import com.example.GestionBibliotheque.model.Livre;
import com.example.GestionBibliotheque.repository.CategorieRepository;
import com.example.GestionBibliotheque.repository.LivreRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/livres")
public class LivreController {

    @Autowired
    private LivreRepository livreRepository;
    @Autowired
    private CategorieRepository categorieRepository;

    @GetMapping("/categorie/{idcat}")
    public String listerParCategorie(@PathVariable Long idcat,
                                     @RequestParam(required = false) String success,
                                     Model model) {
        Categorie categorie = categorieRepository.findById(idcat)
                .orElseThrow(() -> new IllegalArgumentException("Catégorie introuvable"));
        model.addAttribute("categorie", categorie);
        model.addAttribute("livres", livreRepository.findByCategorie(categorie));
        if (success != null) {
            switch (success) {
                case "ajout": model.addAttribute("message", "✅ Livre ajouté !"); break;
                case "modif": model.addAttribute("message", "✏️ Livre modifié !"); break;
                case "suppr": model.addAttribute("message", "🗑️ Livre supprimé !"); break;
            }
        }
        return "livre/liste";
    }

    @GetMapping("/ajouter")
    public String formulaireAjout(@RequestParam Long categorieId,
                                  @RequestParam(required = false) Long id,
                                  Model model) {
        Categorie categorie = categorieRepository.findById(categorieId).orElseThrow();
        if (id != null) {
            Livre livre = livreRepository.findById(id).orElseThrow();
            model.addAttribute("livre", livre);
        } else {
            Livre nouveau = new Livre();
            nouveau.setCategorie(categorie);
            model.addAttribute("livre", nouveau);
        }
        model.addAttribute("categorie", categorie);
        return "livre/ajouter";
    }

    @PostMapping("/save")
    public String sauvegarder(@ModelAttribute Livre livre,
                              @RequestParam Long categorieId,
                              RedirectAttributes ra) {
        Categorie categorie = categorieRepository.findById(categorieId).orElseThrow();
        livre.setCategorie(categorie);
        if (livre.getQuantitedisponible() > livre.getQuantitetotal())
            livre.setQuantitedisponible(livre.getQuantitetotal());
        boolean isNew = (livre.getIdlivre() == null);
        livreRepository.save(livre);
        ra.addAttribute("success", isNew ? "ajout" : "modif");
        return "redirect:/livres/categorie/" + categorieId;
    }

    @GetMapping("/delete/{id}")
    public String supprimer(@PathVariable Long id, RedirectAttributes ra) {
        Livre livre = livreRepository.findById(id).orElseThrow();
        Long idcat = livre.getCategorie().getIdcat();
        livreRepository.deleteById(id);
        ra.addAttribute("success", "suppr");
        return "redirect:/livres/categorie/" + idcat;
    }
}