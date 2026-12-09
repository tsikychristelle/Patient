package com.monApp.Controller;

import java.io.IOException;
import java.time.LocalDate;
import java.util.List;

import com.google.zxing.WriterException;
import com.monApp.Entity.Patient;
import com.monApp.Repository.PatientRepository;
import com.monApp.Repository.SexeRepository;
import com.monApp.Service.PatientQrCodeService;

import annotation.Controller;
import annotation.Inject;
import annotation.Url2;
import config.ModelAndView;
@Controller
public class PatientController {
    @Inject
    PatientRepository patientRepository;
    @Inject
    SexeRepository sexeRepository;
    private final PatientQrCodeService patientQrCodeService = new PatientQrCodeService();

    @Url2(url = "/", value = "GET")
    public ModelAndView getPatients() {
        ModelAndView mv = new ModelAndView();
        mv.setView("Patient");
        showPatients(mv, null);
        return mv;
    }

    private void showPatients(ModelAndView mv, String successMessage) {
        List<Patient> patients = patientRepository.findAll();
        // int failures = ensurePatientQrCodes(patients);
        mv.setAttribute("patients", patients);
        // if (failures > 0) {
        //     mv.setAttribute("error", "Impossible de générer le QR code de " + failures
        //             + " patient(s). Vérifiez la configuration et les droits d’écriture du répertoire.");
        // } else if (successMessage != null) {
        //     mv.setAttribute("success", successMessage);
        // }
    }

    private int ensurePatientQrCodes(List<Patient> patients) {
        int failures = 0;
        for (Patient patient : patients) {
            try {
                patientQrCodeService.ensureQrCode(patient);
            } catch (IOException | WriterException e) {
                failures++;
            }
        }
        return failures;
    }

    @Url2(url= "/patient/delete", value = "GET")
    public ModelAndView delete(Integer id){
        patientRepository.deleteById(id);
        ModelAndView mv = new ModelAndView();
        mv.setView("Patient");
        if(patientRepository.findById(id).isEmpty()){
            showPatients(mv, "Patient supprimé avec succes!");
        }
        else{
            mv.setAttribute("patients", patientRepository.findAll());
            mv.setAttribute("error","erreur lors de la suppression du patient");
        }
        return mv;

    }
    @Url2(url= "/patient/edit", value= "GET")
    public ModelAndView edit(Integer id){
        ModelAndView mv = new ModelAndView();
        mv.setView("Edit");
        mv.setAttribute("patient", patientRepository.findById(id).orElse(null));
        mv.setAttribute("sexes", sexeRepository.findAll());
        
        return mv;
    }
    @Url2(url = "/patient/update", value = "POST")
    public ModelAndView update(Integer id, String nom, String prenom, String dateNaissance,
                               String telephone, String email, String adresse, String sexeId){
        Patient patient1 = id == null ? null : patientRepository.findById(id).orElse(null);
        if(patient1 != null) {
            patient1.setNom(nom);
            patient1.setPrenom(prenom);
            patient1.setDateNaissance(dateNaissance == null || dateNaissance.isBlank()
                    ? null : LocalDate.parse(dateNaissance));
            patient1.setAdresse(adresse);
            patient1.setEmail(email);
            patient1.setTelephone(telephone);
            Integer idSexe = sexeId == null || sexeId.isBlank() ? null : Integer.valueOf(sexeId);
            patient1.setSexe(idSexe == null ? null : sexeRepository.findById(idSexe).orElse(null));
            patientRepository.save(patient1);

        }
        ModelAndView mv = new ModelAndView();
        mv.setView("Patient");
        showPatients(mv, "Patient modifié avec succes!");
        return mv;

    }
    @Url2(url = "/patient/info", value = "GET")
    public ModelAndView getById(Integer id){
        ModelAndView mv = new ModelAndView();
        mv.setView("Detail");
        Patient patient = id == null ? null : patientRepository.findById(id).orElse(null);
        if(patient == null){
            mv.setAttribute("error", "Patient introuvable");
            return mv;
        }
        mv.setAttribute("patient", patient);
        mv.setAttribute("sexe", patient.getSexe());
        // try {
        //     // patientQrCodeService.ensureQrCode(patient);
        //     mv.setAttribute("qrCodeAvailable", true);
        // } catch (IOException | WriterException e) {
        //     e.printStackTrace();
        //     mv.setAttribute("qrCodeError", "Impossible de générer le QR code. Vérifiez les droits d’écriture du répertoire.");
        // }

        mv.setAttribute("qrCodeAvailable", true);
        return mv;

    }
    @Url2(url = "/patient/insert", value = "GET")
    public ModelAndView pageInsert(){
        ModelAndView mv = new ModelAndView();
        mv.setView("Insert");
        mv.setAttribute("sexes", sexeRepository.findAll());
        return mv;
    }
    @Url2(url = "/patient/genererQrCode", value = "GET")
    public ModelAndView genererQrCode(){
        List<Patient> patients = patientRepository.findAll();
        
        int faillures = ensurePatientQrCodes(patients);
        if(faillures > 0){
            ModelAndView mv = new ModelAndView();
            mv.setView("Patient");
            mv.setAttribute("patients", patients);
            mv.setAttribute("error", "Impossible de générer le QR code de " + faillures
                    + " patient(s). Vérifiez la configuration et les droits d’écriture du répertoire.");
            return mv;
        }
        else{
            ModelAndView mv = new ModelAndView();
            mv.setView("Patient");
            showPatients(mv, "QR codes générés avec succès pour tous les patients.");
            return mv;
        }
        
    }
    @Url2(url = "/patient/save", value = "POST")
    public ModelAndView insert(String nom, String prenom, String dateNaissance,
                               String telephone, String email, String adresse, String sexeId){
        Patient patient = new Patient();
        patient.setNom(nom);
        patient.setPrenom(prenom);
        patient.setDateNaissance(dateNaissance == null || dateNaissance.isBlank()
                ? null : LocalDate.parse(dateNaissance));
        patient.setAdresse(adresse);
        patient.setEmail(email);
        patient.setTelephone(telephone);
        Integer idSexe = sexeId == null || sexeId.isBlank() ? null : Integer.valueOf(sexeId);
        patient.setSexe(idSexe == null ? null : sexeRepository.findById(idSexe).orElse(null));
        patientRepository.save(patient);

        ModelAndView mv = new ModelAndView();
        mv.setView("Patient");
        showPatients(mv, "Patient ajouté avec succes!");
        return mv;
    }
}
