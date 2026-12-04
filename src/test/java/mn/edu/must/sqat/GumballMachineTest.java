package mn.edu.must.sqat;

import static org.junit.jupiter.api.Assertions.*;

import mn.edu.must.sqat.GumballMachine.State;
import org.junit.jupiter.api.Test;

/**
 * Хэсэг B: шилжилтийн 100% хамралт — шилжилт бүрд НЭГ тест.
 * Бүтэц: бэлтгэл (тухайн төлөвт хүргэх) + event + assert
 * (очих төлөв, буцаах утга, үлдэгдэл, dispensed).
 */
class GumballMachineTest {

    // ---------- эхлэлийн шилжилтүүд ----------

    @Test
    void init_positive_goesIdle() {
        GumballMachine m = new GumballMachine(3);
        assertEquals(State.IDLE, m.getState());
        assertEquals(3, m.getGumballs());
        assertEquals(0, m.getDispensed());
    }

    @Test
    void init_zero_goesSoldOut() {
        GumballMachine m = new GumballMachine(0);
        assertEquals(State.SOLD_OUT, m.getState());
        assertEquals(0, m.getGumballs());
        assertEquals(0, m.getDispensed());
    }

    // ---------- IDLE ----------

    @Test
    void idle_insertCoin_goesReady() {
        GumballMachine m = new GumballMachine(3);
        assertTrue(m.insertCoin());
        assertEquals(State.READY, m.getState());
        assertEquals(3, m.getGumballs());
    }

    @Test
    void idle_ejectCoin_ignored() {
        GumballMachine m = new GumballMachine(3);
        assertFalse(m.ejectCoin());
        assertEquals(State.IDLE, m.getState());
        assertEquals(3, m.getGumballs());
    }

    @Test
    void idle_turnCrank_ignored() {
        GumballMachine m = new GumballMachine(3);
        assertFalse(m.turnCrank());
        assertEquals(State.IDLE, m.getState());
        assertEquals(3, m.getGumballs());
        assertEquals(0, m.getDispensed());
    }

    @Test
    void idle_refill_staysIdle() {
        GumballMachine m = new GumballMachine(3);
        assertTrue(m.refill(2));
        assertEquals(State.IDLE, m.getState());
        assertEquals(5, m.getGumballs());
    }
}
