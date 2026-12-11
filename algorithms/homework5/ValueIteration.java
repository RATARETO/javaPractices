package Algorithms.homework5;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

public class ValueIteration {

    private static final int FREE = 0;
    private static final int WALL = 1;
    // Порядок действий: 0=UP, 1=DOWN, 2=LEFT, 3=RIGHT
    private static final int[] DX = {-1, 1, 0, 0};
    private static final int[] DY = { 0, 0, -1, 1};

    // Параметры MDP
    private static final double GAMMA   = 0.95;     // дисконтирование
    private static final double SLIP    = 0.10;     // суммарный "промах" (по SLIP/2 в каждую перпендикулярную сторону)
    private static final double THETA   = 1e-6;     // порог остановки Value Iteration
    private static final int    MAX_SWEEPS = 10_000;

    // Оценка доли успешных эпизодов
    private static final int NUM_ROLLOUTS           = 1000;
    private static final int ROLLOUT_HORIZON_FACTOR = 4;

    /** Результат одного "эпизода" обучения/оценки. */
    private static final class EpisodeResult {
        final boolean success;       // найден ли детерминированный путь по жадной политике
        final int pathLength;        // -1, если пути нет
        final int trainingSteps;     // сколько обновлений состояний сделала VI (= sweeps * |S_free|)
        final double successRate;    // доля успешных стохастических эпизодов

        EpisodeResult(boolean success, int pathLength, int trainingSteps, double successRate) {
            this.success = success;
            this.pathLength = pathLength;
            this.trainingSteps = trainingSteps;
            this.successRate = successRate;
        }
    }

    public static void main(String[] args) {
        // 3 разных лабиринта — различаются "плотностью" стен
        double[] wallDensities = {0.35, 0.25, 0.15};
        String[] mazeNames = {"Maze #1 (dense)", "Maze #2 (medium)", "Maze #3 (sparse)"};

        // 3 сида — при одном и том же лабиринте дают разные конфигурации
        long[] seeds = {42L, 1234L, 2024L};

        int size = 21; // нечётный размер сетки, как в Bfs

        int totalTrainings = 0;
        double totalSuccessRateSum = 0.0;
        long totalSteps = 0;
        long totalPath = 0;
        int totalPathsFound = 0;

        for (int m = 0; m < mazeNames.length; m++) {
            System.out.println("=== " + mazeNames[m]
                    + " (wall density = " + wallDensities[m] + ") ===");

            double sumSuccessRate = 0.0;
            long sumSteps = 0;
            long sumPath = 0;
            int pathsFound = 0;

            for (long seed : seeds) {
                int[][] maze = generateMaze(size, wallDensities[m], seed);
                // гарантируем, что старт/финиш проходимы
                maze[0][0] = FREE;
                maze[size - 1][size - 1] = FREE;

                EpisodeResult r = solveMaze(maze, 0, 0, size - 1, size - 1, seed);

                System.out.printf("  seed=%-6d path=%-6s trainingSteps=%-8d successRate=%.3f%n",
                        seed,
                        r.success ? String.valueOf(r.pathLength) : "none",
                        r.trainingSteps,
                        r.successRate);

                sumSuccessRate += r.successRate;
                sumSteps += r.trainingSteps;
                if (r.success) {
                    sumPath += r.pathLength;
                    pathsFound++;
                }

                // накопление по всем лабиринтам
                totalTrainings++;
                totalSuccessRateSum += r.successRate;
                totalSteps += r.trainingSteps;
                if (r.success) {
                    totalPath += r.pathLength;
                    totalPathsFound++;
                }
            }

            System.out.printf("  Summary: avg success rate=%.3f, avg training steps=%.1f, avg path=%.2f%n%n",
                    sumSuccessRate / seeds.length,
                    (double) sumSteps / seeds.length,
                    pathsFound > 0 ? (double) sumPath / pathsFound : Double.NaN);
        }

        System.out.println("=== Overall over all mazes / seeds ===");
        System.out.printf("Trainings: %d%n", totalTrainings);
        System.out.printf("Avg success rate (stochastic rollouts): %.3f%n",
                totalSuccessRateSum / totalTrainings);
        System.out.printf("Avg training steps: %.1f%n",
                (double) totalSteps / totalTrainings);
        System.out.printf("Avg path length (only solved): %.2f%n",
                totalPathsFound > 0 ? (double) totalPath / totalPathsFound : Double.NaN);
    }

