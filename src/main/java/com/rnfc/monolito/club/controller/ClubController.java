package com.rnfc.monolito.club.controller;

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

import com.rnfc.monolito.club.model.Club;
import com.rnfc.monolito.club.service.ClubService;

import io.micrometer.common.lang.NonNull;

@RestController
@RequestMapping("/api/clubs")
public class ClubController {
    @Autowired
    private ClubService clubService;

    @GetMapping
    public ResponseEntity<?> ObtenerClubes() {
        List<Club> clubes =  this.clubService.ObtenerClubes();
        if (clubes.isEmpty()) {
            return ResponseEntity.ok().body("No se encuentran clubs registrados");
        }
        return ResponseEntity.ok(clubes);
    }

    @GetMapping("/{id}") /*Buscar Club */
    public ResponseEntity<?> ObtenerClub(@PathVariable int id) {
        Club club = this.clubService.ObtenerClub(id);
        return ResponseEntity.ok(club);
    }

    @DeleteMapping("/{id}") /*Eliminar Club */
    public ResponseEntity<String> EliminarClub(@PathVariable int id) {
        this.clubService.EliminarClub(id);
        return ResponseEntity.ok("El club ha sido eliminado con exito!");
    }

    @PostMapping  /*Agregar Club */
    public ResponseEntity<String> AgregarClub(@RequestBody @NonNull Club club) {
        this.clubService.AgregarClub(club);
        return ResponseEntity.ok("Club guardado con éxito.");
    }

    @PutMapping("/{id}") /*Actualizar club */
    public ResponseEntity<?> ActualizarClub(@RequestBody @NonNull Club club, @PathVariable int id) {
        this.clubService.ActualizarClub(id, club);
        return ResponseEntity.ok("Club actualizado");
    }

    @GetMapping("/validar/{id}")
    public ResponseEntity<Boolean> validarClub(@PathVariable int id) {
        boolean existe = this.clubService.clubExiste(id);
        return ResponseEntity.ok(existe);
    }
}
