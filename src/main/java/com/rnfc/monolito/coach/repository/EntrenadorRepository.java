package com.rnfc.monolito.coach.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.rnfc.monolito.coach.model.Entrenador;

@Repository
public interface EntrenadorRepository extends JpaRepository<Entrenador, Integer> {
    boolean existsByPnombreAndPapellido(String pNombre, String pApellido);
}
