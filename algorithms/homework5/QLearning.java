package Algorithms.homework5;

import java.util.Random;

public class QLearning {

    private static final int FREE = 0;
    private static final int WALL = 1;
    private static final int[] DX = {-1, 1, 0, 0};
    private static final int[] DY = {0, 0, -1, 1};

    // --- Параметры Q-learning ---
    private static final double ALPHA = 0.2;              // скорость обучения
    private static final double GAMMA = 0.95;             // дисконт
    private static final double EPSILON_START = 1.0;      // exploration в начале
    private static final double EPSILON_END = 0.05;       // exploration в конце
    private static final double REWARD_GOAL = 100.0;      // награда за достижение цели
    private static final double REWARD_STEP = -1.0;       // штраф за каждый шаг
    private static final int MAX_EPISODES = 3000;         // максимум эпизодов обучения
    private static final int MAX_STEPS_PER_EPISODE = 400; // ограничение на эпизод
    private static final int CHECK_EVERY = 20;            // как часто проверять жадную политику

    /** Результат одного "эпизода" поиска пути. */
    private static final class EpisodeResult {
        final boolean success;
        final int pathLength;    // -1, если пути нет
        final int trainingSteps; // сколько действий агент выполнил за всё обучение

        EpisodeResult(boolean success, int pathLength, int trainingSteps) {
            this.success = success;
            this.pathLength = pathLength;
            this.trainingSteps = trainingSteps;
        }
    }

    public static void main(String[] args) {
        // 3 разных лабиринта — различаются "плотностью" стен
        double[] wallDensities = {0.35, 0.25, 0.15};
        String[] mazeNames = {"Maze #1 (dense)", "Maze #2 (medium)", "Maze #3 (sparse)"};

        // 3 сида — при одном и том же лабиринте дают разные конфигурации
        long[] seeds = {42L, 1234L, 2024L};

        int size = 21;

        int totalEpisodes = 0;
        int totalSuccess = 0;
        long totalSteps = 0;
        long totalPath = 0;
        int totalPathsFound = 0;

        for (int m = 0; m < mazeNames.length; m++) {
            System.out.println("=== " + mazeNames[m]
                    + " (wall density = " + wallDensities[m] + ") ===");

            int successCount = 0;
            long sumSteps = 0;
            long sumPath = 0;
            int pathsFound = 0;

            for (long seed : seeds) {
                int[][] maze = generateMaze(size, wallDensities[m], seed);
                maze[0][0] = FREE;
                maze[size - 1][size - 1] = FREE;

                EpisodeResult r = qLearning(maze, 0, 0, size - 1, size - 1, seed);

                System.out.printf("  seed=%-6d path=%-6s trainingSteps=%-6d success=%b%n",
                        seed,
                        r.success ? String.valueOf(r.pathLength) : "none",
                        r.trainingSteps,
                        r.success);

                if (r.success) {
                    successCount++;
                    sumPath += r.pathLength;
                    pathsFound++;
                }
                sumSteps += r.trainingSteps;

                totalEpisodes++;
                if (r.success) totalSuccess++;
                totalSteps += r.trainingSteps;
                if (r.success) {
                    totalPath += r.pathLength;
                    totalPathsFound++;
                }
            }

            System.out.printf("  Summary: success rate=%.2f, avg training steps=%.1f, avg path=%.2f%n%n",
                    (double) successCount / seeds.length,
                    (double) sumSteps / seeds.length,
                    pathsFound > 0 ? (double) sumPath / pathsFound : Double.NaN);
        }

        System.out.println("=== Overall over all mazes / seeds ===");
        System.out.printf("Episodes: %d%n", totalEpisodes);
        System.out.printf("Success rate: %.2f%n", (double) totalSuccess / totalEpisodes);
        System.out.printf("Avg training steps: %.1f%n", (double) totalSteps / totalEpisodes);
        System.out.printf("Avg path length (only solved): %.2f%n",
                totalPathsFound > 0 ? (double) totalPath / totalPathsFound : Double.NaN);
    }

