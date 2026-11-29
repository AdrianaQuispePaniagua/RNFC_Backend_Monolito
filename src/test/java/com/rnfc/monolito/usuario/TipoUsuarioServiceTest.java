package com.rnfc.monolito.usuario;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import com.rnfc.monolito.usuario.controller.TipoUsuarioController;
import com.rnfc.monolito.usuario.model.TipoUsuario;
import com.rnfc.monolito.usuario.service.TipoUsuarioService;

@ExtendWith(MockitoExtension.class)
public class TipoUsuarioServiceTest {

    @Mock
    private TipoUsuarioService tipoUsuarioService;

    @InjectMocks
    private TipoUsuarioController tipoUsuarioController;

    private TipoUsuario tipoAdmin;

    @BeforeEach
    void setUp() {
        tipoAdmin = new TipoUsuario();
        tipoAdmin.setIdTipoUsuario(1);
        tipoAdmin.setNombre("ROL_ADM");
    }


    @Test
    void listarUsuarios_DeberiaRetornarLista() {
        when(tipoUsuarioService.listarTipoUsuario()).thenReturn(Arrays.asList(tipoAdmin));

        List<TipoUsuario> resultado = tipoUsuarioController.listarUsuarios();

        assertNotNull(resultado);
        assertEquals(1, resultado.size());
        assertEquals("ROL_ADM", resultado.get(0).getNombre());
    }

    // --- Pruebas para obtenerUsuarioPorId ---

    @Test
    void obtenerUsuarioPorId_DeberiaRetornarResponseEntityConUsuario() {
        when(tipoUsuarioService.obtenerTipoUsuarioPorId(1)).thenReturn(tipoAdmin);

        ResponseEntity<?> response = tipoUsuarioController.obtenerUsuarioPorId(1);


        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(tipoAdmin, response.getBody());
    }

    // --- Pruebas para crearUsuario ---

    @Test
    void crearUsuario_DeberiaRetornarResponseEntity201() {
        doNothing().when(tipoUsuarioService).crearTipoUsuario(tipoAdmin);

        ResponseEntity<?> response = tipoUsuarioController.crearUsuario(tipoAdmin);

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertEquals(tipoAdmin, response.getBody());
        verify(tipoUsuarioService, times(1)).crearTipoUsuario(tipoAdmin);
    }

    // --- Pruebas para editarUsuario ---

    @Test
    void editarUsuario_DeberiaRetornarResponseEntity200() {

        doNothing().when(tipoUsuarioService).editarTipoUsuario(tipoAdmin, 1);

        ResponseEntity<?> response = tipoUsuarioController.editarUsuario(1, tipoAdmin);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals("Tipo de usuario editado exitosamente.", response.getBody());
        verify(tipoUsuarioService, times(1)).editarTipoUsuario(tipoAdmin, 1);
    }

    // --- Pruebas para borrarUsuario ---

    @Test
    void borrarUsuario_DeberiaRetornarResponseEntity200() {
        doNothing().when(tipoUsuarioService).borrarTipoUsuario(1);

        ResponseEntity<?> response = tipoUsuarioController.borrarUsuario(1);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals("Tipo de usuario eliminado exitosamente.", response.getBody());
        verify(tipoUsuarioService, times(1)).borrarTipoUsuario(1);
    }
}