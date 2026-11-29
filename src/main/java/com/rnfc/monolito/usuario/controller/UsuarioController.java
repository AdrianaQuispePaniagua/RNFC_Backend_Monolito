package com.rnfc.monolito.usuario.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.rnfc.monolito.usuario.DTO.LoginDTO.LoginRequestDTO;
import com.rnfc.monolito.usuario.DTO.LoginDTO.LoginResponseDTO;
import com.rnfc.monolito.usuario.model.Usuario;
import com.rnfc.monolito.usuario.service.JwtService;
import com.rnfc.monolito.usuario.service.UsuarioService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/usuarios")
public class UsuarioController {
    @Autowired
    private UsuarioService usuarioService;
    @Autowired
    private final AuthenticationManager authenticationManager;
    @Autowired
    private JwtService jwtService;

    UsuarioController(AuthenticationManager authenticationManager) {
        this.authenticationManager = authenticationManager;
    }

    @GetMapping
    @PreAuthorize("hasAnyAuthority('ROL_ADM')")
    public ResponseEntity<List<Usuario>> listarUsuarios() {
        return ResponseEntity.ok(this.usuarioService.ListaUsuario());
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('ROL_ADM')")
    public ResponseEntity<?> obtenerUsuarioPorId(@PathVariable Integer id) {
        return ResponseEntity.ok(this.usuarioService.obtenerUsuarioPorId(id));

    }

    @PostMapping
    public ResponseEntity<?> crearUsuario(@Valid @RequestBody Usuario usuario) {
        this.usuarioService.crearUsuario(usuario);
        return ResponseEntity.status(201).body("Usuario creado exitosamente.");
    }


    @PutMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('ROL_ADM','ROL_GESTOR','ROL_USUARIO','ROL_SOPORTE')")
    public ResponseEntity<?> editarUsuario(@Valid @PathVariable Integer id, @RequestBody Usuario usuario) {
        this.usuarioService.editarUsuario(id, usuario);
        return ResponseEntity.status(201).body("Usuario editado exitosamente.");
    }


    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('ROL_ADM')")
    public ResponseEntity<?> borrarUsuario(@PathVariable Integer id) {
        this.usuarioService.borrarUsuario(id);
        return ResponseEntity.ok("Usuario borrado exitosamente.");
    }

    @PutMapping("/{id}/estado")
    @PreAuthorize("hasAuthority('ROL_ADM')")
    public ResponseEntity<?> cambiarEstadoUsuario(@PathVariable Integer id, @RequestBody boolean nuevoEstado) {
        this.usuarioService.cambiarEstadoUsuario(id, nuevoEstado);
        return ResponseEntity.ok("Estado del usuario actualizado exitosamente.");
    }


    @PostMapping("/login")
    public ResponseEntity<LoginResponseDTO> login(@RequestBody LoginRequestDTO request) {

        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.email(),
                        request.password()));

        Usuario usuarioEncontrado = this.usuarioService.findByEmail(request.email());
        String token = jwtService.generarToken(usuarioEncontrado);
        return ResponseEntity.ok(new LoginResponseDTO(token, usuarioEncontrado));
    }
}


