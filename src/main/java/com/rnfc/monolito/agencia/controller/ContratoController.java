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

import com.rnfc.monolito.agencia.model.Contrato;
import com.rnfc.monolito.agencia.service.ContratoService;

import jakarta.validation.Valid;


@RestController
@RequestMapping("/api/contratos")
public class ContratoController {

    @Autowired
    private ContratoService contratoService;

    @GetMapping
    public List<Contrato> listarContratos(){
        return this.contratoService.listarContratos();
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('ROL_GESTOR', 'ROL_ADM')")
    public ResponseEntity<?> obtenerContratoPorId(@PathVariable Integer id){
        Contrato contrato = this.contratoService.obtenerContratoPorId(id);
        return ResponseEntity.ok(contrato);
    }

    @PostMapping
    @PreAuthorize("hasAnyAuthority('ROL_GESTOR', 'ROL_ADM')")
    public ResponseEntity<?> crearContrato(@Valid @RequestBody Contrato contrato){
       this.contratoService.crearContrato(contrato);
        return ResponseEntity.status(201).body("Contrato creado");
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('ROL_GESTOR', 'ROL_ADM')")
    public ResponseEntity<?> actualizarContrato(@Valid @RequestBody Contrato contrato, @PathVariable Integer id){
        this.contratoService.actualizarContrato(id, contrato);
        return ResponseEntity.status(200).body("Contrato actualizado");
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('ROL_GESTOR', 'ROL_ADM')")
    public ResponseEntity<?> eliminarContrato(@PathVariable Integer id){
       this.contratoService.eliminarContrato(id);
        return ResponseEntity.status(200).body("Contrato eliminado");
    }

    

}

