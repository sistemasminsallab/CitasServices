package sv.gob.salud.CitasService;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.lang.ref.WeakReference;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

import sv.gob.salud.CitasService.modelos.entidades.AgendaMedica;
import sv.gob.salud.CitasService.modelos.entidades.RangoHorario;
import sv.gob.salud.CitasService.modelos.enums.Modalidad;
import sv.gob.salud.CitasService.registro.BitacoraOperaciones;
import sv.gob.salud.CitasService.registro.ProxyCita;
import sv.gob.salud.CitasService.registro.RegistroOperacion;
import sv.gob.salud.CitasService.repositorios.RepositorioMemoria;
import sv.gob.salud.CitasService.servicios.CitaServicio;
import sv.gob.salud.CitasService.servicios.OperacionesCita;

/** La bitácora acotada no crece sin límite y deja que el recolector libere lo descartado. */
class BitacoraOperacionesTest {

    private static RegistroOperacion registro(String metodo) {
        return new RegistroOperacion(metodo, 1L);
    }

    @Test
    void conservaSoloLasUltimasN() {
        BitacoraOperaciones bitacora = new BitacoraOperaciones(3);
        for (int i = 1; i <= 5; i++) {
            bitacora.accept(registro("op" + i));
        }
        List<String> metodos = bitacora.ultimas().stream().map(RegistroOperacion::metodo).toList();
        assertEquals(List.of("op3", "op4", "op5"), metodos);       // salieron op1 y op2
    }

    @Test
    void rechazaUnaCapacidadInvalida() {
        assertThrows(IllegalArgumentException.class, () -> new BitacoraOperaciones(0));
    }

    @Test
    void sirveComoDestinoDelProxyDelServicio() {
        RangoHorario jornada = new RangoHorario(1L, LocalTime.of(8, 0), LocalTime.of(12, 0), Modalidad.PRESENCIAL);
        AgendaMedica agenda = new AgendaMedica(1L, null, null, LocalDate.now().plusDays(1), jornada, 6, true);
        RepositorioMemoria repositorio = new RepositorioMemoria(List.of(agenda));
        BitacoraOperaciones bitacora = new BitacoraOperaciones(2);
        OperacionesCita servicio = ProxyCita.conRegistro(new CitaServicio(repositorio, repositorio, List.of()), bitacora);

        servicio.listarCitas();
        servicio.listarAgendas();
        servicio.proximasCitas();

        List<String> metodos = bitacora.ultimas().stream().map(RegistroOperacion::metodo).toList();
        assertEquals(List.of("listarAgendas", "proximasCitas"), metodos);   // listarCitas ya salió
    }

    @Test
    void unaListaSinLimiteMantieneVivoElRegistroDescartado() throws InterruptedException {
        List<RegistroOperacion> sinLimite = new ArrayList<>();
        WeakReference<RegistroOperacion> primero = guardarYSoltar(sinLimite::add);
        sinLimite.add(registro("op2"));
        pedirRecoleccion(primero);
        assertNotNull(primero.get(), "mientras la lista lo referencia, el recolector no puede liberarlo");
    }

    @Test
    void laBitacoraAcotadaDejaQueElRecolectorLibereElRegistroDescartado() throws InterruptedException {
        BitacoraOperaciones bitacora = new BitacoraOperaciones(1);
        WeakReference<RegistroOperacion> primero = guardarYSoltar(bitacora);
        bitacora.accept(registro("op2"));                          // desplaza al primero: queda inalcanzable
        pedirRecoleccion(primero);
        assertNull(primero.get(), "el registro descartado ya no es alcanzable y el recolector lo libera");
    }

    /** Crea un registro, lo entrega al destino y devuelve solo una referencia débil: aquí no queda ninguna fuerte. */
    private static WeakReference<RegistroOperacion> guardarYSoltar(java.util.function.Consumer<RegistroOperacion> destino) {
        RegistroOperacion registro = registro("op1");
        destino.accept(registro);
        return new WeakReference<>(registro);
    }

    /** Sugiere varias veces la recolección (System.gc es solo una sugerencia, no una orden). */
    private static void pedirRecoleccion(WeakReference<RegistroOperacion> referencia) throws InterruptedException {
        for (int i = 0; i < 10 && referencia.get() != null; i++) {
            System.gc();
            Thread.sleep(50);
        }
    }
}
