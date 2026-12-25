package programs;

import com.battle.heroes.army.Unit;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static programs.TestSupport.*;

class SimulateBattleImplTest {

    private TestSupport.RecordingLog log;
    private SimulateBattleImpl battle;

    @BeforeEach
    void setUp() {
        log = new TestSupport.RecordingLog();
        battle = TestSupport.battleWithLog(log);
    }

    @Test
    @Timeout(5)
    void alternatesArmiesAndSortsByAttackDesc() throws InterruptedException {
        Unit p1 = unit("P", 1, 100, 10);
        Unit p2 = unit("P", 9, 100, 10);
        Unit c1 = unit("C", 5, 100, 10);
        Unit c2 = unit("C", 7, 100, 10);
        for (Unit u : List.of(p1, p2, c1, c2)) program(u, () -> null);
        battle.simulate(army(p1, p2), army(c1, c2));
        assertEquals(List.of(p2.getName(), c2.getName(), p1.getName(), c1.getName()), log.attackers());
    }

    @Test
    @Timeout(5)
    void deadUnitsNeverAct() throws InterruptedException {
        Unit p = unit("P", 10, 100, 10);
        Unit c1 = unit("C", 8, 100, 10);
        Unit c2 = unit("C", 6, 100, 10);
        program(p, () -> { Unit t = c1.isAlive() ? c1 : c2; kill(t); return t; });
        program(c1, () -> { throw new AssertionError("мёртвый юнит походил"); });
        program(c2, () -> null);
        battle.simulate(army(p), army(c1, c2));
        assertEquals(List.of(p.getName(), c2.getName(), p.getName()), log.attackers());
        assertEquals(p.getName() + "->" + c1.getName(), log.entries.get(0));
    }

    @Test
    @Timeout(5)
    void largerArmyFinishesItsTurns() throws InterruptedException {
        Unit p1 = unit("P", 3, 100, 10);
        Unit p2 = unit("P", 2, 100, 10);
        Unit p3 = unit("P", 1, 100, 10);
        Unit c = unit("C", 5, 100, 10);
        for (Unit u : List.of(p1, p2, p3, c)) program(u, () -> null);
        battle.simulate(army(p1, p2, p3), army(c));
        assertEquals(List.of(p1.getName(), c.getName(), p2.getName(), p3.getName()), log.attackers());
    }

    @Test
    @Timeout(5)
    void nullTargetIsLogged() throws InterruptedException {
        Unit p = unit("P", 5, 100, 10);
        Unit c = unit("C", 5, 100, 10);
        program(p, () -> null);
        program(c, () -> null);
        battle.simulate(army(p), army(c));
        assertEquals(2, log.entries.size());
        assertTrue(log.entries.stream().allMatch(e -> e.endsWith("->null")));
    }

    @Test
    @Timeout(5)
    void battleEndsWhenOneArmyIsWiped() throws InterruptedException {
        Unit p = unit("P", 10, 100, 10);
        Unit c = unit("C", 5, 100, 10);
        program(p, () -> { kill(c); return c; });
        program(c, () -> { throw new AssertionError("мёртвый юнит походил"); });
        battle.simulate(army(p), army(c));
        assertEquals(List.of(p.getName()), log.attackers());
    }

    @Test
    @Timeout(5)
    void emptyArmiesProduceNoTurns() throws InterruptedException {
        battle.simulate(army(), army());
        Unit p = unit("P", 5, 100, 10);
        program(p, () -> null);
        battle.simulate(army(p), army());
        assertTrue(log.entries.isEmpty());
    }
}