    /**
     * Генерация лабиринта: каждая клетка — стена с вероятностью wallDensity.
     * Сид полностью определяет конфигурацию (как в Bfs).
     */
    private static int[][] generateMaze(int size, double wallDensity, long seed) {
        Random rnd = new Random(seed);
        int[][] maze = new int[size][size];
        for (int i = 0; i < size; i++) {
            for (int j = 0; j < size; j++) {
                maze[i][j] = rnd.nextDouble() < wallDensity ? WALL : FREE;
            }
        }
        return maze;
    }

    /**
     * Один "эпизод" решения лабиринта методом Value Iteration:
     *  - обучение VI (даёт число свипов → trainingSteps),
     *  - извлечение жадной политики (ничьи разрешаются сидом),
     *  - длина детерминированного жадного пути,
     *  - доля успешных стохастических эпизодов по этой политике.
     */
    private static EpisodeResult solveMaze(int[][] maze, int sr, int sc,
                                           int gr, int gc, long seed) {
        double[][] V = new double[maze.length][maze[0].length];

        int sweeps = trainVI(maze, gr, gc, V);

        int freeCells = 0;
        for (int[] row : maze) {
            for (int cell : row) {
                if (cell == FREE) freeCells++;
            }
        }
        int trainingSteps = sweeps * freeCells; // "шаги обучения" — обновления состояний

        Random policyRng = new Random(seed);
        int[][] policy = extractPolicy(maze, V, gr, gc, policyRng);

        int pathLen = greedyPathLength(maze, policy, sr, sc, gr, gc);

        Random rolloutRng = new Random(seed * 31 + 17);
        double successRate = rolloutSuccessRate(
                maze, policy, sr, sc, gr, gc, rolloutRng, NUM_ROLLOUTS);

        boolean success = pathLen >= 0;
        return new EpisodeResult(success, pathLen, trainingSteps, successRate);
    }

    /** Value Iteration. Возвращает число свипов (шагов обучения) до сходимости. */
    private static int trainVI(int[][] maze, int gr, int gc, double[][] V) {
        int n = maze.length, m = maze[0].length;
        int sweeps = 0;

        while (sweeps < MAX_SWEEPS) {
            double[][] newV = new double[n][m];
            double delta = 0.0;

            for (int r = 0; r < n; r++) {
                for (int c = 0; c < m; c++) {
                    if (maze[r][c] == WALL || (r == gr && c == gc)) {
                        newV[r][c] = 0.0; // стены и цель — терминальные
                        continue;
                    }
                    double best = Double.NEGATIVE_INFINITY;
                    for (int a = 0; a < 4; a++) {
                        double q = qValue(maze, V, r, c, a, gr, gc);
                        if (q > best) best = q;
                    }
                    newV[r][c] = best;
                    delta = Math.max(delta, Math.abs(best - V[r][c]));
                }
            }

            for (int r = 0; r < n; r++) System.arraycopy(newV[r], 0, V[r], 0, m);
            sweeps++;

            if (delta < THETA) break;
        }
        return sweeps;
    }

    /** Q-значение состояния (r, c) и действия a при текущем V. */
    private static double qValue(int[][] maze, double[][] V,
                                 int r, int c, int a, int gr, int gc) {
        int n = maze.length, m = maze[0].length;
        double q = 0.0;

        // Намеренное движение
        int nr = r + DX[a], nc = c + DY[a];
        if (!inBounds(nr, nc, n, m) || maze[nr][nc] == WALL) { nr = r; nc = c; }
        q += (1.0 - SLIP) * stepValue(V, nr, nc, gr, gc);

        // Два перпендикулярных направления
        for (int side = -1; side <= 1; side += 2) {
            int pa = perp(a, side);
            int pr = r + DX[pa], pc = c + DY[pa];
            if (!inBounds(pr, pc, n, m) || maze[pr][pc] == WALL) { pr = r; pc = c; }
            q += (SLIP / 2.0) * stepValue(V, pr, pc, gr, gc);
        }
        return q;
    }

