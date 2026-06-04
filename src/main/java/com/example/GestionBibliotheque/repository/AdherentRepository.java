package com.example.GestionBibliotheque.repository;

import com.example.GestionBibliotheque.model.Adherent;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface AdherentRepository extends JpaRepository<Adherent, Long> {
    @Query("SELECT a FROM Adherent a WHERE LOWER(a.nomadh) LIKE LOWER(CONCAT('%', :kw, '%')) OR LOWER(a.prenomadh) LIKE LOWER(CONCAT('%', :kw, '%'))")
    List<Adherent> rechercher(@Param("kw") String keyword);
}