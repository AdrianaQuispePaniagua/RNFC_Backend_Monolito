package com.rnfc.monolito.jugador.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.rnfc.monolito.jugador.service.JugadorService;
import com.rnfc.monolito.jugador.service.PerfilJugadorService;
import com.rnfc.monolito.jugador.service.PerfilJugadorService.DatosPerfil;
import com.rnfc.monolito.jugador.service.PerfilJugadorService.PerfilConTrayectoria;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/jugadores")
public class PerfilJugadorController {

    private final PerfilJugadorService perfilJugadorService;
    private final JugadorService jugadorService;

    public PerfilJugadorController(PerfilJugadorService perfilJugadorService, JugadorService jugadorService) {
        this.perfilJugadorService = perfilJugadorService;
        this.jugadorService = jugadorService;
    }

    // Foto (con autor y licencia), resumen, fuente y trayectoria del jugador
    @GetMapping("/{idJugador}/perfil")
    public ResponseEntity<PerfilConTrayectoria> obtenerPerfil(@PathVariable Integer idJugador) {
        return ResponseEntity.ok(perfilJugadorService.obtenerPerfil(idJugador));
    }

    // Crea o reemplaza el perfil y la trayectoria. Un gestor solo puede editar los jugadores que creó
    @PutMapping("/{idJugador}/perfil")
    @PreAuthorize("hasAnyAuthority('ROL_GESTOR', 'ROL_ADM')")
    public ResponseEntity<PerfilConTrayectoria> guardarPerfil(
            @PathVariable Integer idJugador,
            @Valid @RequestBody DatosPerfil datos,
            Authentication authentication) {
        jugadorService.verificarQuePuedeEditar(idJugador, authentication);
        return ResponseEntity.ok(perfilJugadorService.guardarPerfil(idJugador, datos));
    }
}
