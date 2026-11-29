package com.rnfc.monolito.jugador.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.rnfc.monolito.club.service.ClubService;
import com.rnfc.monolito.geo.service.NacionalidadService;
import com.rnfc.monolito.jugador.model.Jugador;
import com.rnfc.monolito.jugador.repository.JugadorRepository;

@Service
public class JugadorService {
    @Autowired
    private JugadorRepository jugadorRepository;

    @Autowired
    private NacionalidadService nacionalidadService;

    @Autowired
    private ClubService clubService;

    public void guardarJugador(Jugador jugador) {
        if (this.jugadorRepository.existsByPNombreAndPApellido(jugador.getpNombre(), jugador.getpApellido())) {
            throw new IllegalArgumentException("Error: Ya existe un jugador registrado con ese nombre y apellido.");
        }

        validarNacionalidadYClub(jugador);
        this.jugadorRepository.save(jugador);
    }

    public List<Jugador> listarTodos() {
        return this.jugadorRepository.findAll();
    }

    public List<Jugador> listarPorGestor(String emailGestor) {
        return this.jugadorRepository.findByEmailCreador(emailGestor);
    }

    public Jugador buscarPorId(Integer id) {
        return this.jugadorRepository.findById(id).orElseThrow(() ->
            new IllegalArgumentException("Error: El Jugador con ID " + id + " no existe en los registros."));
    }

    public void eliminarJugador(Integer id) {
        if (!this.jugadorRepository.existsById(id)) {
            throw new IllegalArgumentException("Error: El jugador con el ID " + id + " no existe.");
        }
        this.jugadorRepository.deleteById(id);
    }

    public void modificarJugador(Integer id, Jugador jugadorActualizado) {
        if (!this.jugadorRepository.existsById(id)) {
            throw new IllegalArgumentException("Error: El jugador con el ID " + id + " no existe.");
        }

        validarNacionalidadYClub(jugadorActualizado);
        jugadorActualizado.setIdJugador(id);
        this.jugadorRepository.save(jugadorActualizado);
    }

    public boolean jugadorExiste(Integer id) {
        return this.jugadorRepository.existsById(id);
    }

    private void validarNacionalidadYClub(Jugador jugador) {
        if (!this.nacionalidadService.nacionalidadExiste(jugador.getIdNacionalidad())) {
            throw new IllegalArgumentException("Error: La nacionalidad con ID " + jugador.getIdNacionalidad() + " no existe en el sistema geográfico.");
        }

        if (!this.clubService.clubExiste(jugador.getIdClubActual())) {
            throw new IllegalArgumentException("Error: El club con ID " + jugador.getIdClubActual() + " no está registrado en la asociación de clubes.");
        }
    }
}
