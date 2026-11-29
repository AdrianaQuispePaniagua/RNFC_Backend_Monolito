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

import com.rnfc.monolito.geo.model.Region;
import com.rnfc.monolito.geo.service.RegionService;

@RestController
@RequestMapping("/api/regiones")
public class RegionController {
    @Autowired
    private RegionService regionService;

    @GetMapping /*Lista */
    public ResponseEntity<?> ObtenerRegiones() {
        List<Region> regiones = this.regionService.ObtenerRegiones();
        if (regiones.isEmpty()) {
            return ResponseEntity.ok().body("No se encuentran regiones registradas");
        }
        return ResponseEntity.ok(regiones);
    }

    @PostMapping /*Agregar */
    public ResponseEntity<String> AgregarRegion(@RequestBody @NonNull Region region) {
        this.regionService.AgregarRegion(region);
        return ResponseEntity.ok("Region guardada con éxito.");
    }

    @GetMapping("/{id}") /*Buscar */
    public ResponseEntity<?> ObtenerRegion(@PathVariable int id) {
        Region region = this.regionService.ObtenerRegion(id);
        return ResponseEntity.ok(region);
    }

    @PutMapping("/{id}") /*Actualizar/editar */
    public ResponseEntity<?> ActualizarRegion(@RequestBody @NonNull Region region, @PathVariable int id) {
        this.regionService.ActualizarRegion(id, region);
        return ResponseEntity.ok("Region actualizada");
    }

    @DeleteMapping("/{id}") /*Eliminar */
    public ResponseEntity<String> EliminarRegion(@PathVariable int id) {
        this.regionService.EliminarRegion(id);
        return ResponseEntity.ok("La region ha sido eliminado con exito!");
}

    @GetMapping("/validar/{id}")
    public ResponseEntity<Boolean> validarRegion(@PathVariable int id) {
        boolean existe = this.regionService.regionExiste(id);
        return ResponseEntity.ok(existe);
    }
}
