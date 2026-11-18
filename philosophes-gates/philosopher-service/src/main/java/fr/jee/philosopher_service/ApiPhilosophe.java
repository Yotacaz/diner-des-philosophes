package fr.jee.philosopher_service;

import org.springframework.web.service.annotation.HttpExchange;
import org.springframework.web.service.annotation.PostExchange;

@HttpExchange
public interface ApiPhilosophe {
    @PostExchange("/prendre-fourchette")
    void prendreFourchette();

    @PostExchange("/poser-fourchette")
    void poserFourchette();
}
