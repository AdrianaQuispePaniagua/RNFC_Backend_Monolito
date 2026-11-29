package com.rnfc.monolito.jugador.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.rnfc.monolito.jugador.model.PieDominante;

@Repository
public interface PieRepository extends JpaRepository<PieDominante,Integer>{

    boolean existsByDescripcion(String descripcion);
}
