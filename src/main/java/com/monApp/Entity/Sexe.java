package com.monApp.Entity;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

@Entity
public class Sexe {
    @Id@GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    private String libelle;
    public Integer getId(){return  id;}
    public void setId(Integer id){this.id = id;}
    public String getLibelle(){return libelle;}
    public void setLibelle(String libelle){this.libelle = libelle;}
}
