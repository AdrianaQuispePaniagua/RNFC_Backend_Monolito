package com.rnfc.monolito.clasificacionliga;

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

import com.rnfc.monolito.clasificacionliga.model.ClasificacionLiga;
import com.rnfc.monolito.clasificacionliga.repository.ClasificacionLigaRepository;
import com.rnfc.monolito.clasificacionliga.service.ClasificacionLigaService;
import com.rnfc.monolito.club.service.ClubService;
import com.rnfc.monolito.competicion.service.CompeticionService;

@ExtendWith(MockitoExtension.class)
public class ClasificacionLigaServiceTest {

    @Mock
    private ClasificacionLigaRepository clasificacionLigaRepository;

    @Mock
    private CompeticionService competicionService;

    @Mock
    private ClubService clubService;

    @InjectMocks
    private ClasificacionLigaService clasificacionLigaService;

    private ClasificacionLiga clasificacion;

    @BeforeEach
    void setUp() {
        clasificacion = new ClasificacionLiga();
        clasificacion.setIdClasificacion(1);
        clasificacion.setIdCompeticion(10);
        clasificacion.setIdClub(20);
    }

    @Test
    void getAllClasificacionLiga_DeberiaRetornarLista() {
        when(clasificacionLigaRepository.findAll()).thenReturn(Arrays.asList(clasificacion));

        List<ClasificacionLiga> resultado = clasificacionLigaService.getAllClasificacionLiga();

        assertNotNull(resultado);
        assertEquals(1, resultado.size());
        assertEquals(1, resultado.get(0).getIdClasificacion());
    }

    @Test
    void obtenerClasificacionLigaById_CuandoExiste_DeberiaRetornarObjeto() {
        when(clasificacionLigaRepository.findById(1)).thenReturn(Optional.of(clasificacion));

        ClasificacionLiga resultado = clasificacionLigaService.obtenerClasificacionLigaById(1);

        assertNotNull(resultado);
        assertEquals(10, resultado.getIdCompeticion());
    }

    @Test
    void obtenerClasificacionLigaById_CuandoNoExiste_DeberiaLanzarException() {
        when(clasificacionLigaRepository.findById(99)).thenReturn(Optional.empty());

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            clasificacionLigaService.obtenerClasificacionLigaById(99);
        });

        assertEquals("Esquema clasificación de liga no existe", exception.getMessage());
    }

    @Test
    void guardarClasificacionLiga_CuandoTodoEsValido_DeberiaGuardar() {
        when(competicionService.competicionExiste(10)).thenReturn(true);
        when(clubService.clubExiste(20)).thenReturn(true);

        clasificacionLigaService.guardarClasificacionLiga(clasificacion);

        verify(clasificacionLigaRepository, times(1)).save(clasificacion);
    }

    @Test
    void guardarClasificacionLiga_CuandoCompeticionNoExiste_DeberiaLanzarException() {
        when(competicionService.competicionExiste(10)).thenReturn(false);

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            clasificacionLigaService.guardarClasificacionLiga(clasificacion);
        });

        assertEquals("La competición no existe", exception.getMessage());
        verify(clasificacionLigaRepository, never()).save(any(ClasificacionLiga.class));
    }

    @Test
    void guardarClasificacionLiga_CuandoClubNoExiste_DeberiaLanzarException() {
        when(competicionService.competicionExiste(10)).thenReturn(true);
        when(clubService.clubExiste(20)).thenReturn(false);

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            clasificacionLigaService.guardarClasificacionLiga(clasificacion);
        });

        assertEquals("El club no existe", exception.getMessage());
        verify(clasificacionLigaRepository, never()).save(any(ClasificacionLiga.class));
    }

    @Test
    void actualizarClasificacionLiga_CuandoExiste_DeberiaGuardarCambios() {
        when(clasificacionLigaRepository.existsById(1)).thenReturn(true);

        clasificacionLigaService.actualizarClasificacionLiga(clasificacion, 1);

        verify(clasificacionLigaRepository, times(1)).save(clasificacion);
        assertEquals(1, clasificacion.getIdClasificacion());
    }

    @Test
    void actualizarClasificacionLiga_CuandoNoExiste_DeberiaLanzarException() {
        when(clasificacionLigaRepository.existsById(99)).thenReturn(false);

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            clasificacionLigaService.actualizarClasificacionLiga(clasificacion, 99);
        });

        assertEquals("Esquema clasificación de liga no existe", exception.getMessage());
        verify(clasificacionLigaRepository, never()).save(any(ClasificacionLiga.class));
    }

    @Test
    void borrarClasificacionLiga_CuandoExiste_DeberiaEliminar() {
        when(clasificacionLigaRepository.existsById(1)).thenReturn(true);

        clasificacionLigaService.borrarClasificacionLiga(1);

        verify(clasificacionLigaRepository, times(1)).deleteById(1);
    }

    @Test
    void borrarClasificacionLiga_CuandoNoExiste_DeberiaLanzarException() {
        when(clasificacionLigaRepository.existsById(99)).thenReturn(false);

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            clasificacionLigaService.borrarClasificacionLiga(99);
        });

        assertEquals("Esquema clasificación de liga no existe", exception.getMessage());
        verify(clasificacionLigaRepository, never()).deleteById(anyInt());
    }
}
