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

import com.rnfc.monolito.geo.model.Nacionalidad;
import com.rnfc.monolito.geo.service.NacionalidadService;

@RestController
@RequestMapping("/api/nacionalidades")
public class NacionalidadController {
    @Autowired
    private NacionalidadService nacionalidadService;

    @GetMapping /*Listar nacionalidades */
    public ResponseEntity<?> ObtenerNacionalidades() {
        List<Nacionalidad> nacionalidades = this.nacionalidadService.ObtenerNacionalidades();
        if (nacionalidades.isEmpty()) {
            return ResponseEntity.ok().body("No se encuentran nacionalidades registradas");
        }
        return ResponseEntity.ok(nacionalidades);
    }

    @PostMapping /*Agregar nacionalidades*/
    public ResponseEntity<?> AgregarNacionalidad (@RequestBody @NonNull Nacionalidad nacionalidad) {
       this.nacionalidadService.AgregarNacionalidad(nacionalidad);
       return ResponseEntity.ok("Nacionalidad guardada con éxito.");
    }

    @GetMapping("/{id}") /*Buscar nacionalidades */
    public ResponseEntity<?> ObtenerNacionalidad(@PathVariable int id) {
        Nacionalidad nacionalidad = this.nacionalidadService.ObtenerNacionalidad(id);
        return ResponseEntity.ok(nacionalidad);
    }

    @PutMapping("/{id}")/*Actualizar/editar nacionalidad */
    public ResponseEntity<?> ActualizarNacionalidad(@RequestBody @NonNull Nacionalidad nacionalidad, @PathVariable int id) {
        this.nacionalidadService.ActualizarNacionalidad(id, nacionalidad);
        return ResponseEntity.ok("Nacionalidad actualizada");
    }

    @DeleteMapping("/{id}") /*Eliminar */
    public ResponseEntity<?> EliminarNacionalidad(@PathVariable int id) {
        this.nacionalidadService.EliminarNacionalidad(id);
        return ResponseEntity.ok("La nacionalidad ha sido eliminada con exito!");
    }

    @GetMapping("/validar/{id}")
    public ResponseEntity<Boolean> validarNacionalidad(@PathVariable int id) {
        boolean existe = this.nacionalidadService.nacionalidadExiste(id);
        return ResponseEntity.ok(existe);
    }
}
