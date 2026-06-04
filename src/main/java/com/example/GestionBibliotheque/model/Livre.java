package com.example.GestionBibliotheque.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.Min;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "livre")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Livre {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idlivre;

    @ManyToOne
    @JoinColumn(name = "idcat", nullable = false)
    private Categorie categorie;

    private String titrelivre;
    private String auteurlivre;

    @Min(0)
    private Integer quantitetotal = 0;

    @Min(0)
    private Integer quantitedisponible = 0;
}