package sv.gob.salud.CitasService.notificaciones;

import org.springframework.stereotype.Component;

import sv.gob.salud.CitasService.modelos.entidades.Cita;
import sv.gob.salud.CitasService.modelos.enums.EstadoCita;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * Observador concreto: avisa por correo cuando la cita cambia de estado.
 *
 * Al ser un {@code @Component}, Spring lo detecta y lo inyecta en la lista de observadores
 * de {@link sv.gob.salud.CitasService.servicios.CitaServicio} sin configuración extra.
 * Aquí solo imprime; el envío real de correo llega en un módulo posterior.
 */
@Component
public class ObservadorCorreo implements ObservadorCita {
    private static final Logger LOG = LogManager.getLogger(ObservadorCorreo.class);

    @Override
    public void alCambiarEstado(Cita cita, EstadoCita nuevoEstado) {
        LOG.info("Cita {} cambió a {}; se notifica al paciente", cita.getId(), nuevoEstado);
    }
}