    /** Та же генерация, что и в Bfs.java. */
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
     * Обучение табличного Q-learning + извлечение жадной политики.
     * "trainingSteps" — суммарное число действий, выполненных агентом за обучение
     * (по аналогии с числом исследованных вершин в BFS).
     */
    private static EpisodeResult qLearning(int[][] maze, int sx, int sy, int gx, int gy, long seed) {
        int n = maze.length;
        int m = maze[0].length;

        if (maze[sx][sy] == WALL || maze[gx][gy] == WALL) {
            return new EpisodeResult(false, -1, 0);
        }

        // Q[s][a]: s = (x,y), a = 0..3 (вверх, вниз, влево, вправо)
        double[][][] q = new double[n][m][4];
        Random rnd = new Random(seed);

        int trainingActions = 0;

        for (int episode = 1; episode <= MAX_EPISODES; episode++) {
            // линейный отжиг epsilon от EPSILON_START до EPSILON_END
            double progress = (double) episode / MAX_EPISODES;
            double epsilon = EPSILON_START + (EPSILON_END - EPSILON_START) * progress;

            int x = sx, y = sy;
            for (int step = 0; step < MAX_STEPS_PER_EPISODE; step++) {
                trainingActions++;

                int action;
                if (rnd.nextDouble() < epsilon) {
                    action = rnd.nextInt(4);           // исследование
                } else {
                    action = argmax(q[x][y], rnd);     // эксплуатация
                }

                int nx = x + DX[action];
                int ny = y + DY[action];
                double reward;
                boolean terminal = false;

                if (nx < 0 || ny < 0 || nx >= n || ny >= m || maze[nx][ny] == WALL) {
                    // упёрлись в стену/границу — остаёмся на месте
                    reward = REWARD_STEP;
                    nx = x;
                    ny = y;
                } else if (nx == gx && ny == gy) {
                    reward = REWARD_GOAL;
                    terminal = true;
                } else {
                    reward = REWARD_STEP;
                }

                double maxNext = terminal ? 0.0 : maxQ(q[nx][ny]);
                q[x][y][action] += ALPHA * (reward + GAMMA * maxNext - q[x][y][action]);

                x = nx;
                y = ny;
                if (terminal) break;
            }

            // периодически проверяем, решает ли уже жадная политика задачу
            if (episode % CHECK_EVERY == 0 || episode == MAX_EPISODES) {
                int[] greedy = greedyPath(maze, q, sx, sy, gx, gy);
                if (greedy != null) {
                    return new EpisodeResult(true, greedy[0], trainingActions);
                }
            }
        }

        // обучение закончилось, жадная политика так и не нашла путь
        return new EpisodeResult(false, -1, trainingActions);
    }

    /** argmax с равновероятным разрывом ничьих. */
    private static int argmax(double[] values, Random rnd) {
        double best = values[0];
        for (int i = 1; i < values.length; i++) {
            if (values[i] > best) best = values[i];
        }
        int count = 0;
        for (double v : values) if (v == best) count++;
        int pick = rnd.nextInt(count);
        for (int i = 0; i < values.length; i++) {
            if (values[i] == best) {
                if (pick == 0) return i;
                pick--;
            }
        }
        return 0;
    }

    private static double maxQ(double[] values) {
        double best = values[0];
        for (int i = 1; i < values.length; i++) {
            if (values[i] > best) best = values[i];
        }
        return best;
    }

    /**
     * Проход по жадной политике (argmax Q в каждом состоянии) из (sx,sy) в (gx,gy).
     * Возвращает [длина_пути] или null, если политика не приводит к цели
     * (упёрлась в стену, вышла за границу или зациклилась).
     */
    private static int[] greedyPath(int[][] maze, double[][][] q, int sx, int sy, int gx, int gy) {
        int n = maze.length;
        int m = maze[0].length;
        boolean[][] visited = new boolean[n][m];
        Random evalRnd = new Random(0); // фиксированный tie-break для детерминизма

        int x = sx, y = sy, length = 0;
        int maxSteps = n * m * 2;

        while (length <= maxSteps) {
            if (x == gx && y == gy) {
                return new int[]{length};
            }
            if (visited[x][y]) return null; // зациклились
            visited[x][y] = true;

            int action = argmax(q[x][y], evalRnd);
            int nx = x + DX[action];
            int ny = y + DY[action];
            if (nx < 0 || ny < 0 || nx >= n || ny >= m) return null;
            if (maze[nx][ny] == WALL) return null;

            x = nx;
            y = ny;
            length++;
        }
        return null;
    }
}