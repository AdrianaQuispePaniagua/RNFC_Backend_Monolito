package com.rnfc.monolito.jugador.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.rnfc.monolito.jugador.model.Jugador;
import com.rnfc.monolito.jugador.service.JugadorService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/jugadores")
public class JugadorController {
    @Autowired
    private JugadorService jugadorService;

    @PostMapping
    @PreAuthorize("hasAnyAuthority('ROL_GESTOR', 'ROL_ADM')") 
    public ResponseEntity<?> guardarJugador(@Valid @RequestBody Jugador jugador, Authentication authentication) {
        String emailGestorActual = authentication.getName(); 
        jugador.setEmailCreador(emailGestorActual);

        this.jugadorService.guardarJugador(jugador);
        return ResponseEntity.status(HttpStatus.CREATED).body(jugador); 
    }

    @GetMapping
    @PreAuthorize("hasAnyAuthority('ROL_GESTOR', 'ROL_ADM')")
    public ResponseEntity<List<Jugador>> listarTodos(Authentication authentication) {
        String emailGestorActual = authentication.getName();
        boolean esAdmin = authentication.getAuthorities().stream()
                .anyMatch(rol -> rol.getAuthority().equals("ROL_ADM"));

        List<Jugador> lista;
        
        if (esAdmin) {
            lista = this.jugadorService.listarTodos(); 
        } else {
            lista = this.jugadorService.listarPorGestor(emailGestorActual);
        }
        return ResponseEntity.ok(lista);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Jugador> buscarPorId(@PathVariable Integer id) {
        Jugador jugador = this.jugadorService.buscarPorId(id);
        return ResponseEntity.ok(jugador);
    }

    @PutMapping("/{id}")
    public ResponseEntity<String> modificarJugador(@PathVariable Integer id, @Valid @RequestBody Jugador jugador) {
        this.jugadorService.modificarJugador(id, jugador);
        return ResponseEntity.ok("El jugador ha sido modificado con éxito!");
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<String> eliminarJugador(@PathVariable Integer id) {
        this.jugadorService.eliminarJugador(id);
        return ResponseEntity.ok("El jugador ha sido eliminado con éxito!");
    }

    @GetMapping("/validar/{id}") 
    public ResponseEntity<Boolean> validarJugador(@PathVariable int id) {
        boolean existe = this.jugadorService.jugadorExiste(id);
        return ResponseEntity.ok(existe);
    }

}
