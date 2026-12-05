package sv.gob.salud.CitasService.modelos.validacion;

import java.util.List;
import java.util.Objects;
import java.util.function.Function;

/**
 * Resultado de una validación sobre un valor de tipo {@code T}: o el valor es válido, o trae la lista
 * <b>completa</b> de errores. Es un {@code record} genérico: el mismo código sirve para validar una
 * solicitud, un texto o cualquier otro tipo, y quien lo recibe no necesita ningún {@code cast}.
 *
 * <p>Sirve para decirle al usuario todo lo que está mal de una vez, no solo el primer error.
 */
public record Resultado<T>(T valor, List<String> errores) {

    public Resultado {
        Objects.requireNonNull(errores, "La lista de errores es obligatoria");
        errores = List.copyOf(errores);                       // copia defensiva: nadie la altera desde afuera
        if (errores.isEmpty() && valor == null) {
            throw new IllegalArgumentException("Un resultado válido necesita un valor");
        }
        if (!errores.isEmpty() && valor != null) {
            throw new IllegalArgumentException("Un resultado con errores no lleva valor");
        }
    }

    public static <T> Resultado<T> ok(T valor) {
        return new Resultado<>(valor, List.of());
    }

    public static <T> Resultado<T> fallo(List<String> errores) {
        return new Resultado<>(null, errores);
    }

    public boolean esValido() {
        return errores.isEmpty();
    }

    /** Transforma el valor si es válido; si no, conserva los mismos errores. */
    public <R> Resultado<R> mapear(Function<? super T, ? extends R> transformacion) {
        return esValido() ? Resultado.ok(transformacion.apply(valor)) : Resultado.fallo(errores);
    }

    /** Devuelve el valor, o lanza una sola excepción con todos los errores unidos. */
    public T obtenerOLanzar() {
        if (!esValido()) {
            throw new IllegalArgumentException(String.join("; ", errores));
        }
        return valor;
    }
}
