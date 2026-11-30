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
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.server.ResponseStatusException;

import com.rnfc.monolito.jugador.repository.JugadorRepository;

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

    @Mock
    private JugadorRepository jugadorRepository;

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
    void editarUsuario_CuandoExiste_DeberiaGuardarCambiosYMoverSusJugadores() {
        when(usuarioRepository.findById(1)).thenReturn(Optional.of(max));
        when(usuarioRepository.existsByEmail("nuevo@duoc.cl")).thenReturn(false);
        when(usuarioRepository.save(max)).thenReturn(max);

        Usuario datosNuevos = new Usuario();
        datosNuevos.setPrimerNombre("Max");
        datosNuevos.setPrimerApellido("Chandía");
        datosNuevos.setEmail(" Nuevo@duoc.cl ");
        datosNuevos.setIdTipoUsuario(tipoAdmin);

        Usuario editado = usuarioService.editarUsuario(1, datosNuevos, false);

        assertEquals("Max", editado.getPrimerNombre());
        assertEquals("nuevo@duoc.cl", editado.getEmail());
        // Los jugadores que creó siguen siendo suyos con el correo nuevo
        verify(jugadorRepository).actualizarEmailCreador("m.chandia@duoc.cl", "nuevo@duoc.cl");
    }

    @Test
    void editarUsuario_SinSerAdmin_NoPuedeCambiarElRol() {
        TipoUsuario comun = new TipoUsuario();
        comun.setIdTipoUsuario(3);
        max.setIdTipoUsuario(comun);
        when(usuarioRepository.findById(1)).thenReturn(Optional.of(max));

        Usuario datosNuevos = new Usuario();
        datosNuevos.setPrimerNombre("Max");
        datosNuevos.setPrimerApellido("Chandía");
        datosNuevos.setEmail("m.chandia@duoc.cl");
        datosNuevos.setIdTipoUsuario(tipoAdmin);

        ResponseStatusException error = assertThrows(ResponseStatusException.class,
                () -> usuarioService.editarUsuario(1, datosNuevos, false));
        assertEquals(HttpStatus.FORBIDDEN, error.getStatusCode());
        verify(usuarioRepository, never()).save(any(Usuario.class));
    }

    @Test
    void editarUsuario_ConCorreoDeOtro_DeberiaResponderConflicto() {
        when(usuarioRepository.findById(1)).thenReturn(Optional.of(max));
        when(usuarioRepository.existsByEmail("otro@duoc.cl")).thenReturn(true);

        Usuario datosNuevos = new Usuario();
        datosNuevos.setPrimerNombre("Max");
        datosNuevos.setPrimerApellido("Chandía");
        datosNuevos.setEmail("otro@duoc.cl");

        ResponseStatusException error = assertThrows(ResponseStatusException.class,
                () -> usuarioService.editarUsuario(1, datosNuevos, true));
        assertEquals(HttpStatus.CONFLICT, error.getStatusCode());
    }

    @Test
    void registrarUsuario_SiempreQuedaComoUsuarioComun() {
        TipoUsuario comun = new TipoUsuario();
        comun.setIdTipoUsuario(3);
        comun.setNombre(UsuarioService.TIPO_USUARIO_COMUN);
        when(tipoUsuarioRepository.findAll()).thenReturn(List.of(tipoAdmin, comun));
        when(usuarioRepository.existsByEmail("m.chandia@duoc.cl")).thenReturn(false);
        when(passwordEncoder.encode("secreta123")).thenReturn("hash");

        // Aunque pida ser administrador
        usuarioService.registrarUsuario(max);

        assertEquals(comun, max.getIdTipoUsuario());
        verify(usuarioRepository).save(max);
    }

    @Test
    void crearUsuario_ConContrasenaCorta_DeberiaRechazarla() {
        max.setPassword("corta");
        when(tipoUsuarioRepository.findById(1)).thenReturn(Optional.of(tipoAdmin));
        when(usuarioRepository.existsByEmail("m.chandia@duoc.cl")).thenReturn(false);

        ResponseStatusException error = assertThrows(ResponseStatusException.class,
                () -> usuarioService.crearUsuario(max));
        assertEquals(HttpStatus.BAD_REQUEST, error.getStatusCode());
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