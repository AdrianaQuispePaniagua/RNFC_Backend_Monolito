package com.rnfc.monolito.partido.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.rnfc.monolito.partido.model.TipoIncidencia;
import com.rnfc.monolito.partido.repository.TipoIncidenciaRepository;

@Service
public class TipoIncidenciaService {
    @Autowired
    private TipoIncidenciaRepository tipoIncidenciaRepository;

    public boolean guardarTipoIncidencia(TipoIncidencia tipoIncidencia) {
        if (this.tipoIncidenciaRepository.existsByNombreIncidencia(tipoIncidencia.getNombreIncidencia())) {
            return false;
        }
        this.tipoIncidenciaRepository.save(tipoIncidencia);
        return true;
    }

    public List<TipoIncidencia> listarTodos() {
        return this.tipoIncidenciaRepository.findAll();
    }

    public TipoIncidencia buscarPorId(Integer id) {
        return this.tipoIncidenciaRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("El Tipo de Incidencia con ID " + id + " no existe"));
    }

    public boolean modificarTipoIncidencia(Integer id, TipoIncidencia tipoIncidenciaActualizado) {
        if (!this.tipoIncidenciaRepository.existsById(id)) {
            return false;
        }
        tipoIncidenciaActualizado.setIdTipoIncidencia(id);
        this.tipoIncidenciaRepository.save(tipoIncidenciaActualizado);
        return true;
    }

    public boolean eliminarTipoIncidencia(Integer id) {
        if (!this.tipoIncidenciaRepository.existsById(id)) {
            return false;
        }
        try {
            this.tipoIncidenciaRepository.deleteById(id);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

}
