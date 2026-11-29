package com.rnfc.monolito.partido;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.rnfc.monolito.jugador.service.JugadorService;
import com.rnfc.monolito.partido.model.IncidenciaPartido;
import com.rnfc.monolito.partido.model.Partido;
import com.rnfc.monolito.partido.model.TipoIncidencia;
import com.rnfc.monolito.partido.repository.IncidenciaRepository;
import com.rnfc.monolito.partido.service.IncidenciaService;

@ExtendWith(MockitoExtension.class)
public class IncidenciaServiceTest {
    @Mock
    private IncidenciaRepository incidenciaRepository;

    @Mock
    private JugadorService jugadorService;

    @InjectMocks
    private IncidenciaService incidenciaService;

    private IncidenciaPartido incidencia;
    private Partido partido;
    private TipoIncidencia tipoIncidencia;

    @BeforeEach
    void setUp() {
        partido = new Partido();
        partido.setIdPartido(100);

        tipoIncidencia = new TipoIncidencia();
        tipoIncidencia.setIdTipoIncidencia(2);

        incidencia = new IncidenciaPartido();
        incidencia.setIdIncidencia(1);
        incidencia.setPartido(partido);
        incidencia.setIdJugador(9);
        incidencia.setMinuto(45);
        incidencia.setTipoIncidencia(tipoIncidencia);
    }

    @Test
    void guardarIncidencia_CuandoTodoEsValido_DeberiaGuardar() {
        when(incidenciaRepository.existsByPartido_IdPartidoAndIdJugadorAndMinutoAndTipoIncidencia_IdTipoIncidencia(100, 9, 45, 2))
                .thenReturn(false);
        when(jugadorService.jugadorExiste(9)).thenReturn(true);

        incidenciaService.guardarIncidencia(incidencia);

        verify(incidenciaRepository, times(1)).save(incidencia);
    }

    @Test
    void guardarIncidencia_CuandoYaExisteMismoMinutoYJugador_DeberiaLanzarIllegalArgumentException() {
        when(incidenciaRepository.existsByPartido_IdPartidoAndIdJugadorAndMinutoAndTipoIncidencia_IdTipoIncidencia(100, 9, 45, 2))
                .thenReturn(true);

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            incidenciaService.guardarIncidencia(incidencia);
        });

        assertEquals("Error: Esta incidencia ya fue registrada para este jugador en este minuto.", exception.getMessage());
        verify(incidenciaRepository, never()).save(any(IncidenciaPartido.class));
    }

    @Test
    void guardarIncidencia_CuandoJugadorNoExiste_DeberiaLanzarIllegalArgumentException() {
        when(incidenciaRepository.existsByPartido_IdPartidoAndIdJugadorAndMinutoAndTipoIncidencia_IdTipoIncidencia(100, 9, 45, 2))
                .thenReturn(false);
        when(jugadorService.jugadorExiste(9)).thenReturn(false);

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            incidenciaService.guardarIncidencia(incidencia);
        });

        assertEquals("Error: El jugador con ID 9 no existe en el registro nacional.", exception.getMessage());
        verify(incidenciaRepository, never()).save(any(IncidenciaPartido.class));
    }

    @Test
    void listarTodos_DeberiaRetornarListaCompleta() {
        when(incidenciaRepository.findAll()).thenReturn(Arrays.asList(incidencia));

        List<IncidenciaPartido> resultado = incidenciaService.listarTodos();

        assertNotNull(resultado);
        assertEquals(1, resultado.size());
    }

    @Test
    void buscarPorId_CuandoExiste_DeberiaRetornarIncidencia() {
        when(incidenciaRepository.findById(1)).thenReturn(Optional.of(incidencia));

        IncidenciaPartido resultado = incidenciaService.buscarPorId(1);

        assertNotNull(resultado);
        assertEquals(45, resultado.getMinuto());
    }

    @Test
    void buscarPorId_CuandoNoExiste_DeberiaLanzarIllegalArgumentException() {
        when(incidenciaRepository.findById(99)).thenReturn(Optional.empty());

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            incidenciaService.buscarPorId(99);
        });

        assertEquals("La incidencia con ID 99 no existe", exception.getMessage());
    }

    @Test
    void listarPorPartido_DeberiaFiltrarCorrectamente() {
        when(incidenciaRepository.findByPartido_IdPartido(100)).thenReturn(Arrays.asList(incidencia));

        List<IncidenciaPartido> resultado = incidenciaService.listarPorPartido(100);

        assertNotNull(resultado);
        assertEquals(1, resultado.size());
        verify(incidenciaRepository, times(1)).findByPartido_IdPartido(100);
    }

    @Test
    void listarPorJugador_DeberiaFiltrarCorrectamente() {
        when(incidenciaRepository.findByIdJugador(9)).thenReturn(Arrays.asList(incidencia));

        List<IncidenciaPartido> resultado = incidenciaService.listarPorJugador(9);

        assertNotNull(resultado);
        assertEquals(1, resultado.size());
        verify(incidenciaRepository, times(1)).findByIdJugador(9);
    }

    @Test
    void modificarIncidencia_CuandoTodoEsValido_DeberiaGuardarCambios() {
        when(incidenciaRepository.existsById(1)).thenReturn(true);
        when(jugadorService.jugadorExiste(9)).thenReturn(true);

        incidenciaService.modificarIncidencia(1, incidencia);

        verify(incidenciaRepository, times(1)).save(incidencia);
        assertEquals(1, incidencia.getIdIncidencia());
    }

    @Test
    void modificarIncidencia_CuandoIdNoExiste_DeberiaLanzarIllegalArgumentException() {
        when(incidenciaRepository.existsById(99)).thenReturn(false);

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            incidenciaService.modificarIncidencia(99, incidencia);
        });

        assertEquals("Error: La incidencia con ID 99 no existe.", exception.getMessage());
        verify(incidenciaRepository, never()).save(any(IncidenciaPartido.class));
    }

    @Test
    void eliminarIncidencia_CuandoExiste_DeberiaEliminar() {
        when(incidenciaRepository.existsById(1)).thenReturn(true);

        incidenciaService.eliminarIncidencia(1);

        verify(incidenciaRepository, times(1)).deleteById(1);
    }

    @Test
    void eliminarIncidencia_CuandoNoExiste_DeberiaLanzarIllegalArgumentException() {
        when(incidenciaRepository.existsById(99)).thenReturn(false);

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            incidenciaService.eliminarIncidencia(99);
        });

        assertEquals("Error: La incidencia con el ID 99 no existe.", exception.getMessage());
        verify(incidenciaRepository, never()).deleteById(anyInt());
    }
}
