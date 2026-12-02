package com.monApp.Repository;

import annotation.Repository;
import com.monApp.Entity.Patient;
import data.CrudRepository;

@Repository
public interface PatientRepository extends CrudRepository<Patient, Integer> {
}
