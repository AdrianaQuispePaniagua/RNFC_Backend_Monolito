package com.rnfc.monolito.jugador.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.rnfc.monolito.jugador.model.PosicionJugador;
import com.rnfc.monolito.jugador.service.PosicionService;

@RestController
@RequestMapping("/api/posicion")
public class PosicionController {

    @Autowired
    private PosicionService posicionService;

    @PostMapping
    public ResponseEntity<?> guardarPosicion(@RequestBody PosicionJugador posicion) {
        boolean guardado = this.posicionService.guardarPosicion(posicion);
        if (!guardado) { 
            return ResponseEntity.status(400).body("Error: La posicion del jugador ya esta registrada");
        } else {
            return ResponseEntity.ok("La posicion ha sido guardada con exito!");
        }
    }

    @GetMapping
    public ResponseEntity<?> listarTodos() {
        List<PosicionJugador> lista = this.posicionService.listarTodos();
        if (lista.isEmpty()) {
            return ResponseEntity.status(404).body("No se encuentran posiciones registradas");
        } else {
            return ResponseEntity.ok(lista);
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> buscarPorId(@PathVariable Integer id) {
        try {
            PosicionJugador posicion = this.posicionService.buscarPorId(id);
            return ResponseEntity.ok(posicion);
        } catch (RuntimeException e) {
            return ResponseEntity.status(404).body(e.getMessage());
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> modificarPosicion(@PathVariable Integer id, @RequestBody PosicionJugador posicion) {
        boolean modificado = this.posicionService.modificarPosicion(id, posicion);
        if (!modificado) {
            return ResponseEntity.status(404).body("No se ha encontrado la posicion para modificar");
        } else {
            return ResponseEntity.ok("La posicion ha sido modificada con exito!");
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> eliminarPosicion(@PathVariable Integer id) {
        boolean eliminado = this.posicionService.eliminarPosicion(id);
        if (!eliminado) { 
            return ResponseEntity.status(404).body("No se ha encontrado la posicion");
        } else {
            return ResponseEntity.ok("La posicion ha sido eliminada con exito!");
        }
    }
}
