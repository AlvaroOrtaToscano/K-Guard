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

// Pruebas del servicio LecturaService
// El repositorio (JpaRepository) está simulado con Mockito: no se usa base de datos
// Patrón de nombres: metodo_situacion_resultadoEsperado
@ExtendWith(MockitoExtension.class)
class LecturaServiceTest {

    @Mock
    private LecturaRepository repository;

    @InjectMocks
    private LecturaService service;

    private static final LocalDateTime FECHA = LocalDateTime.of(2026, 12, 1, 10, 30);

    // Crea una lectura de prueba
    private Lectura nuevaLectura(String paciente, double valor, LocalDateTime fecha) {
        Lectura lectura = new Lectura();
        lectura.setPacienteId(paciente);
        lectura.setTransmisorId("T001");
        lectura.setValor(valor);
        lectura.setFechaHora(fecha);
        return lectura;
    }

    // ---------- LEER ----------

    @Test
    @DisplayName("listarTodas devuelve todas las lecturas del repositorio")
    void listarTodas_hayLecturas_devuelveLista() {
        // Arrange
        List<Lectura> lecturas = List.of(nuevaLectura("P001", 4.2, FECHA), nuevaLectura("P002", 5.3, FECHA));
        when(repository.findAll()).thenReturn(lecturas);

        // Act
        List<Lectura> resultado = service.listarTodas();

        // Assert
        assertEquals(2, resultado.size());
        verify(repository).findAll();
    }

    @Test
    @DisplayName("buscarPorId devuelve la lectura si existe")
    void buscarPorId_idExistente_devuelveLectura() {
        // Arrange
        Lectura lectura = nuevaLectura("P001", 4.2, FECHA);
        when(repository.findById(1L)).thenReturn(Optional.of(lectura));

        // Act
        Optional<Lectura> resultado = service.buscarPorId(1L);

        // Assert
        assertTrue(resultado.isPresent());
        assertEquals("P001", resultado.get().getPacienteId());
    }

    @Test
    @DisplayName("buscarPorId devuelve vacío si la lectura no existe")
    void buscarPorId_idInexistente_devuelveVacio() {
        // Arrange
        when(repository.findById(999L)).thenReturn(Optional.empty());

        // Act
        Optional<Lectura> resultado = service.buscarPorId(999L);

        // Assert
        assertTrue(resultado.isEmpty());
    }

    @Test
    @DisplayName("listarPorPaciente devuelve las lecturas de ese paciente")
    void listarPorPaciente_pacienteConLecturas_devuelveSusLecturas() {
        // Arrange
        when(repository.findByPacienteIdOrderByFechaHoraDesc("P001"))
                .thenReturn(List.of(nuevaLectura("P001", 4.2, FECHA)));

        // Act
        List<Lectura> resultado = service.listarPorPaciente("P001");

        // Assert
        assertEquals(1, resultado.size());
        assertEquals("P001", resultado.get(0).getPacienteId());
    }

    // ---------- CREAR ----------

    @ParameterizedTest(name = "{0} mEq/L -> {1}")
    @CsvSource({
            "2.8, ROJO", "3.0, AMBAR", "3.2, AMBAR", "3.5, VERDE", "4.2, VERDE",
            "5.0, VERDE", "5.3, AMBAR", "5.5, AMBAR", "5.7, ROJO", "6.4, ROJO"
    })
    @DisplayName("crear clasifica la lectura según los umbrales (VERDE, AMBAR, ROJO)")
    void crear_valorValido_clasificaNivel(double valor, NivelK esperado) {
        // Arrange
        Lectura lectura = nuevaLectura("P001", valor, FECHA);
        when(repository.existsByTransmisorIdAndFechaHora("T001", FECHA)).thenReturn(false);
        when(repository.save(any(Lectura.class))).thenAnswer(inv -> inv.getArgument(0));

        // Act
        Lectura resultado = service.crear(lectura);

        // Assert
        assertEquals(esperado, resultado.getNivel());
        verify(repository).save(lectura);
    }

    @Test
    @DisplayName("crear pone la fecha actual si la lectura llega sin fecha")
    void crear_sinFecha_poneFechaActual() {
        // Arrange
        Lectura lectura = nuevaLectura("P001", 4.2, null);
        when(repository.existsByTransmisorIdAndFechaHora(any(), any())).thenReturn(false);
        when(repository.save(any(Lectura.class))).thenAnswer(inv -> inv.getArgument(0));

        // Act
        Lectura resultado = service.crear(lectura);

        // Assert
        assertNotNull(resultado.getFechaHora());
        assertFalse(resultado.getFechaHora().isAfter(LocalDateTime.now()));
    }

    @Test
    @DisplayName("crear ignora el id que venga y deja que lo ponga la base de datos")
    void crear_conId_borraElId() {
        // Arrange
        Lectura lectura = nuevaLectura("P001", 4.2, FECHA);
        lectura.setId(50L);
        when(repository.existsByTransmisorIdAndFechaHora("T001", FECHA)).thenReturn(false);
        when(repository.save(any(Lectura.class))).thenAnswer(inv -> inv.getArgument(0));

        // Act
        Lectura resultado = service.crear(lectura);

        // Assert
        assertNull(resultado.getId());
    }

    @Test
    @DisplayName("crear da error si la lectura del transmisor ya estaba guardada")
    void crear_lecturaRepetida_lanzaIllegalStateException() {
        // Arrange
        Lectura lectura = nuevaLectura("P001", 4.2, FECHA);
        when(repository.existsByTransmisorIdAndFechaHora("T001", FECHA)).thenReturn(true);

        // Act + Assert
        assertThrows(IllegalStateException.class, () -> service.crear(lectura));
        verify(repository, never()).save(any());
    }

