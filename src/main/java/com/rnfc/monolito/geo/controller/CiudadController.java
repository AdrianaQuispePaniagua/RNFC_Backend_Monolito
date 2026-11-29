package com.rnfc.monolito.geo.controller;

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

import com.rnfc.monolito.geo.model.Ciudad;
import com.rnfc.monolito.geo.service.CiudadService;

import io.micrometer.common.lang.NonNull;

@RestController
@RequestMapping("/api/ciudades")
public class CiudadController {
    @Autowired
    private CiudadService ciudadService;

    @GetMapping
    public ResponseEntity<?> ObtenerCiudades() {
        List<Ciudad> ciudades = this.ciudadService.ObtenerCiudades();
        if (ciudades.isEmpty()) {
            return ResponseEntity.ok().body("No se encuentran ciudades registradas");
        }
        return ResponseEntity.ok(ciudades);
    }

    @PostMapping /* Agregar ciudad */
    public ResponseEntity<String> AgregarCiudad (@RequestBody @NonNull Ciudad ciudad) {
        this.ciudadService.AgregarCiudad(ciudad);
        return ResponseEntity.ok("Ciudad guardada con éxito.");
    }

    @GetMapping("/{id}") /* Buscar ciudad */
    public ResponseEntity<?> ObtenerCiudad(@PathVariable int id) {
        Ciudad ciudad = this.ciudadService.ObtenerCiudad(id);
        return ResponseEntity.ok(ciudad);
    }

    @PutMapping("/{id}") /*Actualizar/editar ciudad */
    public ResponseEntity<?> ActualizarCiudad(@RequestBody @NonNull Ciudad ciudad, @PathVariable int id) {
        this.ciudadService.ActualizarCiudad(id, ciudad);
        return ResponseEntity.ok("Ciudad actualizada");
    }

    @DeleteMapping("/{id}") /*Eliminar */
    public ResponseEntity<String> EliminarCiudad(@PathVariable int id) {
        this.ciudadService.EliminarCiudad(id);
        return ResponseEntity.ok("La ciudad ha sido eliminada con exito!");
    }

    @GetMapping("/validar/{id}")
    public ResponseEntity<Boolean> validarCiudad(@PathVariable int id) {
        boolean existe = this.ciudadService.ciudadExiste(id);
        return ResponseEntity.ok(existe);
    }
}
