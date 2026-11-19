package fr.jee.philosopher_service;

import java.util.Random;

import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
public class QuotidienDuPhilosophe {
    private final Philosophe philosophe;
    private final ApiPhilosophe apiSuperviseur;
    private final ProprietePhilosophe proprietePhilosophe;

    QuotidienDuPhilosophe(ApiPhilosophe apiSuperviseur, Philosophe philosophe,
            ProprietePhilosophe proprietePhilosophe) {
        this.apiSuperviseur = apiSuperviseur;
        this.philosophe = philosophe;
        this.proprietePhilosophe = proprietePhilosophe;
    }

    private void vivre() {
        String id = proprietePhilosophe.getId();
        Random r = new Random();
        try {
            manger(id);
            while (!Thread.currentThread().isInterrupted()) {
                if (r.nextDouble() < 0.2) {
                    System.out.println(id + " - Je pense donc je suis...");
                    for (int i = 0; i < 6; i++) {
                        System.out.println(id + " - hmmm...");
                        Thread.sleep(500);
                    }
                } else {
                    System.out.println(id + " - J'AI FAIM !");
                    try {
                        manger(id);
                    } catch (RuntimeException e) {
                        System.out.println(id + " - Je n'ai pas pu manger : " + e);
                    }
                    Thread.sleep(1000 + r.nextInt(1000)); // digestion / backoff, avoids log flooding
                }
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    private void manger(String id) throws InterruptedException {
        philosophe.prendreSonPropreCouvert();
        try {
            apiSuperviseur.prendreFourchette();
            try {
                System.out.println(id + " - Miam :)");
                Thread.sleep(3000L);
            } finally {
                apiSuperviseur.poserFourchette();
            }
        } finally {
            philosophe.poserSonPropreCouvert();
        }
    }

    @EventListener(ApplicationReadyEvent.class)
    public void demarrer() {
        // this listener runs on the "main" thread: never loop here
        Thread.ofPlatform()
                .name("philosophe-" + proprietePhilosophe.getId())
                .daemon()
                .start(this::vivre);
    }
}
