package fr.jee.philosopher_service;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
public class MainController implements ApiPhilosophe {
    private final Philosophe philosophe;

    MainController(Philosophe philosophe) {
        this.philosophe = philosophe;
    }

    @Override
    public void prendreFourchette() {
        try {
            if (!philosophe.preterCouvertAuVoisin()) {
                throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Couvert occupé");
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Interrompu");
        }
    }

    @Override
    public void poserFourchette() {
        philosophe.recupererCouvertDuVoisin();
    }
}
