package fr.yotacaz.philosophe_assiste;

import java.util.concurrent.Semaphore;
import java.util.concurrent.TimeUnit;

import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import fr.yotacaz.philosophe_assiste.config.KafkaConfig;
import fr.yotacaz.philosophe_assiste.model.PretDeCouvert;
import lombok.extern.log4j.Log4j2;

@Service
@Log4j2
public class Philosophe {
    private final ProprietePhilosophe proprietePhilosophe;
    private final KafkaTemplate<String, Object> kafkaTemplate;
    private final Semaphore couvert = new Semaphore(1, true); // fair, 1 permit = 1 fork

    Philosophe(ProprietePhilosophe proprietePhilosophe, KafkaTemplate<String, Object> kafkaTemplate) {
        this.proprietePhilosophe = proprietePhilosophe;
        this.kafkaTemplate = kafkaTemplate;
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

    public boolean preterCouvertAuVoisin(PretDeCouvert pret) throws InterruptedException { // un autre philo demande
                                                                                           // notre couvert

        if (!couvert.tryAcquire(5, TimeUnit.SECONDS)) {
            return false; // ne pas reter bloquer pr tjr
        }
        kafkaTemplate.send(KafkaConfig.PRETS_TOPICS, pret.idPhilosophe(), pret)
                .whenComplete((res, ex) -> {
                    if (ex != null)
                        log.error("Echec de l'envois de pret {}", pret.idPret());
                });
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
