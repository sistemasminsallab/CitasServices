package sv.gob.salud.CitasService.controladores;

import java.util.Map;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import sv.gob.salud.CitasService.modelos.excepciones.CitaNoDisponibleException;
import sv.gob.salud.CitasService.modelos.excepciones.CitaNoEncontradaException;

/** Traduce las excepciones del dominio a respuestas HTTP en un solo lugar. */
@RestControllerAdvice
public class ManejadorErrores {
    private static final Logger LOG = LogManager.getLogger(ManejadorErrores.class);


    @ExceptionHandler(CitaNoEncontradaException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public Map<String, String> noEncontrada(CitaNoEncontradaException e) {
        LOG.warn("No encontrada: {}", e.getMessage());
        return Map.of("error", e.getMessage());
    }

    @ExceptionHandler(CitaNoDisponibleException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public Map<String, String> citaNoDisponible(CitaNoDisponibleException e) {
        LOG.warn("Conflicto de horario: {}", e.getMessage());
        return Map.of("error", e.getMessage());
    }

    @ExceptionHandler(IllegalArgumentException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Map<String, String> datosInvalidos(IllegalArgumentException e) {
        LOG.warn("Datos inválidos: {}", e.getMessage());
        return Map.of("error", e.getMessage());
    }
}
