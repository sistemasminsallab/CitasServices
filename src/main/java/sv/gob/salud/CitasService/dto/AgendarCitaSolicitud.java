package sv.gob.salud.CitasService.dto;

import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

import sv.gob.salud.CitasService.modelos.enums.Modalidad;
import sv.gob.salud.CitasService.modelos.validacion.Resultado;

public record AgendarCitaSolicitud(Long agendaId, Modalidad modalidad, LocalTime horaInicio, LocalTime horaFin) {

    /** Revisa todos los campos y devuelve la solicitud válida, o la lista completa de lo que falta. */
    public Resultado<AgendarCitaSolicitud> validar() {
        List<String> errores = new ArrayList<>();
        if (agendaId == null) {
            errores.add("La agenda es obligatoria");
        }
        if (modalidad == null) {
            errores.add("La modalidad es obligatoria");
        }
        if (horaInicio == null) {
            errores.add("La hora de inicio es obligatoria");
        }
        if (horaFin == null) {
            errores.add("La hora de fin es obligatoria");
        }
        if (horaInicio != null && horaFin != null && !horaInicio.isBefore(horaFin)) {
            errores.add("La hora de inicio debe ser anterior a la hora de fin");
        }
        return errores.isEmpty() ? Resultado.ok(this) : Resultado.fallo(errores);
    }
}
