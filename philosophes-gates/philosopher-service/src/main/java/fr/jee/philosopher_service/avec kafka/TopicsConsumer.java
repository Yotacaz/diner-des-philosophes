package fr.yotacaz.philosophe_assiste;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.stereotype.Component;

import fr.yotacaz.philosophe_assiste.config.KafkaConfig;
import fr.yotacaz.philosophe_assiste.model.DemandeDeCouvert;
import fr.yotacaz.philosophe_assiste.model.RetourDeCouvert;
import lombok.extern.log4j.Log4j2;

@Component
@Log4j2
public class TopicsConsumer {

    private final ProprietePhilosophe proprietePhilosophe;
    private final Philosophe philosophe;

    TopicsConsumer(Philosophe philosophe, ProprietePhilosophe proprietePhilosophe) {
        this.philosophe = philosophe;
        this.proprietePhilosophe = proprietePhilosophe;
    }

    @KafkaListener(topics = KafkaConfig.DEMANDES_TOPIC)
    public void gererDemande(DemandeDeCouvert demandeDeCouvert,
            @Header(KafkaHeaders.RECEIVED_PARTITION) int partition,
            @Header(KafkaHeaders.OFFSET) int offset) {
        if (!proprietePhilosophe.getId().equals(demandeDeCouvert.idPhilosophe()))
            return;
        philosophe.preterCouvertAuVoisin();
    }

    @KafkaListener(topics = KafkaConfig.PRETS_TOPICS)
    public void recevoirCouvert(DemandeDeCouvert demandeDeCouvert,
            @Header(KafkaHeaders.RECEIVED_PARTITION) int partition,
            @Header(KafkaHeaders.OFFSET) int offset) {
        philosophe.recupererCouvertDuVoisin();
    }

    @KafkaListener(topics = KafkaConfig.RENDUS_TOPIC)
    public void rendreCouvert(RetourDeCouvert retourDeCouvert,
            @Header(KafkaHeaders.RECEIVED_PARTITION) int partition,
            @Header(KafkaHeaders.OFFSET) int offset) {
        // philosophe.();
        // envoyer

    }
}
