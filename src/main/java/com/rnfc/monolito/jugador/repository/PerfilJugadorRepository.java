package com.rnfc.monolito.jugador.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.rnfc.monolito.jugador.model.PerfilJugador;

@Repository
public interface PerfilJugadorRepository extends JpaRepository<PerfilJugador, Integer> {

    Optional<PerfilJugador> findByJugador_IdJugador(Integer idJugador);
}
