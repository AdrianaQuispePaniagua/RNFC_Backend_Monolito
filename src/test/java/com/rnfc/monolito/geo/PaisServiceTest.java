package com.rnfc.monolito.geo;

import com.rnfc.monolito.geo.model.Pais;
import com.rnfc.monolito.geo.repository.PaisRepository;
import com.rnfc.monolito.geo.service.PaisService;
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
public class PaisServiceTest {
    @Mock
    private PaisRepository paisRepository;

    @InjectMocks
    private PaisService paisService;

    private Pais chile;
    private Pais argentina;

    @BeforeEach
    void setUp() {
        // Inicializamos algunos datos de prueba antes de cada test
        chile = new Pais();
        chile.setId_pais(1);
        chile.setNombre("Chile");

        argentina = new Pais();
        argentina.setId_pais(2);
        argentina.setNombre("Argentina");
    }

    // --- Pruebas para ObtenerPaises ---

    @Test
    void obtenerPaises_DeberiaRetornarListaDePaises() {
        // Arrange (Preparar)
        when(paisRepository.findAll()).thenReturn(Arrays.asList(chile, argentina));

        // Act (Actuar)
        List<Pais> resultado = paisService.ObtenerPaises();

        // Assert (Verificar)
        assertNotNull(resultado);
        assertEquals(2, resultado.size());
        verify(paisRepository, times(1)).findAll();
    }

    // --- Pruebas para AgregarPais ---

    @Test
    void agregarPais_CuandoNoExiste_DeberiaGuardarExitosamente() {
        // Arrange
        when(paisRepository.existsByNombre("Chile")).thenReturn(false);

        // Act
        paisService.AgregarPais(chile);

        // Assert
        verify(paisRepository, times(1)).save(chile);
    }

    @Test
    void agregarPais_CuandoYaExisteNombre_DeberiaLanzarIllegalArgumentException() {
        // Arrange
        when(paisRepository.existsByNombre("Chile")).thenReturn(true);

        // Act & Assert
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            paisService.AgregarPais(chile);
        });

        assertEquals("Error: Ya existe un pais registrado con ese nombre.", exception.getMessage());
        verify(paisRepository, never()).save(any(Pais.class)); // Asegura que NO se guardó
    }

    // --- Pruebas para ObtenerPais (Por ID) ---

    @Test
    void obtenerPais_CuandoIdExiste_DeberiaRetornarElPais() {
        // Arrange
        when(paisRepository.findById(1)).thenReturn(Optional.of(chile));

        // Act
        Pais resultado = paisService.ObtenerPais(1);

        // Assert
        assertNotNull(resultado);
        assertEquals("Chile", resultado.getNombre());
    }

    @Test
    void obtenerPais_CuandoIdNoExiste_DeberiaLanzarException() {
        // Arrange
        when(paisRepository.findById(99)).thenReturn(Optional.empty());

        // Act & Assert
        Exception exception = assertThrows(IllegalArgumentException.class, () -> {
            paisService.ObtenerPais(99);
        });

        assertEquals("El pais con el id 99 no existe.", exception.getMessage());
    }

    // --- Pruebas para EliminarPais ---

    @Test
    void eliminarPais_CuandoIdExiste_DeberiaEliminar() {
        // Arrange
        when(paisRepository.existsById(1)).thenReturn(true);

        // Act
        paisService.EliminarPais(1);

        // Assert
        verify(paisRepository, times(1)).deleteById(1);
    }

    @Test
    void eliminarPais_CuandoIdNoExiste_DeberiaLanzarException() {
        // Arrange
        when(paisRepository.existsById(99)).thenReturn(false);

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> paisService.EliminarPais(99));
        verify(paisRepository, never()).deleteById(anyInt());
    }

    // --- Pruebas para ActualizarPais ---

    @Test
    void actualizarPais_CuandoIdExiste_DeberiaGuardarCambios() {
        // Arrange
        when(paisRepository.existsById(1)).thenReturn(true);

        // Act
        paisService.ActualizarPais(1, chile);

        // Assert
        verify(paisRepository, times(1)).save(chile);
    }

    @Test
    void actualizarPais_CuandoIdNoExiste_DeberiaLanzarException() {
        // Arrange
        when(paisRepository.existsById(99)).thenReturn(false);

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> paisService.ActualizarPais(99, chile));
        verify(paisRepository, never()).save(any(Pais.class));
    }

    // --- Pruebas para paisExiste ---

    @Test
    void paisExiste_DeberiaRetornarTrueOFalse() {
        // Arrange
        when(paisRepository.existsById(1)).thenReturn(true);
        when(paisRepository.existsById(99)).thenReturn(false);

        // Act & Assert
        assertTrue(paisService.paisExiste(1));
        assertFalse(paisService.paisExiste(99));
    }
}
