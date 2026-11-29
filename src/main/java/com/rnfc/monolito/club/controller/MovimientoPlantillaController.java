package com.rnfc.monolito.club.controller;

import com.rnfc.monolito.club.model.MovimientoPlantilla;
import com.rnfc.monolito.club.service.MovimientoPlantillaService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.lang.NonNull;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/movimiento_plantilla")
public class MovimientoPlantillaController {
    @Autowired
    private MovimientoPlantillaService movimientoPlantillaService;

    @GetMapping /*Listar movimientos plantilla*/
    public ResponseEntity<?> ObtenerLosMovimientosPlantilla() {
        List<MovimientoPlantilla> movimientoPlantilla = this.movimientoPlantillaService.ObtenerLosMovimientosPlantilla();
        if (movimientoPlantilla.isEmpty()) {
            return ResponseEntity.ok().body("No se encuentran movimientos de plantilla registrados ");
        }
        return ResponseEntity.ok(movimientoPlantilla);
    }

    @GetMapping("/{id}") /*Buscar Club*/
    public ResponseEntity<?> ObtenerMovimientoPlantilla(@PathVariable int id) {
        MovimientoPlantilla mp = this.movimientoPlantillaService.ObtenerMovimientoPlantilla(id);
        return ResponseEntity.status(404).body("No se ha encontrado movimientos de plantilla solicitado");
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> EliminarMovimientoPlantilla(@PathVariable int id) {
        this.movimientoPlantillaService.EliminarMovimientoPlantilla(id);
        return ResponseEntity.ok("EL movimiento de plantilla ha sido eliminado con exito");
    }

    @PostMapping/*Agregar*/
    public ResponseEntity<?> AgregarMovimientoPlantilla(@RequestBody @NonNull MovimientoPlantilla movimientoPlantilla) {
        this.movimientoPlantillaService.AgregarMovimientoPlantilla(movimientoPlantilla);
        return ResponseEntity.ok("Movimiento de plantilla guardado con éxito.");
    }

    @PutMapping("/{id}")/*Actualizar*/
    public ResponseEntity<?> ActualizarMovimientoPlantilla (@RequestBody @NonNull MovimientoPlantilla movimientoPlantilla, @PathVariable int id) {
        this.movimientoPlantillaService.ActualizarMovimientoPlantilla(id, movimientoPlantilla);
        return ResponseEntity.ok("Movimiento actualizado");
    }

    @GetMapping("/validar/{id}")
    public ResponseEntity<Boolean> validarMovimiento(@PathVariable int id) {
        return ResponseEntity.ok(this.movimientoPlantillaService.movimientoExiste(id));
    }
}
