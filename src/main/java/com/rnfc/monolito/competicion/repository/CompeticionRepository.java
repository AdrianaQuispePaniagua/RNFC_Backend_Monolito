package com.rnfc.monolito.competicion.repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.rnfc.monolito.competicion.model.Competicion;

@Repository
public interface CompeticionRepository extends JpaRepository<Competicion, Integer> {

    public boolean existsByNombreCompeticionAndAnnoTemporada(String nombreCompeticion, Integer annoTemporada);

    public List<Competicion> findByAnnoTemporada(Integer annoTemporada);

    public List<Competicion> findByTipoCompeticion_IdTipoCompeticion(Integer idTipoCompeticion);

    public List<Competicion> findByFechaInicioBetween(LocalDate inicio, LocalDate fin);

    Optional<Competicion> findFirstByNombreCompeticionAndAnnoTemporada(String nombreCompeticion, Integer annoTemporada);

}
