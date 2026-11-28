package sv.gob.salud.CitasService.modelos.validacion;

import java.util.List;
import java.util.Objects;
import java.util.function.Function;

/** Resultado genérico: un valor válido o la lista completa e inmutable de errores. */
public record Resultado<T>(T valor, List<String> errores) {

    public Resultado {
        Objects.requireNonNull(errores, "La lista de errores es obligatoria");
        errores = List.copyOf(errores);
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

    /** Transforma el valor si es válido; si no, conserva los errores. */
    public <R> Resultado<R> mapear(Function<? super T, ? extends R> transformacion) {
        return esValido() ? Resultado.ok(transformacion.apply(valor)) : Resultado.fallo(errores);
    }

    public T obtenerOLanzar() {
        if (!esValido()) {
            throw new IllegalArgumentException(String.join("; ", errores));
        }
        return valor;
    }
}
