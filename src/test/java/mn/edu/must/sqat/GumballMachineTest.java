package mn.edu.must.sqat;

import org.junit.jupiter.api.Test;

import static mn.edu.must.sqat.GumballMachine.State.IDLE;
import static mn.edu.must.sqat.GumballMachine.State.READY;
import static mn.edu.must.sqat.GumballMachine.State.SOLD_OUT;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GumballMachineTest {
    @Test
    void startsIdleWithStock() {
        GumballMachine machine = new GumballMachine(3);
        assertEquals(IDLE, machine.getState());
        assertEquals(3, machine.getGumballs());
        assertEquals(0, machine.getDispensed());
    }

    @Test
    void startsSoldOutWithoutStock() {
        GumballMachine machine = new GumballMachine(0);
        assertEquals(SOLD_OUT, machine.getState());
        assertEquals(0, machine.getGumballs());
        assertEquals(0, machine.getDispensed());
    }

    @Test
    void insertCoinMovesIdleToReady() {
        GumballMachine machine = new GumballMachine(3);
        boolean accepted = machine.insertCoin();

        assertTrue(accepted);
        assertEquals(READY, machine.getState());
        assertEquals(3, machine.getGumballs());
        assertEquals(0, machine.getDispensed());
    }

    @Test
    void ejectCoinKeepsMachineIdle() {
        GumballMachine machine = new GumballMachine(3);
        boolean accepted = machine.ejectCoin();

        assertFalse(accepted);
        assertEquals(IDLE, machine.getState());
        assertEquals(3, machine.getGumballs());
        assertEquals(0, machine.getDispensed());
    }

    @Test
    void turnCrankKeepsMachineIdle() {
        GumballMachine machine = new GumballMachine(3);
        boolean accepted = machine.turnCrank();

        assertFalse(accepted);
        assertEquals(IDLE, machine.getState());
        assertEquals(3, machine.getGumballs());
        assertEquals(0, machine.getDispensed());
    }

    @Test
    void refillKeepsMachineIdle() {
        GumballMachine machine = new GumballMachine(3);
        boolean accepted = machine.refill(2);

        assertTrue(accepted);
        assertEquals(IDLE, machine.getState());
        assertEquals(5, machine.getGumballs());
        assertEquals(0, machine.getDispensed());
    }

    @Test
    void secondCoinKeepsMachineReady() {
        GumballMachine machine = new GumballMachine(3);
        assertTrue(machine.insertCoin());
        boolean accepted = machine.insertCoin();

        assertFalse(accepted);
        assertEquals(READY, machine.getState());
        assertEquals(3, machine.getGumballs());
        assertEquals(0, machine.getDispensed());
    }

    @Test
    void ejectCoinMovesReadyToIdle() {
        GumballMachine machine = new GumballMachine(3);
        assertTrue(machine.insertCoin());
        boolean accepted = machine.ejectCoin();

        assertTrue(accepted);
        assertEquals(IDLE, machine.getState());
        assertEquals(3, machine.getGumballs());
        assertEquals(0, machine.getDispensed());
    }

    @Test
    void turnCrankMovesReadyToIdleWithStock() {
        GumballMachine machine = new GumballMachine(3);
        assertTrue(machine.insertCoin());
        boolean accepted = machine.turnCrank();

        assertTrue(accepted);
        assertEquals(IDLE, machine.getState());
        assertEquals(2, machine.getGumballs());
        assertEquals(1, machine.getDispensed());
    }

    @Test
    void turnCrankMovesReadyToSoldOutAfterLastGumball() {
        GumballMachine machine = new GumballMachine(1);
        assertTrue(machine.insertCoin());
        boolean accepted = machine.turnCrank();

        assertTrue(accepted);
        assertEquals(SOLD_OUT, machine.getState());
        assertEquals(0, machine.getGumballs());
        assertEquals(1, machine.getDispensed());
    }

    @Test
    void refillKeepsMachineReady() {
        GumballMachine machine = new GumballMachine(3);
        assertTrue(machine.insertCoin());
        boolean accepted = machine.refill(2);

        assertTrue(accepted);
        assertEquals(READY, machine.getState());
        assertEquals(5, machine.getGumballs());
        assertEquals(0, machine.getDispensed());
    }

    @Test
    void insertCoinKeepsMachineSoldOut() {
        GumballMachine machine = new GumballMachine(0);
        boolean accepted = machine.insertCoin();

        assertFalse(accepted);
        assertEquals(SOLD_OUT, machine.getState());
        assertEquals(0, machine.getGumballs());
        assertEquals(0, machine.getDispensed());
    }

    @Test
    void ejectCoinKeepsMachineSoldOut() {
        GumballMachine machine = new GumballMachine(0);
        boolean accepted = machine.ejectCoin();

        assertFalse(accepted);
        assertEquals(SOLD_OUT, machine.getState());
        assertEquals(0, machine.getGumballs());
        assertEquals(0, machine.getDispensed());
    }

    @Test
    void turnCrankKeepsMachineSoldOut() {
        GumballMachine machine = new GumballMachine(0);
        boolean accepted = machine.turnCrank();

        assertFalse(accepted);
        assertEquals(SOLD_OUT, machine.getState());
        assertEquals(0, machine.getGumballs());
        assertEquals(0, machine.getDispensed());
    }

    @Test
    void refillMovesSoldOutToIdle() {
        GumballMachine machine = new GumballMachine(0);
        boolean accepted = machine.refill(2);

        assertTrue(accepted);
        assertEquals(IDLE, machine.getState());
        assertEquals(2, machine.getGumballs());
        assertEquals(0, machine.getDispensed());
    }

    @Test
    void lastGumballClearsCoinWhenMachineBecomesSoldOut() {
        GumballMachine machine = new GumballMachine(1);
        assertTrue(machine.insertCoin());
        assertTrue(machine.turnCrank());

        assertEquals(SOLD_OUT, machine.getState());
        assertFalse(machine.hasCoin(), "I3: SOLD_OUT must not retain a coin");
    }
}
