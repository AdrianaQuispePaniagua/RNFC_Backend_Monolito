package com.rnfc.monolito.clasificacionliga.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.rnfc.monolito.clasificacionliga.model.ClasificacionLiga;
import com.rnfc.monolito.clasificacionliga.repository.ClasificacionLigaRepository;
import com.rnfc.monolito.club.service.ClubService;
import com.rnfc.monolito.competicion.service.CompeticionService;

@Service
public class ClasificacionLigaService {

    @Autowired
    private ClasificacionLigaRepository clasificacionLigaRepository;

    @Autowired
    private CompeticionService competicionService;

    @Autowired
    private ClubService clubService;

    public List<ClasificacionLiga> getAllClasificacionLiga() {
        return clasificacionLigaRepository.findAll();
    }

    public ClasificacionLiga obtenerClasificacionLigaById(int id) {
        return clasificacionLigaRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Esquema clasificación de liga no existe"));
    }

    public void guardarClasificacionLiga(ClasificacionLiga clasificacionLiga) {
        if (!this.competicionService.competicionExiste(clasificacionLiga.getIdCompeticion())) {
            throw new IllegalArgumentException("La competición no existe");
        }

        if (!this.clubService.clubExiste(clasificacionLiga.getIdClub())) {
            throw new IllegalArgumentException("El club no existe");
        }

        clasificacionLigaRepository.save(clasificacionLiga);
    }

    public void actualizarClasificacionLiga(ClasificacionLiga clasificacionLiga, int id) {
        if (!clasificacionLigaRepository.existsById(id)) {
            throw new IllegalArgumentException("Esquema clasificación de liga no existe");
        }
        clasificacionLiga.setIdClasificacion(id);
        clasificacionLigaRepository.save(clasificacionLiga);
    }

    public void borrarClasificacionLiga(int id) {
        if (!clasificacionLigaRepository.existsById(id)) {
            throw new IllegalArgumentException("Esquema clasificación de liga no existe");
        }
        clasificacionLigaRepository.deleteById(id);
    }
}
