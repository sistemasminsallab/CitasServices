package sv.gob.salud.CitasService;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.LocalDate;

import org.junit.jupiter.api.Test;

import sv.gob.salud.CitasService.modelos.entidades.Establecimiento;
import sv.gob.salud.CitasService.modelos.entidades.Expediente;
import sv.gob.salud.CitasService.modelos.entidades.Paciente;
import sv.gob.salud.CitasService.modelos.enums.Genero;

/** Establecimiento y Expediente como objetos de valor: validados al crearse e iguales por contenido. */
class EntidadesComoRecordTest {

    @Test
    void dosEstablecimientosConLosMismosDatosSonIgualesPeroSonDosObjetos() {
        Establecimiento a = new Establecimiento(1L, "UMS-01", "Unidad Médica San Salvador", "Centro");
        Establecimiento b = new Establecimiento(1L, "UMS-01", "Unidad Médica San Salvador", "Centro");
        assertNotSame(a, b);
        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());
    }

    @Test
    void elEstablecimientoLimpiaEspaciosYRechazaDatosVacios() {
        Establecimiento e = new Establecimiento(1L, "  UMS-01 ", " Unidad Médica ", "   ");
        assertEquals("UMS-01", e.codigo());
        assertEquals("Unidad Médica", e.nombre());
        assertEquals(null, e.direccion());                      // la dirección es opcional
        assertThrows(IllegalArgumentException.class, () -> new Establecimiento(1L, " ", "Unidad", null));
        assertThrows(IllegalArgumentException.class, () -> new Establecimiento(1L, "UMS-01", null, null));
        assertThrows(NullPointerException.class, () -> new Establecimiento(null, "UMS-01", "Unidad", null));
    }

    @Test
    void elExpedienteExigeNumeroYPaciente() {
        Paciente paciente = new Paciente("00000001-8", "Luis", "Pérez", Genero.MASCULINO,
                LocalDate.of(1990, 5, 20), "7000-1111", "luis@correo.com", "1234-24");
        Expediente expediente = new Expediente(1L, " EXP-001 ", paciente);
        assertEquals("EXP-001", expediente.numero());
        assertEquals(paciente, expediente.paciente());
        assertThrows(IllegalArgumentException.class, () -> new Expediente(1L, "", paciente));
        assertThrows(NullPointerException.class, () -> new Expediente(1L, "EXP-001", null));
    }
}
