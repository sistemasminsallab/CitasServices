package sv.gob.salud.CitasService;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import sv.gob.salud.CitasService.modelos.entidades.AgendaMedica;
import sv.gob.salud.CitasService.modelos.entidades.CambioEstado;
import sv.gob.salud.CitasService.modelos.entidades.Cita;
import sv.gob.salud.CitasService.modelos.entidades.RangoHorario;
import sv.gob.salud.CitasService.modelos.enums.EstadoCita;
import sv.gob.salud.CitasService.modelos.enums.Modalidad;
import sv.gob.salud.CitasService.modelos.enums.Prioridad;
import sv.gob.salud.CitasService.modelos.enums.TipoCita;
import sv.gob.salud.CitasService.repositorios.RepositorioMemoria;
import sv.gob.salud.CitasService.servicios.CitaServicio;

/** Cada cita recuerda por qué estados pasó: una lista de {@code record} que nadie puede alterar desde afuera. */
class HistorialEstadosTest {

    private CitaServicio servicio;
    private Cita cita;

    @BeforeEach
    void preparar() {
        RangoHorario jornada = new RangoHorario(1L, LocalTime.of(8, 0), LocalTime.of(12, 0), Modalidad.PRESENCIAL);
        AgendaMedica agenda = new AgendaMedica(1L, null, null, LocalDate.now().plusDays(1), jornada, 6, true);
        cita = agenda.agendarPresencial(10L, null, Prioridad.NORMAL, TipoCita.PRIMERA_VEZ,
                LocalTime.of(8, 0), LocalTime.of(8, 30), "C-1", null);
        RepositorioMemoria repositorio = new RepositorioMemoria(List.of(agenda));
        servicio = new CitaServicio(repositorio, repositorio, List.of());
    }

    @Test
    void unaCitaNuevaNoTieneHistorial() {
        assertTrue(cita.historialDeEstados().isEmpty());
    }

    @Test
    void cadaTransicionQuedaRegistradaEnOrden() {
        servicio.confirmarCita(10L);
        servicio.atenderCita(10L);
        List<CambioEstado> historial = servicio.historialDeCita(10L);
        assertEquals(2, historial.size());
        assertEquals(EstadoCita.PROGRAMADA, historial.get(0).anterior());
        assertEquals(EstadoCita.CONFIRMADA, historial.get(0).nuevo());
        assertEquals(EstadoCita.CONFIRMADA, historial.get(1).anterior());
        assertEquals(EstadoCita.ATENDIDA, historial.get(1).nuevo());
        assertFalse(historial.get(0).momento().isAfter(LocalDateTime.now()));
    }

    @Test
    void unaTransicionIlegalNoDejaRastro() {
        servicio.cancelarCita(10L);
        assertThrows(IllegalStateException.class, () -> servicio.confirmarCita(10L));   // CANCELADA es final
        assertEquals(1, servicio.historialDeCita(10L).size());
    }

    @Test
    void elHistorialEsUnaCopiaQueNadiePuedeModificar() {
        servicio.confirmarCita(10L);
        List<CambioEstado> copia = cita.historialDeEstados();
        assertThrows(UnsupportedOperationException.class, () -> copia.clear());
        servicio.atenderCita(10L);
        assertEquals(1, copia.size());                           // la copia vieja no se entera
        assertEquals(2, cita.historialDeEstados().size());
    }
}
