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

import com.rnfc.monolito.club.service.ClubService;
import com.rnfc.monolito.competicion.service.CompeticionService;
import com.rnfc.monolito.partido.model.Partido;
import com.rnfc.monolito.partido.repository.PartidoRepository;
import com.rnfc.monolito.partido.service.PartidoService;

@ExtendWith(MockitoExtension.class)
public class PartidoServiceTest {
    @Mock
    private PartidoRepository partidoRepository;

    @Mock
    private CompeticionService competicionService;

    @Mock
    private ClubService clubService;

    @InjectMocks
    private PartidoService partidoService;

    private Partido partido;

    @BeforeEach
    void setUp() {
        partido = new Partido();
        partido.setIdPartido(10);
        partido.setIdClubLocal(1);
        partido.setIdClubVisitante(2);
        partido.setJornada(1);
        partido.setIdCompeticion(5);
    }

    @Test
    void guardarPartido_CuandoTodoEsValido_DeberiaGuardar() {
        when(partidoRepository.existsByIdClubLocalAndIdClubVisitanteAndJornada(1, 2, 1)).thenReturn(false);
        when(competicionService.competicionExiste(5)).thenReturn(true);
        when(clubService.clubExiste(1)).thenReturn(true);
        when(clubService.clubExiste(2)).thenReturn(true);

        partidoService.guardarPartido(partido);

        verify(partidoRepository, times(1)).save(partido);
    }

    @Test
    void guardarPartido_CuandoClubLocalYVisitanteSonIguales_DeberiaLanzarIllegalArgumentException() {
        partido.setIdClubVisitante(1);

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            partidoService.guardarPartido(partido);
        });

        assertEquals("Error: El club local y visitante no pueden ser el mismo.", exception.getMessage());
        verify(partidoRepository, never()).save(any(Partido.class));
    }

    @Test
    void guardarPartido_CuandoPartidoYaExisteEnMismaJornada_DeberiaLanzarIllegalArgumentException() {
        when(partidoRepository.existsByIdClubLocalAndIdClubVisitanteAndJornada(1, 2, 1)).thenReturn(true);

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            partidoService.guardarPartido(partido);
        });

        assertEquals("Error: Este partido ya fue registrado en esta jornada.", exception.getMessage());
        verify(partidoRepository, never()).save(any(Partido.class));
    }

    @Test
    void guardarPartido_CuandoCompeticionNoExiste_DeberiaLanzarIllegalArgumentException() {
        when(partidoRepository.existsByIdClubLocalAndIdClubVisitanteAndJornada(1, 2, 1)).thenReturn(false);
        when(competicionService.competicionExiste(5)).thenReturn(false);

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            partidoService.guardarPartido(partido);
        });

        assertEquals("Error: La competición con ID 5 no existe.", exception.getMessage());
        verify(partidoRepository, never()).save(any(Partido.class));
    }

    @Test
    void guardarPartido_CuandoClubLocalNoExiste_DeberiaLanzarIllegalArgumentException() {
        when(partidoRepository.existsByIdClubLocalAndIdClubVisitanteAndJornada(1, 2, 1)).thenReturn(false);
        when(competicionService.competicionExiste(5)).thenReturn(true);
        when(clubService.clubExiste(1)).thenReturn(false);

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            partidoService.guardarPartido(partido);
        });

        assertEquals("Error: El club Local con ID 1 no está registrado.", exception.getMessage());
        verify(partidoRepository, never()).save(any(Partido.class));
    }

    @Test
    void listarTodos_DeberiaRetornarLista() {
        when(partidoRepository.findAll()).thenReturn(Arrays.asList(partido));

        List<Partido> resultado = partidoService.listarTodos();

        assertNotNull(resultado);
        assertEquals(1, resultado.size());
    }

    @Test
    void buscarPorId_CuandoExiste_DeberiaRetornarPartido() {
        when(partidoRepository.findById(10)).thenReturn(Optional.of(partido));

        Partido resultado = partidoService.buscarPorId(10);

        assertNotNull(resultado);
        assertEquals(1, resultado.getJornada());
    }

    @Test
    void buscarPorId_CuandoNoExiste_DeberiaLanzarIllegalArgumentException() {
        when(partidoRepository.findById(99)).thenReturn(Optional.empty());

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            partidoService.buscarPorId(99);
        });

        assertEquals("Error: El Partido con ID 99 no existe", exception.getMessage());
    }

    @Test
    void listarPorCompeticion_DeberiaFiltrarCorrectamente() {
        when(partidoRepository.findByIdCompeticion(5)).thenReturn(Arrays.asList(partido));

        List<Partido> resultado = partidoService.listarPorCompeticion(5);

        assertNotNull(resultado);
        assertEquals(1, resultado.size());
        verify(partidoRepository, times(1)).findByIdCompeticion(5);
    }

    @Test
    void listarPorClub_DeberiaBuscarComoLocalOVisitante() {
        when(partidoRepository.findByIdClubLocalOrIdClubVisitante(1, 1)).thenReturn(Arrays.asList(partido));

        List<Partido> resultado = partidoService.listarPorClub(1);

        assertNotNull(resultado);
        assertEquals(1, resultado.size());
        verify(partidoRepository, times(1)).findByIdClubLocalOrIdClubVisitante(1, 1);
    }

    @Test
    void modificarPartido_CuandoTodoEsValido_DeberiaGuardarCambios() {
        when(partidoRepository.existsById(10)).thenReturn(true);
        when(competicionService.competicionExiste(5)).thenReturn(true);
        when(clubService.clubExiste(1)).thenReturn(true);
        when(clubService.clubExiste(2)).thenReturn(true);

        partidoService.modificarPartido(10, partido);

        verify(partidoRepository, times(1)).save(partido);
        assertEquals(10, partido.getIdPartido());
    }

    @Test
    void modificarPartido_CuandoIdNoExiste_DeberiaLanzarIllegalArgumentException() {
        when(partidoRepository.existsById(99)).thenReturn(false);

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            partidoService.modificarPartido(99, partido);
        });

        assertEquals("Error: El partido con ID 99 no existe.", exception.getMessage());
    }

    @Test
    void eliminarPartido_CuandoExiste_DeberiaEliminar() {
        when(partidoRepository.existsById(10)).thenReturn(true);

        partidoService.eliminarPartido(10);

        verify(partidoRepository, times(1)).deleteById(10);
    }

    @Test
    void eliminarPartido_CuandoNoExiste_DeberiaLanzarIllegalArgumentException() {
        when(partidoRepository.existsById(99)).thenReturn(false);

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            partidoService.eliminarPartido(99);
        });

        assertEquals("Error: El partido con el ID 99 no existe.", exception.getMessage());
        verify(partidoRepository, never()).deleteById(anyInt());
    }
}
