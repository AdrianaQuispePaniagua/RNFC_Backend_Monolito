package com.rnfc.monolito.jugador;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import com.rnfc.monolito.jugador.model.PosicionJugador;
import com.rnfc.monolito.jugador.repository.PosicionRepository;
import com.rnfc.monolito.jugador.service.PosicionService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
public class PosicionServiceTest {
    @Mock
    private PosicionRepository posicionRepository;

    @InjectMocks
    private PosicionService posicionService;

    private PosicionJugador delantero;

    @BeforeEach
    void setUp() {
        delantero = new PosicionJugador();
        delantero.setIdPosicionJugador(1);
        delantero.setDescripcion("Delantero");
    }

    // --- Pruebas para guardarPosicion ---

    @Test
    void guardarPosicion_CuandoNoExiste_DeberiaGuardarYRetornarTrue() {
        // Arrange
        when(posicionRepository.existsByDescripcion("Delantero")).thenReturn(false);

        // Act
        boolean resultado = posicionService.guardarPosicion(delantero);

        // Assert
        assertTrue(resultado);
        verify(posicionRepository, times(1)).save(delantero);
    }

    @Test
    void guardarPosicion_CuandoYaExisteDescripcion_DeberiaRetornarFalse() {
        // Arrange
        when(posicionRepository.existsByDescripcion("Delantero")).thenReturn(true);

        // Act
        boolean resultado = posicionService.guardarPosicion(delantero);

        // Assert
        assertFalse(resultado);
        verify(posicionRepository, never()).save(any(PosicionJugador.class));
    }

    // --- Pruebas para listarTodos ---

    @Test
    void listarTodos_DeberiaRetornarListaCompleta() {
        // Arrange
        when(posicionRepository.findAll()).thenReturn(Arrays.asList(delantero));

        // Act
        List<PosicionJugador> resultado = posicionService.listarTodos();

        // Assert
        assertNotNull(resultado);
        assertEquals(1, resultado.size());
        verify(posicionRepository, times(1)).findAll();
    }

    // --- Pruebas para buscarPorId ---

    @Test
    void buscarPorId_CuandoExiste_DeberiaRetornarPosicion() {
        // Arrange
        when(posicionRepository.findById(1)).thenReturn(Optional.of(delantero));

        // Act
        PosicionJugador resultado = posicionService.buscarPorId(1);

        // Assert
        assertNotNull(resultado);
        assertEquals("Delantero", resultado.getDescripcion());
    }

    @Test
    void buscarPorId_CuandoNoExiste_DeberiaLanzarRuntimeException() {
        // Arrange
        when(posicionRepository.findById(99)).thenReturn(Optional.empty());

        // Act & Assert
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            posicionService.buscarPorId(99);
        });

        assertEquals("La Posicion con ID 99 no existe", exception.getMessage());
    }

    // --- Pruebas para modificarPosicion ---

    @Test
    void modificarPosicion_CuandoIdExiste_DeberiaActualizarYRetornarTrue() {
        // Arrange
        when(posicionRepository.existsById(1)).thenReturn(true);

        // Act
        boolean resultado = posicionService.modificarPosicion(1, delantero);

        // Assert
        assertTrue(resultado);
        verify(posicionRepository, times(1)).save(delantero);
        assertEquals(1, delantero.getIdPosicionJugador()); // Valida la asignación del ID
    }

    @Test
    void modificarPosicion_CuandoIdNoExiste_DeberiaRetornarFalse() {
        // Arrange
        when(posicionRepository.existsById(99)).thenReturn(false);

        // Act
        boolean resultado = posicionService.modificarPosicion(99, delantero);

        // Assert
        assertFalse(resultado);
        verify(posicionRepository, never()).save(any(PosicionJugador.class));
    }

    // --- Pruebas para eliminarPosicion ---

    @Test
    void eliminarPosicion_CuandoIdExiste_DeberiaEliminarYRetornarTrue() {
        // Arrange
        when(posicionRepository.existsById(1)).thenReturn(true);

        // Act
        boolean resultado = posicionService.eliminarPosicion(1);

        // Assert
        assertTrue(resultado);
        verify(posicionRepository, times(1)).deleteById(1);
    }

    @Test
    void eliminarPosicion_CuandoIdNoExiste_DeberiaRetornarFalse() {
        // Arrange
        when(posicionRepository.existsById(99)).thenReturn(false);

        // Act
        boolean resultado = posicionService.eliminarPosicion(99);

        // Assert
        assertFalse(resultado);
        verify(posicionRepository, never()).deleteById(anyInt());
    }

    @Test
    void eliminarPosicion_CuandoFallaLaBaseDeDatos_DeberiaCapturarExceptionYRetornarFalse() {
        // Arrange
        when(posicionRepository.existsById(1)).thenReturn(true);
        // Provocamos un fallo en cascada o de restricción en la BD para activar el bloque catch
        doThrow(new RuntimeException("Data integrity violation")).when(posicionRepository).deleteById(1);

        // Act
        boolean resultado = posicionService.eliminarPosicion(1);

        // Assert
        assertFalse(resultado);
        verify(posicionRepository, times(1)).deleteById(1);
    }
}
