package com.rnfc.monolito.club.repository;

import com.rnfc.monolito.club.model.MovimientoPlantilla;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface MovimientoPlantillaRepository extends JpaRepository<MovimientoPlantilla, Integer> {
}