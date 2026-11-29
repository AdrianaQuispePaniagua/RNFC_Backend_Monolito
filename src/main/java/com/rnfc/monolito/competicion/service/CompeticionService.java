package com.rnfc.monolito.competicion.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.rnfc.monolito.competicion.model.Competicion;
import com.rnfc.monolito.competicion.repository.CompeticionRepository;

@Service
public class CompeticionService {
    @Autowired
    private CompeticionRepository competicionRepository;

    public void guardarCompeticion(Competicion competicion) {
        if (competicion.getFechaInicio().isAfter(competicion.getFechaTermino())) {
            throw new IllegalArgumentException("Error: La fecha de inicio no puede ser posterior a la fecha de termino");
        }

        if (this.competicionRepository.existsByNombreCompeticionAndAnnoTemporada(
                competicion.getNombreCompeticion(), competicion.getAnnoTemporada())) {
            throw new IllegalArgumentException("Error: Ya existe esta competicion para la temporada indicada.");
        }
        
        this.competicionRepository.save(competicion);
    }

    public List<Competicion> listarTodos() {
        return this.competicionRepository.findAll();
    }

    public Competicion buscarPorId(Integer id) {
        return this.competicionRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("La Competicion con ID " + id + " no existe"));
    }

    public List<Competicion> listarPorAnno(Integer anno) {
        return this.competicionRepository.findByAnnoTemporada(anno);
    }

    public List<Competicion> listarPorTipo(Integer idTipoCompeticion) {
        return this.competicionRepository.findByTipoCompeticion_IdTipoCompeticion(idTipoCompeticion);
    }

    public void modificarCompeticion(Integer id, Competicion competicionActualizada) {
        if (!this.competicionRepository.existsById(id)) {
            throw new IllegalArgumentException("Error: La competicion con ID " + id + " no existe.");
        }

        if (competicionActualizada.getFechaInicio().isAfter(competicionActualizada.getFechaTermino())) {
            throw new IllegalArgumentException("Error: La fecha de inicio no puede ser posterior a la fecha de termino");
        }

        competicionActualizada.setIdCompeticion(id);
        this.competicionRepository.save(competicionActualizada);
    }

    public void eliminarCompeticion(Integer id) {
        if (!this.competicionRepository.existsById(id)) {
            throw new IllegalArgumentException("Error: La competicion con ID " + id + " no existe.");
        }
        this.competicionRepository.deleteById(id);
    }

    public boolean competicionExiste(Integer id){
        return this.competicionRepository.existsById(id);
    }
}
