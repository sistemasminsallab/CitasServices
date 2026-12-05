package sv.gob.salud.CitasService;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;

import org.junit.jupiter.api.Test;

import sv.gob.salud.CitasService.dto.Pagina;

class PaginaTest {

    private final List<Integer> numeros = List.of(1, 2, 3, 4, 5);

    @Test
    void devuelveLaPaginaPedidaYElTotal() {
        Pagina<Integer> pagina = Pagina.de(numeros, 1, 2);
        assertEquals(List.of(3, 4), pagina.contenido());
        assertEquals(5, pagina.total());
    }

    @Test
    void laUltimaPaginaPuedeVenirIncompleta() {
        assertEquals(List.of(5), Pagina.de(numeros, 2, 2).contenido());
    }

    @Test
    void unaPaginaFueraDeRangoEstaVacia() {
        Pagina<Integer> pagina = Pagina.de(numeros, 10, 2);
        assertEquals(List.of(), pagina.contenido());
        assertEquals(5, pagina.total());
    }

    @Test
    void unTamanioEnormeNoDesbordaElLimite() {
        Pagina<Integer> pagina = Pagina.de(numeros, 1, Integer.MAX_VALUE);
        assertEquals(List.of(), pagina.contenido());
        assertEquals(5, pagina.total());
        assertEquals(numeros, Pagina.de(numeros, 0, Integer.MAX_VALUE).contenido());
        assertEquals(List.of(), Pagina.de(numeros, 2, Integer.MAX_VALUE).contenido());
    }

    @Test
    void rechazaPaginaNegativaOTamanioCero() {
        assertThrows(IllegalArgumentException.class, () -> Pagina.de(numeros, -1, 2));
        assertThrows(IllegalArgumentException.class, () -> Pagina.de(numeros, 0, 0));
    }
}
