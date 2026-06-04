package com.example.GestionBibliotheque.repository;

import com.example.GestionBibliotheque.model.Categorie;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface CategorieRepository extends JpaRepository<Categorie, Long> {
    Optional<Categorie> findByNomcatIgnoreCase(String nomcat);
}