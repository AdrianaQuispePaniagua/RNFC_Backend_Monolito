package com.rnfc.monolito.geo.service;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Service;

import com.rnfc.monolito.geo.model.Pais;
import com.rnfc.monolito.geo.repository.PaisRepository;

@Service
public class PaisService {
    @Autowired
    private PaisRepository paisRepository;

    public List<Pais> ObtenerPaises() {
        return this.paisRepository.findAll();
    }

    public void AgregarPais(@NonNull Pais pais) {
        if (this.paisRepository.existsByNombre(pais.getNombre())) {
            throw new IllegalArgumentException("Error: Ya existe un pais registrado con ese nombre.");
        }
        this.paisRepository.save(pais);
    }

    public Pais ObtenerPais(int id) {
        return this.paisRepository.findById(id).orElseThrow(() ->
                new IllegalArgumentException("El pais con el id " + id + " no existe."));
    }

    public void EliminarPais (int id) {
        if (!this.paisRepository.existsById(id)) {
            throw new IllegalArgumentException("El pais con el id " + id + " no existe.");
        }
        this.paisRepository.deleteById(id);
    }

    public void ActualizarPais(int id, @NonNull Pais pais) {
        if (!this.paisRepository.existsById(id)) {
            throw new IllegalArgumentException("El pais con el id " + id + " no existe.");
        }
        this.paisRepository.save(pais);
    }

    public boolean paisExiste(Integer id) {
        return this.paisRepository.existsById(id);
    }
}
