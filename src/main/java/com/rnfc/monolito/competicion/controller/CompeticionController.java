package com.rnfc.monolito.competicion.controller;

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

import com.rnfc.monolito.competicion.model.Competicion;
import com.rnfc.monolito.competicion.service.CompeticionService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/competiciones")
public class CompeticionController {
    @Autowired
    private CompeticionService competicionService;

    @PostMapping
    public ResponseEntity<Competicion> guardarCompeticion(@Valid @RequestBody Competicion competicion) {
        this.competicionService.guardarCompeticion(competicion);
        return ResponseEntity.status(HttpStatus.CREATED).body(competicion);
    }

    @GetMapping
    public ResponseEntity<List<Competicion>> listarTodos() {
        List<Competicion> lista = this.competicionService.listarTodos();
        return ResponseEntity.ok(lista);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Competicion> buscarPorId(@PathVariable Integer id) {
        Competicion competicion = this.competicionService.buscarPorId(id);
        return ResponseEntity.ok(competicion);
    }

    @GetMapping("/anno/{anno}")
    public ResponseEntity<List<Competicion>> listarPorAnno(@PathVariable Integer anno) {
        List<Competicion> lista = this.competicionService.listarPorAnno(anno);
        return ResponseEntity.ok(lista);
    }

    @GetMapping("/tipo/{idTipo}")
    public ResponseEntity<List<Competicion>> listarPorTipo(@PathVariable Integer idTipo) {
        List<Competicion> lista = this.competicionService.listarPorTipo(idTipo);
        return ResponseEntity.ok(lista);
    }

    @PutMapping("/{id}")
    public ResponseEntity<String> modificarCompeticion(@PathVariable Integer id, @Valid @RequestBody Competicion competicion) {
        this.competicionService.modificarCompeticion(id, competicion);
        return ResponseEntity.ok("La competicion ha sido modificada con exito!");
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<String> eliminarCompeticion(@PathVariable Integer id) {
        this.competicionService.eliminarCompeticion(id);
        return ResponseEntity.ok("La competicion ha sido eliminada con exito!");
    }

    @GetMapping("/validar/{id}") 
    public ResponseEntity<Boolean> validarCompeticion(@PathVariable int id) {
        boolean existe = this.competicionService.competicionExiste(id);
        return ResponseEntity.ok(existe);
    }

}

