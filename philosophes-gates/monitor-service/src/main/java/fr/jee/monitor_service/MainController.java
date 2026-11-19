package fr.jee.monitor_service;

import org.springframework.web.bind.annotation.RestController;

import fr.jee.monitor_service.model.PhilosopheStatusUpdateDto;
import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;


@RestController
public class MainController {
    
    public ResponseEntity<Void> updateStatus(@Valid @RequestBody PhilosopheStatusUpdateDto philosopherStatus) {
        //TODO
        
        return ResponseEntity.status(HttpStatus.ACCEPTED).build();
    }
    
}
