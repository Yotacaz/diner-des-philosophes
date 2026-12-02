package fr.jee.monitor_service;

import fr.jee.monitor_service.exception.BadPhilosopherException;
import fr.jee.monitor_service.model.PhilosopheStatusUpdateDto;
import fr.jee.monitor_service.model.PhilosopherStatusUpdate;
import fr.jee.monitor_service.model.mappers.PhilosopherStatusUpdateMapper;
import fr.jee.monitor_service.repo.StatusUpdateRepo;
import fr.jee.monitor_service.services.PhilosopherStatusService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.List;

@RestController
@RequestMapping("/api/philosophers")
public class MainController {

    private final PhilosopherStatusService statusService;
    private final StatusUpdateRepo statusUpdateRepo;

    public MainController(PhilosopherStatusService statusService, StatusUpdateRepo statusUpdateRepo) {
        this.statusService = statusService;
        this.statusUpdateRepo = statusUpdateRepo;
    }

    @GetMapping("/{name}/status")
    public PhilosopheStatusUpdateDto getLatestStatus(@PathVariable String name) {
        PhilosopherStatusUpdate latest = statusService.getLatestByName(name);
        if (latest == null) {
            throw new BadPhilosopherException("Unknown philosopher: " + name);
        }
        return PhilosopherStatusUpdateMapper.INSTANCE.toDto(latest);
    }

    @GetMapping("/{name}/history")
    public List<PhilosopheStatusUpdateDto> getHistory(
            @PathVariable String name,
            @RequestParam(required = false) Instant since) {
        Instant cutoff = since != null ? since : Instant.EPOCH;
        List<PhilosopherStatusUpdate> history = statusUpdateRepo.findByNameOrderByTimeDesc(name, cutoff);
        if (history.isEmpty()) {
            throw new BadPhilosopherException("No history found for philosopher: " + name);
        }
        return history.stream()
                .map(PhilosopherStatusUpdateMapper.INSTANCE::toDto)
                .toList();
    }

    @ExceptionHandler(BadPhilosopherException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public String handleBadPhilosopher(BadPhilosopherException ex) {
        return ex.getMessage();
    }
}