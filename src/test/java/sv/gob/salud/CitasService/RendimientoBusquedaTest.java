package sv.gob.salud.CitasService;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import sv.gob.salud.CitasService.modelos.entidades.AgendaMedica;
import sv.gob.salud.CitasService.modelos.entidades.RangoHorario;
import sv.gob.salud.CitasService.modelos.enums.Modalidad;
import sv.gob.salud.CitasService.modelos.enums.Prioridad;
import sv.gob.salud.CitasService.modelos.enums.TipoCita;
import sv.gob.salud.CitasService.repositorios.RepositorioMemoria;

/** Costo de buscar una cita por id cuando el sistema ya tiene miles de citas. */
class RendimientoBusquedaTest {

    private static final int AGENDAS = 200;
    private static final int CITAS_POR_AGENDA = 48;          // una cita cada 30 minutos
    private static final int BUSQUEDAS = 10_000;

    private RepositorioMemoria repositorio;

    @BeforeEach
    void preparar() {
        RangoHorario jornada = new RangoHorario(1L, LocalTime.of(0, 0), LocalTime.of(23, 59), Modalidad.PRESENCIAL);
        List<AgendaMedica> agendas = new ArrayList<>();
        long id = 1;
        for (long a = 1; a <= AGENDAS; a++) {
            AgendaMedica agenda = new AgendaMedica(a, null, null, LocalDate.now().plusDays(1), jornada,
                    CITAS_POR_AGENDA, true);
            for (int k = 0; k < CITAS_POR_AGENDA; k++) {
                LocalTime inicio = LocalTime.of(0, 0).plusMinutes(30L * k);
                agenda.agendarPresencial(id++, null, Prioridad.NORMAL, TipoCita.PRIMERA_VEZ,
                        inicio, inicio.plusMinutes(25), "C-" + k, null);
            }
            agendas.add(agenda);
        }
        repositorio = new RepositorioMemoria(agendas);
    }

    @Test
    void buscarPorIdNoDebeRecorrerNiOrdenarTodasLasCitas() {
        long total = (long) AGENDAS * CITAS_POR_AGENDA;
        long inicio = System.nanoTime();
        for (int i = 0; i < BUSQUEDAS; i++) {
            long idBuscado = 1 + (i * 7919L) % total;     // ids repartidos por todo el sistema
            assertEquals(idBuscado, repositorio.buscarCitaPorId(idBuscado).orElseThrow().getId());
        }
        long milisegundos = Duration.ofNanos(System.nanoTime() - inicio).toMillis();
        System.out.println("buscarCitaPorId x" + BUSQUEDAS + " sobre " + total + " citas: " + milisegundos + " ms");
        assertTrue(milisegundos < 1_000, "tardó " + milisegundos + " ms: cada búsqueda recorre y ordena todas las citas");
    }
}
