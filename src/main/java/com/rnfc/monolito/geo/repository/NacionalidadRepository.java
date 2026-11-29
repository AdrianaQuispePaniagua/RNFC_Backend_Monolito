package com.rnfc.monolito.geo.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.rnfc.monolito.geo.model.Nacionalidad;

@Repository
public interface NacionalidadRepository extends JpaRepository<Nacionalidad,Integer>{
    boolean existsByNombre(String nombre);
}
