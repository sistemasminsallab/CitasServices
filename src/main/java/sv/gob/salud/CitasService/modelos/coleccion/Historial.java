package sv.gob.salud.CitasService.modelos.coleccion;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.Predicate;

/**
 * Historial acotado de elementos de cualquier tipo {@code T}: conserva solo los últimos N y descarta
 * el más antiguo. Es genérico porque la lógica (cola con tope) no depende de qué se guarda: sirve para
 * los cambios de estado de una cita y para las operaciones que mide el Proxy, sin ningún {@code cast}.
 *
 * <p>Es un {@link Consumer}, así que se conecta directo al Proxy: {@code ProxyCita.conRegistro(real, historial)}.
 */
public class Historial<T> implements Consumer<T> {

    private final int capacidad;
    private final Deque<T> elementos = new ArrayDeque<>();

    public Historial(int capacidad) {
        if (capacidad <= 0) {
            throw new IllegalArgumentException("La capacidad debe ser mayor que cero");
        }
        this.capacidad = capacidad;
    }

    @Override
    public synchronized void accept(T elemento) {
        Objects.requireNonNull(elemento, "El elemento es obligatorio");
        if (elementos.size() == capacidad) {
            elementos.removeFirst();          // sale el más antiguo
        }
        elementos.addLast(elemento);
    }

    /** Copia de lo guardado, del más antiguo al más reciente. */
    public synchronized List<T> elementos() {
        return List.copyOf(elementos);
    }

    public synchronized Optional<T> ultimo() {
        return Optional.ofNullable(elementos.peekLast());
    }

    /** Los elementos que cumplen la condición, sin modificar el historial. */
    public synchronized List<T> filtrar(Predicate<? super T> condicion) {
        return elementos.stream().filter(condicion).toList();
    }

    public synchronized int tamanio() {
        return elementos.size();
    }

    public int capacidad() {
        return capacidad;
    }
}
