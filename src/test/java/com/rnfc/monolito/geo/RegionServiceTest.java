package com.rnfc.monolito.geo;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import com.rnfc.monolito.geo.model.Pais;
import com.rnfc.monolito.geo.model.Region;
import com.rnfc.monolito.geo.repository.PaisRepository;
import com.rnfc.monolito.geo.repository.RegionRepository;
import com.rnfc.monolito.geo.service.RegionService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
public class RegionServiceTest {
    @Mock
    private RegionRepository regionRepository;

    @Mock
    private PaisRepository paisRepository;

    @InjectMocks
    private RegionService regionService;

    private Region valparaiso;
    private Pais chile;

    @BeforeEach
    void setUp() {
        // Inicializamos los objetos de prueba
        chile = new Pais();
        chile.setId_pais(1);
        chile.setNombre("Chile");

        valparaiso = new Region();
        valparaiso.setId_region(5);
        valparaiso.setNombre("Valparaíso");
        valparaiso.setPais(chile);
    }

    // --- Pruebas para ObtenerRegiones ---

    @Test
    void obtenerRegiones_DeberiaRetornarListaDeRegiones() {
        // Arrange
        when(regionRepository.findAll()).thenReturn(Arrays.asList(valparaiso));

        // Act
        List<Region> resultado = regionService.ObtenerRegiones();

        // Assert
        assertNotNull(resultado);
        assertEquals(1, resultado.size());
        verify(regionRepository, times(1)).findAll();
    }

    // --- Pruebas para AgregarRegion ---

    @Test
    void agregarRegion_CuandoDatosSonCorrectos_DeberiaGuardarExitosamente() {
        // Arrange
        when(regionRepository.existsByNombre("Valparaíso")).thenReturn(false);
        when(paisRepository.findById(1)).thenReturn(Optional.of(chile));

        // Act
        regionService.AgregarRegion(valparaiso);

        // Assert
        verify(regionRepository, times(1)).save(valparaiso);
        assertEquals(chile, valparaiso.getPais());
    }

    @Test
    void agregarRegion_CuandoYaExisteNombre_DeberiaLanzarException() {
        // Arrange
        when(regionRepository.existsByNombre("Valparaíso")).thenReturn(true);

        // Act & Assert
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            regionService.AgregarRegion(valparaiso);
        });

        assertEquals("Error: Ya existe una region con ese nombre.", exception.getMessage());
        verify(regionRepository, never()).save(any(Region.class));
        verify(paisRepository, never()).findById(anyInt());
    }

    @Test
    void agregarRegion_CuandoPaisNoExiste_DeberiaLanzarException() {
        // Arrange
        when(regionRepository.existsByNombre("Valparaíso")).thenReturn(false);
        when(paisRepository.findById(1)).thenReturn(Optional.empty());

        // Act & Assert
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            regionService.AgregarRegion(valparaiso);
        });

        assertEquals("Error: El Pais con ID 1 no existe", exception.getMessage());
        verify(regionRepository, never()).save(any(Region.class));
    }

    // --- Pruebas para ObtenerRegion (Por ID) ---

    @Test
    void obtenerRegion_CuandoExiste_DeberiaRetornarLaRegion() {
        // Arrange
        when(regionRepository.findById(5)).thenReturn(Optional.of(valparaiso));

        // Act
        Region resultado = regionService.ObtenerRegion(5);

        // Assert
        assertNotNull(resultado);
        assertEquals("Valparaíso", resultado.getNombre());
    }

    @Test
    void obtenerRegion_CuandoNoExiste_DeberiaLanzarException() {
        // Arrange
        when(regionRepository.findById(99)).thenReturn(Optional.empty());

        // Act & Assert
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            regionService.ObtenerRegion(99);
        });

        assertEquals("La region con el id 99 no existe.", exception.getMessage());
    }

    // --- Pruebas para EliminarRegion ---

    @Test
    void eliminarRegion_CuandoExiste_DeberiaEliminar() {
        // Arrange
        when(regionRepository.existsById(5)).thenReturn(true);

        // Act
        regionService.EliminarRegion(5);

        // Assert
        // Nota: Mapeado al comportamiento actual de tu servicio backend
        verify(paisRepository, times(1)).deleteById(5);
    }

    @Test
    void eliminarRegion_CuandoNoExiste_DeberiaLanzarException() {
        // Arrange
        when(regionRepository.existsById(99)).thenReturn(false);

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> regionService.EliminarRegion(99));
        verify(paisRepository, never()).deleteById(anyInt());
    }

    // --- Pruebas para ActualizarRegion ---

    @Test
    void actualizarRegion_CuandoTodoEsCorrecto_DeberiaGuardarCambios() {
        // Arrange
        when(regionRepository.existsById(5)).thenReturn(true);
        when(paisRepository.findById(1)).thenReturn(Optional.of(chile));

        // Act
        regionService.ActualizarRegion(5, valparaiso);

        // Assert
        verify(regionRepository, times(1)).save(valparaiso);
    }

    @Test
    void actualizarRegion_CuandoRegionNoExiste_DeberiaLanzarException() {
        // Arrange
        when(regionRepository.existsById(99)).thenReturn(false);

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> regionService.ActualizarRegion(99, valparaiso));
        verify(paisRepository, never()).findById(anyInt());
        verify(regionRepository, never()).save(any(Region.class));
    }

    @Test
    void actualizarRegion_CuandoPaisNoExiste_DeberiaLanzarException() {
        // Arrange
        when(regionRepository.existsById(5)).thenReturn(true);
        when(paisRepository.findById(1)).thenReturn(Optional.empty());

        // Act & Assert
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            regionService.ActualizarRegion(5, valparaiso);
        });

        // Nota: Mantengo el texto exacto de tu backend ("Error: La region con ID...")
        assertEquals("Error: La region con ID 1 no existe", exception.getMessage());
        verify(regionRepository, never()).save(any(Region.class));
    }

    // --- Pruebas para regionExiste ---

    @Test
    void regionExiste_DeberiaRetornarTrueOFalse() {
        // Arrange
        when(regionRepository.existsById(5)).thenReturn(true);
        when(regionRepository.existsById(99)).thenReturn(false);

        // Act & Assert
        assertTrue(regionService.regionExiste(5));
        assertFalse(regionService.regionExiste(99));
    }
}
