package fr.jee.philosopher_service;

import java.util.concurrent.Semaphore;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.ReentrantLock;

import org.springframework.stereotype.Service;

@Service
public class Philosophe {
    private final ProprietePhilosophe proprietePhilosophe;
    private final Semaphore couvert = new Semaphore(1, true); // fair, 1 permit = 1 fork

    Philosophe(ProprietePhilosophe proprietePhilosophe) {
        this.proprietePhilosophe = proprietePhilosophe;
    }

    public void poserSonPropreCouvert() {
        couvert.release();
        System.out.println("Le philosophe " + proprietePhilosophe.getId() + " a libéré son propre couvert !");
    }

    public void recupererCouvertDuVoisin() {
        couvert.release(); // may be called by a different thread than the one that acquired
        System.out.println(
                "Le voisin de gauche du philosophe " + proprietePhilosophe.getId() + " a libéré son couvert !");
    }

    public boolean preterCouvertAuVoisin() throws InterruptedException { // un autre philo demande notre couvert
        if (!couvert.tryAcquire(5, TimeUnit.SECONDS)) {
            return false; // ne pas reter bloquer pr tjr
        }
        System.out
                .println("Le voisin de gauche du philosophe " + proprietePhilosophe.getId() + " a pris son couvert !");
        return true;
    }

    public void prendreSonPropreCouvert() throws InterruptedException { // DRY
        couvert.acquire();

        System.out.println(
                "Le philosophe " + proprietePhilosophe.getId() + " à pris son propre couvert !");
    }

}
