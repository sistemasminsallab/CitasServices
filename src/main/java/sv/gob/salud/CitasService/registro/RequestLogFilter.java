package sv.gob.salud.CitasService.registro;

import java.io.IOException;

import org.apache.logging.log4j.Level;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Registra cada petición HTTP: al entrar (DEBUG, con la consulta completa) y al terminar (una línea con
 * método, ruta, estado y duración).
 *
 * <p>El nivel de la línea final depende del estado: 5xx = ERROR, 4xx = WARN y el resto = INFO. Si la
 * petición termina con una excepción que nadie atrapó, se registra como ERROR con su traza y se vuelve
 * a lanzar, para que Spring responda 500 como siempre.
 */
@Component
public class RequestLogFilter extends OncePerRequestFilter {
    private static final Logger LOG = LogManager.getLogger(RequestLogFilter.class);

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        long inicio = System.nanoTime();
        boolean fallo = false;
        LOG.debug("Entra {} {}{}", request.getMethod(), request.getRequestURI(),
                request.getQueryString() == null ? "" : "?" + request.getQueryString());
        try {
            chain.doFilter(request, response);
        } catch (ServletException | IOException | RuntimeException e) {
            fallo = true;
            LOG.error("Error no controlado en {} {}", request.getMethod(), request.getRequestURI(), e);
            throw e;
        } finally {
            long milisegundos = (System.nanoTime() - inicio) / 1_000_000;
            int estado = fallo ? 500 : response.getStatus();
            Level nivel = estado >= 500 ? Level.ERROR : estado >= 400 ? Level.WARN : Level.INFO;
            LOG.log(nivel, "{} {} {} {}ms", request.getMethod(), request.getRequestURI(), estado, milisegundos);
        }
    }
}
