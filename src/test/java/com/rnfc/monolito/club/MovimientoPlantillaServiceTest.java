package com.rnfc.monolito.club;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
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

import com.rnfc.monolito.club.model.MovimientoPlantilla;
import com.rnfc.monolito.club.repository.MovimientoPlantillaRepository;
import com.rnfc.monolito.club.service.MovimientoPlantillaService;
import com.rnfc.monolito.jugador.service.JugadorService;

@ExtendWith(MockitoExtension.class)
public class MovimientoPlantillaServiceTest {

    @Mock
    private MovimientoPlantillaRepository movimientoPlantillaRepository;

    @Mock
    private JugadorService jugadorService;

    @InjectMocks
    private MovimientoPlantillaService movimientoPlantillaService;

    private MovimientoPlantilla movimiento;

    @BeforeEach
    void setUp() {
        movimiento = new MovimientoPlantilla();
        movimiento.setId_movimiento(1);
        movimiento.setId_jugador(7);
    }

    @Test
    void obtenerLosMovimientosPlantilla_DeberiaRetornarLista() {
        when(movimientoPlantillaRepository.findAll()).thenReturn(Arrays.asList(movimiento));
        List<MovimientoPlantilla> resultado = movimientoPlantillaService.ObtenerLosMovimientosPlantilla();
        assertNotNull(resultado);
        assertEquals(1, resultado.size());
    }

    @Test
    void obtenerMovimientoPlantilla_CuandoExiste_DeberiaRetornarMovimiento() {
        when(movimientoPlantillaRepository.findById(1)).thenReturn(Optional.of(movimiento));
        MovimientoPlantilla resultado = movimientoPlantillaService.ObtenerMovimientoPlantilla(1);
        assertNotNull(resultado);
        assertEquals(7, resultado.getId_jugador());
    }

    @Test
    void agregarMovimientoPlantilla_CuandoJugadorExiste_DeberiaGuardar() {
        when(jugadorService.jugadorExiste(7)).thenReturn(true);

        movimientoPlantillaService.AgregarMovimientoPlantilla(movimiento);
        verify(movimientoPlantillaRepository, times(1)).save(movimiento);
    }

    @Test
    void agregarMovimientoPlantilla_CuandoJugadorNoExiste_DeberiaLanzarException() {
        when(jugadorService.jugadorExiste(7)).thenReturn(false);

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            movimientoPlantillaService.AgregarMovimientoPlantilla(movimiento);
        });
        assertEquals("Error: El jugador con ID 7 no existe en el sistema.", exception.getMessage());
        verify(movimientoPlantillaRepository, never()).save(any(MovimientoPlantilla.class));
    }

    @Test
    void eliminarMovimientoPlantilla_CuandoExiste_DeberiaEliminar() {
        when(movimientoPlantillaRepository.existsById(1)).thenReturn(true);
        movimientoPlantillaService.EliminarMovimientoPlantilla(1);
        verify(movimientoPlantillaRepository, times(1)).deleteById(1);
    }
}
