package com.rnfc.monolito.agencia.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.rnfc.monolito.agencia.model.Contrato;
import com.rnfc.monolito.agencia.repository.ContratoRepository;
import com.rnfc.monolito.club.service.ClubService;
import com.rnfc.monolito.jugador.service.JugadorService;

@Service
public class ContratoService {

    @Autowired
    private ContratoRepository contratoRepository;

    @Autowired
    private JugadorService jugadorService;

    @Autowired
    private ClubService clubService;

    public List<Contrato> listarContratos() {
        return this.contratoRepository.findAll();
    }

    public void crearContrato(Contrato contrato) {
        if (this.contratoRepository.existsByIdJugador(contrato.getIdJugador())) {
            throw new IllegalArgumentException("Error: El Jugador ya tiene un contrato activo.");
        }

        if (!this.jugadorService.jugadorExiste(contrato.getIdJugador())) {
            throw new IllegalArgumentException("El idJugador no es válido.");
        }

        if (!this.clubService.clubExiste(contrato.getIdClub())) {
            throw new IllegalArgumentException("El idClub no es válido.");
        }

        this.contratoRepository.save(contrato);
    }

    public Contrato obtenerContratoPorId(Integer id) {
        return this.contratoRepository.findById(id).orElseThrow(() ->
                new IllegalArgumentException("Error: El contrato con el id " + id + " no existe."));
    }

    public void actualizarContrato(Integer id, Contrato contrato) {
        if (!this.contratoRepository.existsById(id)) {
            throw new IllegalArgumentException("Error: El contrato con el id " + id + " no existe.");
        }
        contrato.setIdContrato(id);
        this.contratoRepository.save(contrato);
    }

    public void eliminarContrato(Integer id) {
        this.contratoRepository.findById(id).orElseThrow(() ->
                new IllegalArgumentException("Error: El contrato con el id " + id + " no existe."));
        this.contratoRepository.deleteById(id);
    }
}