    private static double stepValue(double[][] V, int r, int c, int gr, int gc) {
        return -1.0 + GAMMA * ((r == gr && c == gc) ? 0.0 : V[r][c]);
    }

    private static boolean inBounds(int r, int c, int n, int m) {
        return r >= 0 && r < n && c >= 0 && c < m;
    }

    /** Перпендикулярное действие: side < 0 — «влево», side > 0 — «вправо» от направления. */
    private static int perp(int action, int side) {
        switch (action) {
            case 0: case 1: return side < 0 ? 2 : 3; // UP/DOWN → LEFT/RIGHT
            default:        return side < 0 ? 0 : 1; // LEFT/RIGHT → UP/DOWN
        }
    }

    /** Жадная политика. Ничьи разрешаются случайно (сид определяет порядок действий). */
    private static int[][] extractPolicy(int[][] maze, double[][] V,
                                         int gr, int gc, Random rng) {
        int n = maze.length, m = maze[0].length;
        int[][] policy = new int[n][m];
        List<Integer> baseOrder = new ArrayList<>();
        for (int i = 0; i < 4; i++) baseOrder.add(i);

        for (int r = 0; r < n; r++) {
            for (int c = 0; c < m; c++) {
                if (maze[r][c] == WALL || (r == gr && c == gc)) {
                    policy[r][c] = -1;
                    continue;
                }
                List<Integer> order = new ArrayList<>(baseOrder);
                Collections.shuffle(order, rng);

                int bestA = -1;
                double bestQ = Double.NEGATIVE_INFINITY;
                for (int a : order) {
                    double q = qValue(maze, V, r, c, a, gr, gc);
                    if (q > bestQ) { bestQ = q; bestA = a; }
                }
                policy[r][c] = bestA;
            }
        }
        return policy;
    }

    /** Длина пути в детерминированной среде по жадной политике. -1, если пути/цикла нет. */
    private static int greedyPathLength(int[][] maze, int[][] policy,
                                        int sr, int sc, int gr, int gc) {
        int n = maze.length, m = maze[0].length;
        int r = sr, c = sc, steps = 0;
        boolean[][] visited = new boolean[n][m];
        int limit = n * m * 4;

        while (!(r == gr && c == gc)) {
            if (steps > limit)          return -1;
            if (visited[r][c])          return -1;
            visited[r][c] = true;

            int a = policy[r][c];
            if (a < 0)                  return -1;
            int nr = r + DX[a], nc = c + DY[a];
            if (!inBounds(nr, nc, n, m))    return -1;
            if (maze[nr][nc] == WALL)       return -1;
            r = nr; c = nc; steps++;
        }
        return steps;
    }

    /** Доля успешных стохастических эпизодов по жадной политике. */
    private static double rolloutSuccessRate(int[][] maze, int[][] policy,
                                             int sr, int sc, int gr, int gc,
                                             Random rng, int episodes) {
        int n = maze.length, m = maze[0].length;
        int limit = n * m * ROLLOUT_HORIZON_FACTOR;
        int successes = 0;

        for (int ep = 0; ep < episodes; ep++) {
            int r = sr, c = sc, steps = 0;

            while (!(r == gr && c == gc) && steps < limit) {
                int a = policy[r][c];
                if (a < 0) break;

                // шум среды: с вероятностью SLIP "сносит" в перпендикулярную сторону
                double u = rng.nextDouble();
                int act;
                if (u < 1.0 - SLIP)            act = a;
                else if (u < 1.0 - SLIP / 2.0) act = perp(a, -1);
                else                            act = perp(a, +1);

                int nr = r + DX[act], nc = c + DY[act];
                if (inBounds(nr, nc, n, m) && maze[nr][nc] == FREE) {
                    r = nr; c = nc;
                }
                steps++;
            }

            if (r == gr && c == gc) successes++;
        }
        return (double) successes / episodes;
    }
}