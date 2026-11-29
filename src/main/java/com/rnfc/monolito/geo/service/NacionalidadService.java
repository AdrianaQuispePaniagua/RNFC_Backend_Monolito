package com.rnfc.monolito.geo.service;

import java.util.List;
import java.util.Optional;

import com.rnfc.monolito.geo.model.Pais;
import com.rnfc.monolito.geo.repository.PaisRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Service;

import com.rnfc.monolito.geo.model.Nacionalidad;
import com.rnfc.monolito.geo.repository.NacionalidadRepository;

@Service
public class NacionalidadService {
    @Autowired
    private NacionalidadRepository nacionalidadRepository;
    @Autowired
    private PaisRepository paisRepository;

    public List<Nacionalidad> ObtenerNacionalidades() {
        return this.nacionalidadRepository.findAll();
    }

    public void AgregarNacionalidad(@NonNull Nacionalidad nacionalidad) {
        if (this.nacionalidadRepository.existsByNombre(nacionalidad.getNombre())) {
            throw new IllegalArgumentException("Error: Ya existe una nacionalidad registrada con ese nombre.");
        }

        int id_pais = nacionalidad.getPais().getId_pais();
        Pais pais_buscado = paisRepository.findById(id_pais)
                .orElseThrow(() -> new IllegalArgumentException("Error: El Pais con ID " + id_pais + " no existe"));

        nacionalidad.setPais(pais_buscado);
        this.nacionalidadRepository.save(nacionalidad);
    }

    public Nacionalidad ObtenerNacionalidad(int id) {
        return this.nacionalidadRepository.findById(id).orElseThrow(() ->
            new IllegalArgumentException("El pais con el id " + id + " no existe."));
    }

    public void EliminarNacionalidad (int id) {
        if (!this.nacionalidadRepository.existsById(id)) {
            throw new IllegalArgumentException("La nacionalidad con el id " + id + " no existe.");
        }
        this.nacionalidadRepository.deleteById(id);
    }

    public void ActualizarNacionalidad(int id, @NonNull Nacionalidad nacionalidad) {
        if (!this.nacionalidadRepository.existsById(id)) {
            throw new IllegalArgumentException("La nacionalidad con el id " + id + " no existe.");
        }

        int id_pais = nacionalidad.getPais().getId_pais();
        Pais pais_buscado = paisRepository.findById(id_pais)
                .orElseThrow(() -> new IllegalArgumentException("Error: La region con ID " + id_pais + " no existe"));

        nacionalidad.setPais(pais_buscado);
        this.nacionalidadRepository.save(nacionalidad);
    }

    public boolean nacionalidadExiste(Integer id) {
        return this.nacionalidadRepository.existsById(id);
    }
}