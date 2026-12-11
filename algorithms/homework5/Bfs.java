package Algorithms.homework5;

import java.util.ArrayDeque;
import java.util.Arrays;
import java.util.Queue;
import java.util.Random;

public class Bfs {

    private static final int FREE = 0;
    private static final int WALL = 1;
    private static final int[] DX = {-1, 1, 0, 0};
    private static final int[] DY = {0, 0, -1, 1};

    /** Результат одного "эпизода" поиска пути. */
    private static final class EpisodeResult {
        final boolean success;
        final int pathLength;    // -1, если пути нет
        final int trainingSteps; // сколько вершин извлекли из очереди (исследовано)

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

        int size = 21; // нечётный размер сетки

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
                // гарантируем, что старт/финиш проходимы
                maze[0][0] = FREE;
                maze[size - 1][size - 1] = FREE;

                EpisodeResult r = bfs(maze, 0, 0, size - 1, size - 1);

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

                // накопление по всем лабиринтам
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

    /**
     * Генерация лабиринта: каждая клетка — стена с вероятностью wallDensity.
     * Сид полностью определяет конфигурацию.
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
     * BFS от (sx, sy) до (gx, gy).
     * Возвращает длину кратчайшего пути, число исследованных вершин и признак успеха.
     */
    private static EpisodeResult bfs(int[][] maze, int sx, int sy, int gx, int gy) {
        int n = maze.length;
        int m = maze[0].length;

        if (maze[sx][sy] == WALL || maze[gx][gy] == WALL) {
            return new EpisodeResult(false, -1, 0);
        }

        int[][] dist = new int[n][m];
        for (int[] row : dist) Arrays.fill(row, -1);

        Queue<int[]> q = new ArrayDeque<>();
        q.add(new int[]{sx, sy});
        dist[sx][sy] = 0;
        int steps = 0;

        while (!q.isEmpty()) {
            int[] cur = q.poll();
            steps++; // "шаг обучения" = одна исследованная вершина
            int x = cur[0], y = cur[1];

            if (x == gx && y == gy) {
                return new EpisodeResult(true, dist[x][y], steps);
            }

            for (int d = 0; d < 4; d++) {
                int nx = x + DX[d];
                int ny = y + DY[d];
                if (nx < 0 || ny < 0 || nx >= n || ny >= m) continue;
                if (maze[nx][ny] == WALL) continue;
                if (dist[nx][ny] != -1) continue;

                dist[nx][ny] = dist[x][y] + 1;
                q.add(new int[]{nx, ny});
            }
        }
        return new EpisodeResult(false, -1, steps);
    }
}