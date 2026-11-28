package sv.gob.salud.CitasService.modelos.entidades;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import sv.gob.salud.CitasService.modelos.enums.EstadoCita;
import sv.gob.salud.CitasService.modelos.enums.Prioridad;
import sv.gob.salud.CitasService.modelos.enums.TipoCita;
import sv.gob.salud.CitasService.modelos.excepciones.CitaNoDisponibleException;

/**
 * Agenda de un médico para un día. Es la que guarda las citas, así que también las crea (Creador)
 * y decide si todavía caben (Experto).
 */
public class AgendaMedica{
    private Long id;
    private Empleado medico;
    private Especialidad especialidad;
    private LocalDate fecha;
    private RangoHorario rangoHorario;
    private int cupoMaximo;
    private boolean activa;
    private final Set<Cita> citas = new HashSet<>();

    public AgendaMedica(Long id, Empleado medico, Especialidad especialidad, LocalDate fecha,
                        RangoHorario rangoHorario, int cupoMaximo, boolean activa) {
        if (cupoMaximo <= 0) {
            throw new IllegalArgumentException("El cupo máximo debe ser mayor que cero");
        }
        this.id = id;
        this.medico = medico;
        this.especialidad = especialidad;
        this.fecha = fecha;
        this.rangoHorario = rangoHorario;
        this.cupoMaximo = cupoMaximo;
        this.activa = activa;
    }

    public Long getId() { return id; }
    public Empleado getMedico() { return medico; }
    public Especialidad getEspecialidad() { return especialidad; }
    public LocalDate getFecha() { return fecha; }
    public RangoHorario getRangoHorario() { return rangoHorario; }
    public int getCupoMaximo() { return cupoMaximo; }
    public boolean isActiva() { return activa; }
    public synchronized Set<Cita> getCitas() { return Set.copyOf(citas); }

    public synchronized int cuposDisponibles() {
        return cupoMaximo - citas.size();
    }

    public synchronized CitaPresencial agendarPresencial(Long id, Expediente expediente, Prioridad prioridad,
            TipoCita tipo, LocalTime inicio, LocalTime fin, String consultorio, Establecimiento establecimiento) {
        CitaPresencial cita = new CitaPresencial(id, this, expediente, siguienteOrden(), EstadoCita.PROGRAMADA,
                prioridad, tipo, null, fecha, inicio, fin, consultorio, establecimiento, null);
        return registrar(cita);
    }

    public synchronized CitaVirtual agendarVirtual(Long id, Expediente expediente, Prioridad prioridad,
            TipoCita tipo, LocalTime inicio, LocalTime fin, String url, String plataforma) {
        CitaVirtual cita = new CitaVirtual(id, this, expediente, siguienteOrden(), EstadoCita.PROGRAMADA,
                prioridad, tipo, null, fecha, inicio, fin, url, plataforma);
        return registrar(cita);
    }

     /**
     * Tramos de la jornada donde cabe una cita de al menos {@code minutosMinimos}. Las citas canceladas no
     * ocupan hora. Una agenda inactiva o sin cupos no ofrece huecos: aunque haya horas libres, no se puede agendar.
     */
    public synchronized List<HuecoLibre> huecosLibres(int minutosMinimos) {
        if (minutosMinimos <= 0) {
            throw new IllegalArgumentException("La duración mínima debe ser mayor que cero");
        }
        if (!activa || cuposDisponibles() == 0) {
            return List.of();
        }
        List<Cita> activas = citas.stream()
                .filter(cita -> !cita.estaCancelada() && cita.getFechaCita().equals(fecha))
                .sorted(Comparator.comparing(Cita::getHoraInicio))
                .toList();
        List<HuecoLibre> huecos = new ArrayList<>();
        LocalTime cursor = rangoHorario.horaInicio();                 // hasta dónde llega lo ocupado
        for (Cita cita : activas) {
            agregarSiCabe(huecos, cursor, cita.getHoraInicio(), minutosMinimos);
            if (cita.getHoraFin().isAfter(cursor)) {
                cursor = cita.getHoraFin();
            }
        }
        agregarSiCabe(huecos, cursor, rangoHorario.horaFin(), minutosMinimos);
        return List.copyOf(huecos);
    }

    private static void agregarSiCabe(List<HuecoLibre> huecos, LocalTime desde, LocalTime hasta, int minutosMinimos) {
        if (desde.isBefore(hasta) && Duration.between(desde, hasta).toMinutes() >= minutosMinimos) {
            huecos.add(new HuecoLibre(desde, hasta));
        }
    }

    private int siguienteOrden() {
        return citas.size() + 1;
    }

    /** Única puerta de entrada de citas: aquí viven todas las reglas de disponibilidad. */
    private <T extends Cita> T registrar(T cita) {
        if (!activa) {
            throw new CitaNoDisponibleException("La agenda no está activa");
        }
        if (cuposDisponibles() == 0) {
            throw new CitaNoDisponibleException("La agenda no tiene cupos disponibles");
        }
        if (!rangoHorario.contiene(cita.getHoraInicio()) || !rangoHorario.contiene(cita.getHoraFin())) {
            throw new CitaNoDisponibleException("La cita queda fuera del horario de la agenda");
        }
        if (citas.stream().anyMatch(cita::seSolapaCon)) {
            throw new CitaNoDisponibleException("La cita se solapa con otra ya agendada");
        }
        if (!citas.add(cita)) {
            throw new CitaNoDisponibleException("Ya existe una cita con el id " + cita.getId());
        }
        return cita;
    }
}
