package com.rnfc.monolito.competicion.controller;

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

import com.rnfc.monolito.competicion.model.TipoCompeticion;
import com.rnfc.monolito.competicion.service.TipoCompeticionService;

@RestController
@RequestMapping("/api/tipocompeticion")
public class TipoCompeticionController {
    @Autowired
    private TipoCompeticionService tipoCompeticionService;

    @PostMapping
    public ResponseEntity<?> guardarTipoCompeticion(@RequestBody TipoCompeticion tipoCompeticion) {
        boolean guardado = this.tipoCompeticionService.guardarTipoCompeticion(tipoCompeticion);
        if (!guardado) {
            return ResponseEntity.status(400).body("Error: El tipo de competicion ya se encuentra registrado");
        } else {
            return ResponseEntity.ok("El tipo de competicion ha sido guardado con exito!");
        }
    }

    @GetMapping
    public ResponseEntity<?> listarTodos() {
        List<TipoCompeticion> lista = this.tipoCompeticionService.listarTodos();
        if (lista.isEmpty()) {
            return ResponseEntity.status(404).body("No se encuentran tipos de competicion registrados");
        } else {
            return ResponseEntity.ok(lista);
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> buscarPorId(@PathVariable Integer id) {
        try {
            TipoCompeticion tipoCompeticion = this.tipoCompeticionService.buscarPorId(id);
            return ResponseEntity.ok(tipoCompeticion);
        } catch (RuntimeException e) {
            return ResponseEntity.status(404).body(e.getMessage());
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> modificarTipoCompeticion(@PathVariable Integer id, @RequestBody TipoCompeticion tipoCompeticion) {
        boolean modificado = this.tipoCompeticionService.modificarTipoCompeticion(id, tipoCompeticion);
        if (!modificado) {
            return ResponseEntity.status(404).body("No se ha encontrado el tipo de competicion para modificar");
        } else {
            return ResponseEntity.ok("El tipo de competicion ha sido modificado con exito!");
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> eliminarTipoCompeticion(@PathVariable Integer id) {
        boolean eliminado = this.tipoCompeticionService.eliminarTipoCompeticion(id);
        if (!eliminado) {
            return ResponseEntity.status(404).body("No se ha encontrado el tipo de competicion");
        } else {
            return ResponseEntity.ok("El tipo de competicion ha sido eliminado con exito!");
        }
    }
}
