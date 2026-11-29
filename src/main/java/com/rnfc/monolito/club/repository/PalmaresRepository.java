package com.rnfc.monolito.club.repository;


import com.rnfc.monolito.club.model.Palmares;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;

@Repository
public interface PalmaresRepository extends JpaRepository<Palmares, Integer> {
    boolean existsByNombreTituloAndAnno(String nombreTitulo, LocalDate anno);
}
