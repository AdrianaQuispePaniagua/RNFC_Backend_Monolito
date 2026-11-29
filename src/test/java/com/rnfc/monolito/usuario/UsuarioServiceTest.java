package com.rnfc.monolito.usuario;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.mockito.ArgumentMatchers.any;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.rnfc.monolito.usuario.model.TipoUsuario;
import com.rnfc.monolito.usuario.model.Usuario;
import com.rnfc.monolito.usuario.repository.TipoUsuarioRepository;
import com.rnfc.monolito.usuario.repository.UsuarioRepository;
import com.rnfc.monolito.usuario.service.UsuarioService;

@ExtendWith(MockitoExtension.class)
public class UsuarioServiceTest {

    @Mock
    private UsuarioRepository usuarioRepository;

    @Mock
    private TipoUsuarioRepository tipoUsuarioRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UsuarioService usuarioService;

    private Usuario max;
    private TipoUsuario tipoAdmin;

    @BeforeEach
    void setUp() {
        tipoAdmin = new TipoUsuario();
        tipoAdmin.setIdTipoUsuario(1);
        tipoAdmin.setNombre("ROL_ADM");

        max = new Usuario();
        max.setIdUsuario(1);
        max.setPrimerNombre("Maximiliano");
        max.setPrimerApellido("Chandía");
        max.setEmail("m.chandia@duoc.cl");
        max.setPassword("secreta123");
        max.setIdTipoUsuario(tipoAdmin);
        max.setEstado(true);
    }

    @Test
    void crearUsuario_CuandoTodoEsValido_DeberiaGuardar() {
        when(usuarioRepository.existsByEmail(max.getEmail())).thenReturn(false);
        when(tipoUsuarioRepository.findById(1)).thenReturn(Optional.of(tipoAdmin));
        when(passwordEncoder.encode("secreta123")).thenReturn("passwordEncriptada123");

        usuarioService.crearUsuario(max);

        verify(usuarioRepository, times(1)).save(max);
        assertEquals("passwordEncriptada123", max.getPassword()); 
    }


    @Test
    void ListaUsuario_DeberiaRetornarLista() {
        when(usuarioRepository.findAll()).thenReturn(Arrays.asList(max));
        List<Usuario> resultado = usuarioService.ListaUsuario();
        assertNotNull(resultado);
        assertEquals(1, resultado.size());
    }


    @Test
    void obtenerUsuarioPorId_CuandoExiste_DeberiaRetornarUsuario() {
        when(usuarioRepository.findById(1)).thenReturn(Optional.of(max));
        Usuario resultado = usuarioService.obtenerUsuarioPorId(1);
        assertNotNull(resultado);
        assertEquals("m.chandia@duoc.cl", resultado.getEmail());
    }

    @Test
    void obtenerUsuarioPorId_CuandoNoExiste_DeberiaLanzarException() {
        when(usuarioRepository.findById(99)).thenReturn(Optional.empty());
        assertThrows(IllegalArgumentException.class, () -> {
            usuarioService.obtenerUsuarioPorId(99);
        });
    }

    

    @Test
    void editarUsuario_CuandoExiste_DeberiaGuardarCambios() {
        when(usuarioRepository.findById(1)).thenReturn(Optional.of(max));
        when(tipoUsuarioRepository.findById(1)).thenReturn(Optional.of(tipoAdmin));
        
        Usuario datosNuevos = new Usuario();
        datosNuevos.setPrimerNombre("Max");
        datosNuevos.setEmail("nuevo@duoc.cl");
        datosNuevos.setIdTipoUsuario(tipoAdmin); 

        usuarioService.editarUsuario(1, datosNuevos);

        verify(usuarioRepository, times(1)).save(max);
    }



    @Test
    void borrarUsuario_CuandoExiste_DeberiaEliminar() {
        when(usuarioRepository.findById(1)).thenReturn(Optional.of(max));

        usuarioService.borrarUsuario(1);

        verify(usuarioRepository, times(1)).delete(max);
    }

    @Test
    void borrarUsuario_CuandoNoExiste_DeberiaLanzarException() {
        when(usuarioRepository.findById(99)).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class, () -> usuarioService.borrarUsuario(99));
        verify(usuarioRepository, never()).delete(any(Usuario.class));
    }


    @Test
    void findByEmail_CuandoExiste_DeberiaRetornarUsuario() {
        when(usuarioRepository.findByEmail("m.chandia@duoc.cl")).thenReturn(max);
        Usuario resultado = usuarioService.findByEmail("m.chandia@duoc.cl");
        assertNotNull(resultado);
        assertEquals(1, resultado.getIdUsuario());
    }
}