package com.rnfc.monolito.geo;

import com.rnfc.monolito.geo.model.Nacionalidad;
import com.rnfc.monolito.geo.model.Pais;
import com.rnfc.monolito.geo.repository.NacionalidadRepository;
import com.rnfc.monolito.geo.repository.PaisRepository;
import com.rnfc.monolito.geo.service.NacionalidadService;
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
public class NacionalidadServiceTest {
    @Mock
    private NacionalidadRepository nacionalidadRepository;

    @Mock
    private PaisRepository paisRepository;

    @InjectMocks
    private NacionalidadService nacionalidadService;

    private Nacionalidad chilena;
    private Pais chile;

    @BeforeEach
    void setUp() {
        // Configuramos las entidades base para usar en los tests
        chile = new Pais();
        chile.setId_pais(1); // Usando el nombre del atributo que pusiste en tu servicio (id_pais)
        chile.setNombre("Chile");

        chilena = new Nacionalidad();
        chilena.setId_nacionalidad(10);
        chilena.setNombre("Chilena");
        chilena.setPais(chile);
    }

    // --- Pruebas para ObtenerNacionalidades ---

    @Test
    void obtenerNacionalidades_DeberiaRetornarLista() {
        // Arrange
        when(nacionalidadRepository.findAll()).thenReturn(Arrays.asList(chilena));

        // Act
        List<Nacionalidad> resultado = nacionalidadService.ObtenerNacionalidades();

        // Assert
        assertNotNull(resultado);
        assertEquals(1, resultado.size());
        verify(nacionalidadRepository, times(1)).findAll();
    }

    // --- Pruebas para AgregarNacionalidad ---

    @Test
    void agregarNacionalidad_CuandoDatosSonCorrectos_DeberiaGuardar() {
        // Arrange
        when(nacionalidadRepository.existsByNombre("Chilena")).thenReturn(false);
        when(paisRepository.findById(1)).thenReturn(Optional.of(chile));

        // Act
        nacionalidadService.AgregarNacionalidad(chilena);

        // Assert
        verify(nacionalidadRepository, times(1)).save(chilena);
        assertEquals(chile, chilena.getPais()); // Verifica que se asoció el país correctamente
    }

    @Test
    void agregarNacionalidad_CuandoYaExisteNombre_DeberiaLanzarException() {
        // Arrange
        when(nacionalidadRepository.existsByNombre("Chilena")).thenReturn(true);

        // Act & Assert
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            nacionalidadService.AgregarNacionalidad(chilena);
        });

        assertEquals("Error: Ya existe una nacionalidad registrada con ese nombre.", exception.getMessage());
        verify(nacionalidadRepository, never()).save(any(Nacionalidad.class));
        verify(paisRepository, never()).findById(anyInt()); // Ni siquiera debería buscar el país
    }

    @Test
    void agregarNacionalidad_CuandoPaisNoExiste_DeberiaLanzarException() {
        // Arrange
        when(nacionalidadRepository.existsByNombre("Chilena")).thenReturn(false);
        when(paisRepository.findById(1)).thenReturn(Optional.empty()); // El país no existe

        // Act & Assert
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            nacionalidadService.AgregarNacionalidad(chilena);
        });

        assertEquals("Error: El Pais con ID 1 no existe", exception.getMessage());
        verify(nacionalidadRepository, never()).save(any(Nacionalidad.class));
    }

    // --- Pruebas para ObtenerNacionalidad ---

    @Test
    void obtenerNacionalidad_CuandoExiste_DeberiaRetornarla() {
        // Arrange
        when(nacionalidadRepository.findById(10)).thenReturn(Optional.of(chilena));

        // Act
        Nacionalidad resultado = nacionalidadService.ObtenerNacionalidad(10);

        // Assert
        assertNotNull(resultado);
        assertEquals("Chilena", resultado.getNombre());
    }

    @Test
    void obtenerNacionalidad_CuandoNoExiste_DeberiaLanzarException() {
        // Arrange
        when(nacionalidadRepository.findById(99)).thenReturn(Optional.empty());

        // Act & Assert
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            nacionalidadService.ObtenerNacionalidad(99);
        });

        // Nota: Mantengo el texto exacto de tu backend ("El pais con el id...")
        assertEquals("El pais con el id 99 no existe.", exception.getMessage());
    }

    // --- Pruebas para EliminarNacionalidad ---

    @Test
    void eliminarNacionalidad_CuandoExiste_DeberiaEliminar() {
        // Arrange
        when(nacionalidadRepository.existsById(10)).thenReturn(true);

        // Act
        nacionalidadService.EliminarNacionalidad(10);

        // Assert
        verify(nacionalidadRepository, times(1)).deleteById(10);
    }

    @Test
    void eliminarNacionalidad_CuandoNoExiste_DeberiaLanzarException() {
        // Arrange
        when(nacionalidadRepository.existsById(99)).thenReturn(false);

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> nacionalidadService.EliminarNacionalidad(99));
        verify(nacionalidadRepository, never()).deleteById(anyInt());
    }

    // --- Pruebas para ActualizarNacionalidad ---

    @Test
    void actualizarNacionalidad_CuandoTodoEsCorrecto_DeberiaGuardar() {
        // Arrange
        when(nacionalidadRepository.existsById(10)).thenReturn(true);
        when(paisRepository.findById(1)).thenReturn(Optional.of(chile));

        // Act
        nacionalidadService.ActualizarNacionalidad(10, chilena);

        // Assert
        verify(nacionalidadRepository, times(1)).save(chilena);
    }

    @Test
    void actualizarNacionalidad_CuandoNacionalidadNoExiste_DeberiaLanzarException() {
        // Arrange
        when(nacionalidadRepository.existsById(99)).thenReturn(false);

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> nacionalidadService.ActualizarNacionalidad(99, chilena));
        verify(paisRepository, never()).findById(anyInt());
        verify(nacionalidadRepository, never()).save(any(Nacionalidad.class));
    }

    @Test
    void actualizarNacionalidad_CuandoPaisNoExiste_DeberiaLanzarException() {
        // Arrange
        when(nacionalidadRepository.existsById(10)).thenReturn(true);
        when(paisRepository.findById(1)).thenReturn(Optional.empty());

        // Act & Assert
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            nacionalidadService.ActualizarNacionalidad(10, chilena);
        });

        // Nota: Mantengo el texto exacto de tu backend ("Error: La region con ID...")
        assertEquals("Error: La region con ID 1 no existe", exception.getMessage());
        verify(nacionalidadRepository, never()).save(any(Nacionalidad.class));
    }

    // --- Pruebas para nacionalidadExiste ---

    @Test
    void nacionalidadExiste_DeberiaRetornarTrueOFalse() {
        // Arrange
        when(nacionalidadRepository.existsById(10)).thenReturn(true);
        when(nacionalidadRepository.existsById(99)).thenReturn(false);

        // Act & Assert
        assertTrue(nacionalidadService.nacionalidadExiste(10));
        assertFalse(nacionalidadService.nacionalidadExiste(99));
    }
}
