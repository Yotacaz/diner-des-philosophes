package fr.jee.dining.forks;

public interface ForkTable {
    /** Returns the current availability without reserving the fork. */
    boolean isAvailable(int forkId);

    /** Atomically reserves one fork; returns false if another philosopher holds it. */
    boolean take(int forkId, int philosopherId);

    /**
     * Attempts to acquire both forks and rolls back any claims made by this call on failure.
     * Implementations may expose intermediate state unless they provide atomic acquisition.
     */
    boolean takeBoth(int philosopherId, int firstForkId, int secondForkId);

    /** Releases a fork or throws if the philosopher is not its owner. */
    void release(int forkId, int philosopherId);
}
