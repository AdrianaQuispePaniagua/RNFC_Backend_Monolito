package com.rnfc.monolito.partido;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import com.rnfc.monolito.partido.model.TipoIncidencia;
import com.rnfc.monolito.partido.repository.TipoIncidenciaRepository;
import com.rnfc.monolito.partido.service.TipoIncidenciaService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
public class TipoIncidenciaServiceTest {
    @Mock
    private TipoIncidenciaRepository tipoIncidenciaRepository;

    @InjectMocks
    private TipoIncidenciaService tipoIncidenciaService;

    private TipoIncidencia gol;

    @BeforeEach
    void setUp() {
        gol = new TipoIncidencia();
        gol.setIdTipoIncidencia(1);
        gol.setNombreIncidencia("Gol");
    }

    // --- Pruebas para guardarTipoIncidencia ---

    @Test
    void guardarTipoIncidencia_CuandoNoExiste_DeberiaGuardarYRetornarTrue() {
        // Arrange
        when(tipoIncidenciaRepository.existsByNombreIncidencia("Gol")).thenReturn(false);

        // Act
        boolean resultado = tipoIncidenciaService.guardarTipoIncidencia(gol);

        // Assert
        assertTrue(resultado);
        verify(tipoIncidenciaRepository, times(1)).save(gol);
    }

    @Test
    void guardarTipoIncidencia_CuandoYaExisteNombre_DeberiaRetornarFalse() {
        // Arrange
        when(tipoIncidenciaRepository.existsByNombreIncidencia("Gol")).thenReturn(true);

        // Act
        boolean resultado = tipoIncidenciaService.guardarTipoIncidencia(gol);

        // Assert
        assertFalse(resultado);
        verify(tipoIncidenciaRepository, never()).save(any(TipoIncidencia.class));
    }

    // --- Pruebas para listarTodos ---

    @Test
    void listarTodos_DeberiaRetornarListaCompleta() {
        // Arrange
        when(tipoIncidenciaRepository.findAll()).thenReturn(Arrays.asList(gol));

        // Act
        List<TipoIncidencia> resultado = tipoIncidenciaService.listarTodos();

        // Assert
        assertNotNull(resultado);
        assertEquals(1, resultado.size());
        verify(tipoIncidenciaRepository, times(1)).findAll();
    }

    // --- Pruebas para buscarPorId ---

    @Test
    void buscarPorId_CuandoExiste_DeberiaRetornarTipoIncidencia() {
        // Arrange
        when(tipoIncidenciaRepository.findById(1)).thenReturn(Optional.of(gol));

        // Act
        TipoIncidencia resultado = tipoIncidenciaService.buscarPorId(1);

        // Assert
        assertNotNull(resultado);
        assertEquals("Gol", resultado.getNombreIncidencia());
    }

    @Test
    void buscarPorId_CuandoNoExiste_DeberiaLanzarRuntimeException() {
        // Arrange
        when(tipoIncidenciaRepository.findById(99)).thenReturn(Optional.empty());

        // Act & Assert
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            tipoIncidenciaService.buscarPorId(99);
        });

        assertEquals("El Tipo de Incidencia con ID 99 no existe", exception.getMessage());
    }

    // --- Pruebas para modificarTipoIncidencia ---

    @Test
    void modificarTipoIncidencia_CuandoIdExiste_DeberiaActualizarYRetornarTrue() {
        // Arrange
        when(tipoIncidenciaRepository.existsById(1)).thenReturn(true);

        // Act
        boolean resultado = tipoIncidenciaService.modificarTipoIncidencia(1, gol);

        // Assert
        assertTrue(resultado);
        verify(tipoIncidenciaRepository, times(1)).save(gol);
        assertEquals(1, gol.getIdTipoIncidencia()); // Verifica que asigne correctamente el ID de la URL
    }

    @Test
    void modificarTipoIncidencia_CuandoIdNoExiste_DeberiaRetornarFalse() {
        // Arrange
        when(tipoIncidenciaRepository.existsById(99)).thenReturn(false);

        // Act
        boolean resultado = tipoIncidenciaService.modificarTipoIncidencia(99, gol);

        // Assert
        assertFalse(resultado);
        verify(tipoIncidenciaRepository, never()).save(any(TipoIncidencia.class));
    }

    // --- Pruebas para eliminarTipoIncidencia ---

    @Test
    void eliminarTipoIncidencia_CuandoIdExiste_DeberiaEliminarYRetornarTrue() {
        // Arrange
        when(tipoIncidenciaRepository.existsById(1)).thenReturn(true);

        // Act
        boolean resultado = tipoIncidenciaService.eliminarTipoIncidencia(1);

        // Assert
        assertTrue(resultado);
        verify(tipoIncidenciaRepository, times(1)).deleteById(1);
    }

    @Test
    void eliminarTipoIncidencia_CuandoIdNoExiste_DeberiaRetornarFalse() {
        // Arrange
        when(tipoIncidenciaRepository.existsById(99)).thenReturn(false);

        // Act
        boolean resultado = tipoIncidenciaService.eliminarTipoIncidencia(99);

        // Assert
        assertFalse(resultado);
        verify(tipoIncidenciaRepository, never()).deleteById(anyInt());
    }

    @Test
    void eliminarTipoIncidencia_CuandoFallaLaBaseDeDatos_DeberiaCapturarExceptionYRetornarFalse() {
        // Arrange
        when(tipoIncidenciaRepository.existsById(1)).thenReturn(true);
        // Simulamos un error (ej. una restricción de clave foránea porque el tipo ya está asignado a un partido)
        doThrow(new RuntimeException("Data integrity violation")).when(tipoIncidenciaRepository).deleteById(1);

        // Act
        boolean resultado = tipoIncidenciaService.eliminarTipoIncidencia(1);

        // Assert
        assertFalse(resultado);
        verify(tipoIncidenciaRepository, times(1)).deleteById(1);
    }
}
