package sv.gob.salud.CitasService;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import sv.gob.salud.CitasService.modelos.entidades.AgendaMedica;
import sv.gob.salud.CitasService.modelos.entidades.RangoHorario;
import sv.gob.salud.CitasService.modelos.enums.Modalidad;
import sv.gob.salud.CitasService.repositorios.RepositorioMemoria;
import sv.gob.salud.CitasService.servicios.CitaServicio;

/** Práctica individual: índice ordenado por fecha (TreeMap) y su costo frente a recorrer todo. */
class PracticaAgendasPorFechaTest {

    private final LocalDate hoy = LocalDate.now();
    private final RangoHorario jornada = new RangoHorario(1L, LocalTime.of(8, 0), LocalTime.of(12, 0), Modalidad.PRESENCIAL);
    private RepositorioMemoria repositorio;
    private CitaServicio servicio;

    private AgendaMedica agenda(long id, int diasDesdeHoy) {
        return new AgendaMedica(id, null, null, hoy.plusDays(diasDesdeHoy), jornada, 6, true);
    }

    @BeforeEach
    void preparar() {
        // dos agendas el día 1, una el día 3, una el día 10 (a propósito, fuera de orden)
        repositorio = new RepositorioMemoria(List.of(agenda(3, 10), agenda(1, 1), agenda(2, 1), agenda(4, 3)));
        servicio = new CitaServicio(repositorio, repositorio, List.of());
    }

    // --- Parte A: índice por fecha ---

    @Test
    void agendasDeFechaDevuelveSoloLasDeEseDia() {
        List<Long> ids = servicio.agendasDeFecha(hoy.plusDays(1)).stream().map(AgendaMedica::getId).toList();
        assertEquals(List.of(1L, 2L), ids);
    }

    @Test
    void unDiaSinAgendasDevuelveListaVacia() {
        assertTrue(servicio.agendasDeFecha(hoy.plusDays(2)).isEmpty());
    }

    // --- Parte B: rangos con TreeMap ---

    @Test
    void agendasEntreIncluyeLosExtremosYVaOrdenadaPorFecha() {
        List<Long> ids = servicio.agendasEntre(hoy.plusDays(1), hoy.plusDays(3)).stream()
                .map(AgendaMedica::getId).toList();
        assertEquals(List.of(1L, 2L, 4L), ids);          // día 1, día 1 y día 3; el día 10 queda fuera
    }

    @Test
    void unRangoInvertidoSeRechaza() {
        assertThrows(IllegalArgumentException.class,
                () -> servicio.agendasEntre(hoy.plusDays(5), hoy.plusDays(1)));
    }

    // --- Parte C: el costo se mide ---

    @Test
    void elIndiceEsMuchoMasRapidoQueRecorrerTodasLasAgendas() {
        List<AgendaMedica> muchas = new ArrayList<>();
        for (long i = 1; i <= 20_000; i++) {
            muchas.add(agenda(i, (int) (i % 365)));
        }
        RepositorioMemoria grande = new RepositorioMemoria(muchas);
        LocalDate dia = hoy.plusDays(200);

        long t0 = System.nanoTime();
        int ingenuo = 0;
        for (int i = 0; i < 1_000; i++) {
            ingenuo = grande.buscarAgendas().stream().filter(a -> a.getFecha().equals(dia)).toList().size();
        }
        long tIngenuo = System.nanoTime() - t0;

        t0 = System.nanoTime();
        int conIndice = 0;
        for (int i = 0; i < 1_000; i++) {
            conIndice = grande.buscarAgendasPorFecha(dia).size();
        }
        long tIndice = System.nanoTime() - t0;

        assertEquals(ingenuo, conIndice);                                   // mismo resultado
        System.out.printf("recorrer todas: %,d ns; con índice: %,d ns%n", tIngenuo, tIndice);
        assertTrue(tIndice * 10 < tIngenuo, "el índice debería ser al menos 10 veces más rápido");
    }
}
