package fr.yotacaz.philosophe_assiste.model;

import java.time.Instant;

public record RetourDeCouvert(String idRetour, String idPhilosophe, int idFourchette, Instant renduA) {

}
