package fr.jee.supervisor_service.api;

import fr.jee.dining.forks.ForkTable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/forks/{forkId}")
public class ForkController {
    private final ForkTable forkTable;

    public ForkController(ForkTable forkTable) {
        this.forkTable = forkTable;
    }

    @GetMapping("/availability")
    public ForkAvailabilityResponse getAvailability(@PathVariable int forkId) {
        return new ForkAvailabilityResponse(forkId, forkTable.isAvailable(forkId));
    }

    @PostMapping("/take")
    public ResponseEntity<Object> take(
            @PathVariable int forkId,
            @RequestBody TakeForkRequest request) {
        if (!forkTable.take(forkId, request.philosopherId())) {
            ProblemDetail problem = ProblemDetail.forStatusAndDetail(
                    HttpStatus.CONFLICT, "Fork " + forkId + " is not available");
            return ResponseEntity.status(HttpStatus.CONFLICT).body(problem);
        }
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/holder/{philosopherId}")
    public ResponseEntity<Void> release(
            @PathVariable int forkId,
            @PathVariable int philosopherId) {
        forkTable.release(forkId, philosopherId);
        return ResponseEntity.noContent().build();
    }
}
