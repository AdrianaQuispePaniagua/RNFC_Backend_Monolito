package com.rnfc.monolito.geo;


import com.rnfc.monolito.geo.model.Ciudad;
import com.rnfc.monolito.geo.model.Region;
import com.rnfc.monolito.geo.repository.CiudadRepository;
import com.rnfc.monolito.geo.repository.RegionRepository;
import com.rnfc.monolito.geo.service.CiudadService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class CiudadServiceTest {
    @Mock
    private CiudadRepository ciudadRepository;

    @Mock
    private RegionRepository regionRepository;

    @InjectMocks
    private CiudadService ciudadService;

    private Ciudad santiago;
    private Region metropolitana;

    @BeforeEach
    void setUp() {
        // Configuramos los objetos de prueba
        metropolitana = new Region();
        metropolitana.setId_region(7);
        metropolitana.setNombre("Metropolitana");

        santiago = new Ciudad();
        santiago.setId_ciudad(101);
        santiago.setNombre("Santiago");
        santiago.setRegion(metropolitana);
    }

    // --- Pruebas para ObtenerCiudades ---

    @Test
    void obtenerCiudades_DeberiaRetornarListaDeCiudades() {
        // Arrange
        when(ciudadRepository.findAll()).thenReturn(Arrays.asList(santiago));

        // Act
        List<Ciudad> resultado = ciudadService.ObtenerCiudades();

        // Assert
        assertNotNull(resultado);
        assertEquals(1, resultado.size());
        verify(ciudadRepository, times(1)).findAll();
    }

    // --- Pruebas para AgregarCiudad ---

    @Test
    void agregarCiudad_CuandoDatosSonCorrectos_DeberiaGuardarExitosamente() {
        // Arrange
        when(ciudadRepository.existsByNombre("Santiago")).thenReturn(false);
        when(regionRepository.findById(7)).thenReturn(Optional.of(metropolitana));

        // Act
        ciudadService.AgregarCiudad(santiago);

        // Assert
        verify(ciudadRepository, times(1)).save(santiago);
        assertEquals(metropolitana, santiago.getRegion()); // Valida que se asoció la región
    }

    @Test
    void agregarCiudad_CuandoYaExisteNombre_DeberiaLanzarException() {
        // Arrange
        when(ciudadRepository.existsByNombre("Santiago")).thenReturn(true);

        // Act & Assert
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            ciudadService.AgregarCiudad(santiago);
        });

        assertEquals("Error: Ya existe una ciudad con ese nombre.", exception.getMessage());
        verify(ciudadRepository, never()).save(any(Ciudad.class));
        verify(regionRepository, never()).findById(anyInt());
    }

    @Test
    void agregarCiudad_CuandoRegionNoExiste_DeberiaLanzarException() {
        // Arrange
        when(ciudadRepository.existsByNombre("Santiago")).thenReturn(false);
        when(regionRepository.findById(7)).thenReturn(Optional.empty()); // La región no existe

        // Act & Assert
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            ciudadService.AgregarCiudad(santiago);
        });

        assertEquals("Error: La region con ID 7 no existe", exception.getMessage());
        verify(ciudadRepository, never()).save(any(Ciudad.class));
    }

    // --- Pruebas para ObtenerCiudad (Por ID) ---

    @Test
    void obtenerCiudad_CuandoExiste_DeberiaRetornarLaCiudad() {
        // Arrange
        when(ciudadRepository.findById(101)).thenReturn(Optional.of(santiago));

        // Act
        Ciudad resultado = ciudadService.ObtenerCiudad(101);

        // Assert
        assertNotNull(resultado);
        assertEquals("Santiago", resultado.getNombre());
    }

    @Test
    void obtenerCiudad_CuandoNoExiste_DeberiaLanzarException() {
        // Arrange
        when(ciudadRepository.findById(999)).thenReturn(Optional.empty());

        // Act & Assert
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            ciudadService.ObtenerCiudad(999);
        });

        assertEquals("La ciudad con el id 999 no existe.", exception.getMessage());
    }

    // --- Pruebas para EliminarCiudad ---

    @Test
    void eliminarCiudad_CuandoExiste_DeberiaEliminar() {
        // Arrange
        when(ciudadRepository.existsById(101)).thenReturn(true);

        // Act
        ciudadService.EliminarCiudad(101);

        // Assert
        verify(ciudadRepository, times(1)).deleteById(101);
    }

    @Test
    void eliminarCiudad_CuandoNoExiste_DeberiaLanzarException() {
        // Arrange
        when(ciudadRepository.existsById(999)).thenReturn(false);

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> ciudadService.EliminarCiudad(999));
        verify(ciudadRepository, never()).deleteById(anyInt());
    }

    // --- Pruebas para ActualizarCiudad ---

    @Test
    void actualizarCiudad_CuandoTodoEsCorrecto_DeberiaGuardarCambios() {
        // Arrange
        when(ciudadRepository.existsById(101)).thenReturn(true);
        when(regionRepository.findById(7)).thenReturn(Optional.of(metropolitana));

        // Act
        ciudadService.ActualizarCiudad(101, santiago);

        // Assert
        verify(ciudadRepository, times(1)).save(santiago);
    }

    @Test
    void actualizarCiudad_CuandoCiudadNoExiste_DeberiaLanzarException() {
        // Arrange
        when(ciudadRepository.existsById(999)).thenReturn(false);

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> ciudadService.ActualizarCiudad(999, santiago));
        verify(regionRepository, never()).findById(anyInt());
        verify(ciudadRepository, never()).save(any(Ciudad.class));
    }

    @Test
    void actualizarCiudad_CuandoRegionNoExiste_DeberiaLanzarException() {
        // Arrange
        when(ciudadRepository.existsById(101)).thenReturn(true);
        when(regionRepository.findById(7)).thenReturn(Optional.empty());

        // Act & Assert
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            ciudadService.ActualizarCiudad(101, santiago);
        });

        assertEquals("Error: La region con ID 7 no existe", exception.getMessage());
        verify(ciudadRepository, never()).save(any(Ciudad.class));
    }

    // --- Pruebas para ciudadExiste ---

    @Test
    void ciudadExiste_DeberiaRetornarTrueOFalse() {
        // Arrange
        when(ciudadRepository.existsById(101)).thenReturn(true);
        when(ciudadRepository.existsById(999)).thenReturn(false);

        // Act & Assert
        assertTrue(ciudadService.ciudadExiste(101));
        assertFalse(ciudadService.ciudadExiste(999));
    }

}
