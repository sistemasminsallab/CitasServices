package sv.gob.salud.CitasService.modelos.entidades;

import java.time.Duration;
import java.time.LocalTime;
import java.util.Objects;

/** Un tramo de horas sin citas dentro de una agenda. Es un valor: se calcula, no se guarda ni se modifica. */
public record HuecoLibre(LocalTime inicio, LocalTime fin) {

    public HuecoLibre {
        Objects.requireNonNull(inicio, "La hora de inicio es obligatoria");
        Objects.requireNonNull(fin, "La hora de fin es obligatoria");
        if (!inicio.isBefore(fin)) {
            throw new IllegalArgumentException("El inicio del hueco debe ser anterior a su fin");
        }
    }

    public long duracionMinutos() {
        return Duration.between(inicio, fin).toMinutes();
    }
}
