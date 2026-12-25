package programs;

import com.battle.heroes.army.Army;
import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.PrintBattleLog;
import com.battle.heroes.army.programs.SimulateBattle;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Deque;
import java.util.List;

public class SimulateBattleImpl implements SimulateBattle {
    private PrintBattleLog printBattleLog;
    private static final Comparator<Unit> BY_ATTACK_DESC =
            Comparator.comparingInt(Unit::getBaseAttack).reversed();

    @Override
    public void simulate(Army playerArmy, Army computerArmy) throws InterruptedException {
        if (playerArmy == null || computerArmy == null) {
            return;
        }

        while (hasAlive(playerArmy) && hasAlive(computerArmy)) {
            long stateBefore = stateChecksum(playerArmy, computerArmy);

            Deque<Unit> playerQueue = aliveSortedQueue(playerArmy);
            Deque<Unit> computerQueue = aliveSortedQueue(computerArmy);

            while (!playerQueue.isEmpty() || !computerQueue.isEmpty()) {
                Unit playerUnit = playerQueue.poll();
                if (playerUnit != null && playerUnit.isAlive()) {
                    Unit target = playerUnit.getProgram().attack();
                    log(playerUnit, target);
                }
                Unit computerUnit = computerQueue.poll();
                if (computerUnit != null && computerUnit.isAlive()) {
                    Unit target = computerUnit.getProgram().attack();
                    log(computerUnit, target);
                }
            }

            // Защита от вечного цикла: за раунд ничего не изменилось
            if (stateChecksum(playerArmy, computerArmy) == stateBefore) {
                break;
            }
        }
    }

    private void log(Unit unit, Unit target) {
        if (printBattleLog != null) {
            printBattleLog.printBattleLog(unit, target);
        }
    }

    private static Deque<Unit> aliveSortedQueue(Army army) {
        List<Unit> alive = new ArrayList<>();
        for (Unit u : unitsOf(army)) {
            if (u != null && u.isAlive()) {
                alive.add(u);
            }
        }
        alive.sort(BY_ATTACK_DESC);
        return new ArrayDeque<>(alive);
    }

    private static boolean hasAlive(Army army) {
        for (Unit u : unitsOf(army)) {
            if (u != null && u.isAlive()) return true;
        }
        return false;
    }

    private static List<Unit> unitsOf(Army army) {
        List<Unit> units = army.getUnits();
        return units == null ? List.of() : units;
    }

    private static long stateChecksum(Army a, Army b) {
        long sum = 0;
        for (Army army : List.of(a, b)) {
            for (Unit u : unitsOf(army)) {
                if (u == null) continue;
                sum = sum * 31 + u.getxCoordinate();
                sum = sum * 31 + u.getyCoordinate();
                sum = sum * 31 + u.getHealth();
                sum = sum * 31 + (u.isAlive() ? 1 : 0);
            }
        }
        return sum;
    }
}