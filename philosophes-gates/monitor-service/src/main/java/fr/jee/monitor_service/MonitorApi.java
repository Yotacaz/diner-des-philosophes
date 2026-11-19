package fr.jee.monitor_service;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.service.annotation.HttpExchange;
import org.springframework.web.service.annotation.PostExchange;

import fr.jee.monitor_service.model.PhilosopheStatusUpdateDto;
import jakarta.validation.Valid;

@HttpExchange
public interface MonitorApi {
    @PostExchange("/update-status")
    ResponseEntity<Void> updateStatus(@Valid @RequestBody PhilosopheStatusUpdateDto philosopherStatus);
}
