package com.monApp.Controller;

import java.util.LinkedHashMap;
import java.util.Map;

import com.monApp.Entity.Patient;
import com.monApp.Repository.PatientRepository;

import annotation.Controller;
import annotation.Inject;
import annotation.JSON;
import annotation.Url2;
import jakarta.servlet.http.HttpServletResponse;

@Controller
public class PatientApiController {
    @Inject
    PatientRepository patientRepository;

    @JSON
    @Url2(url = "/api/patient", value = "GET")
    public Object getPatient(Integer id, HttpServletResponse response) {
        if (id == null || id <= 0) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            return error("Identifiant de patient invalide");
        }

        Patient patient = patientRepository.findById(id).orElse(null);
        if (patient == null) {
            response.setStatus(HttpServletResponse.SC_NOT_FOUND);
            return error("Patient introuvable");
        }

        Map<String, Object> data = new LinkedHashMap<>();
        data.put("id", patient.getId());
        data.put("nom", patient.getNom());
        data.put("prenom", patient.getPrenom());
        data.put("dateNaissance", patient.getDateNaissance() == null
                ? null : patient.getDateNaissance().toString());
        data.put("sexe", patient.getSexe() == null
                ? null : patient.getSexe().getLibelle());
        data.put("telephone", patient.getTelephone());
        data.put("email", patient.getEmail());
        data.put("adresse", patient.getAdresse());
        return data;
    }

    private Map<String, Object> error(String message) {
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("error", message);
        return data;
    }
}
