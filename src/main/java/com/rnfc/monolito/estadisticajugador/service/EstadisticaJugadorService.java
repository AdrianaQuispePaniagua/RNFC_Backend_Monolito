package com.rnfc.monolito.estadisticajugador.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.rnfc.monolito.estadisticajugador.model.EstadisticaJugador;
import com.rnfc.monolito.estadisticajugador.repository.EstadisticaJugadorRepository;
import com.rnfc.monolito.jugador.service.JugadorService;

@Service
public class EstadisticaJugadorService {

    @Autowired
    private EstadisticaJugadorRepository estadisticaJugadorRepository;

    @Autowired
    private JugadorService jugadorService;

    public EstadisticaJugador guardarEstadistica(EstadisticaJugador estadistica) {
        validarJugadorExistente(estadistica.getIdJugador());
        return this.estadisticaJugadorRepository.save(estadistica);
    }

    public List<EstadisticaJugador> listarTodos() {
        return this.estadisticaJugadorRepository.findAll();
    }

    public EstadisticaJugador buscarPorId(Integer id) {
        return this.estadisticaJugadorRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Error: La estadística con ID " + id + " no existe en los registros."));
    }

    public EstadisticaJugador modificarEstadistica(Integer id, EstadisticaJugador estadisticaActualizada) {
        if (!this.estadisticaJugadorRepository.existsById(id)) {
            throw new IllegalArgumentException("Error: La estadística con ID " + id + " no existe.");
        }
        validarJugadorExistente(estadisticaActualizada.getIdJugador());
        estadisticaActualizada.setIdEstadistica(id);
        return this.estadisticaJugadorRepository.save(estadisticaActualizada);
    }

    public void eliminarEstadistica(Integer id) {
        if (!this.estadisticaJugadorRepository.existsById(id)) {
            throw new IllegalArgumentException("Error: La estadística con ID " + id + " no existe.");
        }
        this.estadisticaJugadorRepository.deleteById(id);
    }

    public boolean estadisticaExiste(Integer id) {
        return this.estadisticaJugadorRepository.existsById(id);
    }

    private void validarJugadorExistente(Integer idJugador) {
        if (idJugador == null) {
            throw new IllegalArgumentException("Error: El id del jugador es obligatorio.");
        }

        if (!this.jugadorService.jugadorExiste(idJugador)) {
            throw new IllegalArgumentException("Error: El jugador con ID " + idJugador + " no existe en el sistema de jugadores.");
        }
    }
}
