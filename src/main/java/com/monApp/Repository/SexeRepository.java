package com.monApp.Repository;

import annotation.Repository;
import com.monApp.Entity.Sexe;
import data.CrudRepository;

@Repository
public interface SexeRepository extends CrudRepository<Sexe, Integer> {
}
