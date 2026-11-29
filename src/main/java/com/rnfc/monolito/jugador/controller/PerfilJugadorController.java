package com.rnfc.monolito.jugador.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.rnfc.monolito.jugador.service.PerfilJugadorService;

@RestController
@RequestMapping("/api/jugadores")
public class PerfilJugadorController {

    private final PerfilJugadorService perfilJugadorService;

    public PerfilJugadorController(PerfilJugadorService perfilJugadorService) {
        this.perfilJugadorService = perfilJugadorService;
    }

    // Foto (con autor y licencia), resumen, fuente y trayectoria del jugador
    @GetMapping("/{idJugador}/perfil")
    public ResponseEntity<PerfilJugadorService.PerfilConTrayectoria> obtenerPerfil(@PathVariable Integer idJugador) {
        return ResponseEntity.ok(perfilJugadorService.obtenerPerfil(idJugador));
    }
}
