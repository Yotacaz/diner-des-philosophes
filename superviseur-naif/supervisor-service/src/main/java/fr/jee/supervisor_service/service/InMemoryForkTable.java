package fr.jee.supervisor_service.service;

import fr.jee.dining.forks.ForkOwnershipException;
import fr.jee.dining.forks.ForkTable;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class InMemoryForkTable implements ForkTable {
    private final int forkCount;
    private final ConcurrentMap<Integer, Integer> owners = new ConcurrentHashMap<>();

    public InMemoryForkTable(@Value("${supervisor.fork-count:5}") int forkCount) {
        if (forkCount <= 0) {
            throw new IllegalArgumentException("Fork count must be positive");
        }
        this.forkCount = forkCount;
    }

    @Override
    public boolean isAvailable(int forkId) {
        validateForkId(forkId);
        return !owners.containsKey(forkId);
    }

    @Override
    public boolean take(int forkId, int philosopherId) {
        validateForkId(forkId);
        validatePhilosopherId(philosopherId);
        return owners.putIfAbsent(forkId, philosopherId) == null;
    }

    @Override
    public boolean takeBoth(int philosopherId, int firstForkId, int secondForkId) {
        validatePhilosopherId(philosopherId);
        validateForkId(firstForkId);
        validateForkId(secondForkId);
        if (firstForkId == secondForkId || !take(firstForkId, philosopherId)) {
            return false;
        }
        if (take(secondForkId, philosopherId)) {
            return true;
        }
        release(firstForkId, philosopherId);
        return false;
    }

    @Override
    public void release(int forkId, int philosopherId) {
        validateForkId(forkId);
        validatePhilosopherId(philosopherId);
        if (!owners.remove(forkId, philosopherId)) {
            throw new ForkOwnershipException(forkId, philosopherId);
        }
    }

    private void validateForkId(int forkId) {
        if (forkId < 0 || forkId >= forkCount) {
            throw new IllegalArgumentException("Fork id must be between 0 and " + (forkCount - 1));
        }
    }

    private void validatePhilosopherId(int philosopherId) {
        if (philosopherId < 0) {
            throw new IllegalArgumentException("Philosopher id must not be negative");
        }
    }
}
