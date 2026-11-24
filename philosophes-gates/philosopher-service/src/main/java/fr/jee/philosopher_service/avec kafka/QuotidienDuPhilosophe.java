package fr.yotacaz.philosophe_assiste;

import java.util.Random;

import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
public class QuotidienDuPhilosophe {
    private static final Random R = new Random();
    private final Philosophe philosophe;
    private final ProprietePhilosophe proprietePhilosophe;

    QuotidienDuPhilosophe(Philosophe philosophe,
            ProprietePhilosophe proprietePhilosophe) {
        this.philosophe = philosophe;
        this.proprietePhilosophe = proprietePhilosophe;
    }

    private void vivre() {
        String id = proprietePhilosophe.getId();
        try {
            manger(id);
            while (!Thread.currentThread().isInterrupted()) {
                if (R.nextDouble() < 0.2) {
                    System.out.println(id + " - Je pense donc je suis...");
                    for (int i = 0; i < 6; i++) {
                        System.out.println(id + " - hmmm...");
                        Thread.sleep(500);
                    }
                } else {
                    System.out.println(id + " - J'AI FAIM !");
                    tryManger(id);
                    Thread.sleep(1000l + R.nextInt(1000)); // digestion / backoff, avoids log flooding
                }
            }
        } catch (InterruptedException _) {
            Thread.currentThread().interrupt();
        }
    }

    private void tryManger(String id) throws InterruptedException {
        try {
            manger(id);
        } catch (RuntimeException e) {
            System.out.println(id + " - Je n'ai pas pu manger : " + e);
        }
    }

    private void manger(String id) throws InterruptedException {
        philosophe.prendreSonPropreCouvert();
        try {
            philosophe.recupererCouvertDuVoisin();
            try {
                System.out.println(id + " - Miam :)");
                Thread.sleep(3000L);
            } finally {
                philosophe.poserFourchette();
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
