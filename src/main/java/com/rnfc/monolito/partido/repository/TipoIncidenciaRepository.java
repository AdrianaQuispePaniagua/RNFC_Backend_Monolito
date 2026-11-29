package com.rnfc.monolito.partido.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.rnfc.monolito.partido.model.TipoIncidencia;

@Repository
public interface TipoIncidenciaRepository extends JpaRepository<TipoIncidencia, Integer>{

    boolean existsByNombreIncidencia(String nombreIncidencia);
    
}
