package com.example.GestionBibliotheque.controller;

import com.example.GestionBibliotheque.model.Emprunt;
import com.example.GestionBibliotheque.repository.AdherentRepository;
import com.example.GestionBibliotheque.repository.EmpruntRepository;
import com.example.GestionBibliotheque.repository.LivreRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

@Controller
public class DashboardController {

    @Autowired
    private AdherentRepository adherentRepository;
    @Autowired
    private LivreRepository livreRepository;
    @Autowired
    private EmpruntRepository empruntRepository;

    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        long totalAdherents = 0;
        long totalLivres = 0;
        long empruntsActifs = 0;
        List<Emprunt> allEmprunts = new ArrayList<>();
        
        try {
            totalAdherents = adherentRepository.count();
            totalLivres = livreRepository.count();
            allEmprunts = empruntRepository.findAll();
            if (allEmprunts == null) allEmprunts = new ArrayList<>();
            
            empruntsActifs = allEmprunts.stream()
                    .filter(e -> e != null && e.getDateretoureelle() == null)
                    .count();
        } catch (Exception e) {
            e.printStackTrace();
        }
        
        model.addAttribute("totalAdherents", totalAdherents);
        model.addAttribute("totalLivres", totalLivres);
        model.addAttribute("empruntsActifs", empruntsActifs);
        
        // 10 derniers emprunts
        List<Emprunt> derniersEmprunts = allEmprunts.stream()
                .filter(Objects::nonNull)
                .filter(e -> e.getDateemprunt() != null)
                .sorted((e1, e2) -> e2.getDateemprunt().compareTo(e1.getDateemprunt()))
                .limit(10)
                .collect(Collectors.toList());
        
        // Status map
        Map<Long, String> statusMap = new HashMap<>();
        Map<Long, Long> amendeMap = new HashMap<>();
        LocalDate today = LocalDate.now();
        for (Emprunt e : derniersEmprunts) {
            if (e == null) continue;
            Long id = e.getIdemprunt();
            if (id == null) continue;
            if (e.getDateretoureelle() != null) {
                statusMap.put(id, "Terminé");
            } else if (e.getDateretourprevue() != null && today.isAfter(e.getDateretourprevue())) {
                statusMap.put(id, "Retard");
            } else {
                statusMap.put(id, "En cours");
            }
            amendeMap.put(id, e.calculerAmende());
        }
        
        model.addAttribute("derniersEmprunts", derniersEmprunts);
        model.addAttribute("statusMap", statusMap);
        model.addAttribute("amendeMap", amendeMap);
        
        // Graphique
        Map<String, Long> empruntsParMois = new LinkedHashMap<>();
        for (int i = 5; i >= 0; i--) {
            LocalDate mois = LocalDate.now().minusMonths(i);
            String key = mois.getMonth().toString() + " " + mois.getYear();
            long count = allEmprunts.stream()
                    .filter(e -> e != null && e.getDateemprunt() != null)
                    .filter(e -> e.getDateemprunt().getYear() == mois.getYear() &&
                                 e.getDateemprunt().getMonth() == mois.getMonth())
                    .count();
            empruntsParMois.put(key, count);
        }
        model.addAttribute("empruntsParMois", empruntsParMois);
        
        return "index";
    }
}