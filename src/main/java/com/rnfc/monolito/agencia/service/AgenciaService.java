package com.rnfc.monolito.agencia.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.rnfc.monolito.agencia.model.Agencia;
import com.rnfc.monolito.agencia.repository.AgenciaRepository;
import com.rnfc.monolito.geo.service.NacionalidadService;

@Service
public class AgenciaService {

    @Autowired
    private AgenciaRepository agenciaRepository;

    @Autowired
    private NacionalidadService nacionalidadService;

    public List<Agencia> listarAgencias() {
        return this.agenciaRepository.findAll();
    }

    public void crearAgencia(Agencia agencia) {
        if (this.agenciaRepository.existsByNombreAgencia(agencia.getNombreAgencia())) {
            throw new IllegalArgumentException("Error: El nombre de la agencia ya existe.");
        }

        if (!this.nacionalidadService.nacionalidadExiste(agencia.getNacionalidad())) {
            throw new IllegalArgumentException("Error: La nacionalidad no existe.");
        }

        this.agenciaRepository.save(agencia);
    }

    public Agencia obtenerAgenciaPorId(Integer id) {
        return this.agenciaRepository.findById(id).orElseThrow(() ->
                new IllegalArgumentException("Error: La agencia con el id " + id + " no existe."));
    }

    public void actualizarAgencia(Integer id, Agencia agencia) {
        if (!this.agenciaRepository.existsById(id)) {
            throw new IllegalArgumentException("Error: La agencia con el id " + id + " no existe.");
        }
        agencia.setIdAgencia(id);
        this.agenciaRepository.save(agencia);
    }

    public void eliminarAgencia(Integer id) {
        if (!this.agenciaRepository.existsById(id)) {
            throw new IllegalArgumentException("Error: La agencia con el id " + id + " no existe.");
        }
        this.agenciaRepository.deleteById(id);
    }
}
