package sv.gob.salud.CitasService.dto;

import java.util.List;
import java.util.Objects;
import java.util.function.Function;

/**
 * Una página de resultados de cualquier tipo {@code T}. Es un {@code record} genérico: el mismo código
 * sirve para citas, agendas o texto, y el compilador verifica el tipo sin ningún {@code cast}.
 */
public record Pagina<T>(List<T> contenido, int numero, int tamanio, long total) {

    public Pagina {
        Objects.requireNonNull(contenido, "El contenido es obligatorio");
        if (numero < 0) {
            throw new IllegalArgumentException("El número de página no puede ser negativo");
        }
        if (tamanio <= 0) {
            throw new IllegalArgumentException("El tamaño de página debe ser mayor que cero");
        }
        if (total < 0) {
            throw new IllegalArgumentException("El total no puede ser negativo");
        }
        contenido = List.copyOf(contenido);   // copia defensiva: la página no comparte la lista original
    }

    public int totalPaginas() {
        return (int) ((total + tamanio - 1) / tamanio);
    }

    public boolean esUltima() {
        return numero + 1 >= totalPaginas();
    }

    /** Transforma cada elemento (p. ej. de entidad a respuesta) conservando los datos de paginación. */
    public <R> Pagina<R> mapear(Function<? super T, ? extends R> transformacion) {
        List<R> convertidos = contenido.stream().<R>map(transformacion).toList();
        return new Pagina<>(convertidos, numero, tamanio, total);
    }

    /** Recorta la página pedida de una lista completa sin copiar todos los elementos. */
    public static <T> Pagina<T> de(List<T> todos, int numero, int tamanio) {
        if (numero < 0 || tamanio <= 0) {
            throw new IllegalArgumentException("Página inválida: número >= 0 y tamaño > 0");
        }
        int desde = (int) Math.min((long) numero * tamanio, todos.size());
        int hasta = Math.min(desde + tamanio, todos.size());
        return new Pagina<>(todos.subList(desde, hasta), numero, tamanio, todos.size());
    }
}
