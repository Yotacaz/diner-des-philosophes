package fr.jee.supervisor_attentif.service;

import fr.jee.dining.forks.ForkOwnershipException;
import fr.jee.dining.forks.ForkTable;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.locks.ReentrantLock;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class LockedForkTable implements ForkTable {
    private final int forkCount;
    private final Map<Integer, Integer> owners = new HashMap<>();
    private final ReentrantLock lock = new ReentrantLock();

    public LockedForkTable(@Value("${supervisor.fork-count:5}") int forkCount) {
        if (forkCount <= 0) {
            throw new IllegalArgumentException("Fork count must be positive");
        }
        this.forkCount = forkCount;
    }

    @Override
    public boolean isAvailable(int forkId) {
        validateForkId(forkId);
        lock.lock();
        try {
            return !owners.containsKey(forkId);
        } finally {
            lock.unlock();
        }
    }

    @Override
    public boolean take(int forkId, int philosopherId) {
        validateForkId(forkId);
        validatePhilosopherId(philosopherId);
        lock.lock();
        try {
            if (owners.containsKey(forkId)) {
                return false;
            }
            owners.put(forkId, philosopherId);
            return true;
        } finally {
            lock.unlock();
        }
    }

    @Override
    public boolean takeBoth(int philosopherId, int firstForkId, int secondForkId) {
        validatePhilosopherId(philosopherId);
        validateForkId(firstForkId);
        validateForkId(secondForkId);
        if (firstForkId == secondForkId) {
            return false;
        }

        lock.lock();
        try {
            if (owners.containsKey(firstForkId) || owners.containsKey(secondForkId)) {
                return false;
            }
            owners.put(firstForkId, philosopherId);
            owners.put(secondForkId, philosopherId);
            return true;
        } finally {
            lock.unlock();
        }
    }

    @Override
    public void release(int forkId, int philosopherId) {
        validateForkId(forkId);
        validatePhilosopherId(philosopherId);
        lock.lock();
        try {
            if (!owners.containsKey(forkId) || owners.get(forkId) != philosopherId) {
                throw new ForkOwnershipException(forkId, philosopherId);
            }
            owners.remove(forkId);
        } finally {
            lock.unlock();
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
