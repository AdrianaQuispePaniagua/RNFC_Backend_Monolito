package com.rnfc.monolito.partido.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.rnfc.monolito.partido.model.Partido;

@Repository
public interface PartidoRepository extends JpaRepository<Partido, Integer>{

    boolean existsByIdClubLocalAndIdClubVisitanteAndJornada(Integer idClubLocal, Integer idClubVisitante, Integer jornada);

    List<Partido> findByIdCompeticion(Integer idCompeticion);

    List<Partido> findByIdClubLocalOrIdClubVisitante(Integer idClubLocal, Integer idClubVisitante);


}
