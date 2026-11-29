package com.rnfc.monolito.estadisticajugador.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.rnfc.monolito.estadisticajugador.model.EstadisticaJugador;
import com.rnfc.monolito.estadisticajugador.service.EstadisticaJugadorService;
import jakarta.validation.Valid;

@RestController
@RequestMapping({"/api/estadisticas-jugador", "/api/estadisticas-jugadores"})
public class EstadisticaJugadorController {

    @Autowired
    private EstadisticaJugadorService estadisticaJugadorService;

    @PostMapping
    public ResponseEntity<EstadisticaJugador> guardarEstadistica(@Valid @RequestBody EstadisticaJugador estadistica) {
        return ResponseEntity.status(HttpStatus.CREATED).body(this.estadisticaJugadorService.guardarEstadistica(estadistica));
    }

    @GetMapping
    public ResponseEntity<List<EstadisticaJugador>> listarTodos() {
        return ResponseEntity.ok(this.estadisticaJugadorService.listarTodos());
    }

    @GetMapping("/{id}")
    public ResponseEntity<EstadisticaJugador> buscarPorId(@PathVariable Integer id) {
        return ResponseEntity.ok(this.estadisticaJugadorService.buscarPorId(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<EstadisticaJugador> modificarEstadistica(@PathVariable Integer id, @Valid @RequestBody EstadisticaJugador estadistica) {
        return ResponseEntity.ok(this.estadisticaJugadorService.modificarEstadistica(id, estadistica));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<String> eliminarEstadistica(@PathVariable Integer id) {
        this.estadisticaJugadorService.eliminarEstadistica(id);
        return ResponseEntity.ok("La estadística ha sido eliminada con éxito!");
    }

    @GetMapping("/validar/{id}")
    public ResponseEntity<Boolean> validarEstadistica(@PathVariable Integer id) {
        return ResponseEntity.ok(this.estadisticaJugadorService.estadisticaExiste(id));
    }
}
