package com.rnfc.monolito.usuario.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.rnfc.monolito.usuario.model.TipoUsuario;
import com.rnfc.monolito.usuario.service.TipoUsuarioService;

import jakarta.validation.Valid;



@RestController
@RequestMapping("/api/usuariotipo")
public class TipoUsuarioController {

    @Autowired
    private TipoUsuarioService tipoUsuarioService;

    @GetMapping
    public List<TipoUsuario> listarUsuarios (){
        return this.tipoUsuarioService.listarTipoUsuario();
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> obtenerUsuarioPorId (@PathVariable Integer id){
        return ResponseEntity.ok(this.tipoUsuarioService.obtenerTipoUsuarioPorId(id));
    }

    @PostMapping
    @PreAuthorize("hasAuthority('ROL_ADM')") // del nombre del tipo sale el rol del token
    public ResponseEntity<?> crearUsuario (@Valid @RequestBody TipoUsuario tipoUsuario){
       this.tipoUsuarioService.crearTipoUsuario(tipoUsuario);
       return ResponseEntity.status(201).body(tipoUsuario);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('ROL_ADM')") // del nombre del tipo sale el rol del token
    public ResponseEntity<?> editarUsuario (@Valid @PathVariable Integer id, @RequestBody  TipoUsuario tipoUsuario){
       this.tipoUsuarioService.editarTipoUsuario(tipoUsuario, id);
       return ResponseEntity.status(200).body("Tipo de usuario editado exitosamente.");
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('ROL_ADM')") // del nombre del tipo sale el rol del token
    public ResponseEntity<?> borrarUsuario (@PathVariable Integer id){
        this.tipoUsuarioService.borrarTipoUsuario(id);
        return ResponseEntity.ok("Tipo de usuario eliminado exitosamente.");
    }

}

