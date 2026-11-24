package com.philosophers;

/**
 * Point d'entree utilise par les philosophes pour signaler leur etat au moniteur.
 * (Plus de HTTP : l'implementation publie sur Kafka.)
 */
public interface MonitorApi {
    void updateStatus(PhilosopheStatusUpdateDto philosopherStatus);
}
