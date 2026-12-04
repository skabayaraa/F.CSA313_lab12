package mn.edu.must.sqat;

import static org.junit.jupiter.api.Assertions.assertNull;

import mn.edu.must.sqat.GumballMachine.State;
import org.junit.jupiter.api.Test;

/**
 * Хэсэг C: мини bounded model checker.
 */
class ExplorerTest {

    static final String[] EVENTS = {"insertCoin", "ejectCoin", "turnCrank", "refill(2)"};
    static final int[] INITIAL = {0, 1, 3};

    static void apply(GumballMachine m, int e) {
        switch (e) {
            case 0 -> m.insertCoin();
            case 1 -> m.ejectCoin();
            case 2 -> m.turnCrank();
            case 3 -> m.refill(2);
            default -> throw new IllegalArgumentException();
        }
    }

    /** Зөрчигдсөн инвариантын нэр, зөрчилгүй бол null. */
    static String violated(GumballMachine m) {
        if (m.getGumballs() < 0) return "I1: gumballs >= 0";
        if ((m.getState() == State.SOLD_OUT) != (m.getGumballs() == 0))
            return "I2: state == SOLD_OUT <=> gumballs == 0";
        if (m.hasCoin() != (m.getState() == State.READY))
            return "I3: hasCoin == true <=> state == READY";
        return null;
    }

    @Test
    void initialStatesKeepInvariants() {
        for (int g0 : INITIAL) {
            assertNull(violated(new GumballMachine(g0)), "initial gumballs=" + g0);
        }
    }
}
