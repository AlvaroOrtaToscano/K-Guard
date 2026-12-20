package com.example.demo.model;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.time.LocalDateTime;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

public class LecturaTest {

    private Lectura lectura;

    @BeforeEach
    public void setUp() {
        lectura = new Lectura();
    }

    @Test
    @DisplayName("Comprueba que una lectura nueva empieza sin datos")
    public void lectura_Constructor_CamposVacios() {
        // Arrange (la lectura se crea en setUp)

        // Act
        Long id = lectura.getId();
        double valor = lectura.getValor();

        // Assert
        assertNull(id);
        assertEquals(0.0, valor);
        assertNull(lectura.getPacienteId());
        assertNull(lectura.getTransmisorId());
        assertNull(lectura.getFechaHora());
        assertNull(lectura.getNivel());
    }

    @Test
    @DisplayName("Comprueba que el id se guarda y se obtiene correctamente")
    public void id_getId_Correcto() {
        // Arrange
        Long id = 1L;
        lectura.setId(id);

        // Act
        Long idObtenido = lectura.getId();

        // Assert
        assertEquals(id, idObtenido);
    }

    @Test
    @DisplayName("Comprueba que el paciente se guarda y se obtiene correctamente")
    public void pacienteId_getPacienteId_Correcto() {
        // Arrange
        String paciente = "PAC-001";
        lectura.setPacienteId(paciente);

        // Act
        String pacienteObtenido = lectura.getPacienteId();

        // Assert
        assertEquals(paciente, pacienteObtenido);
    }

    @Test
    @DisplayName("Comprueba que el transmisor se guarda y se obtiene correctamente")
    public void transmisorId_getTransmisorId_Correcto() {
        // Arrange
        String transmisor = "TX-01";
        lectura.setTransmisorId(transmisor);

        // Act
        String transmisorObtenido = lectura.getTransmisorId();

        // Assert
        assertEquals(transmisor, transmisorObtenido);
    }

    @Test
    @DisplayName("Comprueba que el valor de potasio se guarda y se obtiene correctamente")
    public void valor_getValor_Correcto() {
        // Arrange
        double valor = 4.2;
        lectura.setValor(valor);

        // Act
        double valorObtenido = lectura.getValor();

        // Assert
        assertEquals(valor, valorObtenido);
    }

    @Test
    @DisplayName("Comprueba que la fecha y hora se guarda y se obtiene correctamente")
    public void fechaHora_getFechaHora_Correcto() {
        // Arrange
        LocalDateTime fecha = LocalDateTime.of(2026, 12, 7, 12, 40);
        lectura.setFechaHora(fecha);

        // Act
        LocalDateTime fechaObtenida = lectura.getFechaHora();

        // Assert
        assertEquals(fecha, fechaObtenida);
    }

    @Test
    @DisplayName("Comprueba que el nivel se guarda y se obtiene correctamente")
    public void nivel_getNivel_Correcto() {
        // Arrange
        lectura.setNivel(NivelK.AMBAR);

        // Act
        NivelK nivelObtenido = lectura.getNivel();

        // Assert
        assertEquals(NivelK.AMBAR, nivelObtenido);
    }

    @Test
    @DisplayName("Comprueba que el enumerado NivelK tiene los niveles VERDE, AMBAR y ROJO")
    public void nivelK_values_TresNiveles() {
        // Arrange
        NivelK[] esperados = { NivelK.VERDE, NivelK.AMBAR, NivelK.ROJO };

        // Act
        NivelK[] obtenidos = NivelK.values();

        // Assert
        assertArrayEquals(esperados, obtenidos);
        assertEquals(NivelK.ROJO, NivelK.valueOf("ROJO"));
    }
}
