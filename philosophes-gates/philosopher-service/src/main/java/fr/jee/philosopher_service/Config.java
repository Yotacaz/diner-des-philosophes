package fr.jee.philosopher_service;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.support.RestClientAdapter;
import org.springframework.web.service.invoker.HttpServiceProxyFactory;

@Configuration
public class Config {

    @Bean // bean name is produitServiceClient (other names won't link)
    RestClient produitServiceClient(ProprietePhilosophe proprietePhilosophe) {
        return RestClient.builder()
                .baseUrl("http://" + proprietePhilosophe.getAdresseVoisin() + ":8080")
                .build();
    }

    @Bean
    HttpServiceProxyFactory httpServiceProxyFactory(RestClient produitServiceClient) {
        return HttpServiceProxyFactory.builderFor(RestClientAdapter.create(produitServiceClient)).build();
    }

    @Bean
    ApiPhilosophe apiSuperviseur(HttpServiceProxyFactory httpServiceProxyFactory) {
        return httpServiceProxyFactory.createClient(ApiPhilosophe.class);
    }
}
