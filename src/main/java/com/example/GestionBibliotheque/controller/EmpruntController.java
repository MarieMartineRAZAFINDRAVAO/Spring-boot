package com.example.GestionBibliotheque.controller;

import com.example.GestionBibliotheque.model.Adherent;
import com.example.GestionBibliotheque.model.Categorie;
import com.example.GestionBibliotheque.model.Emprunt;
import com.example.GestionBibliotheque.model.Livre;
import com.example.GestionBibliotheque.repository.AdherentRepository;
import com.example.GestionBibliotheque.repository.CategorieRepository;
import com.example.GestionBibliotheque.repository.EmpruntRepository;
import com.example.GestionBibliotheque.repository.LivreRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Controller
@RequestMapping("/emprunts")
public class EmpruntController {

    @Autowired
    private EmpruntRepository empruntRepository;
    @Autowired
    private AdherentRepository adherentRepository;
    @Autowired
    private CategorieRepository categorieRepository;
    @Autowired
    private LivreRepository livreRepository;

    @GetMapping
    public String lister(@RequestParam(required = false) String success,
                         @RequestParam(required = false) String error,
                         Model model) {
        List<Emprunt> emprunts = empruntRepository.findAll();
        
        Map<Long, String> statusMap = new HashMap<>();
        Map<Long, Long> amendeMap = new HashMap<>();
        for (Emprunt e : emprunts) {
            statusMap.put(e.getIdemprunt(), computeStatus(e));
            amendeMap.put(e.getIdemprunt(), e.calculerAmende());
        }
        
        model.addAttribute("emprunts", emprunts);
        model.addAttribute("statusMap", statusMap);
        model.addAttribute("amendeMap", amendeMap);

        if (success != null) {
            if (success.equals("emprunt")) model.addAttribute("message", "✅ Emprunt effectué !");
            else if (success.equals("retour")) model.addAttribute("message", "✅ Retour effectué !");
        }
        if (error != null) {
            if (error.equals("plus_dispo")) model.addAttribute("errorMsg", "❌ Ce livre n'est plus disponible.");
            else model.addAttribute("errorMsg", "❌ Une erreur est survenue.");
        }
        return "emprunt/liste";
    }

    private String computeStatus(Emprunt e) {
        if (e.getDateretoureelle() != null) return "Terminé";
        LocalDate today = LocalDate.now();
        if (e.getDateretourprevue() != null && today.isAfter(e.getDateretourprevue())) return "Retard";
        return "En cours";
    }

    @GetMapping("/ajouter")
    public String formulaireAjout(Model model) {
        model.addAttribute("adherents", adherentRepository.findAll());
        model.addAttribute("categories", categorieRepository.findAll());
        return "emprunt/ajouter";
    }

    @GetMapping("/livresParCategorie")
    @ResponseBody
    public List<Livre> getLivresByCategorie(@RequestParam Long idcat) {
        Optional<Categorie> cat = categorieRepository.findById(idcat);
        if (cat.isPresent()) {
            return livreRepository.findByCategorie(cat.get());
        }
        return new ArrayList<>();
    }

    @PostMapping("/save")
    public String sauvegarder(@RequestParam Long idadherent,
                              @RequestParam Long idlivre,
                              RedirectAttributes ra) {
        Optional<Adherent> adherentOpt = adherentRepository.findById(idadherent);
        Optional<Livre> livreOpt = livreRepository.findById(idlivre);

        if (adherentOpt.isEmpty() || livreOpt.isEmpty()) {
            ra.addAttribute("error", "not_found");
            return "redirect:/emprunts";
        }
        if (empruntRepository.existsByAdherentAndDateretoureelleIsNull(adherentOpt.get())) {
            ra.addFlashAttribute("errorMsg", "❌ Cet adhérent a déjà un emprunt non retourné. Veuillez d'abord rendre le livre actuel.");
            return "redirect:/emprunts/ajouter";
        }

        Livre livre = livreOpt.get();
        if (livre.getQuantitedisponible() <= 0) {
            ra.addAttribute("error", "plus_dispo");
            return "redirect:/emprunts";
        }

        Emprunt emprunt = new Emprunt();
        emprunt.setAdherent(adherentOpt.get());
        emprunt.setLivre(livre);
        emprunt.setDateemprunt(LocalDate.now());
        emprunt.setDateretourprevue(LocalDate.now().plusDays(14));
        emprunt.setDateretoureelle(null);

        livre.setQuantitedisponible(livre.getQuantitedisponible() - 1);
        livreRepository.save(livre);
        empruntRepository.save(emprunt);

        ra.addFlashAttribute("success", "Nouvel emprunt : " + livre.getTitrelivre());
        ra.addAttribute("success", "emprunt");
        return "redirect:/emprunts";
    }

    @GetMapping("/retour/{id}")
    public String retourLivre(@PathVariable Long id, RedirectAttributes ra) {
        Optional<Emprunt> empruntOpt = empruntRepository.findById(id);
        if (empruntOpt.isEmpty()) {
            ra.addAttribute("error", "not_found");
            return "redirect:/emprunts";
        }

        Emprunt emprunt = empruntOpt.get();
        if (emprunt.getDateretoureelle() != null) {
            ra.addAttribute("error", "deja_retourne");
            return "redirect:/emprunts";
        }

        LocalDate today = LocalDate.now();
        emprunt.setDateretoureelle(today);
        Livre livre = emprunt.getLivre();
        livre.setQuantitedisponible(livre.getQuantitedisponible() + 1);
        livreRepository.save(livre);
        empruntRepository.save(emprunt);

        // Kajy amende raha tara
        if (today.isAfter(emprunt.getDateretourprevue())) {
            long joursRetard = ChronoUnit.DAYS.between(emprunt.getDateretourprevue(), today);
            long amende = joursRetard * 1000;
            ra.addFlashAttribute("warning", "⚠️ Retard de " + joursRetard + " jour(s). Amende à payer : " + amende + " Ar");
            ra.addFlashAttribute("success", "Retour du livre : " + livre.getTitrelivre());
        } else {
            ra.addFlashAttribute("success", "Retour du livre : " + livre.getTitrelivre());
        }

        ra.addAttribute("success", "retour");
        return "redirect:/emprunts";
    }

    @GetMapping("/facture/{id}")
    public String afficherFacture(@PathVariable Long id, Model model) {
        Emprunt emprunt = empruntRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Emprunt non trouvé"));
        model.addAttribute("emprunt", emprunt);
        return "emprunt/facture";
    }

    @GetMapping("/supprimer/{id}")
    public String supprimerEmprunt(@PathVariable Long id, RedirectAttributes ra) {
        Emprunt emprunt = empruntRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Emprunt non trouvé"));
        
        if (emprunt.getDateretoureelle() == null) {
            Livre livre = emprunt.getLivre();
            livre.setQuantitedisponible(livre.getQuantitedisponible() + 1);
            livreRepository.save(livre);
        }
        
        empruntRepository.deleteById(id);
        ra.addFlashAttribute("success", "Emprunt supprimé avec succès !");
        return "redirect:/emprunts";
    }
}