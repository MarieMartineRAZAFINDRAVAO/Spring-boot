package com.example.GestionBibliotheque.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "adherent")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Adherent {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idadh;

    private String nomadh;
    private String prenomadh;
    private String adrsadh;
    private String teladh;
    private String carriereadh;
}