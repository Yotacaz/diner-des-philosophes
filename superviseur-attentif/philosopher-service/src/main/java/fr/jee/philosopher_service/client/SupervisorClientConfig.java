package fr.jee.philosopher_service.client;

import fr.jee.philosopher_service.client.SupervisorClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.support.RestClientAdapter;
import org.springframework.web.service.invoker.HttpServiceProxyFactory;

import java.time.Duration;

@Configuration
public class SupervisorClientConfig {

    @Bean("httpExchangeSupervisorClient")
    public SupervisorClient httpExchangeSupervisorClient(
            @Value("${supervisor.url:http://supervisor:8080}") String supervisorUrl) {

        SimpleClientHttpRequestFactory requestFactory = new SimpleClientHttpRequestFactory();
        requestFactory.setConnectTimeout(Duration.ofMillis(500));
        requestFactory.setReadTimeout(Duration.ofSeconds(1));

        RestClient restClient = RestClient.builder()
                .baseUrl(supervisorUrl)
                .requestFactory(requestFactory)
                .build();

        HttpServiceProxyFactory factory = HttpServiceProxyFactory
                .builderFor(RestClientAdapter.create(restClient))
                .build();

        return factory.createClient(SupervisorClient.class);
    }
}