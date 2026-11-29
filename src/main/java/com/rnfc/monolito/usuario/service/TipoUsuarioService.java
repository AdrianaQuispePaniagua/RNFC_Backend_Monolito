package com.rnfc.monolito.usuario.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.rnfc.monolito.usuario.model.TipoUsuario;
import com.rnfc.monolito.usuario.repository.TipoUsuarioRepository;

@Service
public class TipoUsuarioService {

    @Autowired
    private TipoUsuarioRepository tipoUsuarioRepository;

    public List<TipoUsuario> listarTipoUsuario (){
        return this.tipoUsuarioRepository.findAll();
    
    }

    public TipoUsuario obtenerTipoUsuarioPorId(Integer id){
        return this.tipoUsuarioRepository.findById(id).orElseThrow(() 
        -> new IllegalArgumentException("Tipo de usuario no encontrado"));
    }

    public void crearTipoUsuario(TipoUsuario tipoUsuario){


        if (this.tipoUsuarioRepository.existsByNombre(tipoUsuario.getNombre())) {
            throw new IllegalStateException("Error: El tipo de usuario no se ha creado. El nombre ya existe.");
        }

        this.tipoUsuarioRepository.save(tipoUsuario);
    }

    public void editarTipoUsuario (TipoUsuario tipoUsuario, int id){

        TipoUsuario tipoUsuarioExistente =
        this.tipoUsuarioRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Error: El tipo de usuario no se ha editado. El ID no existe."));

        tipoUsuarioExistente.setNombre(tipoUsuario.getNombre());
        this.tipoUsuarioRepository.save(tipoUsuarioExistente);
    }

    public void borrarTipoUsuario (Integer id){
        TipoUsuario tipoUsuario = this.tipoUsuarioRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Error: El tipo de usuario no se ha eliminado. El ID no existe."));
        this.tipoUsuarioRepository.delete(tipoUsuario);
    }


}

