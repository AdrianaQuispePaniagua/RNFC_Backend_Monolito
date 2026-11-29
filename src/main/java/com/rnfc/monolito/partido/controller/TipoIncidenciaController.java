package com.rnfc.monolito.partido.controller;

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

import com.rnfc.monolito.partido.model.TipoIncidencia;
import com.rnfc.monolito.partido.service.TipoIncidenciaService;

@RestController
@RequestMapping("/api/tipoincidencia")
public class TipoIncidenciaController {
    @Autowired
    private TipoIncidenciaService tipoIncidenciaService;

    @PostMapping
    public ResponseEntity<?> guardarTipoIncidencia(@RequestBody TipoIncidencia tipoIncidencia) {
        boolean guardado = this.tipoIncidenciaService.guardarTipoIncidencia(tipoIncidencia);
        if (!guardado) {
            return ResponseEntity.status(400).body("Error: El tipo de incidencia ya se encuentra registrado");
        } else {
            return ResponseEntity.ok("El tipo de incidencia ha sido guardado con exito!");
        }
    }

    @GetMapping
    public ResponseEntity<?> listarTodos() {
        List<TipoIncidencia> lista = this.tipoIncidenciaService.listarTodos();
        if (lista.isEmpty()) {
            return ResponseEntity.status(404).body("No se encuentran tipos de incidencia registrados");
        } else {
            return ResponseEntity.ok(lista);
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> buscarPorId(@PathVariable Integer id) {
        try {
            TipoIncidencia tipoIncidencia = this.tipoIncidenciaService.buscarPorId(id);
            return ResponseEntity.ok(tipoIncidencia);
        } catch (RuntimeException e) {
            return ResponseEntity.status(404).body(e.getMessage());
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> modificarTipoIncidencia(@PathVariable Integer id, @RequestBody TipoIncidencia tipoIncidencia) {
        boolean modificado = this.tipoIncidenciaService.modificarTipoIncidencia(id, tipoIncidencia);
        if (!modificado) {
            return ResponseEntity.status(404).body("No se ha encontrado el tipo de incidencia para modificar");
        } else {
            return ResponseEntity.ok("El tipo de incidencia ha sido modificado con exito!");
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> eliminarTipoIncidencia(@PathVariable Integer id) {
        boolean eliminado = this.tipoIncidenciaService.eliminarTipoIncidencia(id);
        if (!eliminado) {
            return ResponseEntity.status(404).body("No se ha encontrado el tipo de incidencia");
        } else {
            return ResponseEntity.ok("El tipo de incidencia ha sido eliminado con exito!");
        }
    }
}
