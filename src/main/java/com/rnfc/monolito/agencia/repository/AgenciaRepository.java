package com.rnfc.monolito.agencia.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.rnfc.monolito.agencia.model.Agencia;

@Repository
public interface AgenciaRepository extends JpaRepository<Agencia, Integer>{

    public boolean existsByNombreAgencia(String nombreAgencia);

}

