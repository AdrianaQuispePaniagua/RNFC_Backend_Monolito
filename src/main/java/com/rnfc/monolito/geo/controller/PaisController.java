package com.rnfc.monolito.geo.controller;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.lang.NonNull;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.rnfc.monolito.geo.model.Pais;
import com.rnfc.monolito.geo.service.PaisService;

@RestController
@RequestMapping("/api/paises")
public class PaisController {
    @Autowired
    private PaisService paisService;

    @GetMapping /*Lista */
    public ResponseEntity<?> ObtenerPaises() {
        List<Pais> paises = this.paisService.ObtenerPaises();
        if (paises.isEmpty()) {
            return ResponseEntity.ok().body("No se encuentran jugadores registrados");
        }
        return ResponseEntity.ok(paises);
    }

    @PostMapping /*Agregar */
    public ResponseEntity<?> AgregarPais(@RequestBody @NonNull Pais pais) {
        this.paisService.AgregarPais(pais);
        return ResponseEntity.ok("Pais guardado con éxito.");
    }

    @GetMapping("/{id}") /*Buscar */
    public ResponseEntity<?> ObtenerPais(@PathVariable int id) {
        Pais pais = this.paisService.ObtenerPais(id);
        return ResponseEntity.ok(pais);
    }

    @PutMapping("/{id}") /*Actualiza/editar */
    public ResponseEntity<?> ActualizarPais(@RequestBody @NonNull Pais pais, @PathVariable int id) {
        this.paisService.ActualizarPais(id, pais);
        return ResponseEntity.ok("Pais actualizado");
    }

    @DeleteMapping("/{id}") /*Eliminar */
    public ResponseEntity<?> EliminarPais(@PathVariable int id) {
        this.paisService.EliminarPais(id);
        return ResponseEntity.ok("El Pais ha sido eliminado con exito!");
    }

    @GetMapping("/validar/{id}")
    public ResponseEntity<Boolean> validarPais(@PathVariable int id) {
        boolean existe = this.paisService.paisExiste(id);
        return ResponseEntity.ok(existe);
    }
}
