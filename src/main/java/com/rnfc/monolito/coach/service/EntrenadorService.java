package com.rnfc.monolito.coach.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.rnfc.monolito.coach.model.Entrenador;
import com.rnfc.monolito.coach.repository.EntrenadorRepository;
import com.rnfc.monolito.geo.service.PaisService;

import io.micrometer.common.lang.NonNull;

@Service
public class EntrenadorService {
    @Autowired
    private EntrenadorRepository entrenadorRepository;

    @Autowired
    private PaisService paisService;

    public List<Entrenador> ObtenerEntrenadores() {
        return this.entrenadorRepository.findAll();
    }

    public Entrenador ObtenerEntrenador(int id) {
        return this.entrenadorRepository.findById(id).orElseThrow(() ->
                new IllegalArgumentException("El entrenador con el id " + id + " no existe."));
    }

    public void AgregarEntrenador(@NonNull Entrenador entrenador) {
        if (this.entrenadorRepository.existsByPnombreAndPapellido(entrenador.getPnombre(), entrenador.getPapellido())) {
            throw new IllegalArgumentException("Error: Ya existe un entrenador con ese nombre.");
        }

        if (!this.paisService.paisExiste(entrenador.getId_pais())) {
            throw new IllegalArgumentException("Error: El pais con ID " + entrenador.getId_pais() + " no existe en el sistema geográfico.");
        }

        this.entrenadorRepository.save(entrenador);
    }

    public void ActualizarEntrenador(int id, @NonNull Entrenador entrenador) {
        if (!this.entrenadorRepository.existsById(id)) {
            throw new IllegalArgumentException("Error: El entrenador con ID " + id + " no existe.");
        }

        if (!this.paisService.paisExiste(entrenador.getId_pais())) {
            throw new IllegalArgumentException("Error: El pais con ID " + entrenador.getId_pais() + " no existe en el sistema geográfico.");
        }

        entrenador.setIdEntrenador(id);
        this.entrenadorRepository.save(entrenador);
    }

    public void EliminarEntrenador(int id) {
        if (!this.entrenadorRepository.existsById(id)) {
            throw new IllegalArgumentException("El entrenador con el id " + id + " no existe.");
        }
        this.entrenadorRepository.deleteById(id);
    }

    public boolean entrenadorExiste(Integer id) {
        return this.entrenadorRepository.existsById(id);
    }
}
