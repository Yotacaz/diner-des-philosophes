package fr.jee.dining.forks;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SuppressWarnings("java:S5960")
public abstract class ForkTableContractTest {
    protected abstract ForkTable createForkTable();

    @Test
    void forksAreAvailableInitially() {
        ForkTable table = createForkTable();

        assertTrue(table.isAvailable(0));
        assertTrue(table.isAvailable(1));
    }

    @Test
    void aForkCanHaveOnlyOneOwner() {
        ForkTable table = createForkTable();

        assertTrue(table.take(0, 10));
        assertFalse(table.take(0, 11));
        assertFalse(table.isAvailable(0));
    }

    @Test
    void releasingTheOwnedForkMakesItAvailable() {
        ForkTable table = createForkTable();
        assertTrue(table.take(0, 10));

        table.release(0, 10);

        assertTrue(table.isAvailable(0));
    }

    @Test
    void successfulTwoForkAcquisitionReservesBothForks() {
        ForkTable table = createForkTable();

        assertTrue(table.takeBoth(10, 0, 1));

        assertFalse(table.isAvailable(0));
        assertFalse(table.isAvailable(1));
    }

    @Test
    void anotherPhilosopherCannotReleaseTheFork() {
        ForkTable table = createForkTable();
        assertTrue(table.take(0, 10));

        assertThrows(ForkOwnershipException.class, () -> table.release(0, 11));

        assertFalse(table.isAvailable(0));
    }

    @Test
    void failedTwoForkAcquisitionRollsBackTheFirstFork() {
        ForkTable table = createForkTable();
        assertTrue(table.take(1, 11));

        assertFalse(table.takeBoth(10, 0, 1));

        assertTrue(table.isAvailable(0));
        assertFalse(table.isAvailable(1));
    }
}
