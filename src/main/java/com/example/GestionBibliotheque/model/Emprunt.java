package com.example.GestionBibliotheque.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

@Entity
@Table(name = "emprunt")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Emprunt {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idemprunt;

    @ManyToOne
    @JoinColumn(name = "idadherent", nullable = false)
    private Adherent adherent;

    @ManyToOne
    @JoinColumn(name = "idlivre", nullable = false)
    private Livre livre;

    private LocalDate dateemprunt;
    private LocalDate dateretourprevue;
    private LocalDate dateretoureelle;

    @Transient
    public long calculerAmende() {
        final long TARIF = 1000;
        final long JOURS_GRACE = 5; // 5 jours de grâce avant de commencer l'amende
        
        // Raha efa namerina ny boky
        if (dateretoureelle != null) {
            // Raha tara ny daty famerenana
            if (dateretoureelle.isAfter(dateretourprevue)) {
                long joursRetard = ChronoUnit.DAYS.between(dateretourprevue, dateretoureelle);
                // Esorina ny 5 jours de grâce (raha mihoatra)
                long joursPayants = joursRetard > JOURS_GRACE ? joursRetard - JOURS_GRACE : 0;
                return joursPayants * TARIF;
            }
            return 0;
        } 
        // Mbola tsy namerina
        else {
            LocalDate today = LocalDate.now();
            if (today.isAfter(dateretourprevue)) {
                long joursRetard = ChronoUnit.DAYS.between(dateretourprevue, today);
                long joursPayants = joursRetard > JOURS_GRACE ? joursRetard - JOURS_GRACE : 0;
                return joursPayants * TARIF;
            }
            return 0;
        }
    }
}