package fr.jee.philosopher_service;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import lombok.Getter;
import lombok.Setter;

@Component
@Getter
@Setter
@ConfigurationProperties
public class ProprietePhilosophe {
    private String id;

    private String adresseVoisin;

}