    @Test
    @DisplayName("crear da error si no se indica el paciente")
    void crear_sinPaciente_lanzaIllegalArgumentException() {
        // Arrange
        Lectura lectura = nuevaLectura(null, 4.2, FECHA);

        // Act + Assert
        IllegalArgumentException error = assertThrows(IllegalArgumentException.class, () -> service.crear(lectura));
        assertEquals("La lectura tiene que indicar el paciente.", error.getMessage());
        verify(repository, never()).save(any());
    }

    @Test
    @DisplayName("crear da error si el paciente está en blanco")
    void crear_pacienteEnBlanco_lanzaIllegalArgumentException() {
        // Arrange
        Lectura lectura = nuevaLectura("   ", 4.2, FECHA);

        // Act + Assert
        assertThrows(IllegalArgumentException.class, () -> service.crear(lectura));
        verify(repository, never()).save(any());
    }

    @ParameterizedTest(name = "valor = {0}")
    @CsvSource({ "0", "-1", "10.5", "15" })
    @DisplayName("crear da error si el valor de potasio está fuera de rango (0-10)")
    void crear_valorFueraDeRango_lanzaIllegalArgumentException(double valor) {
        // Arrange
        Lectura lectura = nuevaLectura("P001", valor, FECHA);

        // Act + Assert
        IllegalArgumentException error = assertThrows(IllegalArgumentException.class, () -> service.crear(lectura));
        assertEquals("El valor de potasio no es válido (debe estar entre 0 y 10 mEq/L).", error.getMessage());
        verify(repository, never()).save(any());
    }

    @Test
    @DisplayName("crear da error si la fecha de la lectura es futura")
    void crear_fechaFutura_lanzaIllegalArgumentException() {
        // Arrange
        Lectura lectura = nuevaLectura("P001", 4.2, LocalDateTime.now().plusDays(1));

        // Act + Assert
        IllegalArgumentException error = assertThrows(IllegalArgumentException.class, () -> service.crear(lectura));
        assertEquals("La fecha de la lectura no puede ser futura.", error.getMessage());
        verify(repository, never()).save(any());
    }

    // ---------- ACTUALIZAR ----------

    @Test
    @DisplayName("actualizar cambia los datos y vuelve a clasificar la lectura")
    void actualizar_idExistente_actualizaYReclasifica() {
        // Arrange
        Lectura guardada = nuevaLectura("P001", 4.2, FECHA);
        guardada.setId(1L);
        guardada.setNivel(NivelK.VERDE);
        Lectura datos = nuevaLectura("P001", 6.4, FECHA.minusHours(1));
        when(repository.findById(1L)).thenReturn(Optional.of(guardada));
        when(repository.save(any(Lectura.class))).thenAnswer(inv -> inv.getArgument(0));

        // Act
        Optional<Lectura> resultado = service.actualizar(1L, datos);

        // Assert
        assertTrue(resultado.isPresent());
        assertEquals(6.4, resultado.get().getValor());
        assertEquals(NivelK.ROJO, resultado.get().getNivel());
        assertEquals(FECHA.minusHours(1), resultado.get().getFechaHora());
    }

    @Test
    @DisplayName("actualizar mantiene la fecha antigua si no se manda una nueva")
    void actualizar_sinFecha_mantieneFechaAnterior() {
        // Arrange
        Lectura guardada = nuevaLectura("P001", 4.2, FECHA);
        Lectura datos = nuevaLectura("P001", 3.2, null);
        when(repository.findById(1L)).thenReturn(Optional.of(guardada));
        when(repository.save(any(Lectura.class))).thenAnswer(inv -> inv.getArgument(0));

        // Act
        Optional<Lectura> resultado = service.actualizar(1L, datos);

        // Assert
        assertEquals(FECHA, resultado.get().getFechaHora());
        assertEquals(NivelK.AMBAR, resultado.get().getNivel());
    }

    @Test
    @DisplayName("actualizar devuelve vacío si la lectura no existe")
    void actualizar_idInexistente_devuelveVacio() {
        // Arrange
        when(repository.findById(999L)).thenReturn(Optional.empty());

        // Act
        Optional<Lectura> resultado = service.actualizar(999L, nuevaLectura("P001", 4.2, FECHA));

        // Assert
        assertTrue(resultado.isEmpty());
        verify(repository, never()).save(any());
    }

    @Test
    @DisplayName("actualizar da error si los datos nuevos no son válidos")
    void actualizar_valorNoValido_lanzaIllegalArgumentException() {
        // Arrange
        Lectura guardada = nuevaLectura("P001", 4.2, FECHA);
        when(repository.findById(1L)).thenReturn(Optional.of(guardada));

        // Act + Assert
        assertThrows(IllegalArgumentException.class,
                () -> service.actualizar(1L, nuevaLectura("P001", 15, FECHA)));
        verify(repository, never()).save(any());
    }

    // ---------- BORRAR ----------

    @Test
    @DisplayName("borrar elimina la lectura y devuelve true si existe")
    void borrar_idExistente_devuelveTrue() {
        // Arrange
        when(repository.existsById(1L)).thenReturn(true);

        // Act
        boolean resultado = service.borrar(1L);

        // Assert
        assertTrue(resultado);
        verify(repository).deleteById(1L);
    }

    @Test
    @DisplayName("borrar devuelve false y no borra nada si la lectura no existe")
    void borrar_idInexistente_devuelveFalse() {
        // Arrange
        when(repository.existsById(999L)).thenReturn(false);

        // Act
        boolean resultado = service.borrar(999L);

        // Assert
        assertFalse(resultado);
        verify(repository, never()).deleteById(any());
    }
}
