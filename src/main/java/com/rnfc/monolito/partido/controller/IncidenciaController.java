package com.rnfc.monolito.partido.controller;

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

import com.rnfc.monolito.partido.model.IncidenciaPartido;
import com.rnfc.monolito.partido.service.IncidenciaService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/incidencias")
public class IncidenciaController {
    @Autowired
    private IncidenciaService incidenciaService;

    @PostMapping
    public ResponseEntity<IncidenciaPartido> guardarIncidencia(@Valid @RequestBody IncidenciaPartido incidencia) {
        this.incidenciaService.guardarIncidencia(incidencia);
        return ResponseEntity.status(HttpStatus.CREATED).body(incidencia);
    }

    @GetMapping
    public ResponseEntity<List<IncidenciaPartido>> listarTodos() {
        List<IncidenciaPartido> lista = this.incidenciaService.listarTodos();
        return ResponseEntity.ok(lista);
    }

    @GetMapping("/{id}")
    public ResponseEntity<IncidenciaPartido> buscarPorId(@PathVariable Integer id) {
        IncidenciaPartido incidencia = this.incidenciaService.buscarPorId(id);
        return ResponseEntity.ok(incidencia);
    }

    @GetMapping("/partido/{id}")
    public ResponseEntity<List<IncidenciaPartido>> listarPorPartido(@PathVariable Integer id) {
        List<IncidenciaPartido> lista = this.incidenciaService.listarPorPartido(id);
        return ResponseEntity.ok(lista);
    }

    @GetMapping("/jugador/{id}")
    public ResponseEntity<List<IncidenciaPartido>> listarPorJugador(@PathVariable Integer id) {
        List<IncidenciaPartido> lista = this.incidenciaService.listarPorJugador(id);
        return ResponseEntity.ok(lista);
    }

    @PutMapping("/{id}")
    public ResponseEntity<String> modificarIncidencia(@PathVariable Integer id, @Valid @RequestBody IncidenciaPartido incidencia) {
        this.incidenciaService.modificarIncidencia(id, incidencia);
        return ResponseEntity.ok("La incidencia ha sido modificada con exito!");
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<String> eliminarIncidencia(@PathVariable Integer id) {
        this.incidenciaService.eliminarIncidencia(id);
        return ResponseEntity.ok("La incidencia ha sido eliminada con exito!");
    }
}
