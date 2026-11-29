package com.rnfc.monolito.coach.controller;

import java.util.List;
import java.util.Optional;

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

import com.rnfc.monolito.coach.model.Entrenador;
import com.rnfc.monolito.coach.service.EntrenadorService;

import io.micrometer.common.lang.NonNull;

@RestController
@RequestMapping("/api/entrenadores")
public class EntrenadorController {
    @Autowired
    private EntrenadorService entrenadorService;

    @GetMapping /*Listar entrenador */
    public ResponseEntity<?> ObtenerEntrenadores() {
        List<Entrenador> entrenadores = this.entrenadorService.ObtenerEntrenadores();
        if (entrenadores.isEmpty()) {
            return ResponseEntity.ok().body("No se encuentran entrenadores registrados");
        }
        return ResponseEntity.ok(entrenadores);
    }

    @PostMapping
    public ResponseEntity<?> AgregarEntrenador(@RequestBody @NonNull Entrenador entrenador) {
        this.entrenadorService.AgregarEntrenador(entrenador);
        return ResponseEntity.ok("Entrenador guardado con éxito.");
    }

    @GetMapping("/{id}") /*Buscar Entrenador */
    public ResponseEntity<?> ObtenerEntrenador(@PathVariable int id) {
        Entrenador entrenador = this.entrenadorService.ObtenerEntrenador(id);
        return ResponseEntity.ok(entrenador);
    }
    
    @PutMapping("/{id}")
    public ResponseEntity<?> ActualizarEntrenador(@RequestBody @NonNull Entrenador entrenador, @PathVariable int id) {
        this.entrenadorService.ActualizarEntrenador(id, entrenador);
        return ResponseEntity.ok("Entrenador actualizado");
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> EliminarEntrenador(@PathVariable int id) {
        this.entrenadorService.EliminarEntrenador(id);
        return ResponseEntity.ok("El Entrenador ha sido eliminado con exito!");
    }

    @GetMapping("/validar/{id}")
    public ResponseEntity<Boolean> validarEntrenador(@PathVariable int id) {
        boolean existe = this.entrenadorService.entrenadorExiste(id);
        return ResponseEntity.ok(existe);
    }
}
