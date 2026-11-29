package com.rnfc.monolito.coach;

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

import com.rnfc.monolito.coach.model.Entrenador;
import com.rnfc.monolito.coach.repository.EntrenadorRepository;
import com.rnfc.monolito.coach.service.EntrenadorService;
import com.rnfc.monolito.geo.service.PaisService;

@ExtendWith(MockitoExtension.class)
public class EntrenadorServiceTest {

    @Mock
    private EntrenadorRepository entrenadorRepository;

    @Mock
    private PaisService paisService;

    @InjectMocks
    private EntrenadorService entrenadorService;

    private Entrenador entrenador;

    @BeforeEach
    void setUp() {
        entrenador = new Entrenador();
        entrenador.setIdEntrenador(1);
        entrenador.setPnombre("Marcelo");
        entrenador.setPapellido("Bielsa");
        entrenador.setId_pais(56);
    }

    @Test
    void obtenerEntrenadores_DeberiaRetornarLista() {
        when(entrenadorRepository.findAll()).thenReturn(Arrays.asList(entrenador));
        List<Entrenador> resultado = entrenadorService.ObtenerEntrenadores();
        assertNotNull(resultado);
        assertEquals(1, resultado.size());
        verify(entrenadorRepository, times(1)).findAll();
    }

    @Test
    void obtenerEntrenador_CuandoExiste_DeberiaRetornarEntrenador() {
        when(entrenadorRepository.findById(1)).thenReturn(Optional.of(entrenador));
        Entrenador resultado = entrenadorService.ObtenerEntrenador(1);
        assertNotNull(resultado);
        assertEquals("Marcelo", resultado.getPnombre());
    }

    @Test
    void obtenerEntrenador_CuandoNoExiste_DeberiaLanzarException() {
        when(entrenadorRepository.findById(99)).thenReturn(Optional.empty());
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            entrenadorService.ObtenerEntrenador(99);
        });
        assertEquals("El entrenador con el id 99 no existe.", exception.getMessage());
    }

    @Test
    void agregarEntrenador_CuandoDatosSonCorrectos_DeberiaGuardar() {
        when(entrenadorRepository.existsByPnombreAndPapellido("Marcelo", "Bielsa")).thenReturn(false);
        when(paisService.paisExiste(56)).thenReturn(true);

        entrenadorService.AgregarEntrenador(entrenador);
        verify(entrenadorRepository, times(1)).save(entrenador);
    }

    @Test
    void agregarEntrenador_CuandoNombreYApellidoExisten_DeberiaLanzarException() {
        when(entrenadorRepository.existsByPnombreAndPapellido("Marcelo", "Bielsa")).thenReturn(true);
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            entrenadorService.AgregarEntrenador(entrenador);
        });
        assertEquals("Error: Ya existe un entrenador con ese nombre.", exception.getMessage());
        verify(entrenadorRepository, never()).save(any(Entrenador.class));
    }

    @Test
    void agregarEntrenador_CuandoPaisNoExiste_DeberiaLanzarException() {
        when(entrenadorRepository.existsByPnombreAndPapellido("Marcelo", "Bielsa")).thenReturn(false);
        when(paisService.paisExiste(56)).thenReturn(false);

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            entrenadorService.AgregarEntrenador(entrenador);
        });
        assertEquals("Error: El pais con ID 56 no existe en el sistema geográfico.", exception.getMessage());
        verify(entrenadorRepository, never()).save(any(Entrenador.class));
    }

    @Test
    void actualizarEntrenador_CuandoIdNoExiste_DeberiaLanzarException() {
        when(entrenadorRepository.existsById(99)).thenReturn(false);
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            entrenadorService.ActualizarEntrenador(99, entrenador);
        });
        assertEquals("Error: El entrenador con ID 99 no existe.", exception.getMessage());
    }

    @Test
    void eliminarEntrenador_CuandoExiste_DeberiaEliminar() {
        when(entrenadorRepository.existsById(1)).thenReturn(true);
        entrenadorService.EliminarEntrenador(1);
        verify(entrenadorRepository, times(1)).deleteById(1);
    }

    @Test
    void eliminarEntrenador_CuandoNoExiste_DeberiaLanzarException() {
        when(entrenadorRepository.existsById(99)).thenReturn(false);
        assertThrows(IllegalArgumentException.class, () -> entrenadorService.EliminarEntrenador(99));
        verify(entrenadorRepository, never()).deleteById(anyInt());
    }
}
