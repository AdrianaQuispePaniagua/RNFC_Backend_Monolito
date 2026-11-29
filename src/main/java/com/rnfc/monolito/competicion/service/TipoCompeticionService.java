package com.rnfc.monolito.competicion.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.rnfc.monolito.competicion.model.TipoCompeticion;
import com.rnfc.monolito.competicion.repository.TipoCompeticionRepository;

@Service
public class TipoCompeticionService {

    @Autowired
    private TipoCompeticionRepository tipoCompeticionRepository;

    public boolean guardarTipoCompeticion(TipoCompeticion tipoCompeticion) {
        if (this.tipoCompeticionRepository.existsByNombreTipoCompeticion(tipoCompeticion.getNombreTipoCompeticion())) {
            return false;
        }
        this.tipoCompeticionRepository.save(tipoCompeticion);
        return true;
    }

    public List<TipoCompeticion> listarTodos() {
        return this.tipoCompeticionRepository.findAll();
    }

    public TipoCompeticion buscarPorId(Integer id) {
        return this.tipoCompeticionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("El Tipo de Competicion con ID " + id + " no existe"));
    }

    public boolean modificarTipoCompeticion(Integer id, TipoCompeticion tipoCompeticionActualizado) {
        if (!this.tipoCompeticionRepository.existsById(id)) {
            return false;
        }
        tipoCompeticionActualizado.setIdTipoCompeticion(id);
        this.tipoCompeticionRepository.save(tipoCompeticionActualizado);
        return true;
    }

    public boolean eliminarTipoCompeticion(Integer id) {
        if (!this.tipoCompeticionRepository.existsById(id)) {
            return false;
        }
        try {
            this.tipoCompeticionRepository.deleteById(id);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

}
