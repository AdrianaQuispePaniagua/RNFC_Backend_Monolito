package com.rnfc.monolito.geo.service;

import java.util.List;
import java.util.Optional;

import com.rnfc.monolito.geo.model.Region;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.rnfc.monolito.geo.model.Ciudad;
import com.rnfc.monolito.geo.repository.CiudadRepository;
import com.rnfc.monolito.geo.repository.RegionRepository;

import io.micrometer.common.lang.NonNull;

@Service
public class CiudadService {

    @Autowired
    private CiudadRepository ciudadRepository;
    @Autowired
    private RegionRepository regionRepository;

    public List<Ciudad> ObtenerCiudades() {
        return this.ciudadRepository.findAll();
    }

     public void AgregarCiudad(@NonNull Ciudad ciudad) {
        if (this.ciudadRepository.existsByNombre(ciudad.getNombre())) {
            throw new IllegalArgumentException("Error: Ya existe una ciudad con ese nombre.");
        }

        int id_region = ciudad.getRegion().getId_region();
        Region region_buscada = regionRepository.findById(id_region)
                        .orElseThrow(() -> new IllegalArgumentException("Error: La region con ID " + id_region + " no existe"));

        ciudad.setRegion(region_buscada);
        this.ciudadRepository.save(ciudad);
    }

    public Ciudad ObtenerCiudad(int id) {
        return this.ciudadRepository.findById(id).orElseThrow(() ->
                new IllegalArgumentException("La ciudad con el id " + id + " no existe."));
    }

    public void EliminarCiudad(int id) {
        if (!this.ciudadRepository.existsById(id)) {
            throw new IllegalArgumentException("La ciudad con el id " + id + " no existe.");
        }
        this.ciudadRepository.deleteById(id);
    }

    public void ActualizarCiudad(int id, @NonNull Ciudad ciudad) {
        if (!this.ciudadRepository.existsById(id)) {
            throw new IllegalArgumentException("La ciudad con el id " + id + " no existe.");
        }

        int id_region = ciudad.getRegion().getId_region();
        Region region_buscada = regionRepository.findById(id_region)
                .orElseThrow(() -> new IllegalArgumentException("Error: La region con ID " + id_region + " no existe"));

        ciudad.setRegion(region_buscada);
        this.ciudadRepository.save(ciudad);
    }

    public boolean ciudadExiste(Integer id){
        return this.ciudadRepository.existsById(id);
    }
}
