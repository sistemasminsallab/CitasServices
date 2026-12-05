package sv.gob.salud.CitasService.modelos.entidades;

import java.time.LocalDateTime;
import java.util.Objects;

import sv.gob.salud.CitasService.modelos.enums.EstadoCita;

/** Un renglón del historial de una cita: de qué estado a cuál pasó y cuándo. Es un valor, no se modifica. */
public record CambioEstado(EstadoCita anterior, EstadoCita nuevo, LocalDateTime momento) {

    public CambioEstado {
        Objects.requireNonNull(anterior, "El estado anterior es obligatorio");
        Objects.requireNonNull(nuevo, "El estado nuevo es obligatorio");
        Objects.requireNonNull(momento, "El momento del cambio es obligatorio");
    }
}
