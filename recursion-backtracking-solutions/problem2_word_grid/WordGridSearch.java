import java.util.*;

/**
 * Problem 2 - Word search in a 4x4 grid (8 directions, each cell used once per word).
 *   exists()   : backtracking, stops at the first path
 *   findAll()  : backtracking, collects every path
 *
 * State   : (row, col, index in word) + visited[][] + current path
 * Choices : the 8 neighbouring cells
 * Constraints : inside grid, not visited, letter == word[index]
 * Goal    : index == word.length() - 1 matched
 */
public class WordGridSearch {

    static final int[][] DIRS = {{-1,-1},{-1,0},{-1,1},{0,-1},{0,1},{1,-1},{1,0},{1,1}};

    private final char[][] g;
    private final int rows, cols;
    private boolean[][] visited;
    private Deque<int[]> path;
    private String word;
    private boolean trace;
    private List<List<String>> allPaths;
    private int stateVisits;

    WordGridSearch(char[][] grid) { g = grid; rows = grid.length; cols = grid[0].length; }

    // ---------- decision version ----------
    boolean exists(String w, boolean trace) {
        init(w, trace);
        for (int r = 0; r < rows; r++)
            for (int c = 0; c < cols; c++)
                if (g[r][c] == w.charAt(0) && dfsFirst(r, c, 0)) return true;
        return false;
    }

    private boolean dfsFirst(int r, int c, int idx) {
        if (r < 0 || c < 0 || r >= rows || c >= cols) return false;      // constraint: bounds
        if (visited[r][c] || g[r][c] != word.charAt(idx)) return false;   // constraint: unused + matches
        visited[r][c] = true;                                             // MAKE CHOICE
        path.addLast(new int[]{r, c});
        stateVisits++;
        log(idx, "PLACE  " + g[r][c] + " at (" + r + "," + c + ")");
        if (idx == word.length() - 1) {                                   // GOAL
            log(idx, "GOAL reached -> path " + pathString());
            return true;
        }
        for (int[] d : DIRS)
            if (dfsFirst(r + d[0], c + d[1], idx + 1)) return true;
        log(idx, "DEAD END at (" + r + "," + c + ") - no neighbour gives '" + word.charAt(idx + 1) + "'");
        visited[r][c] = false;                                            // UNDO CHOICE (backtrack)
        path.removeLast();
        log(idx, "UNDO   " + g[r][c] + " at (" + r + "," + c + ")");
        return false;
    }

    // ---------- enumeration version (part e) ----------
    List<List<String>> findAll(String w, boolean trace) {
        init(w, trace);
        allPaths = new ArrayList<>();
        for (int r = 0; r < rows; r++)
            for (int c = 0; c < cols; c++)
                dfsAll(r, c, 0);
        return allPaths;
    }

    private void dfsAll(int r, int c, int idx) {
        if (r < 0 || c < 0 || r >= rows || c >= cols) return;
        if (visited[r][c] || g[r][c] != word.charAt(idx)) return;
        visited[r][c] = true;
        path.addLast(new int[]{r, c});
        stateVisits++;
        log(idx, "PLACE  " + g[r][c] + " at (" + r + "," + c + ")");
        if (idx == word.length() - 1) {
            allPaths.add(new ArrayList<>(Arrays.asList(pathString().split(" -> "))));
            log(idx, "GOAL -> saved " + pathString());
        } else {
            for (int[] d : DIRS) dfsAll(r + d[0], c + d[1], idx + 1);     // no early return
        }
        visited[r][c] = false;                                            // always undo
        path.removeLast();
        log(idx, "UNDO   " + g[r][c] + " at (" + r + "," + c + ")");
    }

    // ---------- helpers ----------
    private void init(String w, boolean trace) {
        word = w; this.trace = trace; stateVisits = 0;
        visited = new boolean[rows][cols];
        path = new ArrayDeque<>();
    }
    private void log(int depth, String msg) {
        if (trace) System.out.println("  ".repeat(depth) + msg);
    }
    private String pathString() {
        StringBuilder sb = new StringBuilder();
        for (int[] p : path) {
            if (sb.length() > 0) sb.append(" -> ");
            sb.append(g[p[0]][p[1]]).append("(").append(p[0]).append(",").append(p[1]).append(")");
        }
        return sb.toString();
    }

    public static void main(String[] args) {
        char[][] grid = {
            {'C','A','T','S'},
            {'O','R','E','A'},
            {'D','E','A','M'},
            {'E','L','L','S'}
        };
        WordGridSearch s = new WordGridSearch(grid);

        System.out.println("=== exists(\"DREAM\") with trace ===");
        System.out.println("Result: " + s.exists("DREAM", true) + "   (states visited: " + s.stateVisits + ")");

        System.out.println("\n=== findAll(\"DREAM\") with trace ===");
        List<List<String>> all = s.findAll("DREAM", true);
        System.out.println("\nTotal ways: " + all.size() + "   (states visited: " + s.stateVisits + ")");
        for (List<String> p : all) System.out.println("  " + String.join(" -> ", p));

        System.out.println("\nexists(\"CAT\")   = " + s.exists("CAT", false));
        System.out.println("exists(\"XYZ\")   = " + s.exists("XYZ", false));
    }
}
