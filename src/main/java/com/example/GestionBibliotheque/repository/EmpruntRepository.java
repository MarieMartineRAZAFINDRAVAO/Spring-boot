package com.example.GestionBibliotheque.repository;

import com.example.GestionBibliotheque.model.Emprunt;
import com.example.GestionBibliotheque.model.Adherent;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface EmpruntRepository extends JpaRepository<Emprunt, Long> {
    List<Emprunt> findByAdherent(Adherent adherent);
    List<Emprunt> findByDateretoureelleIsNull();
    boolean existsByAdherentAndDateretoureelleIsNull(Adherent adherent);
}