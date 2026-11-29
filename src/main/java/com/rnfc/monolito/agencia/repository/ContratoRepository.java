package com.rnfc.monolito.agencia.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.rnfc.monolito.agencia.model.Contrato;

@Repository
public interface ContratoRepository extends JpaRepository<Contrato, Integer> {
    public boolean existsByIdJugador(Integer idJugador);
}

