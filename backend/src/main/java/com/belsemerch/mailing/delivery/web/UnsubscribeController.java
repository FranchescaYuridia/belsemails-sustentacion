package com.belsemerch.mailing.delivery.web;

import com.belsemerch.mailing.delivery.application.DeliveryHistory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/unsubscribe")
public class UnsubscribeController {
    private final DeliveryHistory history;

    public UnsubscribeController(DeliveryHistory history) {
        this.history = history;
    }

    // Los escáneres de enlaces suelen hacer GET. Solo se modifica el consentimiento con POST.
    @GetMapping("/{token}")
    public ResponseEntity<String> confirm(@PathVariable UUID token) {
        return html(HttpStatus.OK, """
                <h1>Cancelar suscripción</h1>
                <p>Confirma que quieres dejar de recibir correos de BelseMerch.</p>
                <form method="post"><button type="submit">Dejar de recibir correos</button></form>
                """);
    }

    @PostMapping("/{token}")
    public ResponseEntity<String> unsubscribe(@PathVariable UUID token) {
        if (!history.unsubscribe(token)) {
            return html(HttpStatus.NOT_FOUND, "<h1>Enlace de baja inválido</h1>");
        }
        return html(HttpStatus.OK, "<h1>Suscripción cancelada</h1><p>Dejarás de recibir correos de BelseMerch.</p>");
    }

    private ResponseEntity<String> html(HttpStatus status, String body) {
        return ResponseEntity.status(status)
                .contentType(MediaType.parseMediaType("text/html;charset=UTF-8"))
                .header(HttpHeaders.CACHE_CONTROL, "no-store")
                .header("Referrer-Policy", "no-referrer")
                .header("Content-Security-Policy", "default-src 'none'; form-action 'self'; frame-ancestors 'none'")
                .body("""
                        <!doctype html><html lang="es"><meta charset="UTF-8">
                        <meta name="viewport" content="width=device-width,initial-scale=1">
                        <title>BelseMerch</title><main>%s</main></html>
                        """.formatted(body));
    }
}
