package cl.aura.profesionales;

import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import java.net.http.HttpClient;
import java.time.Duration;
import java.util.List;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.HttpStatus;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/profesionales")
public class Profesionales {
    public record Profesional(long id, String nombre, String especialidad) {}
    public record Alta(@Positive long id, @NotBlank @Size(max = 100) String nombre,
                       @NotBlank @Size(max = 100) String especialidad) {}
    public record Asociacion(@Positive long tratamientoId) {}

    private final JdbcTemplate db;
    private final RestClient tratamientos;

    Profesionales(JdbcTemplate db) {
        this.db = db;
        var cliente = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(2)).build();
        var fabrica = new JdkClientHttpRequestFactory(cliente);
        fabrica.setReadTimeout(Duration.ofSeconds(3));
        this.tratamientos = RestClient.builder().baseUrl("http://127.0.0.1:8082")
            .requestFactory(fabrica).build();
    }

    @GetMapping
    public List<Profesional> listar(@RequestParam(required = false) Long tratamientoId) {
        if (tratamientoId == null) {
            return db.query("SELECT * FROM profesional ORDER BY nombre",
                (fila, n) -> new Profesional(fila.getLong("id"), fila.getString("nombre"), fila.getString("especialidad")));
        }
        return db.query("""
            SELECT p.* FROM profesional p JOIN profesional_tratamiento pt ON pt.profesional_id=p.id
            WHERE pt.tratamiento_id=? ORDER BY p.nombre
            """, (fila, n) -> new Profesional(fila.getLong("id"), fila.getString("nombre"), fila.getString("especialidad")), tratamientoId);
    }

    @GetMapping("/{id}")
    public Profesional buscar(@PathVariable long id) {
        return db.query("SELECT * FROM profesional WHERE id = ?",
            (fila, n) -> new Profesional(fila.getLong("id"), fila.getString("nombre"), fila.getString("especialidad")), id)
            .stream().findFirst()
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Profesional no encontrado"));
    }

    @PostMapping
    @SecurityRequirement(name = "jwt")
    @ResponseStatus(HttpStatus.CREATED)
    public Profesional crear(@Valid @RequestBody Alta datos) {
        var profesional = new Profesional(datos.id(), datos.nombre().strip(), datos.especialidad().strip());
        try {
            db.update("INSERT INTO profesional (id, nombre, especialidad) VALUES (?, ?, ?)",
                profesional.id(), profesional.nombre(), profesional.especialidad());
        } catch (DuplicateKeyException error) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Ya existe un profesional con ese ID");
        }
        return profesional;
    }

    @PostMapping("/{id}/tratamientos")
    @SecurityRequirement(name = "jwt")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void asociar(@PathVariable long id, @Valid @RequestBody Asociacion datos) {
        if (db.queryForList("SELECT id FROM profesional WHERE id = ?", id).isEmpty()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Profesional no encontrado");
        }
        try {
            tratamientos.get().uri("/api/tratamientos/{id}", datos.tratamientoId()).retrieve().toBodilessEntity();
        } catch (HttpClientErrorException.NotFound error) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Tratamiento no encontrado");
        } catch (RestClientException error) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "No se pudo consultar Tratamientos");
        }
        db.update("""
            INSERT INTO profesional_tratamiento (profesional_id, tratamiento_id) VALUES (?, ?)
            ON DUPLICATE KEY UPDATE tratamiento_id = tratamiento_id
            """, id, datos.tratamientoId());
    }
}
