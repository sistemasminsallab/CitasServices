package sv.gob.salud.CitasService.notificaciones;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.stereotype.Component;

import sv.gob.salud.CitasService.modelos.entidades.Cita;
import sv.gob.salud.CitasService.modelos.enums.EstadoCita;

/**
 * Observador concreto: deja rastro de auditoría cuando la cita cambia de estado.
 *
 * Demuestra el valor del patrón: agregar este segundo observador NO tocó ni el servicio ni
 * el observador de correo. El sujeto notifica a todos por igual.
 */
@Component
public class ObservadorAuditoria implements ObservadorCita {
    private static final Logger LOG = LogManager.getLogger(ObservadorAuditoria.class);

    @Override
    public void alCambiarEstado(Cita cita, EstadoCita nuevoEstado) {
        LOG.info("Cita {} pasó a estado {}", cita.getId(), nuevoEstado);
    }
}
