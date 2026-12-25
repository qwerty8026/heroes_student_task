package programs;

import com.battle.heroes.army.Army;
import com.battle.heroes.army.Unit;
import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.*;
import static programs.TestSupport.*;

class GeneratePresetImplTest {

    private final GeneratePresetImpl generator = new GeneratePresetImpl();

    private List<Unit> fourTypes() {
        return List.of(
                unit("лучник", 12, 30, 100),
                unit("всадник", 15, 100, 150),
                unit("мечник", 10, 80, 90),
                unit("копейщик", 8, 60, 60)
        );
    }

    @Test
    void respectsLimitsAndUsesAllTypes() {
        for (int run = 0; run < 25; run++) {
            Army army = generator.generate(fourTypes(), 1500);
            List<Unit> units = army.getUnits();

            assertFalse(units.isEmpty());

            int sum = units.stream().mapToInt(Unit::getCost).sum();
            assertTrue(sum <= 1500);
            assertEquals(sum, army.getPoints());

            Map<String, Long> byType = units.stream()
                    .collect(Collectors.groupingBy(Unit::getUnitType, Collectors.counting()));

            assertEquals(4, byType.size(), "Все типы войск должны присутствовать");

            byType.values().forEach(count -> assertTrue(count <= 11));

            long uniqueNames = units.stream()
                    .map(Unit::getName)
                    .distinct()
                    .count();
            assertEquals(units.size(), uniqueNames);

            long uniqueCoordinates = units.stream()
                    .map(u -> u.getxCoordinate() + "_" + u.getyCoordinate())
                    .distinct()
                    .count();
            assertEquals(units.size(), uniqueCoordinates);

            for (Unit u : units) {
                assertTrue(u.getxCoordinate() >= 0 && u.getxCoordinate() <= 2);
                assertTrue(u.getyCoordinate() >= 0 && u.getyCoordinate() <= 20);
            }
        }
    }

    @Test
    void compositionVariesBetweenRuns() {
        Set<String> variants = new HashSet<>();

        for (int run = 0; run < 60; run++) {
            Army army = generator.generate(fourTypes(), 1000);

            String signature = army.getUnits().stream()
                    .collect(Collectors.groupingBy(Unit::getUnitType, Collectors.counting()))
                    .entrySet().stream()
                    .sorted(Map.Entry.comparingByKey())
                    .map(e -> e.getKey() + ":" + e.getValue())
                    .collect(Collectors.joining(","));

            variants.add(signature);
        }

        assertTrue(variants.size() > 1, "Состав армии должен меняться от запуска к запуску");
    }

    @Test
    void emptyInputOrZeroBudget() {
        assertTrue(generator.generate(List.of(), 1500).getUnits().isEmpty());
        assertEquals(0, generator.generate(List.of(unit("A", 10, 10, 10)), 0).getPoints());
    }

    @Test
    void neverExceedsBudgetEvenWithExpensiveUnits() {
        List<Unit> types = List.of(
                unit("дорогой", 20, 100, 1000),
                unit("дешёвый", 5, 50, 900)
        );

        Army army = generator.generate(types, 1000);

        int sum = army.getUnits().stream().mapToInt(Unit::getCost).sum();
        assertTrue(sum <= 1000);
        assertFalse(army.getUnits().isEmpty());
    }
}