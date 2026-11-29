package com.rnfc.monolito.clasificacionliga.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.rnfc.monolito.clasificacionliga.model.ClasificacionLiga;
import com.rnfc.monolito.clasificacionliga.service.ClasificacionLigaService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/clasificacionliga")
public class ClasificacionLigaController {

    @Autowired
    private ClasificacionLigaService clasificacionLigaService;


    @GetMapping
    @PreAuthorize("hasAuthority('ROL_SOPORTE', 'ROL_ADM')")
    public ResponseEntity<?> getAllClasificacionLiga() {
        return ResponseEntity.ok(clasificacionLigaService.getAllClasificacionLiga());
    }   
    
    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('ROL_SOPORTE', 'ROL_ADM')")
    public ResponseEntity<?> getClasificacionLigaById(@PathVariable int id) {
        ClasificacionLiga clasificacionLiga = this.clasificacionLigaService.obtenerClasificacionLigaById(id);
        return ResponseEntity.ok(clasificacionLiga);
    }

    @PostMapping
    @PreAuthorize("hasAuthority('ROL_SOPORTE', 'ROL_ADM')")
    public ResponseEntity<?> crearClasificacionLiga(@Valid @RequestBody ClasificacionLiga clasificacionLiga) {
       this.clasificacionLigaService.guardarClasificacionLiga(clasificacionLiga);
        return ResponseEntity.status(201).body(clasificacionLiga);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('ROL_SOPORTE', 'ROL_ADM')")
    public ResponseEntity<?> actualizarClasificacionLiga(@RequestBody ClasificacionLiga clasificacionLiga, @PathVariable int id) {
       this.clasificacionLigaService.actualizarClasificacionLiga(clasificacionLiga, id);
        return ResponseEntity.ok("Clasificación de liga actualizada");
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('ROL_SOPORTE', 'ROL_ADM')")
    public ResponseEntity<?> borrarClasificacionLiga(@PathVariable int id) {
       this.clasificacionLigaService.borrarClasificacionLiga(id);
        return ResponseEntity.ok("Clasificación de liga eliminada");
    }

    

}
