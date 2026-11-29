package com.rnfc.monolito.jugador.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.rnfc.monolito.jugador.model.Jugador;

@Repository
public interface JugadorRepository extends JpaRepository <Jugador, Integer> {

    public boolean existsByPNombreAndPApellido(String pNombre, String pApellido);

    public List<Jugador> findByEmailCreador(String emailCreador);

    Optional<Jugador> findByCodigo(String codigo);
}
