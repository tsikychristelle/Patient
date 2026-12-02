package com.monApp.Entity;

import jakarta.persistence.*;

import javax.swing.*;
import java.time.LocalDate;

@Entity
public class Patient {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    private String nom;
    private String prenom;
    private LocalDate dateNaissance;
    @OneToOne
    @JoinColumn(name = "idSexe")
    private Sexe sexe;
    private String telephone;
    private String email;
    private String adresse;

    public Integer getId() {
        return id;
    }
    public void setId(Integer id){this.id = id;}
    public String getNom() { return nom;}
    public void setNom(String nom) { this.nom = nom; }
    public String getPrenom() { return prenom; }
    public void setPrenom(String prenom) { this.prenom = prenom; }
    public LocalDate getDateNaissance() { return dateNaissance; }
    public void setDateNaissance(LocalDate dateNaissance) { this.dateNaissance = dateNaissance; }
    public Sexe getSexe(){return sexe;}
    public void setSexe(Sexe sexe) {
        this.sexe = sexe;
    }
    public String getTelephone(){return  telephone;}
    public void setTelephone(String telephone){this.telephone = telephone;}
    public String getEmail(){return email;}
    public void setEmail(String email){this.email = email;}
    public String getAdresse(){return  adresse;}
    public void setAdresse(String adresse){this.adresse = adresse;}
}
