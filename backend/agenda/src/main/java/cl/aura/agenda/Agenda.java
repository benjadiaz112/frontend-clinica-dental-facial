package cl.aura.agenda;

import java.time.*;
import java.net.http.HttpClient;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/agenda")
public class Agenda {
    public record Bloque(long id, long profesionalId, LocalDateTime inicio) {}
    private final JdbcTemplate db;
    private final ZoneId chile = ZoneId.of("America/Santiago");
    private final RestClient profesionales;

    @Autowired
    Agenda(JdbcTemplate db) {
        this(db, crearCliente());
    }

    Agenda(JdbcTemplate db, RestClient profesionales) {
        this.db = db;
        this.profesionales = profesionales;
    }

    private static RestClient crearCliente() {
        var cliente = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(2)).build();
        var fabrica = new JdkClientHttpRequestFactory(cliente);
        fabrica.setReadTimeout(Duration.ofSeconds(3));
        return RestClient.builder().baseUrl("http://127.0.0.1:8083")
            .requestFactory(fabrica).build();
    }

    @GetMapping
    public List<Bloque> disponibles(@RequestParam long profesionalId) {
        try {
            profesionales.get().uri("/api/profesionales/{id}", profesionalId).retrieve().toBodilessEntity();
        } catch (HttpClientErrorException.NotFound error) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Profesional no encontrado");
        } catch (RestClientException error) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "No se pudo consultar Profesionales");
        }
        prepararHorarios(profesionalId);
        return db.query("""
            SELECT id, profesional_id, inicio FROM bloque WHERE profesional_id=? AND inicio>? AND reserva IS NULL
            ORDER BY inicio
            """, (fila, n) -> new Bloque(fila.getLong("id"), fila.getLong("profesional_id"),
                fila.getObject("inicio", LocalDateTime.class)), profesionalId, LocalDateTime.now(chile));
    }

    @Bean
    ApplicationRunner prepararHorarios() {
        return args -> {
            for (long profesional=1; profesional<=3; profesional++) {
                prepararHorarios(profesional);
            }
        };
    }

    private void prepararHorarios(long profesional) {
        LocalDate hoy = LocalDate.now(chile);
        for (int dia=1; dia<=7; dia++) {
            for (int hora : new int[]{10, 12, 15}) {
                db.update("INSERT IGNORE INTO bloque (profesional_id, inicio) VALUES (?, ?)",
                    profesional, hoy.plusDays(dia).atTime(hora, 0));
            }
        }
    }
}
