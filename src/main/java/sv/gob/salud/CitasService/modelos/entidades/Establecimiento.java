package sv.gob.salud.CitasService.modelos.entidades;

import java.util.Objects;

import sv.gob.salud.CitasService.modelos.validacion.Validaciones;

/**
 * Objeto de valor: una unidad de atención. Es un {@code record}: campos finales, validada al crearse
 * e igual por contenido. Los campos que nunca se usaron (correo, teléfono, horarios) se quitaron:
 * se agregan cuando haya un caso de uso que los necesite.
 */
public record Establecimiento(Long id, String codigo, String nombre, String direccion) {

    /** Constructor compacto: valida y limpia antes de asignar los campos. */
    public Establecimiento {
        Objects.requireNonNull(id, "El id del establecimiento es obligatorio");
        codigo = Validaciones.textoObligatorio(codigo, "El código del establecimiento es obligatorio");
        nombre = Validaciones.textoObligatorio(nombre, "El nombre del establecimiento es obligatorio");
        direccion = Validaciones.textoOpcional(direccion);
    }
}
