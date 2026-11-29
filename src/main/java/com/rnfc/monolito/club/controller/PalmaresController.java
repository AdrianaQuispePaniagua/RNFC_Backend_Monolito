package com.rnfc.monolito.club.controller;

import com.rnfc.monolito.club.model.Palmares;
import com.rnfc.monolito.club.service.PalmaresService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.lang.NonNull;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/palmares")
public class PalmaresController {
    @Autowired
    private PalmaresService palmaresService;

    @GetMapping /*Lista*/
    public ResponseEntity<?> ObtenerLosPalmares() {
        List<Palmares> palmares = this.palmaresService.ObtenerLosPalmares();
        if (palmares.isEmpty()) {
            return  ResponseEntity.ok().body("No se encuentran palmares registrados");
        }
        return ResponseEntity.ok(palmares);
    }

    @PostMapping /*Agregar*/
    public ResponseEntity<String> AgregarPalmares (@RequestBody @NonNull Palmares palmares) {
        this.palmaresService.AgregarPalmares(palmares);
        return ResponseEntity.ok("Palmares guardado con éxito.");
    }

     @GetMapping("/{id}") /*Buscar*/
    public ResponseEntity<?> ObtenerPalmares(@PathVariable int id) {
        Palmares palmares = this.palmaresService.ObtenerPalmares(id);
        return ResponseEntity.ok(palmares);
     }

     @PutMapping("/{id}") /*Actualizar/editar*/
    public ResponseEntity<?> ActualizarPalmares(@RequestBody @NonNull Palmares palmares, @PathVariable int id) {
        this.palmaresService.ActualizarPalmares(id, palmares);
        return ResponseEntity.ok("Palmares actualizado");
     }

     @DeleteMapping("/{id}")
    public ResponseEntity<String> EliminarPalmares(@PathVariable int id) {
        this.palmaresService.EliminarPalmares(id);
        return ResponseEntity.ok("¡El palmares ha sido eliminado con éxito!");
     }

     @GetMapping("/validad/{id}")
    public ResponseEntity<Boolean> validarPalmares(@PathVariable int id){
        boolean existe = this.palmaresService.palmaresExiste(id);
        return ResponseEntity.ok(existe);
     }
}
