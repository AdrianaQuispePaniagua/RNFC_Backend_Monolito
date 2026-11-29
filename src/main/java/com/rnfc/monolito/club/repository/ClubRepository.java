package com.rnfc.monolito.club.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.rnfc.monolito.club.model.Club;

@Repository
public interface ClubRepository extends JpaRepository<Club, Integer> {
    boolean existsByNombre(String nombre);
}
