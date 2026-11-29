package com.rnfc.monolito.jugador;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import com.rnfc.monolito.jugador.model.PieDominante;
import com.rnfc.monolito.jugador.repository.PieRepository;
import com.rnfc.monolito.jugador.service.PieService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
public class PieServiceTest {
    @Mock
    private PieRepository pieRepository;

    @InjectMocks
    private PieService pieService;

    private PieDominante derecho;

    @BeforeEach
    void setUp() {
        derecho = new PieDominante();
        derecho.setIdPieDominante(1);
        derecho.setDescripcion("Derecho");
    }

    // --- Pruebas para guardarPie ---

    @Test
    void guardarPie_CuandoNoExiste_DeberiaGuardarYRetornarTrue() {
        // Arrange
        when(pieRepository.existsByDescripcion("Derecho")).thenReturn(false);

        // Act
        boolean resultado = pieService.guardarPie(derecho);

        // Assert
        assertTrue(resultado);
        verify(pieRepository, times(1)).save(derecho);
    }

    @Test
    void guardarPie_CuandoYaExisteDescripcion_DeberiaRetornarFalse() {
        // Arrange
        when(pieRepository.existsByDescripcion("Derecho")).thenReturn(true);

        // Act
        boolean resultado = pieService.guardarPie(derecho);

        // Assert
        assertFalse(resultado);
        verify(pieRepository, never()).save(any(PieDominante.class));
    }

    // --- Pruebas para listarTodos ---

    @Test
    void listarTodos_DeberiaRetornarListaCompleta() {
        // Arrange
        when(pieRepository.findAll()).thenReturn(Arrays.asList(derecho));

        // Act
        List<PieDominante> resultado = pieService.listarTodos();

        // Assert
        assertNotNull(resultado);
        assertEquals(1, resultado.size());
        verify(pieRepository, times(1)).findAll();
    }

    // --- Pruebas para buscarPorId ---

    @Test
    void buscarPorId_CuandoExiste_DeberiaRetornarPieDominante() {
        // Arrange
        when(pieRepository.findById(1)).thenReturn(Optional.of(derecho));

        // Act
        PieDominante resultado = pieService.buscarPorId(1);

        // Assert
        assertNotNull(resultado);
        assertEquals("Derecho", resultado.getDescripcion());
    }

    @Test
    void buscarPorId_CuandoNoExiste_DeberiaLanzarRuntimeException() {
        // Arrange
        when(pieRepository.findById(99)).thenReturn(Optional.empty());

        // Act & Assert
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            pieService.buscarPorId(99);
        });

        assertEquals("El Pie Dominante con ID 99 no existe", exception.getMessage());
    }

    // --- Pruebas para modificarPie ---

    @Test
    void modificarPie_CuandoIdExiste_DeberiaActualizarYRetornarTrue() {
        // Arrange
        when(pieRepository.existsById(1)).thenReturn(true);

        // Act
        boolean resultado = pieService.modificarPie(1, derecho);

        // Assert
        assertTrue(resultado);
        verify(pieRepository, times(1)).save(derecho);
        assertEquals(1, derecho.getIdPieDominante()); // Valida que se asigne el ID correcto de la ruta URL
    }

    @Test
    void modificarPie_CuandoIdNoExiste_DeberiaRetornarFalse() {
        // Arrange
        when(pieRepository.existsById(99)).thenReturn(false);

        // Act
        boolean resultado = pieService.modificarPie(99, derecho);

        // Assert
        assertFalse(resultado);
        verify(pieRepository, never()).save(any(PieDominante.class));
    }

    // --- Pruebas para eliminarPie ---

    @Test
    void eliminarPie_CuandoIdExiste_DeberiaEliminarYRetornarTrue() {
        // Arrange
        when(pieRepository.existsById(1)).thenReturn(true);

        // Act
        boolean resultado = pieService.eliminarPie(1);

        // Assert
        assertTrue(resultado);
        verify(pieRepository, times(1)).deleteById(1);
    }

    @Test
    void eliminarPie_CuandoIdNoExiste_DeberiaRetornarFalse() {
        // Arrange
        when(pieRepository.existsById(99)).thenReturn(false);

        // Act
        boolean resultado = pieService.eliminarPie(99);

        // Assert
        assertFalse(resultado);
        verify(pieRepository, never()).deleteById(anyInt());
    }

    @Test
    void eliminarPie_CuandoFallaLaBaseDeDatos_DeberiaCapturarExceptionYRetornarFalse() {
        // Arrange
        when(pieRepository.existsById(1)).thenReturn(true);
        // Provocamos un error en el repositorio para que salte al bloque catch
        doThrow(new RuntimeException("Error inesperado en DB")).when(pieRepository).deleteById(1);

        // Act
        boolean resultado = pieService.eliminarPie(1);

        // Assert
        assertFalse(resultado);
        verify(pieRepository, times(1)).deleteById(1);
    }
}
