package com.example.demo.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.example.demo.model.Lectura;
import com.example.demo.model.LecturaRepository;
import com.example.demo.model.NivelK;

@ExtendWith(MockitoExtension.class)
public class LecturaServiceTest {

    @Mock
    LecturaRepository repository;

    @InjectMocks
    private LecturaService service;

    // Una fecha pasada fija para las lecturas de prueba
    private final LocalDateTime fecha = LocalDateTime.now().minusHours(1).withNano(0);

    // Crea una lectura con los datos indicados (para no repetir código en cada test)
    private Lectura nuevaLectura(String paciente, double valor, LocalDateTime fechaHora) {
        Lectura lectura = new Lectura();
        lectura.setPacienteId(paciente);
        lectura.setTransmisorId("TX-01");
        lectura.setValor(valor);
        lectura.setFechaHora(fechaHora);
        return lectura;
    }

    // ===================== LEER =====================

    @Test
    @DisplayName("Comprueba que si no hay lecturas se obtiene una lista vacía")
    public void listarTodas_sinLecturas_listaVacia() {
        // Arrange (el mock devuelve una lista vacía por defecto)

        // Act
        List<Lectura> resultado = service.listarTodas();

        // Assert
        assertEquals(0, resultado.size());
        verify(repository).findAll();
    }

    @Test
    @DisplayName("Comprueba que se obtienen todas las lecturas guardadas")
    public void listarTodas_variasLecturas_listaConTodas() {
        // Arrange
        Lectura l1 = nuevaLectura("PAC-001", 4.2, fecha);
        Lectura l2 = nuevaLectura("PAC-002", 5.3, fecha);
        when(repository.findAll()).thenReturn(Arrays.asList(l1, l2));

        // Act
        List<Lectura> resultado = service.listarTodas();

        // Assert
        assertEquals(2, resultado.size());
        verify(repository).findAll();
    }

    @Test
    @DisplayName("Comprueba que se obtiene una lectura por su id")
    public void buscarPorId_lecturaExistente_lecturaObtenida() {
        // Arrange
        Lectura lectura = nuevaLectura("PAC-001", 4.2, fecha);
        when(repository.findById(1L)).thenReturn(Optional.of(lectura));

        // Act
        Optional<Lectura> resultado = service.buscarPorId(1L);

        // Assert
        assertTrue(resultado.isPresent());
        assertEquals(lectura, resultado.get());
        verify(repository).findById(1L);
    }

    @Test
    @DisplayName("Comprueba que buscar un id que no existe devuelve vacío")
    public void buscarPorId_lecturaNoExistente_vacio() {
        // Arrange
        when(repository.findById(99L)).thenReturn(Optional.empty());

        // Act
        Optional<Lectura> resultado = service.buscarPorId(99L);

        // Assert
        assertFalse(resultado.isPresent());
    }

    @Test
    @DisplayName("Comprueba que se obtienen las lecturas de un paciente")
    public void listarPorPaciente_pacienteConLecturas_lecturasDelPaciente() {
        // Arrange
        Lectura lectura = nuevaLectura("PAC-001", 4.2, fecha);
        when(repository.findByPacienteIdOrderByFechaHoraDesc("PAC-001")).thenReturn(Arrays.asList(lectura));

        // Act
        List<Lectura> resultado = service.listarPorPaciente("PAC-001");

        // Assert
        assertEquals(1, resultado.size());
        verify(repository).findByPacienteIdOrderByFechaHoraDesc("PAC-001");
    }

    // ===================== CREAR =====================

    @Test
    @DisplayName("Comprueba que se guarda una lectura válida con su nivel y sin el id que traiga")
    public void crear_lecturaValida_lecturaGuardada() {
        // Arrange
        Lectura lectura = nuevaLectura("PAC-001", 4.2, fecha);
        lectura.setId(50L);
        when(repository.existsByTransmisorIdAndFechaHora("TX-01", fecha)).thenReturn(false);
        when(repository.save(lectura)).thenReturn(lectura);

        // Act
        Lectura resultado = service.crear(lectura);

        // Assert
        assertEquals(NivelK.VERDE, resultado.getNivel());
        assertNull(resultado.getId());
        verify(repository).save(lectura);
    }

