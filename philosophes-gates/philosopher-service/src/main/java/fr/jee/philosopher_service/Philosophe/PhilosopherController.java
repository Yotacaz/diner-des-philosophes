package fr.jee.philosopher_service.Philosophe;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;

@RestController
@RequestMapping("/api/philosophers")
public class PhilosopherController {

    public record StateRequest(State state) {}

    public record StateEvent(String nom, State state, Instant time) {}

    @PostMapping("/notify_monitor/{philosopher}")
    public ResponseEntity<StateEvent> updateState(
            @PathVariable Philosopher philosopher) {
        StateEvent event = new StateEvent(nom, request.state(), Instant.now());
        return ResponseEntity.status(HttpStatus.CREATED).body(event);
    }
}
