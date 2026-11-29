package com.rnfc.monolito.jugador.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.rnfc.monolito.jugador.model.PieDominante;
import com.rnfc.monolito.jugador.repository.PieRepository;

@Service
public class PieService {

    @Autowired
    private PieRepository pieRepository;

    public boolean guardarPie(PieDominante pieDom) {
        if (pieRepository.existsByDescripcion(pieDom.getDescripcion())) {
            return false; 
        }
        
        pieRepository.save(pieDom);
        return true;
    }

    public List<PieDominante> listarTodos() {
        return pieRepository.findAll();
    }

    public PieDominante buscarPorId(Integer id) {
        return pieRepository.findById(id).orElseThrow(() -> new RuntimeException("El Pie Dominante con ID " + id + " no existe"));
    }

    public boolean eliminarPie(Integer id) {
        if (!pieRepository.existsById(id)) {
            return false;
        }
        
        try {
            pieRepository.deleteById(id);
            return true;
        } catch (Exception e) {
            return false; 
        }
    }

    public boolean modificarPie(Integer id, PieDominante pieActualizado) {
        if (!pieRepository.existsById(id)) {
            return false; 
        }
        
        pieActualizado.setIdPieDominante(id);
        pieRepository.save(pieActualizado);
        return true;
    }


}
