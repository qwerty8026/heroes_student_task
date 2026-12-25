package programs;

import com.battle.heroes.army.Army;
import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.GeneratePreset;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Random;

public class GeneratePresetImpl implements GeneratePreset {

    private static final int MAX_UNITS_PER_TYPE = 11;
    private static final int FIELD_HEIGHT = 21;
    private static final int COLUMNS = 3;
    private static final int MAX_ROW_SPACING = 3;

    private final Random random = new Random();

    private static final class Slot {
        final int typeIndex;
        final double score;

        Slot(int typeIndex, double score) {
            this.typeIndex = typeIndex;
            this.score = score;
        }
    }

    @Override
    public Army generate(List<Unit> unitList, int maxPoints) {
        List<Unit> result = new ArrayList<>();
        Army army = new Army();
        army.setUnits(result);
        army.setPoints(0);

        if (unitList == null || unitList.isEmpty() || maxPoints <= 0) {
            return army;
        }

        List<Unit> prototypes = new ArrayList<>(unitList);
        prototypes.removeIf(u -> u == null || u.getCost() <= 0);

        if (prototypes.isEmpty()) {
            return army;
        }

        int n = prototypes.size();
        int[] counts = new int[n];
        int spent = 0;

        // 1) Гарантируем по одному юниту каждого типа, если хватает бюджета.
        // Сначала дешёвые, чтобы при ограниченном бюджете включить максимум разных типов.
        List<Integer> byCost = new ArrayList<>();
        for (int i = 0; i < n; i++) {
            byCost.add(i);
        }
        byCost.sort(Comparator.comparingInt(i -> prototypes.get(i).getCost()));

        for (int idx : byCost) {
            int cost = prototypes.get(idx).getCost();
            if (spent + cost <= maxPoints) {
                counts[idx] = 1;
                spent += cost;
            }
        }

        // 2) Создаём слоты для дополнительных юнитов.
        // Всего не более 10 на тип, поэтому слотов O(n).
        List<Slot> slots = new ArrayList<>();

        for (int i = 0; i < n; i++) {
            if (counts[i] == 0) {
                continue;
            }

            double baseWeight = weight(prototypes.get(i)) + 1e-6;
            int capacity = MAX_UNITS_PER_TYPE - counts[i];

            for (int extra = 1; extra <= capacity; extra++) {
                double randomFactor = 0.7 + random.nextDouble() * 0.6;
                double score = baseWeight * randomFactor / extra;
                slots.add(new Slot(i, score));
            }
        }

        // 3) Один раз сортируем слоты по приоритету и жадно выбираем подходящие.
        slots.sort((a, b) -> Double.compare(b.score, a.score));

        for (Slot slot : slots) {
            int idx = slot.typeIndex;
            Unit proto = prototypes.get(idx);

            if (counts[idx] >= MAX_UNITS_PER_TYPE) {
                continue;
            }

            if (spent + proto.getCost() <= maxPoints) {
                counts[idx]++;
                spent += proto.getCost();
            }
        }

        // 4) Создаём юнитов.
        for (int i = 0; i < n; i++) {
            Unit proto = prototypes.get(i);
            for (int k = 1; k <= counts[i]; k++) {
                result.add(copyOf(proto, proto.getUnitType() + " " + k));
            }
        }

        // 5) Перемешиваем, чтобы разные типы стояли в строю вперемешку, и расставляем ровно.
        Collections.shuffle(result, random);
        placeComputerArmy(result);

        army.setPoints(spent);
        return army;
    }

    private double weight(Unit u) {
        return (double) u.getBaseAttack() / u.getCost()
                + 0.3 * (double) u.getHealth() / u.getCost();
    }

    private void placeComputerArmy(List<Unit> units) {
        int total = units.size();
        if (total == 0) {
            return;
        }

        int totalRows = (total + COLUMNS - 1) / COLUMNS;

        int rowSpacing;
        if (totalRows <= 1) {
            rowSpacing = 0;
        } else {
            int maxSpacingToFit = (FIELD_HEIGHT - 1) / (totalRows - 1);
            rowSpacing = Math.max(1, Math.min(MAX_ROW_SPACING, maxSpacingToFit));
        }

        int formationHeight = (totalRows - 1) * rowSpacing;
        int startY = Math.max(0, (FIELD_HEIGHT - 1 - formationHeight) / 2);

        int index = 0;
        for (int row = 0; row < totalRows && index < total; row++) {
            int y = startY + row * rowSpacing;
            int inRow = Math.min(COLUMNS, total - index);

            for (int col = 0; col < inRow; col++) {
                Unit u = units.get(index++);
                u.setxCoordinate(col);
                u.setyCoordinate(y);
            }
        }
    }

    private Unit copyOf(Unit proto, String name) {
        return new Unit(
                name,
                proto.getUnitType(),
                proto.getHealth(),
                proto.getBaseAttack(),
                proto.getCost(),
                proto.getAttackType(),
                proto.getAttackBonuses(),
                proto.getDefenceBonuses(),
                0,
                0);
    }
}