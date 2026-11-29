package com.rnfc.monolito.partido.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.rnfc.monolito.club.service.ClubService;
import com.rnfc.monolito.competicion.service.CompeticionService;
import com.rnfc.monolito.partido.model.Partido;
import com.rnfc.monolito.partido.repository.PartidoRepository;

@Service
public class PartidoService {
    @Autowired
    private PartidoRepository partidoRepository;

    @Autowired
    private CompeticionService competicionService;

    @Autowired
    private ClubService clubService;

    public void guardarPartido(Partido partido) {
        if (partido.getIdClubLocal().equals(partido.getIdClubVisitante())) {
            throw new IllegalArgumentException("Error: El club local y visitante no pueden ser el mismo.");
        }

        if (this.partidoRepository.existsByIdClubLocalAndIdClubVisitanteAndJornada(
                partido.getIdClubLocal(),
                partido.getIdClubVisitante(),
                partido.getJornada())) {
            throw new IllegalArgumentException("Error: Este partido ya fue registrado en esta jornada.");
        }

        validarCompeticion(partido.getIdCompeticion());
        validarClub(partido.getIdClubLocal(), "Local");
        validarClub(partido.getIdClubVisitante(), "Visitante");

        this.partidoRepository.save(partido);
    }

    public List<Partido> listarTodos() {
        return this.partidoRepository.findAll();
    }

    public Partido buscarPorId(Integer id) {
        return this.partidoRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Error: El Partido con ID " + id + " no existe"));
    }

    public List<Partido> listarPorCompeticion(Integer idCompeticion) {
        return this.partidoRepository.findByIdCompeticion(idCompeticion);
    }

    public List<Partido> listarPorClub(Integer idClub) {
        return this.partidoRepository.findByIdClubLocalOrIdClubVisitante(idClub, idClub);
    }

    public void modificarPartido(Integer id, Partido partidoActualizado) {
        if (!this.partidoRepository.existsById(id)) {
            throw new IllegalArgumentException("Error: El partido con ID " + id + " no existe.");
        }

        if (partidoActualizado.getIdClubLocal().equals(partidoActualizado.getIdClubVisitante())) {
            throw new IllegalArgumentException("Error: El club local y visitante no pueden ser el mismo.");
        }

        validarCompeticion(partidoActualizado.getIdCompeticion());
        validarClub(partidoActualizado.getIdClubLocal(), "Local");
        validarClub(partidoActualizado.getIdClubVisitante(), "Visitante");

        partidoActualizado.setIdPartido(id);
        this.partidoRepository.save(partidoActualizado);
    }

    public void eliminarPartido(Integer id) {
        if (!this.partidoRepository.existsById(id)) {
            throw new IllegalArgumentException("Error: El partido con el ID " + id + " no existe.");
        }
        this.partidoRepository.deleteById(id);
    }

    private void validarCompeticion(Integer idCompeticion) {
        if (!this.competicionService.competicionExiste(idCompeticion)) {
            throw new IllegalArgumentException("Error: La competición con ID " + idCompeticion + " no existe.");
        }
    }

    private void validarClub(Integer idClub, String tipo) {
        if (!this.clubService.clubExiste(idClub)) {
            throw new IllegalArgumentException("Error: El club " + tipo + " con ID " + idClub + " no está registrado.");
        }
    }
}
