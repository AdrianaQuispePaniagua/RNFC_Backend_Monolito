package com.rnfc.monolito.club.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.rnfc.monolito.club.model.Club;
import com.rnfc.monolito.club.repository.ClubRepository;
import com.rnfc.monolito.coach.service.EntrenadorService;
import com.rnfc.monolito.geo.service.CiudadService;

import io.micrometer.common.lang.NonNull;

@Service
public class ClubService {
    @Autowired
    private ClubRepository clubRepository;

    @Autowired
    private CiudadService ciudadService;

    @Autowired
    private EntrenadorService entrenadorService;

    public Club ObtenerClub(int id) {
        return this.clubRepository.findById(id).orElseThrow(() ->
                new IllegalArgumentException("El Club con el id " + id + " no existe."));
    }

    public List<Club> ObtenerClubes() {
        return this.clubRepository.findAll();
    }

    public void EliminarClub(int id) {
        if (!this.clubRepository.existsById(id)) {
            throw new IllegalArgumentException("El club con el id " + id + " no existe.");
        }
        this.clubRepository.deleteById(id);
    }

    public void AgregarClub(@NonNull Club club) {
        if (this.clubRepository.existsByNombre(club.getNombre())) {
            throw new IllegalArgumentException("Error: Ya existe un club con ese nombre.");
        }

        validarCiudadYEntrenador(club);
        this.clubRepository.save(club);
    }

    public void ActualizarClub(int id, @NonNull Club club) {
        if (!this.clubRepository.existsById(id)) {
            throw new IllegalArgumentException("Error: El club con ID " + id + " no existe.");
        }

        validarCiudadYEntrenador(club);
        club.setId_club(id);
        this.clubRepository.save(club);
    }

    public boolean clubExiste(int id) {
        return this.clubRepository.existsById(id);
    }

    private void validarCiudadYEntrenador(Club club) {
        if (!this.ciudadService.ciudadExiste(club.getId_ciudad())) {
            throw new IllegalArgumentException("Error: La ciudad con ID " + club.getId_ciudad() + " no existe en el sistema geográfico.");
        }

        if (!this.entrenadorService.entrenadorExiste(club.getId_entrenador())) {
            throw new IllegalArgumentException("Error: El entrenador con ID " + club.getId_entrenador() + " no existe en el sistema Entrenadores.");
        }
    }
}
