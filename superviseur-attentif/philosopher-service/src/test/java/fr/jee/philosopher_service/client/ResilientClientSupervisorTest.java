package fr.jee.philosopher_service.client;

import fr.jee.philosopher_service.client.SupervisorClient.ForkAvailabilityResponse;
import fr.jee.philosopher_service.client.SupervisorClient.TakeForkRequest;
import io.github.resilience4j.circuitbreaker.CallNotPermittedException;
import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import io.github.resilience4j.circuitbreaker.CircuitBreakerConfig;
import io.github.resilience4j.circuitbreaker.CircuitBreakerRegistry;
import io.github.resilience4j.retry.RetryConfig;
import io.github.resilience4j.retry.RetryRegistry;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.ResourceAccessException;

import java.nio.charset.StandardCharsets;
import java.time.Duration;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ResilientSupervisorClientTest {

    @Mock
    private SupervisorClient delegate;

    private CircuitBreakerRegistry circuitBreakerRegistry;
    private ResilientSupervisorClient client;

    @BeforeEach
    void setUp() {
        RetryConfig retryConfig = RetryConfig.custom()
                .maxAttempts(3)
                .waitDuration(Duration.ofMillis(10))
                .retryExceptions(ResourceAccessException.class)
                .ignoreExceptions(HttpClientErrorException.Conflict.class)
                .build();

        CircuitBreakerConfig cbConfig = CircuitBreakerConfig.custom()
                .slidingWindowSize(4)
                .minimumNumberOfCalls(2)
                .failureRateThreshold(50)
                .waitDurationInOpenState(Duration.ofSeconds(10))
                .ignoreExceptions(HttpClientErrorException.Conflict.class)
                .build();

        RetryRegistry retryRegistry = RetryRegistry.of(retryConfig);
        circuitBreakerRegistry = CircuitBreakerRegistry.of(cbConfig);
        client = new ResilientSupervisorClient(delegate, retryRegistry, circuitBreakerRegistry);
    }

    @Test
    void shouldRetryTransientFailureAndSucceed() {
        when(delegate.getAvailability(1))
                .thenThrow(new ResourceAccessException("Connection reset"))
                .thenReturn(new ForkAvailabilityResponse(1, true));

        ForkAvailabilityResponse res = client.getAvailability(1);

        assertNotNull(res);
        assertTrue(res.available());
        verify(delegate, times(2)).getAvailability(1);
    }

    @Test
    void shouldOpenCircuitBreakerAfterRepeatedFailures() {
        when(delegate.release(1, 0))
                .thenThrow(new ResourceAccessException("Supervisor unreachable"));

        assertThrows(ResourceAccessException.class, () -> client.release(1, 0));
        assertThrows(CallNotPermittedException.class, () -> client.release(1, 0));
        assertEquals(CircuitBreaker.State.OPEN,
                circuitBreakerRegistry.circuitBreaker("supervisorClient").getState());
    }

    @Test
    void shouldNotRetryOrTripCircuitOnConflict() {
        HttpClientErrorException.Conflict conflict = (HttpClientErrorException.Conflict)
                HttpClientErrorException.create(
                        HttpStatus.CONFLICT,
                        "Conflict",
                        HttpHeaders.EMPTY,
                        "Fork 1 is not available".getBytes(StandardCharsets.UTF_8),
                        StandardCharsets.UTF_8
                );

        when(delegate.take(1, new TakeForkRequest(0))).thenThrow(conflict);

        assertThrows(HttpClientErrorException.Conflict.class,
                () -> client.take(1, new TakeForkRequest(0)));
        verify(delegate, times(1)).take(1, new TakeForkRequest(0));
        assertEquals(CircuitBreaker.State.CLOSED,
                circuitBreakerRegistry.circuitBreaker("supervisorClient").getState());
    }
}