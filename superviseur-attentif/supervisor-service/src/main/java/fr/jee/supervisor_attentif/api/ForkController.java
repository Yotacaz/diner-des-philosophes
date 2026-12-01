package fr.jee.supervisor_attentif.api;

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
@RequestMapping("/api/forks")
public class ForkController {
    private final ForkTable forkTable;

    public ForkController(ForkTable forkTable) {
        this.forkTable = forkTable;
    }

    @GetMapping("/{forkId}/availability")
    public ForkAvailabilityResponse getAvailability(@PathVariable int forkId) {
        return new ForkAvailabilityResponse(forkId, forkTable.isAvailable(forkId));
    }

    @PostMapping("/take-both")
    public ResponseEntity<Object> takeBoth(@RequestBody TakeBothForksRequest request) {
        if (request.firstForkId() == request.secondForkId()) {
            throw new IllegalArgumentException("Two distinct fork ids are required");
        }
        if (!forkTable.takeBoth(
                request.philosopherId(), request.firstForkId(), request.secondForkId())) {
            ProblemDetail problem = ProblemDetail.forStatusAndDetail(
                    HttpStatus.CONFLICT, "One or both forks are not available");
            return ResponseEntity.status(HttpStatus.CONFLICT).body(problem);
        }
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{forkId}/holder/{philosopherId}")
    public ResponseEntity<Void> release(
            @PathVariable int forkId,
            @PathVariable int philosopherId) {
        forkTable.release(forkId, philosopherId);
        return ResponseEntity.noContent().build();
    }
}
