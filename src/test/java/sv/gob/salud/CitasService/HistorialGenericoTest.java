package sv.gob.salud.CitasService;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import org.junit.jupiter.api.Test;

import sv.gob.salud.CitasService.modelos.coleccion.Historial;
import sv.gob.salud.CitasService.modelos.entidades.AgendaMedica;
import sv.gob.salud.CitasService.modelos.entidades.RangoHorario;
import sv.gob.salud.CitasService.modelos.enums.Modalidad;
import sv.gob.salud.CitasService.registro.ProxyCita;
import sv.gob.salud.CitasService.registro.RegistroOperacion;
import sv.gob.salud.CitasService.repositorios.RepositorioMemoria;
import sv.gob.salud.CitasService.servicios.CitaServicio;
import sv.gob.salud.CitasService.servicios.OperacionesCita;

/** Historial&lt;T&gt;: una sola clase, acotada, que sirve para cualquier tipo de elemento y sin casts. */
class HistorialGenericoTest {

    @Test
    void conservaSoloLosUltimosN() {
        Historial<String> historial = new Historial<>(3);
        for (int i = 1; i <= 5; i++) {
            historial.accept("op" + i);
        }
        assertEquals(List.of("op3", "op4", "op5"), historial.elementos());
        assertEquals(3, historial.tamanio());
    }

    @Test
    void funcionaConCualquierTipoSinCasts() {
        Historial<Integer> numeros = new Historial<>(2);
        numeros.accept(10);
        numeros.accept(20);
        int suma = numeros.elementos().get(0) + numeros.elementos().get(1);   // Integer, no Object
        assertEquals(30, suma);
        int ultimo = numeros.ultimo().orElseThrow();
        assertEquals(20, ultimo);
    }

    @Test
    void ultimoDeUnHistorialVacioEsOptionalVacio() {
        assertTrue(new Historial<String>(2).ultimo().isEmpty());
    }

    @Test
    void filtraSinModificarLoGuardado() {
        Historial<String> historial = new Historial<>(5);
        historial.accept("confirmar");
        historial.accept("cancelar");
        historial.accept("confirmar");
        assertEquals(2, historial.filtrar(texto -> texto.equals("confirmar")).size());
        assertEquals(3, historial.tamanio());
    }

    @Test
    void entregaUnaCopiaQueNoSeModifica() {
        Historial<String> historial = new Historial<>(2);
        historial.accept("a");
        assertThrows(UnsupportedOperationException.class, () -> historial.elementos().add("b"));
    }

    @Test
    void rechazaCapacidadInvalidaYElementosNulos() {
        assertThrows(IllegalArgumentException.class, () -> new Historial<String>(0));
        assertThrows(NullPointerException.class, () -> new Historial<String>(2).accept(null));
    }

    @Test
    void sirveComoDestinoDelProxyDelServicio() {
        RangoHorario jornada = new RangoHorario(1L, LocalTime.of(8, 0), LocalTime.of(12, 0), Modalidad.PRESENCIAL);
        AgendaMedica agenda = new AgendaMedica(1L, null, null, LocalDate.now().plusDays(1), jornada, 6, true);
        RepositorioMemoria repositorio = new RepositorioMemoria(List.of(agenda));
        Historial<RegistroOperacion> bitacora = new Historial<>(2);       // el mismo Historial<T>, otro tipo
        OperacionesCita servicio = ProxyCita.conRegistro(new CitaServicio(repositorio, repositorio, List.of()), bitacora);

        servicio.listarCitas();
        servicio.listarAgendas();
        servicio.proximasCitas();

        List<String> metodos = bitacora.elementos().stream().map(RegistroOperacion::metodo).toList();
        assertEquals(List.of("listarAgendas", "proximasCitas"), metodos);   // listarCitas ya salió
    }
}
