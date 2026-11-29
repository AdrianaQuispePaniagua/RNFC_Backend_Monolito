package com.rnfc.monolito.agencia.controller;

import java.util.List;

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

import com.rnfc.monolito.agencia.model.Agencia;
import com.rnfc.monolito.agencia.service.AgenciaService;

import jakarta.validation.Valid;


@RestController
@RequestMapping("/api/agencias")
public class AgenciaController {

    @Autowired
    private AgenciaService agenciaService;

    @GetMapping
    public List<Agencia> listarAgencias(){
        return this.agenciaService.listarAgencias();
    }
    
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('ROL_SOPORTE', 'ROL_ADM')")
    public ResponseEntity<?> obtenerAgenciaPorId(@PathVariable Integer id){
        Agencia agencia = this.agenciaService.obtenerAgenciaPorId(id);
        return ResponseEntity.ok(agencia);
    }

    @PostMapping
    @PreAuthorize("hasAnyAuthority('ROL_SOPORTE', 'ROL_ADM')")
    public ResponseEntity<?> crearAgencia(@Valid @RequestBody Agencia agencia){
      this.agenciaService.crearAgencia(agencia);
        return ResponseEntity.status(201).body(agencia);
    }


    @PutMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('ROL_SOPORTE', 'ROL_ADM')")
    public ResponseEntity<String> actualizarAgencia(@PathVariable Integer id, @Valid @RequestBody Agencia agencia){
        this.agenciaService.actualizarAgencia(id, agencia);
        return ResponseEntity.status(200).body("Agencia actualizada");
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('ROL_SOPORTE', 'ROL_ADM')")
    public ResponseEntity<String> eliminarAgencia(@PathVariable Integer id){
        this.agenciaService.eliminarAgencia(id);
        return ResponseEntity.status(200).body("Agencia eliminada");
    }

}

