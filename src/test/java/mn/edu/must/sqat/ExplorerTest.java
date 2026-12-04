package mn.edu.must.sqat;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.ArrayList;
import java.util.List;
import mn.edu.must.sqat.GumballMachine.State;
import org.junit.jupiter.api.Test;

/**
 * Хэсэг C: мини bounded model checker.
 * Гүн 0..5 хүртэлх БҮХ event-ийн дарааллыг, эхний бохь {0, 1, 3} тус бүрээс
 * ажиллуулж I1-I3 инвариантуудыг шалгана. Гүнийг өсгөж хайдаг тул
 * (iterative deepening) эхний олдсон зөрчил нь хамгийн богино сөрөг жишээ.
 */
class ExplorerTest {

    static final String[] EVENTS = {"insertCoin", "ejectCoin", "turnCrank", "refill(2)"};
    static final int[] INITIAL = {0, 1, 3};
    static final int MAX_DEPTH = 5;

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

    static String describe(int[] seq) {
        List<String> names = new ArrayList<>();
        for (int e : seq) names.add(EVENTS[e]);
        return names.toString();
    }

    @Test
    void allSequencesUpToDepth5KeepInvariants() {
        long checked = 0, violations = 0;
        String shortest = null;

        for (int depth = 0; depth <= MAX_DEPTH; depth++) {
            long total = (long) Math.pow(EVENTS.length, depth);
            for (int g0 : INITIAL) {
                for (long code = 0; code < total; code++) {
                    // code-ийг 4-тын тооллын системээр задлаад дараалал болгоно
                    int[] seq = new int[depth];
                    long c = code;
                    for (int i = depth - 1; i >= 0; i--) { seq[i] = (int) (c % EVENTS.length); c /= EVENTS.length; }

                    GumballMachine m = new GumballMachine(g0);
                    for (int e : seq) apply(m, e);
                    checked++;

                    String v = violated(m);
                    if (v != null) {
                        violations++;
                        if (shortest == null) {
                            shortest = "gumballs=" + g0 + ", sequence=" + describe(seq)
                                    + " (length " + depth + ") -> " + v
                                    + " [state=" + m.getState() + ", hasCoin=" + m.hasCoin()
                                    + ", gumballs=" + m.getGumballs() + "]";
                        }
                    }
                }
            }
        }

        System.out.println("=== Bounded model checker (depth 0.." + MAX_DEPTH + ", initial gumballs {0,1,3}) ===");
        System.out.println("Checked sequences      : " + checked + " (without empty sequence: " + (checked - INITIAL.length) + ")");
        System.out.println("Violating sequences    : " + violations);
        System.out.println("Shortest counterexample: " + (shortest == null ? "none" : shortest));

        assertEquals(0, violations, "Invariant violated. Shortest counterexample: " + shortest);
    }
}
