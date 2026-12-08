package mn.edu.must.sqat;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

import org.junit.jupiter.api.Test;

import static mn.edu.must.sqat.GumballMachine.State.READY;
import static mn.edu.must.sqat.GumballMachine.State.SOLD_OUT;
import static org.junit.jupiter.api.Assertions.assertEquals;

class ExplorerTest {
    private record Event(String name, Consumer<GumballMachine> apply) {}

    @Test
    void invariantsHoldForAllSequencesThroughDepthFive() {
        List<Event> events = List.of(
                new Event("insertCoin", GumballMachine::insertCoin),
                new Event("ejectCoin", GumballMachine::ejectCoin),
                new Event("turnCrank", GumballMachine::turnCrank),
                new Event("refill(2)", machine -> machine.refill(2)));
        int checked = 0;
        int violations = 0;
        String shortest = null;

        for (int depth = 0, sequenceCount = 1; depth <= 5; depth++, sequenceCount *= events.size()) {
            for (int initialStock : new int[]{0, 1, 3}) {
                for (int sequence = 0; sequence < sequenceCount; sequence++) {
                    GumballMachine machine = new GumballMachine(initialStock);
                    List<String> path = new ArrayList<>(depth);
                    int remaining = sequence;
                    for (int step = 0; step < depth; step++) {
                        Event event = events.get(remaining % events.size());
                        remaining /= events.size();
                        event.apply().accept(machine);
                        path.add(event.name());
                    }

                    checked++;
                    List<String> broken = violatedInvariants(machine);
                    if (!broken.isEmpty()) {
                        violations++;
                        if (shortest == null) {
                            shortest = "initialStock=" + initialStock + ", sequence=" + path
                                    + ", invariants=" + broken;
                        }
                    }
                }
            }
        }

        System.out.println("Checked sequences: " + checked);
        System.out.println("Violating sequences: " + violations);
        System.out.println("Shortest counterexample: " + (shortest == null ? "none" : shortest));
        assertEquals(4095, checked);
        assertEquals(0, violations, "Invariant violation: " + shortest);
    }

    private static List<String> violatedInvariants(GumballMachine machine) {
        List<String> broken = new ArrayList<>();
        int stock = machine.getGumballs();
        GumballMachine.State state = machine.getState();
        if (stock < 0) {
            broken.add("I1");
        }
        if ((state == SOLD_OUT) != (stock == 0)) {
            broken.add("I2");
        }
        if (machine.hasCoin() != (state == READY)) {
            broken.add("I3");
        }
        return broken;
    }
}
