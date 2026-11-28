package sv.gob.salud.CitasService;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import sv.gob.salud.CitasService.modelos.entidades.AgendaMedica;
import sv.gob.salud.CitasService.modelos.entidades.Cita;
import sv.gob.salud.CitasService.modelos.entidades.HuecoLibre;
import sv.gob.salud.CitasService.modelos.entidades.RangoHorario;
import sv.gob.salud.CitasService.modelos.enums.EstadoCita;
import sv.gob.salud.CitasService.modelos.enums.Modalidad;
import sv.gob.salud.CitasService.modelos.enums.Prioridad;
import sv.gob.salud.CitasService.modelos.enums.TipoCita;
import sv.gob.salud.CitasService.repositorios.RepositorioMemoria;
import sv.gob.salud.CitasService.servicios.CitaServicio;

/** Los huecos libres se calculan a partir de las citas activas de la agenda. */
class HuecosLibresTest {

    private AgendaMedica agenda;
    private CitaServicio servicio;

    private Cita cita(long id, int horaInicio, int minutoInicio, int horaFin, int minutoFin) {
        return agenda.agendarPresencial(id, null, Prioridad.NORMAL, TipoCita.PRIMERA_VEZ,
                LocalTime.of(horaInicio, minutoInicio), LocalTime.of(horaFin, minutoFin), "C-1", null);
    }

    @BeforeEach
    void preparar() {
        RangoHorario jornada = new RangoHorario(1L, LocalTime.of(8, 0), LocalTime.of(12, 0), Modalidad.PRESENCIAL);
        agenda = new AgendaMedica(1L, null, null, LocalDate.now().plusDays(1), jornada, 6, true);
        RepositorioMemoria repositorio = new RepositorioMemoria(List.of(agenda));
        servicio = new CitaServicio(repositorio, repositorio, List.of());
    }

    @Test
    void unaAgendaSinCitasTieneLaJornadaCompletaLibre() {
        assertEquals(List.of(new HuecoLibre(LocalTime.of(8, 0), LocalTime.of(12, 0))), agenda.huecosLibres(30));
    }

    @Test
    void losHuecosQuedanEntreLasCitasEnOrdenCronologico() {
        cita(2, 9, 0, 10, 0);
        cita(1, 8, 0, 8, 30);
        assertEquals(List.of(
                new HuecoLibre(LocalTime.of(8, 30), LocalTime.of(9, 0)),
                new HuecoLibre(LocalTime.of(10, 0), LocalTime.of(12, 0))), agenda.huecosLibres(30));
    }

    @Test
    void sePuedePedirUnaDuracionMinima() {
        cita(1, 8, 0, 8, 30);
        cita(2, 9, 0, 10, 0);
        assertEquals(List.of(new HuecoLibre(LocalTime.of(10, 0), LocalTime.of(12, 0))), agenda.huecosLibres(45));
        assertEquals(120, agenda.huecosLibres(45).get(0).duracionMinutos());
    }

    @Test
    void unaCitaCanceladaLiberaSuHueco() {
        Cita primera = cita(1, 8, 0, 9, 0);
        cita(2, 10, 0, 11, 0);
        primera.cambiarEstadoCita(EstadoCita.CANCELADA);
        assertEquals(List.of(
                new HuecoLibre(LocalTime.of(8, 0), LocalTime.of(10, 0)),
                new HuecoLibre(LocalTime.of(11, 0), LocalTime.of(12, 0))), agenda.huecosLibres(30));
    }

    @Test
    void unaAgendaLlenaOInactivaNoOfreceHuecos() {
        RangoHorario jornada = new RangoHorario(2L, LocalTime.of(8, 0), LocalTime.of(12, 0), Modalidad.PRESENCIAL);
        AgendaMedica pequena = new AgendaMedica(2L, null, null, LocalDate.now().plusDays(1), jornada, 1, true);
        pequena.agendarPresencial(1L, null, Prioridad.NORMAL, TipoCita.PRIMERA_VEZ,
                LocalTime.of(8, 0), LocalTime.of(8, 30), "C-1", null);
        assertTrue(pequena.huecosLibres(30).isEmpty());
        AgendaMedica inactiva = new AgendaMedica(3L, null, null, LocalDate.now().plusDays(1), jornada, 6, false);
        assertTrue(inactiva.huecosLibres(30).isEmpty());
    }

    @Test
    void rechazaUnaDuracionInvalida() {
        assertThrows(IllegalArgumentException.class, () -> agenda.huecosLibres(0));
        assertThrows(IllegalArgumentException.class, () -> new HuecoLibre(LocalTime.of(9, 0), LocalTime.of(9, 0)));
    }

    @Test
    void elServicioConsultaLosHuecosPorIdDeAgenda() {
        cita(1, 8, 0, 8, 30);
        assertEquals(List.of(new HuecoLibre(LocalTime.of(8, 30), LocalTime.of(12, 0))), servicio.huecosLibres(1L, 30));
    }
}
