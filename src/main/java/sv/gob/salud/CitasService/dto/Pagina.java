package sv.gob.salud.CitasService.dto;

import java.util.List;

/** Una página de resultados y el total de elementos disponibles. */
public record Pagina<T>(List<T> contenido, int pagina, int tamanio, int total) {

    public static <T> Pagina<T> de(List<T> todos, int pagina, int tamanio) {
        if (pagina < 0 || tamanio < 1) {
            throw new IllegalArgumentException("La página debe ser >= 0 y el tamaño >= 1");
        }
        int desde = (int) Math.min((long) pagina * tamanio, todos.size());
        int hasta = (int) Math.min((long) desde + tamanio, todos.size());
        return new Pagina<>(List.copyOf(todos.subList(desde, hasta)), pagina, tamanio, todos.size());
    }
}
