package com.rnfc.monolito.usuario.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import com.rnfc.monolito.usuario.DTO.LoginDTO.LoginRequestDTO;
import com.rnfc.monolito.usuario.DTO.LoginDTO.LoginResponseDTO;
import com.rnfc.monolito.usuario.DTO.UsuarioEditadoDTO;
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

    // Datos de quien inició sesión (cualquier rol)
    @GetMapping("/me")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<Usuario> obtenerUsuarioActual(Authentication authentication) {
        return ResponseEntity.ok(this.usuarioService.obtenerPorEmail(authentication.getName()));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('ROL_ADM')")
    public ResponseEntity<?> obtenerUsuarioPorId(@PathVariable Integer id) {
        return ResponseEntity.ok(this.usuarioService.obtenerUsuarioPorId(id));

    }

    // Ruta pública para registrarse: sin sesión de administrador, la cuenta queda como usuario común
    @PostMapping
    public ResponseEntity<Usuario> crearUsuario(@Valid @RequestBody Usuario usuario, Authentication authentication) {
        Usuario creado = esAdmin(authentication)
                ? this.usuarioService.crearUsuario(usuario)
                : this.usuarioService.registrarUsuario(usuario);
        return ResponseEntity.status(HttpStatus.CREATED).body(creado);
    }

    // Cada usuario edita su propia cuenta; el administrador, cualquiera (y es el único que cambia roles)
    @PutMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('ROL_ADM','ROL_GESTOR','ROL_USUARIO','ROL_SOPORTE')")
    public ResponseEntity<UsuarioEditadoDTO> editarUsuario(
            @PathVariable Integer id, @RequestBody Usuario usuario, Authentication authentication) {
        boolean esAdmin = esAdmin(authentication);
        boolean esPropio = esPropio(id, authentication);
        if (!esAdmin && !esPropio) {
            throw new AccessDeniedException("Solo puedes editar tu propia cuenta.");
        }
        Usuario editado = this.usuarioService.editarUsuario(id, usuario, esAdmin);
        // El token anterior lleva el correo y el rol de antes
        String token = esPropio ? jwtService.generarToken(editado) : null;
        return ResponseEntity.ok(new UsuarioEditadoDTO(editado, token));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('ROL_ADM')")
    public ResponseEntity<?> borrarUsuario(@PathVariable Integer id, Authentication authentication) {
        if (esPropio(id, authentication)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "No puedes eliminar tu propia cuenta.");
        }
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

    private static boolean esAdmin(Authentication authentication) {
        return authentication != null
                && !(authentication instanceof AnonymousAuthenticationToken)
                && authentication.getAuthorities().stream().anyMatch(rol -> "ROL_ADM".equals(rol.getAuthority()));
    }

    private boolean esPropio(Integer id, Authentication authentication) {
        return this.usuarioService.obtenerUsuarioPorId(id).getEmail().equalsIgnoreCase(authentication.getName());
    }
}