    @Test
    @DisplayName("Comprueba que si la lectura llega sin fecha se le pone la fecha actual")
    public void crear_sinFecha_fechaActualAsignada() {
        // Arrange
        Lectura lectura = nuevaLectura("PAC-001", 4.2, null);
        when(repository.save(lectura)).thenReturn(lectura);

        // Act
        Lectura resultado = service.crear(lectura);

        // Assert
        assertNotNull(resultado.getFechaHora());
        verify(repository).save(lectura);
    }

    @Test
    @DisplayName("Comprueba que no se guarda una lectura repetida del mismo transmisor y hora")
    public void crear_lecturaRepetida_lanzaExcepcion() {
        // Arrange
        Lectura lectura = nuevaLectura("PAC-001", 4.2, fecha);
        when(repository.existsByTransmisorIdAndFechaHora("TX-01", fecha)).thenReturn(true);

        // Act & Assert
        assertThrows(IllegalStateException.class, () -> {
            service.crear(lectura);
        });
        verify(repository, never()).save(any());
    }

    @Test
    @DisplayName("Comprueba que no se guarda una lectura sin paciente")
    public void crear_pacienteNull_lanzaExcepcion() {
        // Arrange
        Lectura lectura = nuevaLectura(null, 4.2, fecha);

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> {
            service.crear(lectura);
        });
        verify(repository, never()).save(any());
    }

    @Test
    @DisplayName("Comprueba que no se guarda una lectura con el paciente vacío")
    public void crear_pacienteVacio_lanzaExcepcion() {
        // Arrange
        Lectura lectura = nuevaLectura("  ", 4.2, fecha);

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> {
            service.crear(lectura);
        });
        verify(repository, never()).save(any());
    }

    @Test
    @DisplayName("Comprueba que no se guarda una lectura con valor 0")
    public void crear_valorCero_lanzaExcepcion() {
        // Arrange
        Lectura lectura = nuevaLectura("PAC-001", 0, fecha);

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> {
            service.crear(lectura);
        });
        verify(repository, never()).save(any());
    }

    @Test
    @DisplayName("Comprueba que no se guarda una lectura con valor negativo")
    public void crear_valorNegativo_lanzaExcepcion() {
        // Arrange
        Lectura lectura = nuevaLectura("PAC-001", -2.0, fecha);

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> {
            service.crear(lectura);
        });
        verify(repository, never()).save(any());
    }

    @Test
    @DisplayName("Comprueba que no se guarda una lectura con valor mayor que 10 mEq/L")
    public void crear_valorMayorQue10_lanzaExcepcion() {
        // Arrange
        Lectura lectura = nuevaLectura("PAC-001", 15.0, fecha);

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> {
            service.crear(lectura);
        });
        verify(repository, never()).save(any());
    }

    @Test
    @DisplayName("Comprueba que no se guarda una lectura con fecha futura")
    public void crear_fechaFutura_lanzaExcepcion() {
        // Arrange
        Lectura lectura = nuevaLectura("PAC-001", 4.2, LocalDateTime.now().plusDays(1));

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> {
            service.crear(lectura);
        });
        verify(repository, never()).save(any());
    }

    @ParameterizedTest
    @CsvSource({
            "2.99, ROJO",
            "3.0, AMBAR",
            "3.49, AMBAR",
            "3.5, VERDE",
            "5.0, VERDE",
            "5.01, AMBAR",
            "5.5, AMBAR",
            "5.51, ROJO"
    })
    @DisplayName("Comprueba que se asigna el color correcto en los límites de cada umbral (RF2)")
    public void crear_valoresLimite_nivelCorrecto(double valor, NivelK nivelEsperado) {
        // Arrange
        Lectura lectura = nuevaLectura("PAC-001", valor, fecha);
        when(repository.save(lectura)).thenReturn(lectura);

        // Act
        Lectura resultado = service.crear(lectura);

        // Assert
        assertEquals(nivelEsperado, resultado.getNivel());
    }

    // ===================== ACTUALIZAR =====================

    @Test
    @DisplayName("Comprueba que se actualiza una lectura y se recalcula su nivel")
    public void actualizar_lecturaExistente_lecturaActualizada() {
        // Arrange
        Lectura existente = nuevaLectura("PAC-001", 5.3, fecha);
        existente.setNivel(NivelK.AMBAR);
        Lectura datos = nuevaLectura("PAC-002", 4.6, fecha.minusMinutes(5));
        when(repository.findById(1L)).thenReturn(Optional.of(existente));
        when(repository.save(existente)).thenReturn(existente);

        // Act
        Optional<Lectura> resultado = service.actualizar(1L, datos);

        // Assert
        assertTrue(resultado.isPresent());
        assertEquals("PAC-002", resultado.get().getPacienteId());
        assertEquals(4.6, resultado.get().getValor());
        assertEquals(fecha.minusMinutes(5), resultado.get().getFechaHora());
        assertEquals(NivelK.VERDE, resultado.get().getNivel());
        verify(repository).save(existente);
    }

    @Test
    @DisplayName("Comprueba que si los datos nuevos no traen fecha se mantiene la original")
    public void actualizar_sinFecha_mantieneFechaOriginal() {
        // Arrange
        Lectura existente = nuevaLectura("PAC-001", 5.3, fecha);
        Lectura datos = nuevaLectura("PAC-001", 4.6, null);
        when(repository.findById(1L)).thenReturn(Optional.of(existente));
        when(repository.save(existente)).thenReturn(existente);

        // Act
        Optional<Lectura> resultado = service.actualizar(1L, datos);

        // Assert
        assertEquals(fecha, resultado.get().getFechaHora());
    }

    @Test
    @DisplayName("Comprueba que actualizar una lectura que no existe devuelve vacío y no guarda nada")
    public void actualizar_lecturaNoExistente_vacio() {
        // Arrange
        Lectura datos = nuevaLectura("PAC-001", 4.2, fecha);
        when(repository.findById(99L)).thenReturn(Optional.empty());

        // Act
        Optional<Lectura> resultado = service.actualizar(99L, datos);

        // Assert
        assertFalse(resultado.isPresent());
        verify(repository, never()).save(any());
    }

    @Test
    @DisplayName("Comprueba que no se actualiza una lectura con un valor no válido")
    public void actualizar_valorNoValido_lanzaExcepcion() {
        // Arrange
        Lectura existente = nuevaLectura("PAC-001", 5.3, fecha);
        Lectura datos = nuevaLectura("PAC-001", 15.0, fecha);
        when(repository.findById(1L)).thenReturn(Optional.of(existente));

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> {
            service.actualizar(1L, datos);
        });
        verify(repository, never()).save(any());
    }

    // ===================== BORRAR =====================

    @Test
    @DisplayName("Comprueba que se borra una lectura que existe")
    public void borrar_lecturaExistente_lecturaBorrada() {
        // Arrange
        when(repository.existsById(1L)).thenReturn(true);

        // Act
        boolean resultado = service.borrar(1L);

        // Assert
        assertTrue(resultado);
        verify(repository).deleteById(1L);
    }

    @Test
    @DisplayName("Comprueba que no se borra nada si la lectura no existe")
    public void borrar_lecturaNoExistente_devuelveFalse() {
        // Arrange
        when(repository.existsById(99L)).thenReturn(false);

        // Act
        boolean resultado = service.borrar(99L);

        // Assert
        assertFalse(resultado);
        verify(repository, never()).deleteById(any());
    }
}
