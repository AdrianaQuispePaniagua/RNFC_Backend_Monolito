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

import com.rnfc.monolito.partido.model.Partido;
import com.rnfc.monolito.partido.service.PartidoService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/partidos")
public class PartidoController {
    @Autowired
    private PartidoService partidoService;

    @PostMapping
    public ResponseEntity<Partido> guardarPartido(@Valid @RequestBody Partido partido) {
        this.partidoService.guardarPartido(partido);
        return ResponseEntity.status(HttpStatus.CREATED).body(partido);
    }

    @GetMapping
    public ResponseEntity<List<Partido>> listarTodos() {
        List<Partido> lista = this.partidoService.listarTodos();
        return ResponseEntity.ok(lista);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Partido> buscarPorId(@PathVariable Integer id) {
        Partido partido = this.partidoService.buscarPorId(id);
        return ResponseEntity.ok(partido);
    }

    @GetMapping("/competicion/{id}")
    public ResponseEntity<List<Partido>> listarPorCompeticion(@PathVariable Integer id) {
        List<Partido> lista = this.partidoService.listarPorCompeticion(id);
        return ResponseEntity.ok(lista);
    }

    @GetMapping("/club/{id}")
    public ResponseEntity<List<Partido>> listarPorClub(@PathVariable Integer id) {
        List<Partido> lista = this.partidoService.listarPorClub(id);
        return ResponseEntity.ok(lista);
    }

    @PutMapping("/{id}")
    public ResponseEntity<String> modificarPartido(@PathVariable Integer id, @Valid @RequestBody Partido partido) {
        this.partidoService.modificarPartido(id, partido);
        return ResponseEntity.ok("El partido ha sido modificado con exito!");
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<String> eliminarPartido(@PathVariable Integer id) {
        this.partidoService.eliminarPartido(id);
        return ResponseEntity.ok("El partido ha sido eliminado con exito!");
    }

}
