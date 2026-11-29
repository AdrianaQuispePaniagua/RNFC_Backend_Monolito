package com.rnfc.monolito.club.service;


import com.rnfc.monolito.club.model.Club;
import com.rnfc.monolito.club.model.Palmares;
import com.rnfc.monolito.club.repository.ClubRepository;
import com.rnfc.monolito.club.repository.PalmaresRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class PalmaresService {

    @Autowired
    private PalmaresRepository palmaresRepository;
    @Autowired
    private ClubRepository clubRepository;

    public List<Palmares> ObtenerLosPalmares() {
        return this.palmaresRepository.findAll();
    }

    public void AgregarPalmares(@NonNull Palmares palmares) {
        if (this.palmaresRepository.existsByNombreTituloAndAnno(palmares.getNombreTitulo(), palmares.getAnno())) {
            throw new IllegalArgumentException("Error: Ya existe un palmares con ese nombre.");
        }

        int id_club= palmares.getClub().getId_club();
        Club club_buscado = clubRepository.findById(id_club)
                .orElseThrow(() -> new IllegalArgumentException("Error: EL Club con Id" + id_club + "no existe"));

        palmares.setClub(club_buscado);
        this.palmaresRepository.save(palmares);
    }

    public Palmares ObtenerPalmares(int id) {
        return this.palmaresRepository.findById(id).orElseThrow(() ->
                new IllegalArgumentException("El palmares con el id " + id + " no existe."));
    }

    public void EliminarPalmares(int id) {
        if (!this.palmaresRepository.existsById(id)) {
            throw new IllegalArgumentException("El palmares con el id " + id + " no existe.");
        }
        this.palmaresRepository.deleteById(id);
    }

    public void ActualizarPalmares(int id, @NonNull Palmares palmares) {
        if (!this.palmaresRepository.existsById(id)) {
            throw new IllegalArgumentException("Error: Ya existe un palmares con ese nombre.");
        }

        int id_club = palmares.getClub().getId_club();
        Club club_buscado = clubRepository.findById(id_club)
                .orElseThrow(() -> new IllegalArgumentException("Error: El Club con ID" + id_club + "no existe"));

        palmares.setClub(club_buscado);
        this.palmaresRepository.save(palmares);
    }

    public boolean palmaresExiste(Integer id) {
        return this.palmaresRepository.existsById(id);
    }
}
