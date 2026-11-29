package com.rnfc.monolito.jugador.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.rnfc.monolito.jugador.model.PosicionJugador;

@Repository
public interface PosicionRepository extends JpaRepository<PosicionJugador,Integer>{
    boolean existsByDescripcion(String descripcion);
}
