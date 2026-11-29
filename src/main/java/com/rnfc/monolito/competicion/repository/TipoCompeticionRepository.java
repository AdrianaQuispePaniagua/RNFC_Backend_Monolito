package com.rnfc.monolito.competicion.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.rnfc.monolito.competicion.model.TipoCompeticion;

@Repository
public interface TipoCompeticionRepository extends JpaRepository<TipoCompeticion, Integer>{


    boolean existsByNombreTipoCompeticion(String nombreTipoCompetencion);

}
