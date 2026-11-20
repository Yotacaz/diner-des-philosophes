package fr.yotacaz.philosophe_assiste.model;

import java.time.Instant;

public record PretDeCouvert(String idPret, String idPhilosophe, int idFourchette, Instant preteA) {
    
}
