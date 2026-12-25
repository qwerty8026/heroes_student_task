package programs;

import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.Edge;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.*;
import static programs.TestSupport.*;

class UnitTargetPathFinderImplTest {

    private final UnitTargetPathFinderImpl finder = new UnitTargetPathFinderImpl();

    private static Unit at(int x, int y) {
        return TestSupport.at(unit("U", 5, 10, 10), x, y);
    }

    @Test
    void exampleFromSpec() {
        Unit attacker = at(1, 2);
        Unit target = at(0, 0);
        List<Edge> path = finder.getTargetPath(attacker, target, List.of(attacker, target));
        assertEquals(3, path.size());
        assertEquals(1, path.get(0).getX());
        assertEquals(2, path.get(0).getY());
        assertEquals(0, path.get(2).getX());
        assertEquals(0, path.get(2).getY());
        assertValid(path, List.of());
    }

    @Test
    void straightAndDiagonalWithoutObstacles() {
        assertEquals(6, finder.getTargetPath(at(0, 0), at(5, 0), List.of()).size());
        assertEquals(4, finder.getTargetPath(at(0, 0), at(3, 3), List.of()).size());
        assertEquals(2, finder.getTargetPath(at(0, 0), at(1, 0), List.of()).size());
    }

    @Test
    void wallWithSingleGap() {
        Unit attacker = at(0, 0);
        Unit target = at(10, 0);
        List<Unit> all = new ArrayList<>(List.of(attacker, target));
        for (int y = 0; y < 21; y++) {
            if (y != 10) all.add(at(5, y));
        }
        List<Edge> path = finder.getTargetPath(attacker, target, all);
        assertEquals(21, path.size());
        assertTrue(path.stream().anyMatch(e -> e.getX() == 5 && e.getY() == 10));
        assertValid(path, all.subList(2, all.size()));
    }

    @Test
    void fullWallMeansNoPath() {
        Unit attacker = at(0, 0);
        Unit target = at(10, 0);
        List<Unit> all = new ArrayList<>(List.of(attacker, target));
        for (int y = 0; y < 21; y++) all.add(at(5, y));
        assertTrue(finder.getTargetPath(attacker, target, all).isEmpty());
    }

    @Test
    void surroundedTargetMeansNoPath() {
        Unit attacker = at(0, 0);
        Unit target = at(10, 10);
        List<Unit> all = new ArrayList<>(List.of(attacker, target));
        for (int dx = -1; dx <= 1; dx++)
            for (int dy = -1; dy <= 1; dy++)
                if (dx != 0 || dy != 0) all.add(at(10 + dx, 10 + dy));
        assertTrue(finder.getTargetPath(attacker, target, all).isEmpty());
    }

    @Test
    void deadUnitsDoNotBlock() {
        Unit attacker = at(0, 0);
        Unit target = at(2, 2);
        Unit dead = at(1, 1);
        kill(dead);
        assertEquals(3, finder.getTargetPath(attacker, target, List.of(attacker, target, dead)).size());
    }

    private static void assertValid(List<Edge> path, List<Unit> blockers) {
        Set<Integer> blocked = blockers.stream()
                .filter(Unit::isAlive)
                .map(u -> u.getyCoordinate() * 27 + u.getxCoordinate())
                .collect(Collectors.toSet());
        Set<Integer> seen = new HashSet<>();
        for (int i = 0; i < path.size(); i++) {
            Edge e = path.get(i);
            assertTrue(seen.add(e.getY() * 27 + e.getX()), "клетка повторяется");
            assertFalse(blocked.contains(e.getY() * 27 + e.getX()), "путь через юнита");
            if (i > 0) {
                Edge p = path.get(i - 1);
                int step = Math.max(Math.abs(e.getX() - p.getX()), Math.abs(e.getY() - p.getY()));
                assertEquals(1, step, "шаг больше одной клетки");
            }
        }
    }
}