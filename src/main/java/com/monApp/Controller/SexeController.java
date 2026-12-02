package com.monApp.Controller;

import annotation.Controller;
import annotation.Inject;
import annotation.JSON;
import annotation.Url2;
import com.monApp.Entity.Sexe;
import com.monApp.Repository.SexeRepository;

import java.util.List;

@Controller
public class SexeController {
    @Inject
    SexeRepository sexeRepository;

    @JSON
    @Url2(url = "/sexes", value = "GET")
    public List<Sexe> getSexes() {
        return sexeRepository.findAll();
    }

    @JSON
    @Url2(url = "/sexe", value = "GET")
    public Sexe getSexe(Integer id) {
        return sexeRepository.findById(id).orElse(null);
    }

    @JSON
    @Url2(url = "/sexe/save", value = "POST")
    public Sexe save(Integer id, String libelle) {
        Sexe sexe = new Sexe();
        if (id != null) {
            sexe.setId(id);
        }
        sexe.setLibelle(libelle);
        return sexeRepository.save(sexe);
    }

    @JSON
    @Url2(url = "/sexe/delete", value = "POST")
    public String delete(Integer id) {
        sexeRepository.deleteById(id);
        return sexeRepository.findById(id).isEmpty()
                ? "Sexe supprimé avec succès"
                : "Erreur lors de la suppression du sexe";
    }
}
