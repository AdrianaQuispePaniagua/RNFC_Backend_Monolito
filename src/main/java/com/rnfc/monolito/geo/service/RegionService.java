package com.rnfc.monolito.geo.service;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Service;

import com.rnfc.monolito.geo.model.Pais;
import com.rnfc.monolito.geo.model.Region;
import com.rnfc.monolito.geo.repository.PaisRepository;
import com.rnfc.monolito.geo.repository.RegionRepository;

@Service
public class RegionService {

    @Autowired
    private RegionRepository regionRepository;
    @Autowired
    private PaisRepository paisRepository;

    public List<Region> ObtenerRegiones() {
        return this.regionRepository.findAll();
    }

    public void AgregarRegion(@NonNull Region region) {
        if (this.regionRepository.existsByNombre(region.getNombre())) {
            throw new IllegalArgumentException("Error: Ya existe una region con ese nombre.");
        }

        int id_pais = region.getPais().getId_pais();
        Pais pais_buscado = paisRepository.findById(id_pais)
                    .orElseThrow(() -> new IllegalArgumentException("Error: El Pais con ID " + id_pais + " no existe"));

        region.setPais(pais_buscado);
        this.regionRepository.save(region);
    }

    public Region ObtenerRegion(int id) {
        return this.regionRepository.findById(id).orElseThrow(() ->
            new IllegalArgumentException("La region con el id " + id + " no existe."));
    }

    public void EliminarRegion(int id) {
        if (!this.regionRepository.existsById(id)) {
            throw new IllegalArgumentException("La region con el id " + id + " no existe.");
        }
        this.paisRepository.deleteById(id);
    }


    public void ActualizarRegion(int id, @NonNull Region region) {
        if (!this.regionRepository.existsById(id)) {
            throw new IllegalArgumentException("La region con el id " + id + " no existe.");
        }

        int id_pais = region.getPais().getId_pais();
        Pais pais_buscado = paisRepository.findById(id_pais)
                .orElseThrow(() -> new IllegalArgumentException("Error: La region con ID " + id_pais + " no existe"));

        region.setPais(pais_buscado);
        this.regionRepository.save(region);
    }

    public boolean regionExiste(Integer id){
        return this.regionRepository.existsById(id);
    }
}
