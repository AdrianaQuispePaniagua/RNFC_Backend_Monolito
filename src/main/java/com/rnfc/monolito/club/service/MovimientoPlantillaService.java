package com.rnfc.monolito.club.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Service;

import com.rnfc.monolito.club.model.MovimientoPlantilla;
import com.rnfc.monolito.club.repository.MovimientoPlantillaRepository;
import com.rnfc.monolito.jugador.service.JugadorService;

@Service
public class MovimientoPlantillaService {
    @Autowired
    private MovimientoPlantillaRepository movimientoPlantillaRepository;

    @Autowired
    private JugadorService jugadorService;

    public List<MovimientoPlantilla> ObtenerLosMovimientosPlantilla() {
        return this.movimientoPlantillaRepository.findAll();
    }

    public MovimientoPlantilla ObtenerMovimientoPlantilla(int id) {
        return this.movimientoPlantillaRepository.findById(id).orElseThrow(() ->
                new IllegalArgumentException("El movimiento con el id " + id + " no existe."));
    }

    public void AgregarMovimientoPlantilla(@NonNull MovimientoPlantilla movimientoPlantilla) {
        if (!this.jugadorService.jugadorExiste(movimientoPlantilla.getId_jugador())) {
            throw new IllegalArgumentException("Error: El jugador con ID " + movimientoPlantilla.getId_jugador() + " no existe en el sistema.");
        }

        this.movimientoPlantillaRepository.save(movimientoPlantilla);
    }

    public void ActualizarMovimientoPlantilla(int id, @NonNull MovimientoPlantilla movimientoPlantilla) {
        if (!this.jugadorService.jugadorExiste(movimientoPlantilla.getId_jugador())) {
            throw new IllegalArgumentException("Error: El jugador con ID " + movimientoPlantilla.getId_jugador() + " no existe en el sistema.");
        }

        movimientoPlantilla.setId_movimiento(id);
        this.movimientoPlantillaRepository.save(movimientoPlantilla);
    }

    public void EliminarMovimientoPlantilla(int id) {
        if (!this.movimientoPlantillaRepository.existsById(id)) {
            throw new IllegalArgumentException("El movimiento con el id " + id + " no existe.");
        }
        this.movimientoPlantillaRepository.deleteById(id);
    }

    public boolean movimientoExiste(int id) {
        return this.movimientoPlantillaRepository.existsById(id);
    }
}
