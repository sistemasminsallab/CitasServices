package sv.gob.salud.CitasService.modelos.entidades;

import java.util.Objects;

import sv.gob.salud.CitasService.modelos.validacion.Validaciones;

/**
 * Objeto de valor: el expediente que vincula una cita con su paciente. La inmutabilidad es
 * superficial: el record no cambia de paciente, pero el {@link Paciente} sigue siendo mutable.
 */
public record Expediente(Long id, String numero, Paciente paciente) {

    public Expediente {
        Objects.requireNonNull(id, "El id del expediente es obligatorio");
        numero = Validaciones.textoObligatorio(numero, "El número de expediente es obligatorio");
        Objects.requireNonNull(paciente, "El paciente es obligatorio");
    }
}
