package sv.gob.salud.CitasService;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

import sv.gob.salud.CitasService.dto.Pagina;
import sv.gob.salud.CitasService.modelos.entidades.AgendaMedica;
import sv.gob.salud.CitasService.modelos.entidades.Cita;
import sv.gob.salud.CitasService.modelos.entidades.RangoHorario;
import sv.gob.salud.CitasService.modelos.enums.Modalidad;
import sv.gob.salud.CitasService.modelos.enums.Prioridad;
import sv.gob.salud.CitasService.modelos.enums.TipoCita;
import sv.gob.salud.CitasService.repositorios.RepositorioMemoria;
import sv.gob.salud.CitasService.servicios.CitaServicio;

/** Pagina&lt;T&gt;: un record genérico que sirve para cualquier tipo, sin casts. */
class PaginaTest {

    @Test
    void recortaLaPaginaPedidaYCalculaLosTotales() {
        List<String> nombres = List.of("Ana", "Beto", "Carla", "Dani", "Eva");
        Pagina<String> segunda = Pagina.de(nombres, 1, 2);
        assertEquals(List.of("Carla", "Dani"), segunda.contenido());
        assertEquals(5, segunda.total());
        assertEquals(3, segunda.totalPaginas());
        assertFalse(segunda.esUltima());
        assertTrue(Pagina.de(nombres, 2, 2).esUltima());     // la última trae solo "Eva"
    }

    @Test
    void funcionaConCualquierTipoSinCasts() {
        Pagina<Integer> numeros = Pagina.de(List.of(10, 20, 30), 0, 2);
        int suma = numeros.contenido().get(0) + numeros.contenido().get(1);   // Integer, no Object
        assertEquals(30, suma);
    }

    @Test
    void unaPaginaFueraDeRangoEsVaciaPeroValida() {
        Pagina<String> lejana = Pagina.de(List.of("Ana"), 9, 5);
        assertTrue(lejana.contenido().isEmpty());
        assertEquals(1, lejana.total());
    }

    @Test
    void mapearConservaLosDatosDePaginacion() {
        Pagina<Integer> largos = Pagina.de(List.of("Ana", "Beto"), 0, 10).mapear(String::length);
        assertEquals(List.of(3, 4), largos.contenido());
        assertEquals(2, largos.total());
    }

    @Test
    void laPaginaCopiaLaListaQueRecibe() {
        List<String> origen = new ArrayList<>(List.of("Ana"));
        Pagina<String> pagina = new Pagina<>(origen, 0, 10, 1);
        origen.add("Beto");                                    // mutar el original después
        assertEquals(1, pagina.contenido().size());            // la página no se entera
        assertThrows(UnsupportedOperationException.class, () -> pagina.contenido().add("X"));
    }

    @Test
    void rechazaParametrosInvalidos() {
        assertThrows(IllegalArgumentException.class, () -> Pagina.de(List.of("Ana"), -1, 5));
        assertThrows(IllegalArgumentException.class, () -> Pagina.de(List.of("Ana"), 0, 0));
        assertThrows(NullPointerException.class, () -> new Pagina<String>(null, 0, 5, 0));
    }

    @Test
    void elServicioPaginaLasCitasOrdenadasPorId() {
        RangoHorario jornada = new RangoHorario(1L, LocalTime.of(8, 0), LocalTime.of(12, 0), Modalidad.PRESENCIAL);
        AgendaMedica agenda = new AgendaMedica(1L, null, null, LocalDate.now().plusDays(1), jornada, 6, true);
        for (int k = 0; k < 5; k++) {
            LocalTime inicio = LocalTime.of(8, 0).plusMinutes(30L * k);
            agenda.agendarPresencial(10L + k, null, Prioridad.NORMAL, TipoCita.PRIMERA_VEZ,
                    inicio, inicio.plusMinutes(25), "C-" + k, null);
        }
        RepositorioMemoria repositorio = new RepositorioMemoria(List.of(agenda));
        CitaServicio servicio = new CitaServicio(repositorio, repositorio, List.of());

        Pagina<Cita> pagina = servicio.listarCitasPaginadas(1, 2);
        assertEquals(List.of(12L, 13L), pagina.contenido().stream().map(Cita::getId).toList());
        assertEquals(5, pagina.total());
        assertEquals(3, pagina.totalPaginas());
    }
}
