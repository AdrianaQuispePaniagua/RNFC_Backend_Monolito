package com.rnfc.monolito.agencia;

import static org.junit.jupiter.api.Assertions.assertEquals;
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

import com.rnfc.monolito.agencia.model.Contrato;
import com.rnfc.monolito.agencia.repository.ContratoRepository;
import com.rnfc.monolito.agencia.service.ContratoService;
import com.rnfc.monolito.club.service.ClubService;
import com.rnfc.monolito.jugador.service.JugadorService;

@ExtendWith(MockitoExtension.class)
public class ContratoServiceTest {

    @Mock
    private ContratoRepository contratoRepository;

    @Mock
    private JugadorService jugadorService;

    @Mock
    private ClubService clubService;

    @InjectMocks
    private ContratoService contratoService;

    private Contrato contrato;

    @BeforeEach
    void setUp() {
        contrato = new Contrato();
        contrato.setIdContrato(1);
        contrato.setIdJugador(100);
        contrato.setIdClub(200);
    }

    @Test
    void listarContratos_DeberiaRetornarLista() {
        when(contratoRepository.findAll()).thenReturn(Arrays.asList(contrato));
        List<Contrato> resultado = contratoService.listarContratos();
        assertEquals(1, resultado.size());
    }

    @Test
    void crearContrato_CuandoTodoEsValido_DeberiaGuardar() {
        when(contratoRepository.existsByIdJugador(100)).thenReturn(false);
        when(jugadorService.jugadorExiste(100)).thenReturn(true);
        when(clubService.clubExiste(200)).thenReturn(true);

        contratoService.crearContrato(contrato);

        verify(contratoRepository, times(1)).save(contrato);
    }

    @Test
    void crearContrato_CuandoJugadorYaTieneContrato_DeberiaLanzarException() {
        when(contratoRepository.existsByIdJugador(100)).thenReturn(true);

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            contratoService.crearContrato(contrato);
        });
        assertEquals("Error: El Jugador ya tiene un contrato activo.", exception.getMessage());
        verify(contratoRepository, never()).save(any());
    }

    @Test
    void crearContrato_CuandoJugadorNoValido_DeberiaLanzarException() {
        when(contratoRepository.existsByIdJugador(100)).thenReturn(false);
        when(jugadorService.jugadorExiste(100)).thenReturn(false);

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            contratoService.crearContrato(contrato);
        });
        assertEquals("El idJugador no es válido.", exception.getMessage());
        verify(contratoRepository, never()).save(any());
    }

    @Test
    void crearContrato_CuandoClubNoValido_DeberiaLanzarException() {
        when(contratoRepository.existsByIdJugador(100)).thenReturn(false);
        when(jugadorService.jugadorExiste(100)).thenReturn(true);
        when(clubService.clubExiste(200)).thenReturn(false);

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            contratoService.crearContrato(contrato);
        });
        assertEquals("El idClub no es válido.", exception.getMessage());
        verify(contratoRepository, never()).save(any());
    }

    @Test
    void obtenerContratoPorId_Existe_DeberiaRetornar() {
        when(contratoRepository.findById(1)).thenReturn(Optional.of(contrato));
        Contrato resultado = contratoService.obtenerContratoPorId(1);
        assertEquals(100, resultado.getIdJugador());
    }

    @Test
    void actualizarContrato_Existe_DeberiaGuardar() {
        when(contratoRepository.existsById(1)).thenReturn(true);
        contratoService.actualizarContrato(1, contrato);
        verify(contratoRepository, times(1)).save(contrato);
    }

    @Test
    void eliminarContrato_Existe_DeberiaEliminar() {
        when(contratoRepository.findById(1)).thenReturn(Optional.of(contrato));
        contratoService.eliminarContrato(1);
        verify(contratoRepository, times(1)).deleteById(1);
    }
}
