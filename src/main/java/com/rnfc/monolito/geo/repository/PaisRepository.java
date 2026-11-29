package com.rnfc.monolito.geo.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.rnfc.monolito.geo.model.Pais;

@Repository
public interface PaisRepository extends JpaRepository<Pais, Integer>{
    boolean existsByNombre(String nombre);
}
