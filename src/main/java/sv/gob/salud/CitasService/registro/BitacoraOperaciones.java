package sv.gob.salud.CitasService.registro;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;
import java.util.function.Consumer;

/**
 * Bitácora en memoria de las últimas N operaciones del servicio. Está <b>acotada</b> a propósito: una
 * lista que solo crece mantiene referencias vivas a cada registro y, en un servicio que nunca se
 * detiene, termina en {@code OutOfMemoryError}. Al llegar a la capacidad se descarta el más antiguo,
 * que deja de ser alcanzable y el recolector puede liberarlo.
 *
 * <p>Es un {@link Consumer}, así que se conecta directo al Proxy: {@code ProxyCita.conRegistro(real, bitacora)}.
 */
public class BitacoraOperaciones implements Consumer<RegistroOperacion> {

    private final int capacidad;
    private final Deque<RegistroOperacion> registros = new ArrayDeque<>();

    public BitacoraOperaciones(int capacidad) {
        if (capacidad <= 0) {
            throw new IllegalArgumentException("La capacidad debe ser mayor que cero");
        }
        this.capacidad = capacidad;
    }

    @Override
    public synchronized void accept(RegistroOperacion registro) {
        if (registros.size() == capacidad) {
            registros.removeFirst();          // sale el más antiguo
        }
        registros.addLast(registro);
    }

    /** Copia de los registros guardados, del más antiguo al más reciente. */
    public synchronized List<RegistroOperacion> ultimas() {
        return List.copyOf(registros);
    }
}
