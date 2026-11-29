package com.rnfc.monolito.usuario.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.rnfc.monolito.usuario.model.Usuario;
import com.rnfc.monolito.usuario.repository.TipoUsuarioRepository;
import com.rnfc.monolito.usuario.repository.UsuarioRepository;

@Service
public class UsuarioService {
    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private TipoUsuarioRepository tipoUsuarioRepository;
    @Autowired
    private PasswordEncoder passwordEncoder;

    public List<Usuario> ListaUsuario (){
        return this.usuarioRepository.findAll();
    }

    public Usuario obtenerUsuarioPorId(Integer id){
        return this.usuarioRepository.findById(id)
        .orElseThrow(() -> new IllegalArgumentException("Usuario no encontrado"));
    }

    public void crearUsuario(Usuario usuario){
        if (this.usuarioRepository.existsByEmail(usuario.getEmail())) {
            throw new IllegalStateException("Error: El usuario no se ha creado. El email ya está registrado.");
        }
        
        if (usuario.getIdTipoUsuario() == null || usuario.getIdTipoUsuario().getIdTipoUsuario() == null) {
            throw new IllegalArgumentException("Error: Debe proporcionar un idTipoUsuario.");
        }
            
        Integer idBuscado = usuario.getIdTipoUsuario().getIdTipoUsuario();

        usuario.setIdTipoUsuario(tipoUsuarioRepository.findById(idBuscado)
                .orElseThrow(
                    () -> new IllegalArgumentException("Error: El usuario no se ha creado. El tipo de usuario con ID " + idBuscado + " no es válido o no existe.")
                ));
        String passwordEncriptada = passwordEncoder.encode(usuario.getPassword());
        usuario.setPassword(passwordEncriptada);
        this.usuarioRepository.save(usuario);
            
    }

    
    public void editarUsuario (Integer idUsuario, Usuario usuario){

        Usuario usuarioExistente = this.usuarioRepository.findById(idUsuario)
        .orElseThrow(() -> new IllegalArgumentException("Usuario no encontrado"));

        if (usuario.getIdTipoUsuario() != null
                && usuario.getIdTipoUsuario().getIdTipoUsuario() != null) {
            Integer idBuscado = usuario.getIdTipoUsuario().getIdTipoUsuario();
            usuarioExistente.setIdTipoUsuario(tipoUsuarioRepository.findById(idBuscado)
                    .orElseThrow(
                        () -> new IllegalArgumentException("Error: El usuario no se ha editado. El tipo de usuario con ID " + idBuscado + " no es válido o no existe.")
                    ));
        }

        usuarioExistente.setPrimerNombre(usuario.getPrimerNombre());
        usuarioExistente.setSegundoNombre(usuario.getSegundoNombre());
        usuarioExistente.setPrimerApellido(usuario.getPrimerApellido());
        usuarioExistente.setSegundoApellido(usuario.getSegundoApellido());
        usuarioExistente.setEmail(usuario.getEmail());

        String nuevaPassword = usuario.getPassword();
        if (nuevaPassword != null && !nuevaPassword.isBlank()) {
            usuarioExistente.setPassword(passwordEncoder.encode(nuevaPassword));
        }

        this.usuarioRepository.save(usuarioExistente);
        
    }

    public Usuario findByEmail(String email) {
        return this.usuarioRepository.findByEmail(email);
    }

    public void borrarUsuario (Integer id){
        
     Usuario usuario = this.usuarioRepository.findById(id)
        .orElseThrow(() -> new IllegalArgumentException("Usuario no encontrado"));

        this.usuarioRepository.delete(usuario);
    }

    public void cambiarEstadoUsuario(Integer idUsuario, boolean nuevoEstado) {
        Usuario usuarioExistente = this.usuarioRepository.findById(idUsuario)
                .orElseThrow(() -> new IllegalArgumentException("Usuario no encontrado"));

        usuarioExistente.setEstado(nuevoEstado);
        this.usuarioRepository.save(usuarioExistente);
    }

}

