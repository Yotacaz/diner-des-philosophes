package fr.yotacaz.philosophe_assiste.model;

import java.time.Instant;

public record DemandeDeCouvert(String idDemande,String idPhilosophe, boolean utiliseUnAutreCouvert, Instant demandeA) {

}
