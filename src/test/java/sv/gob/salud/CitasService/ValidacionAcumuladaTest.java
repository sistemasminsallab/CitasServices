package sv.gob.salud.CitasService;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalTime;
import java.util.List;

import org.junit.jupiter.api.Test;

import sv.gob.salud.CitasService.dto.AgendarCitaSolicitud;
import sv.gob.salud.CitasService.modelos.enums.Modalidad;
import sv.gob.salud.CitasService.modelos.validacion.Resultado;
import sv.gob.salud.CitasService.repositorios.RepositorioMemoria;
import sv.gob.salud.CitasService.servicios.CitaServicio;

/** Resultado&lt;T&gt;: un valor válido o la lista completa de errores, sin lanzar al primero que aparezca. */
class ValidacionAcumuladaTest {

    @Test
    void unResultadoValidoLlevaSuValorYNingunError() {
        Resultado<String> ok = Resultado.ok("Ana");
        assertTrue(ok.esValido());
        assertEquals("Ana", ok.obtenerOLanzar());
        assertTrue(ok.errores().isEmpty());
    }

    @Test
    void unResultadoConErroresLosEntregaTodosJuntos() {
        Resultado<String> fallo = Resultado.fallo(List.of("falta A", "falta B"));
        assertFalse(fallo.esValido());
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class, fallo::obtenerOLanzar);
        assertEquals("falta A; falta B", e.getMessage());
    }

    @Test
    void mapearTransformaElValorOConservaLosErrores() {
        int longitud = Resultado.ok("Ana").mapear(String::length).obtenerOLanzar();
        assertEquals(3, longitud);
        Resultado<Integer> conErrores = Resultado.<String>fallo(List.of("falta A")).mapear(String::length);
        assertEquals(List.of("falta A"), conErrores.errores());
    }

    @Test
    void laListaDeErroresSeCopiaYNoCambiaDesdeAfuera() {
        List<String> origen = new java.util.ArrayList<>(List.of("falta A"));
        Resultado<String> fallo = Resultado.fallo(origen);
        origen.add("falta B");
        assertEquals(1, fallo.errores().size());
        assertThrows(UnsupportedOperationException.class, () -> fallo.errores().add("X"));
    }

    @Test
    void unaSolicitudCompletaEsValida() {
        var solicitud = new AgendarCitaSolicitud(1L, Modalidad.PRESENCIAL, LocalTime.of(8, 0), LocalTime.of(8, 30));
        assertTrue(solicitud.validar().esValido());
    }

    @Test
    void unaSolicitudVaciaReportaTodosSusErroresALaVez() {
        var vacia = new AgendarCitaSolicitud(null, null, null, null);
        assertEquals(List.of(
                "La agenda es obligatoria",
                "La modalidad es obligatoria",
                "La hora de inicio es obligatoria",
                "La hora de fin es obligatoria"), vacia.validar().errores());
    }

    @Test
    void unHorarioInvertidoSeReportaJuntoConOtrosErrores() {
        var solicitud = new AgendarCitaSolicitud(null, Modalidad.VIRTUAL, LocalTime.of(9, 0), LocalTime.of(8, 0));
        assertEquals(List.of("La agenda es obligatoria", "La hora de inicio debe ser anterior a la hora de fin"),
                solicitud.validar().errores());
    }

    @Test
    void elServicioRechazaUnaSolicitudInvalidaConTodosLosMensajes() {
        RepositorioMemoria repositorio = new RepositorioMemoria(List.of());
        CitaServicio servicio = new CitaServicio(repositorio, repositorio, List.of());
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> servicio.agendar(new AgendarCitaSolicitud(null, null, LocalTime.of(8, 0), null)));
        assertEquals("La agenda es obligatoria; La modalidad es obligatoria; La hora de fin es obligatoria",
                e.getMessage());
    }
}
