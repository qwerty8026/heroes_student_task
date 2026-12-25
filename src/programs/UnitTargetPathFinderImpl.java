package programs;

import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.Edge;
import com.battle.heroes.army.programs.UnitTargetPathFinder;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class UnitTargetPathFinderImpl implements UnitTargetPathFinder {

    private static final int WIDTH = 27;
    private static final int HEIGHT = 21;

    // 8 направлений; диагонали первыми — путь как в примере ТЗ: (1,2)->(0,1)->(0,0)
    private static final int[] DX = {-1, -1, 1, 1, 0, 0, -1, 1};
    private static final int[] DY = {-1, 1, -1, 1, -1, 1, 0, 0};

    @Override
    public List<Edge> getTargetPath(Unit attackUnit, Unit targetUnit, List<Unit> existingUnitList) {
        if (attackUnit == null || targetUnit == null) {
            return Collections.emptyList();
        }
        int startX = attackUnit.getxCoordinate(), startY = attackUnit.getyCoordinate();
        int targetX = targetUnit.getxCoordinate(), targetY = targetUnit.getyCoordinate();
        if (!inBounds(startX, startY) || !inBounds(targetX, targetY)) {
            return Collections.emptyList();
        }

        int start = startY * WIDTH + startX;
        int goal = targetY * WIDTH + targetX;
        if (start == goal) {
            return List.of(new Edge(startX, startY));
        }

        // 1. Препятствия: все живые юниты, кроме атакующего и цели
        boolean[] blocked = new boolean[WIDTH * HEIGHT];
        if (existingUnitList != null) {
            for (Unit u : existingUnitList) {
                if (u == null || !u.isAlive()) continue;
                int x = u.getxCoordinate(), y = u.getyCoordinate();
                if (!inBounds(x, y)) continue;
                int idx = y * WIDTH + x;
                if (idx != start && idx != goal) {
                    blocked[idx] = true;
                }
            }
        }

        // 2. BFS: parent[idx] = -1 — не посещена; parent[start] = start — маркер старта
        int[] parent = new int[WIDTH * HEIGHT];
        Arrays.fill(parent, -1);
        parent[start] = start;

        int[] queue = new int[WIDTH * HEIGHT];
        int head = 0, tail = 0;
        queue[tail++] = start;
        boolean found = false;

        while (head < tail && !found) {
            int cur = queue[head++];
            int cx = cur % WIDTH, cy = cur / WIDTH;
            for (int d = 0; d < 8; d++) {
                int nx = cx + DX[d], ny = cy + DY[d];
                if (!inBounds(nx, ny)) continue;
                int ni = ny * WIDTH + nx;
                if (blocked[ni] || parent[ni] != -1) continue;
                parent[ni] = cur;
                if (ni == goal) {
                    found = true;
                    break;
                }
                queue[tail++] = ni;
            }
        }
        if (!found) {
            return Collections.emptyList();
        }

        // 3. Восстановление пути от цели к старту и разворот
        List<Edge> path = new ArrayList<>();
        for (int cur = goal; ; cur = parent[cur]) {
            path.add(new Edge(cur % WIDTH, cur / WIDTH));
            if (cur == start) break;
        }
        Collections.reverse(path);
        return path;
    }

    private static boolean inBounds(int x, int y) {
        return x >= 0 && x < WIDTH && y >= 0 && y < HEIGHT;
    }
}