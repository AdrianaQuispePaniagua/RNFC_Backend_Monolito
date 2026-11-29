package com.rnfc.monolito.clasificacionliga.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.rnfc.monolito.clasificacionliga.model.ClasificacionLiga;

@Repository
public interface ClasificacionLigaRepository extends JpaRepository<ClasificacionLiga, Integer> {

}
