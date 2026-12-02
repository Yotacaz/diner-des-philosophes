package fr.jee.philosopher_service.client;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.service.annotation.DeleteExchange;
import org.springframework.web.service.annotation.GetExchange;
import org.springframework.web.service.annotation.HttpExchange;
import org.springframework.web.service.annotation.PostExchange;

@HttpExchange("/api/forks")
public interface SupervisorClient {

    record ForkAvailabilityResponse(int forkId, boolean available) {}

    record TakeBothForksRequest(int philosopherId, int firstForkId, int secondForkId) {}

    @GetExchange("/{forkId}/availability")
    ForkAvailabilityResponse getAvailability(@PathVariable("forkId") int forkId);

    @PostExchange("/take-both")
    ResponseEntity<Void> takeBoth(@RequestBody TakeBothForksRequest request);

    @DeleteExchange("/{forkId}/holder/{philosopherId}")
    ResponseEntity<Void> release(
            @PathVariable("forkId") int forkId,
            @PathVariable("philosopherId") int philosopherId);
}