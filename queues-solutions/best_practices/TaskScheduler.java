import java.util.*;

public class TaskScheduler {
    static int shortestPath(int[][] grid, int[] start, int[] goal) {
        int rows = grid.length, cols = grid[0].length;
        boolean[][] seen = new boolean[rows][cols];
        Queue<int[]> queue = new ArrayDeque<>();
        queue.add(new int[]{start[0], start[1], 0});
        seen[start[0]][start[1]] = true;
        int[][] moves = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};
        while (!queue.isEmpty()) {
            int[] cur = queue.poll();
            if (cur[0] == goal[0] && cur[1] == goal[1]) return cur[2];
            for (int[] m : moves) {
                int r = cur[0] + m[0], c = cur[1] + m[1];
                if (r >= 0 && c >= 0 && r < rows && c < cols && grid[r][c] == 0 && !seen[r][c]) {
                    seen[r][c] = true;
                    queue.add(new int[]{r, c, cur[2] + 1});
                }
            }
        }
        return -1;
    }

    public static void main(String[] args) {
        Queue<String> tasks = new ArrayDeque<>();
        tasks.add("send email");
        tasks.add("resize image");
        tasks.add("generate report");
        while (!tasks.isEmpty()) System.out.println("Running: " + tasks.poll());

        int[][] grid = {
            {0, 0, 1, 0},
            {1, 0, 1, 0},
            {0, 0, 0, 0},
            {0, 1, 1, 0}
        };
        System.out.println("Shortest path: " + shortestPath(grid, new int[]{0, 0}, new int[]{3, 3}));
    }
}
