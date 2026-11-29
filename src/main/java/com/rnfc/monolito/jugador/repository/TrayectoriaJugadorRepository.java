package com.rnfc.monolito.jugador.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.rnfc.monolito.jugador.model.TrayectoriaJugador;

@Repository
public interface TrayectoriaJugadorRepository extends JpaRepository<TrayectoriaJugador, Integer> {

    List<TrayectoriaJugador> findByJugador_IdJugadorOrderByOrdenAsc(Integer idJugador);
}
