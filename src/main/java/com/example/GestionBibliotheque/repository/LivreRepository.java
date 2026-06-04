package com.example.GestionBibliotheque.repository;

import com.example.GestionBibliotheque.model.Livre;
import com.example.GestionBibliotheque.model.Categorie;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface LivreRepository extends JpaRepository<Livre, Long> {
    List<Livre> findByCategorie(Categorie categorie);
    
    @Query("SELECT l FROM Livre l WHERE LOWER(l.titrelivre) LIKE LOWER(CONCAT('%', :kw, '%')) OR LOWER(l.auteurlivre) LIKE LOWER(CONCAT('%', :kw, '%'))")
    List<Livre> rechercher(@Param("kw") String keyword);
}