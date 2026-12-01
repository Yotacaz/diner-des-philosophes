package fr.jee.supervisor_attentif;

import fr.jee.dining.forks.ForkTable;
import fr.jee.dining.forks.ForkTableContractTest;
import fr.jee.supervisor_attentif.service.LockedForkTable;

class LockedForkTableContractTest extends ForkTableContractTest {
    @Override
    protected ForkTable createForkTable() {
        return new LockedForkTable(5);
    }
}
