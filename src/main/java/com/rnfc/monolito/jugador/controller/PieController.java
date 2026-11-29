package com.rnfc.monolito.jugador.controller;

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

import com.rnfc.monolito.jugador.model.PieDominante;
import com.rnfc.monolito.jugador.service.PieService;

@RestController
@RequestMapping("/api/piedominante")
public class PieController {

    @Autowired
    private PieService pieService;

    @PostMapping
    public ResponseEntity<?> guardarPie(@RequestBody PieDominante pieDom) {
        boolean guardado = this.pieService.guardarPie(pieDom);
        if (!guardado) { 
            return ResponseEntity.status(400).body("Error: El pie dominante ya esta registrado");
        } else {
            return ResponseEntity.ok("El pie dominante ha sido guardado con exito!");
        }
    }

    @GetMapping
    public ResponseEntity<?> listarTodos() {
        List<PieDominante> lista = this.pieService.listarTodos();
        if (lista.isEmpty()) {
            return ResponseEntity.status(404).body("No se encuentran pies dominantes registrados");
        } else {
            return ResponseEntity.ok(lista);
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> buscarPorId(@PathVariable Integer id) {
        try {
            PieDominante pie = this.pieService.buscarPorId(id);
            return ResponseEntity.ok(pie);
        } catch (RuntimeException e) {
            return ResponseEntity.status(404).body(e.getMessage());
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> eliminarPie(@PathVariable Integer id) {
        boolean eliminado = this.pieService.eliminarPie(id);
        if (!eliminado) { 
            return ResponseEntity.status(404).body("No se ha encontrado el pie dominante");
        } else {
            return ResponseEntity.ok("El pie dominante ha sido eliminado con exito!");
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> modificarPie(@PathVariable Integer id, @RequestBody PieDominante pieDom) {
        boolean modificado = this.pieService.modificarPie(id, pieDom);
        
        if (!modificado) {
            return ResponseEntity.status(404).body("No se ha encontrado el pie dominante para modificar");
        } else {
            return ResponseEntity.ok("El pie dominante ha sido modificado con exito!");
        }
    }

}
