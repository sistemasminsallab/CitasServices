package sv.gob.salud.CitasService.repositorios;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import sv.gob.salud.CitasService.modelos.entidades.AgendaMedica;

public interface AgendaRepositorio {
    List<AgendaMedica> buscarAgendas();

    Optional<AgendaMedica> buscarAgendaPorId(Long id);

    /** Agendas de un día, sin recorrer todas las agendas del sistema. */
    List<AgendaMedica> buscarAgendasPorFecha(LocalDate fecha);

    /** Agendas entre dos fechas (ambas incluidas), ordenadas por fecha. */
    List<AgendaMedica> buscarAgendasEntre(LocalDate desde, LocalDate hasta);
}
