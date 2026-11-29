package com.rnfc.monolito.geo.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.rnfc.monolito.geo.model.Region;

@Repository
public interface RegionRepository extends JpaRepository<Region, Integer> {
    boolean existsByNombre(String nombre);
}
