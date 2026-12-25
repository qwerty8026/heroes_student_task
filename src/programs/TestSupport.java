package programs;

import com.battle.heroes.army.Army;
import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.PrintBattleLog;
import com.battle.heroes.army.programs.Program;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.function.Supplier;

final class TestSupport {
    private static int seq;

    static Unit unit(String type, int attack, int health, int cost) {
        return new Unit(type + "-" + (++seq), type, health, attack, cost, "ближняя",
                new HashMap<>(), new HashMap<>(), 0, 0);
    }

    static Unit at(Unit u, int x, int y) {
        u.setxCoordinate(x);
        u.setyCoordinate(y);
        return u;
    }

    static Army army(Unit... units) {
        Army a = new Army();
        a.setUnits(new ArrayList<>(Arrays.asList(units)));
        a.setPoints(Arrays.stream(units).mapToInt(Unit::getCost).sum());
        return a;
    }

    static void program(Unit u, Supplier<Unit> attackLogic) {
        // 4-й параметр — GameSpeedUtil, в тестах не нужен → null
        u.setProgram(new Program(u, null, null, null) {
            @Override
            public Unit attack() {
                return attackLogic.get();
            }
        });
    }

    static void kill(Unit u) {
        u.setHealth(0);
        u.setAlive(false);
    }

    static SimulateBattleImpl battleWithLog(PrintBattleLog log) {
        try {
            SimulateBattleImpl impl = new SimulateBattleImpl();
            Field f = SimulateBattleImpl.class.getDeclaredField("printBattleLog");
            f.setAccessible(true);
            f.set(impl, log);
            return impl;
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Не удалось установить printBattleLog", e);
        }
    }

    static final class RecordingLog implements PrintBattleLog {
        final List<String> entries = new ArrayList<>();

        @Override
        public void printBattleLog(Unit attacker, Unit target) {
            entries.add(attacker.getName() + "->" + (target == null ? "null" : target.getName()));
        }

        List<String> attackers() {
            return entries.stream().map(e -> e.split("->")[0]).toList();
        }
    }
}