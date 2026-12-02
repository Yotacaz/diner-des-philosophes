package fr.jee.philosopher_service.client;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.service.annotation.DeleteExchange;
import org.springframework.web.service.annotation.GetExchange;
import org.springframework.web.service.annotation.HttpExchange;
import org.springframework.web.service.annotation.PostExchange;

@HttpExchange("/api/forks/{forkId}")
public interface SupervisorClient {

    record ForkAvailabilityResponse(int forkId, boolean available) {}

    record TakeForkRequest(int philosopherId) {}

    @GetExchange("/availability")
    ForkAvailabilityResponse getAvailability(@PathVariable("forkId") int forkId);

    @PostExchange("/take")
    ResponseEntity<Void> take(
            @PathVariable("forkId") int forkId,
            @RequestBody TakeForkRequest request);

    @DeleteExchange("/holder/{philosopherId}")
    ResponseEntity<Void> release(
            @PathVariable("forkId") int forkId,
            @PathVariable("philosopherId") int philosopherId);
}