package sv.gob.salud.CitasService.controladores;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import sv.gob.salud.CitasService.dto.AgendaRespuesta;
import sv.gob.salud.CitasService.dto.AgendarCitaSolicitud;
import sv.gob.salud.CitasService.dto.CitaRespuesta;
import sv.gob.salud.CitasService.dto.Pagina;
import sv.gob.salud.CitasService.modelos.entidades.Cita;
import sv.gob.salud.CitasService.servicios.CitaServicio;

/** Controlador: recibe, delega y responde. Cero reglas de negocio. */
@RestController
@RequestMapping("/api")
public class CitaControlador {
    private final CitaServicio servicio;

    public CitaControlador(CitaServicio servicio) {
        this.servicio = servicio;
    }

    @GetMapping("/citas")
    public List<CitaRespuesta> listarCitas() {
        return servicio.listarCitas().stream().map(CitaRespuesta::de).toList();
    }

    @GetMapping("/citas/paginadas")
    public Pagina<CitaRespuesta> listarCitasPaginadas(@RequestParam(defaultValue = "0") int pagina,
                                                      @RequestParam(defaultValue = "10") int tamanio) {
        Pagina<Cita> resultado = servicio.listarCitasPaginadas(pagina, tamanio);
        return new Pagina<>(resultado.contenido().stream().map(CitaRespuesta::de).toList(),
                resultado.pagina(), resultado.tamanio(), resultado.total());
    }

    @GetMapping("/citas/{id}")
    public CitaRespuesta obtenerCita(@PathVariable Long id) {
        return CitaRespuesta.de(servicio.obtenerCita(id));
    }

    @PostMapping("/citas")
    @ResponseStatus(HttpStatus.CREATED)
    public CitaRespuesta agendar(@RequestBody AgendarCitaSolicitud solicitud) {
        return CitaRespuesta.de(servicio.agendar(solicitud));
    }

    @GetMapping("/agendas")
    public List<AgendaRespuesta> listarAgendas() {
        return servicio.listarAgendas().stream().map(AgendaRespuesta::de).toList();
    }
}
