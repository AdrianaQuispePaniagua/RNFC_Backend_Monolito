package com.rnfc.monolito.jugador.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.rnfc.monolito.jugador.model.PosicionJugador;
import com.rnfc.monolito.jugador.repository.PosicionRepository;

@Service
public class PosicionService {
    @Autowired
    private PosicionRepository posicionRepository;

    public boolean guardarPosicion(PosicionJugador posicion) {
        if (posicionRepository.existsByDescripcion(posicion.getDescripcion())) {
            return false; 
        }
        
        posicionRepository.save(posicion);
        return true;
    }

    public List<PosicionJugador> listarTodos() {
        return posicionRepository.findAll();
    }

    public PosicionJugador buscarPorId(Integer id) {
        return posicionRepository.findById(id).orElseThrow(() -> new RuntimeException("La Posicion con ID " + id + " no existe"));
    }


    public boolean eliminarPosicion(Integer id) {
        if (!posicionRepository.existsById(id)) {
            return false;
        }
        
        try {
            posicionRepository.deleteById(id);
            return true;
        } catch (Exception e) {
            return false; 
        }
    }

    public boolean modificarPosicion(Integer id, PosicionJugador posicionActualizada) {
        if (!posicionRepository.existsById(id)) {
            return false; 
        }
        
        posicionActualizada.setIdPosicionJugador(id);
        posicionRepository.save(posicionActualizada);
        return true;
    }
}
