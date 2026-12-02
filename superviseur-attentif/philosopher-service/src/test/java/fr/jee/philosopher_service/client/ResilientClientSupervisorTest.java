package fr.jee.philosopher_service.client;

import fr.jee.philosopher_service.client.SupervisorClient.TakeBothForksRequest;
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
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.ResourceAccessException;

import java.nio.charset.StandardCharsets;
import java.time.Duration;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ResilientSupervisorClientTakeBothTest {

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
    void shouldRetryTakeBothOnTransientFailureAndSucceed() {
        TakeBothForksRequest request = new TakeBothForksRequest(0, 0, 1);
        when(delegate.takeBoth(request))
                .thenThrow(new ResourceAccessException("Connection reset"))
                .thenReturn(ResponseEntity.noContent().build());

        ResponseEntity<Void> response = client.takeBoth(request);

        assertEquals(HttpStatus.NO_CONTENT, response.getStatusCode());
        verify(delegate, times(2)).takeBoth(request);
    }

    @Test
    void shouldNotRetryOrTripCircuitOnConflictForTakeBoth() {
        TakeBothForksRequest request = new TakeBothForksRequest(0, 0, 1);
        HttpClientErrorException.Conflict conflict = (HttpClientErrorException.Conflict)
                HttpClientErrorException.create(
                        HttpStatus.CONFLICT,
                        "Conflict",
                        HttpHeaders.EMPTY,
                        "One or both forks are not available".getBytes(StandardCharsets.UTF_8),
                        StandardCharsets.UTF_8
                );

        when(delegate.takeBoth(request)).thenThrow(conflict);

        assertThrows(HttpClientErrorException.Conflict.class, () -> client.takeBoth(request));
        verify(delegate, times(1)).takeBoth(request);
        assertEquals(CircuitBreaker.State.CLOSED,
                circuitBreakerRegistry.circuitBreaker("supervisorClient").getState());
    }

    @Test
    void shouldOpenCircuitBreakerOnRepeatedTakeBothFailures() {
        TakeBothForksRequest request = new TakeBothForksRequest(2, 2, 3);
        when(delegate.takeBoth(request))
                .thenThrow(new ResourceAccessException("Supervisor down"));

        assertThrows(ResourceAccessException.class, () -> client.takeBoth(request));
        assertThrows(ResourceAccessException.class, () -> client.takeBoth(request));
        assertThrows(CallNotPermittedException.class, () -> client.takeBoth(request));
        assertEquals(CircuitBreaker.State.OPEN,
                circuitBreakerRegistry.circuitBreaker("supervisorClient").getState());
    }
}