package com.example.demo.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.time.LocalDateTime;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

// Pruebas de la entidad Lectura
// Patrón de nombres: metodo_situacion_resultadoEsperado
class LecturaTest {

    @Test
    @DisplayName("Una lectura nueva empieza con todos sus campos vacíos")
    void constructor_lecturaNueva_camposVacios() {
        // Arrange + Act
        Lectura lectura = new Lectura();

        // Assert
        assertNull(lectura.getId());
        assertNull(lectura.getPacienteId());
        assertNull(lectura.getTransmisorId());
        assertEquals(0.0, lectura.getValor());
        assertNull(lectura.getFechaHora());
        assertNull(lectura.getNivel());
    }

    @Test
    @DisplayName("Los setters guardan los datos y los getters los devuelven")
    void settersYGetters_datosValidos_devuelvenLosMismosDatos() {
        // Arrange
        Lectura lectura = new Lectura();
        LocalDateTime fecha = LocalDateTime.of(2026, 12, 1, 10, 30);

        // Act
        lectura.setId(1L);
        lectura.setPacienteId("P001");
        lectura.setTransmisorId("T001");
        lectura.setValor(4.2);
        lectura.setFechaHora(fecha);
        lectura.setNivel(NivelK.VERDE);

        // Assert
        assertEquals(1L, lectura.getId());
        assertEquals("P001", lectura.getPacienteId());
        assertEquals("T001", lectura.getTransmisorId());
        assertEquals(4.2, lectura.getValor());
        assertEquals(fecha, lectura.getFechaHora());
        assertEquals(NivelK.VERDE, lectura.getNivel());
    }

    @Test
    @DisplayName("El nivel de potasio solo puede ser VERDE, AMBAR o ROJO")
    void nivelK_valores_sonVerdeAmbarRojo() {
        // Arrange + Act
        NivelK[] niveles = NivelK.values();

        // Assert
        assertEquals(3, niveles.length);
        assertEquals(NivelK.VERDE, NivelK.valueOf("VERDE"));
        assertEquals(NivelK.AMBAR, NivelK.valueOf("AMBAR"));
        assertEquals(NivelK.ROJO, NivelK.valueOf("ROJO"));
    }
}
