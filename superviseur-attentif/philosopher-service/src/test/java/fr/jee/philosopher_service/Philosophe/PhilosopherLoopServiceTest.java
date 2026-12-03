package fr.jee.philosopher_service.Philosophe;

import fr.jee.philosopher_service.client.SupervisorClient;
import fr.jee.philosopher_service.client.SupervisorClient.TakeBothForksRequest;
import fr.jee.philosopher_service.philosophe.PhilosopherLoopService;
import fr.jee.philosopher_service.philosophe.PhilosopherStateEvent;
import fr.jee.philosopher_service.philosophe.PhilosopherStateProducer;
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
import java.util.concurrent.CompletableFuture;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PhilosopherLoopServiceTest {

    @Mock
    private SupervisorClient supervisorClient;

    @Mock
    private PhilosopherStateProducer stateProducer;

    private PhilosopherLoopService service;

    @BeforeEach
    void setUp() {
        lenient().when(stateProducer.publish(any(PhilosopherStateEvent.class)))
                .thenReturn(CompletableFuture.completedFuture(null));
        service = new PhilosopherLoopService(supervisorClient, stateProducer, 1, 1, 2);
    }

    @Test
    void shouldAcquireBothForksEatAndReleaseBoth() {
        TakeBothForksRequest expectedRequest = new TakeBothForksRequest(1, 1, 2);
        when(supervisorClient.takeBoth(expectedRequest)).thenReturn(ResponseEntity.noContent().build());
        when(supervisorClient.release(1, 1)).thenReturn(ResponseEntity.noContent().build());
        when(supervisorClient.release(2, 1)).thenReturn(ResponseEntity.noContent().build());

        assertDoesNotThrow(() -> service.runCycle());

        verify(supervisorClient, times(1)).takeBoth(expectedRequest);
        verify(supervisorClient, times(1)).release(1, 1);
        verify(supervisorClient, times(1)).release(2, 1);
        verify(stateProducer, times(4)).publish(any(PhilosopherStateEvent.class));
    }

    @Test
    void shouldNotReleaseForksWhenTakeBothReturnsConflict() {
        TakeBothForksRequest expectedRequest = new TakeBothForksRequest(1, 1, 2);
        HttpClientErrorException.Conflict conflict = (HttpClientErrorException.Conflict)
                HttpClientErrorException.create(
                        HttpStatus.CONFLICT,
                        "Conflict",
                        HttpHeaders.EMPTY,
                        "One or both forks are not available".getBytes(StandardCharsets.UTF_8),
                        StandardCharsets.UTF_8
                );

        when(supervisorClient.takeBoth(expectedRequest)).thenThrow(conflict);

        assertDoesNotThrow(() -> service.runCycle());

        verify(supervisorClient, times(1)).takeBoth(expectedRequest);
        verify(supervisorClient, never()).release(anyInt(), anyInt());
    }

    @Test
    void shouldAssignAdjacentForksFromPhilosopherIdByDefault() {
        PhilosopherLoopService customAssignment =
                new PhilosopherLoopService(supervisorClient, stateProducer, 4, 4, 0);
        when(supervisorClient.takeBoth(new TakeBothForksRequest(4, 4, 0)))
                .thenThrow(HttpClientErrorException.Conflict.class);

        assertDoesNotThrow(customAssignment::runCycle);

        verify(supervisorClient).takeBoth(new TakeBothForksRequest(4, 4, 0));
    }

    @Test
    void shouldCatchTransientSupervisorErrorWithoutCrashingCycle() {
        when(supervisorClient.takeBoth(any(TakeBothForksRequest.class)))
                .thenThrow(new ResourceAccessException("Supervisor unavailable"));

        assertDoesNotThrow(() -> service.runCycle());

        verify(supervisorClient, never()).release(anyInt(), anyInt());
    }
}