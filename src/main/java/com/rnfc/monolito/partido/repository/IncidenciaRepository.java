package com.rnfc.monolito.partido.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.rnfc.monolito.partido.model.IncidenciaPartido;

@Repository
public interface IncidenciaRepository extends JpaRepository<IncidenciaPartido, Integer> {

    List<IncidenciaPartido> findByPartido_IdPartido(Integer idPartido);

    List<IncidenciaPartido> findByIdJugador(Integer idJugador);

    boolean existsByPartido_IdPartidoAndIdJugadorAndMinutoAndTipoIncidencia_IdTipoIncidencia(
            Integer idPartido, Integer idJugador, Integer minuto, Integer idTipoIncidencia);

}
