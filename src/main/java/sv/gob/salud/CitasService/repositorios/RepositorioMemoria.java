package sv.gob.salud.CitasService.repositorios;

import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.NavigableMap;
import java.util.Optional;
import java.util.TreeMap;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;

import org.springframework.stereotype.Repository;

import sv.gob.salud.CitasService.modelos.entidades.AgendaMedica;
import sv.gob.salud.CitasService.modelos.entidades.Cita;

/**
 * Implementación sin base de datos: las citas viven dentro de sus agendas.
 * Cuando llegue la BD (M7) se reemplaza esta clase y nada más cambia.
 */
@Repository
public class RepositorioMemoria implements CitaRepositorio, AgendaRepositorio {
    private final List<AgendaMedica> agendas;
    /** Índice por id: buscar una agenda es O(1) en vez de recorrer la lista. */
    private final Map<Long, AgendaMedica> agendasPorId;
    /** Índice ordenado por fecha: buscar un día es O(log n) y un rango no recorre todas las agendas. */
    private final NavigableMap<LocalDate, List<AgendaMedica>> agendasPorFecha;
    private final AtomicLong secuencia = new AtomicLong(100);

    public RepositorioMemoria(List<AgendaMedica> agendas) {
        this.agendas = agendas;
        this.agendasPorId = agendas.stream().collect(Collectors.toMap(
                AgendaMedica::getId, agenda -> agenda, (primera, repetida) -> primera, LinkedHashMap::new));
        this.agendasPorFecha = agendas.stream().collect(Collectors.groupingBy(
                AgendaMedica::getFecha, TreeMap::new, Collectors.toList()));
    }

    @Override
    public List<AgendaMedica> buscarAgendas() {
        return List.copyOf(agendas);
    }

    @Override
    public Optional<AgendaMedica> buscarAgendaPorId(Long id) {
        return Optional.ofNullable(agendasPorId.get(id));
    }

    @Override
    public List<AgendaMedica> buscarAgendasPorFecha(LocalDate fecha) {
        return List.copyOf(agendasPorFecha.getOrDefault(fecha, List.of()));
    }

    @Override
    public List<AgendaMedica> buscarAgendasEntre(LocalDate desde, LocalDate hasta) {
        if (desde.isAfter(hasta)) {
            throw new IllegalArgumentException("El rango de fechas está invertido");
        }
        return agendasPorFecha.subMap(desde, true, hasta, true).values().stream()
                .flatMap(List::stream).toList();
    }

    @Override
    public List<Cita> buscarCitas() {
        return agendas.stream().flatMap(a -> a.getCitas().stream())
                .sorted((x, y) -> x.getId().compareTo(y.getId())).toList();
    }

    @Override
    public Optional<Cita> buscarCitaPorId(Long id) {
        // Cada agenda tiene su índice por id: se pregunta a las agendas, no se arma ni se ordena la lista completa.
        return agendas.stream().map(agenda -> agenda.buscarCita(id)).flatMap(Optional::stream).findFirst();
    }

    @Override
    public Long siguienteId() {
        return secuencia.incrementAndGet();
    }
}
