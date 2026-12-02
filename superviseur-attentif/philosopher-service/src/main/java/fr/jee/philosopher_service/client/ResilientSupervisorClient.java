package fr.jee.philosopher_service.client;

import fr.jee.philosopher_service.client.SupervisorClient.ForkAvailabilityResponse;
import fr.jee.philosopher_service.client.SupervisorClient.TakeForkRequest;
import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import io.github.resilience4j.circuitbreaker.CircuitBreakerRegistry;
import io.github.resilience4j.decorators.Decorators;
import io.github.resilience4j.retry.Retry;
import io.github.resilience4j.retry.RetryRegistry;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Primary;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;

import java.util.function.Supplier;

@Component
@Primary
public class ResilientSupervisorClient implements SupervisorClient {

    private final SupervisorClient delegate;
    private final Retry retry;
    private final CircuitBreaker circuitBreaker;

    public ResilientSupervisorClient(
            @Qualifier("httpExchangeSupervisorClient") SupervisorClient delegate,
            RetryRegistry retryRegistry,
            CircuitBreakerRegistry circuitBreakerRegistry) {
        this.delegate = delegate;
        this.retry = retryRegistry.retry("supervisorClient");
        this.circuitBreaker = circuitBreakerRegistry.circuitBreaker("supervisorClient");
    }

    @Override
    public ForkAvailabilityResponse getAvailability(int forkId) {
        return decorate(() -> delegate.getAvailability(forkId)).get();
    }

    @Override
    public ResponseEntity<Void> take(int forkId, TakeForkRequest request) {
        return decorate(() -> delegate.take(forkId, request)).get();
    }

    @Override
    public ResponseEntity<Void> release(int forkId, int philosopherId) {
        return decorate(() -> delegate.release(forkId, philosopherId)).get();
    }

    private <T> Supplier<T> decorate(Supplier<T> supplier) {
        Supplier<T> withRetry = Retry.decorateSupplier(retry, () -> {
            try {
                return supplier.get();
            } catch (HttpClientErrorException.Conflict ex) {
                // Fork unavailable: do not retry or trip the circuit breaker
                throw ex;
            }
        });
        return Decorators.ofSupplier(withRetry)
                .withCircuitBreaker(circuitBreaker)
                .decorate();
    }
}