package fr.jee.dining.forks;

public class ForkOwnershipException extends RuntimeException {
    public ForkOwnershipException(int forkId, int philosopherId) {
        super("Philosopher " + philosopherId + " does not own fork " + forkId);
    }
}
