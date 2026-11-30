package cl.aura.agenda;

import java.time.LocalDate;
import java.time.ZoneId;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;
import org.springframework.web.server.ResponseStatusException;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.*;
import static org.springframework.test.web.client.response.MockRestResponseCreators.*;

class AgendaTest {
    private final JdbcTemplate db = mock(JdbcTemplate.class);
    private final RestClient.Builder cliente = RestClient.builder().baseUrl("http://127.0.0.1:8083");
    private final MockRestServiceServer servidor = MockRestServiceServer.bindTo(cliente).build();
    private final Agenda agenda = new Agenda(db, cliente.build());

    @Test
    void preparaHorariosParaProfesionalesNuevosSinModificarBloquesExistentes() {
        servidor.expect(requestTo("http://127.0.0.1:8083/api/profesionales/4"))
            .andRespond(withSuccess());

        agenda.disponibles(4);

        LocalDate manana = LocalDate.now(ZoneId.of("America/Santiago")).plusDays(1);
        String consulta = "INSERT IGNORE INTO bloque (profesional_id, inicio) VALUES (?, ?)";
        verify(db).update(consulta, 4L, manana.atTime(10, 0));
        verify(db).update(consulta, 4L, manana.atTime(12, 0));
        verify(db).update(consulta, 4L, manana.atTime(15, 0));
        verify(db, times(21)).update(eq(consulta), eq(4L), any());
        servidor.verify();
    }

    @Test
    void rechazaProfesionalesInexistentesSinCrearHorarios() {
        servidor.expect(requestTo("http://127.0.0.1:8083/api/profesionales/999"))
            .andRespond(withStatus(HttpStatus.NOT_FOUND));

        var error = assertThrows(ResponseStatusException.class, () -> agenda.disponibles(999));

        assertEquals(HttpStatus.NOT_FOUND, error.getStatusCode());
        verifyNoInteractions(db);
    }
}
