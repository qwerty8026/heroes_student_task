package programs;

import com.battle.heroes.army.Unit;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static programs.TestSupport.*;

class SuitableForAttackUnitsFinderImplTest {

    private final SuitableForAttackUnitsFinderImpl finder = new SuitableForAttackUnitsFinderImpl();

    @Test
    void leftArmyTargetPicksRightmostInEachRow() {
        Unit a = at(unit("C", 5, 10, 10), 0, 0);
        Unit b = at(unit("C", 5, 10, 10), 1, 0);
        Unit c = at(unit("C", 5, 10, 10), 2, 0);
        Unit d = at(unit("C", 5, 10, 10), 0, 1);
        List<List<Unit>> rows = List.of(
                new ArrayList<>(List.of(b, c, a)),
                new ArrayList<>(List.of(d)),
                new ArrayList<>());
        assertEquals(List.of(c, d), finder.getSuitableUnits(rows, true));
    }

    @Test
    void rightArmyTargetPicksLeftmostInEachRow() {
        Unit a = at(unit("P", 5, 10, 10), 24, 0);
        Unit b = at(unit("P", 5, 10, 10), 25, 0);
        Unit c = at(unit("P", 5, 10, 10), 26, 0);
        assertEquals(List.of(a), finder.getSuitableUnits(List.of(List.of(c, a, b)), false));
    }

    @Test
    void deadUnitsAreIgnoredAndDoNotCover() {
        Unit deadFront = at(unit("C", 5, 10, 10), 2, 0);
        kill(deadFront);
        Unit alive = at(unit("C", 5, 10, 10), 1, 0);
        Unit back = at(unit("C", 5, 10, 10), 0, 0);
        assertEquals(List.of(alive),
                finder.getSuitableUnits(List.of(List.of(back, deadFront, alive)), true));
    }

    @Test
    void allDeadOrEmptyReturnsEmpty() {
        Unit dead = at(unit("C", 5, 10, 10), 2, 0);
        kill(dead);
        assertTrue(finder.getSuitableUnits(List.of(List.of(dead)), true).isEmpty());
        assertTrue(finder.getSuitableUnits(List.of(), true).isEmpty());
        assertTrue(finder.getSuitableUnits(List.of(new ArrayList<>()), false).isEmpty());
    }

    @Test
    void singleUnitRowIsSuitableForBothDirections() {
        Unit u = at(unit("C", 5, 10, 10), 1, 1);
        assertEquals(List.of(u), finder.getSuitableUnits(List.of(List.of(u)), true));
        assertEquals(List.of(u), finder.getSuitableUnits(List.of(List.of(u)), false));
    }

    @Test
    void threeFullRowsGiveOneTargetPerRow() {
        List<List<Unit>> rows = new ArrayList<>();
        for (int y = 0; y < 3; y++) {
            List<Unit> row = new ArrayList<>();
            for (int x = 0; x < 3; x++) {
                row.add(at(unit("C", 5, 10, 10), x, y));
            }
            rows.add(row);
        }
        List<Unit> result = finder.getSuitableUnits(rows, true);
        assertEquals(3, result.size());
        assertTrue(result.stream().allMatch(u -> u.getxCoordinate() == 2));
    }

    @Test
    void gapInRowDoesNotUncoverBackUnit() {
        Unit back = at(unit("C", 5, 10, 10), 0, 0);
        Unit front = at(unit("C", 5, 10, 10), 2, 0);
        assertEquals(List.of(front), finder.getSuitableUnits(List.of(List.of(back, front)), true));
    }

    @Test
    void nullInputAndNullRowsAreSafe() {
        assertTrue(finder.getSuitableUnits(null, true).isEmpty());
        List<List<Unit>> rows = new ArrayList<>();
        rows.add(null);
        Unit u = at(unit("C", 5, 10, 10), 0, 0);
        rows.add(List.of(u));
        assertEquals(List.of(u), finder.getSuitableUnits(rows, true));
    }
}