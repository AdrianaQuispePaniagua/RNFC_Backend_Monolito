package com.rnfc.monolito.estadisticajugador;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doNothing;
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

import com.rnfc.monolito.estadisticajugador.model.EstadisticaJugador;
import com.rnfc.monolito.estadisticajugador.repository.EstadisticaJugadorRepository;
import com.rnfc.monolito.estadisticajugador.service.EstadisticaJugadorService;
import com.rnfc.monolito.jugador.service.JugadorService;

@ExtendWith(MockitoExtension.class)
public class EstadisticaJugadorServiceTest {

    @Mock
    private EstadisticaJugadorRepository estadisticaJugadorRepository;

    @Mock
    private JugadorService jugadorService;

    @InjectMocks
    private EstadisticaJugadorService estadisticaJugadorService;

    private EstadisticaJugador estadisticaMock;

    @BeforeEach
    void setUp() {
        estadisticaMock = new EstadisticaJugador();
        estadisticaMock.setIdEstadistica(1);
        estadisticaMock.setIdJugador(100);
    }

    @Test
    void guardarEstadistica_ConJugadorValido_DeberiaGuardarYRetornar() {
        when(jugadorService.jugadorExiste(100)).thenReturn(true);
        when(estadisticaJugadorRepository.save(any(EstadisticaJugador.class))).thenReturn(estadisticaMock);

        EstadisticaJugador resultado = estadisticaJugadorService.guardarEstadistica(estadisticaMock);

        assertNotNull(resultado);
        assertEquals(100, resultado.getIdJugador());
        verify(jugadorService, times(1)).jugadorExiste(100);
        verify(estadisticaJugadorRepository, times(1)).save(estadisticaMock);
    }

    @Test
    void guardarEstadistica_CuandoJugadorNoExiste_DeberiaLanzarIllegalArgumentException() {
        when(jugadorService.jugadorExiste(100)).thenReturn(false);

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            estadisticaJugadorService.guardarEstadistica(estadisticaMock);
        });

        assertEquals("Error: El jugador con ID 100 no existe en el sistema de jugadores.", exception.getMessage());
        verify(estadisticaJugadorRepository, never()).save(any(EstadisticaJugador.class));
    }

    @Test
    void listarTodos_DeberiaRetornarLista() {
        when(estadisticaJugadorRepository.findAll()).thenReturn(Arrays.asList(estadisticaMock));

        List<EstadisticaJugador> resultado = estadisticaJugadorService.listarTodos();

        assertNotNull(resultado);
        assertEquals(1, resultado.size());
        verify(estadisticaJugadorRepository, times(1)).findAll();
    }

    @Test
    void buscarPorId_CuandoExiste_DeberiaRetornarEstadistica() {
        when(estadisticaJugadorRepository.findById(1)).thenReturn(Optional.of(estadisticaMock));

        EstadisticaJugador resultado = estadisticaJugadorService.buscarPorId(1);

        assertNotNull(resultado);
        assertEquals(1, resultado.getIdEstadistica());
    }

    @Test
    void buscarPorId_CuandoNoExiste_DeberiaLanzarIllegalArgumentException() {
        when(estadisticaJugadorRepository.findById(1)).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class, () -> {
            estadisticaJugadorService.buscarPorId(1);
        });
    }

    @Test
    void modificarEstadistica_CuandoTodoEsCorrecto_DeberiaRetornarEstadisticaActualizada() {
        when(estadisticaJugadorRepository.existsById(1)).thenReturn(true);
        when(jugadorService.jugadorExiste(100)).thenReturn(true);
        when(estadisticaJugadorRepository.save(any(EstadisticaJugador.class))).thenReturn(estadisticaMock);

        EstadisticaJugador resultado = estadisticaJugadorService.modificarEstadistica(1, estadisticaMock);

        assertNotNull(resultado);
        assertEquals(1, resultado.getIdEstadistica());
        verify(estadisticaJugadorRepository, times(1)).save(estadisticaMock);
    }

    @Test
    void modificarEstadistica_CuandoEstadisticaNoExiste_DeberiaLanzarIllegalArgumentException() {
        when(estadisticaJugadorRepository.existsById(1)).thenReturn(false);

        assertThrows(IllegalArgumentException.class, () -> {
            estadisticaJugadorService.modificarEstadistica(1, estadisticaMock);
        });
    }

    @Test
    void eliminarEstadistica_CuandoExiste_DeberiaEliminar() {
        when(estadisticaJugadorRepository.existsById(1)).thenReturn(true);
        doNothing().when(estadisticaJugadorRepository).deleteById(1);

        estadisticaJugadorService.eliminarEstadistica(1);

        verify(estadisticaJugadorRepository, times(1)).deleteById(1);
    }

    @Test
    void eliminarEstadistica_CuandoNoExiste_DeberiaLanzarIllegalArgumentException() {
        when(estadisticaJugadorRepository.existsById(1)).thenReturn(false);

        assertThrows(IllegalArgumentException.class, () -> {
            estadisticaJugadorService.eliminarEstadistica(1);
        });

        verify(estadisticaJugadorRepository, times(0)).deleteById(1);
    }

    @Test
    void estadisticaExiste_DeberiaRetornarTrue() {
        when(estadisticaJugadorRepository.existsById(1)).thenReturn(true);

        boolean existe = estadisticaJugadorService.estadisticaExiste(1);

        assertTrue(existe);
    }
}
