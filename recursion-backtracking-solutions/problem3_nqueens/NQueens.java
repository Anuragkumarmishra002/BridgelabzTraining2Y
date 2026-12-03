import java.util.*;

/**
 * Problem 3 - N-Queens: basic, optimized (1D array + diagonal arrays), bitmask,
 * first-solution-only, and forbidden squares.
 */
public class NQueens {

    // =====================================================================
    // 1) BASIC version from the lecture: 2D board + isSafe() scanning. O(n) check.
    // =====================================================================
    static long basicNodes;

    static int basicCount(int n) {
        basicNodes = 0;
        return basicSolve(new int[n][n], 0, n);
    }

    private static int basicSolve(int[][] b, int row, int n) {
        if (row == n) return 1;
        int count = 0;
        for (int col = 0; col < n; col++) {
            if (isSafe(b, row, col, n)) {
                b[row][col] = 1;  basicNodes++;
                count += basicSolve(b, row + 1, n);
                b[row][col] = 0;
            }
        }
        return count;
    }

    private static boolean isSafe(int[][] b, int row, int col, int n) {
        for (int i = 0; i < row; i++) if (b[i][col] == 1) return false;
        for (int i = row - 1, j = col - 1; i >= 0 && j >= 0; i--, j--) if (b[i][j] == 1) return false;
        for (int i = row - 1, j = col + 1; i >= 0 && j < n; i--, j++) if (b[i][j] == 1) return false;
        return true;
    }

    // =====================================================================
    // 2) OPTIMIZED version: board[row] = col, cols[], d1[row-col+n-1], d2[row+col]. O(1) check.
    // =====================================================================
    static class Solver {
        final int n;
        final int[] board;                       // board[row] = column of queen (-1 = none)
        final boolean[] cols, d1, d2;            // occupied column / "\" diagonal / "/" diagonal
        boolean[][] forbidden;                   // optional blocked squares
        boolean stopAtFirst, trace, collect;
        long nodes;                              // number of queens placed (search-tree nodes)
        final long[] perRow;                     // placements per row (width of each tree level)
        long solutionCount;
        final List<int[]> solutions = new ArrayList<>();

        Solver(int n) {
            this.n = n;
            board = new int[n];
            perRow = new long[n];
            Arrays.fill(board, -1);
            cols = new boolean[n];
            d1 = new boolean[2 * n - 1];
            d2 = new boolean[2 * n - 1];
        }

        /** returns true only when we want to stop (first solution found and stopAtFirst). */
        boolean place(int row) {
            if (row == n) {                                         // goal: all queens placed
                solutionCount++;
                if (collect) solutions.add(board.clone());
                if (trace) System.out.println("SOLUTION FOUND: board = " + Arrays.toString(board));
                return stopAtFirst;                                 // stop early if only one is needed
            }
            boolean placedAny = false;
            for (int col = 0; col < n; col++) {
                if (forbidden != null && forbidden[row][col]) {     // forbidden-square extension
                    if (trace) System.out.println("row " + row + " col " + col + ": forbidden square");
                    continue;
                }
                int a = row - col + n - 1, b = row + col;
                if (cols[col] || d1[a] || d2[b]) {                  // O(1) conflict test
                    if (trace) System.out.println("row " + row + " col " + col + ": conflict ("
                            + (cols[col] ? "column" : d1[a] ? "diagonal \\" : "diagonal /") + ")");
                    continue;
                }
                placedAny = true;
                board[row] = col; cols[col] = d1[a] = d2[b] = true; nodes++; perRow[row]++;      // MAKE CHOICE
                if (trace) System.out.println("PLACE  (" + row + "," + col + ")  board=" + Arrays.toString(board)
                        + "  cols=" + bits(cols) + "  d1=" + bits(d1) + "  d2=" + bits(d2));
                if (place(row + 1)) return true;                                   // RECURSE
                board[row] = -1; cols[col] = d1[a] = d2[b] = false;                // UNDO
                if (trace) System.out.println("UNDO   (" + row + "," + col + ")  board=" + Arrays.toString(board)
                        + "  cols=" + bits(cols) + "  d1=" + bits(d1) + "  d2=" + bits(d2));
            }
            if (!placedAny && trace) System.out.println("row " + row + ": no safe column -> BACKTRACK");
            return false;
        }

        private static String bits(boolean[] a) {
            StringBuilder sb = new StringBuilder();
            for (boolean x : a) sb.append(x ? '1' : '0');
            return sb.toString();
        }
    }

    // =====================================================================
    // 3) BITMASK version (counting only) - very fast
    // =====================================================================
    static long bitCount(int n, int cols, int ld, int rd) {
        int all = (1 << n) - 1;
        if (cols == all) return 1;
        long count = 0;
        int avail = all & ~(cols | ld | rd);
        while (avail != 0) {
            int bit = avail & -avail;                 // lowest free column
            avail -= bit;
            count += bitCount(n, cols | bit, ((ld | bit) << 1) & all, (rd | bit) >> 1);
        }
        return count;
    }

    // =====================================================================
    static void printBoard(int[] board) {
        for (int r = 0; r < board.length; r++) {
            StringBuilder sb = new StringBuilder();
            for (int c = 0; c < board.length; c++) sb.append(board[r] == c ? "Q " : ". ");
            System.out.println(sb.toString().trim());
        }
    }


    static long choose(int n, int k) {   // C(n,k) for the brute-force size
        long r = 1;
        for (int i = 1; i <= k; i++) r = r * (n - k + i) / i;
        return r;
    }

    public static void main(String[] args) {
        System.out.println("=== (a) Search space sizes for N = 8 ===");
        System.out.println("C(64,8)  any 8 squares           = " + choose(64, 8));
        System.out.println("8^8      one queen per row       = " + (long) Math.pow(8, 8));
        System.out.println("8!       one per row AND column  = 40320");

        Solver all8 = new Solver(8);
        all8.place(0);
        System.out.println("Backtracking, ALL solutions: queens placed (nodes) = " + all8.nodes
                + ", solutions = " + all8.solutionCount);
        System.out.println("Placements per row (tree level widths) = " + Arrays.toString(all8.perRow));
        Solver first8 = new Solver(8);
        first8.stopAtFirst = true; first8.collect = true;
        first8.place(0);
        System.out.println("Backtracking, FIRST solution: queens placed (nodes) = " + first8.nodes
                + ", board = " + Arrays.toString(first8.solutions.get(0)));

        System.out.println("\n=== Correctness check: number of solutions ===");
        System.out.println(" N | basic | optimized | bitmask | nodes (optimized)");
        for (int n = 1; n <= 10; n++) {
            Solver s = new Solver(n);
            s.place(0);
            System.out.printf("%2d | %5d | %9d | %7d | %d%n", n, basicCount(n), s.solutionCount, bitCount(n, 0, 0, 0), s.nodes);
        }

        System.out.println("\n=== (c) Trace of the optimized solution for N = 4 (stop at first) ===");
        Solver t = new Solver(4);
        t.trace = true; t.stopAtFirst = true; t.collect = true;
        t.place(0);
        System.out.println("Queens placed: " + t.nodes);
        printBoard(t.solutions.get(0));

        System.out.println("\n=== (d) First solution for larger N (stops immediately) ===");
        for (int n : new int[]{8, 12, 20, 25}) {
            Solver s = new Solver(n);
            s.stopAtFirst = true; s.collect = true;
            s.place(0);
            System.out.println("N=" + n + ": nodes = " + s.nodes + ", board = " + Arrays.toString(s.solutions.get(0)));
        }

        System.out.println("\n=== (e) Forbidden squares ===");
        Solver base = new Solver(4);
        base.collect = true; base.place(0);
        System.out.println("N=4 no forbidden squares: " + base.solutionCount + " solutions");

        Solver f1 = new Solver(4);
        f1.forbidden = new boolean[4][4];
        f1.forbidden[0][1] = true;
        f1.place(0);
        System.out.println("N=4, forbidden (0,1): " + f1.solutionCount + " solution(s), nodes = " + f1.nodes);

        Solver f2 = new Solver(4);
        f2.forbidden = new boolean[4][4];
        f2.forbidden[0][1] = true; f2.forbidden[0][2] = true;
        f2.place(0);
        System.out.println("N=4, forbidden (0,1),(0,2): " + f2.solutionCount + " solution(s), nodes = " + f2.nodes);

        Solver f3 = new Solver(8);
        f3.forbidden = new boolean[8][8];
        int[][] blocked = {{0,0},{1,2},{2,4},{3,6},{4,1},{5,3},{6,5},{7,7}};
        for (int[] p : blocked) f3.forbidden[p[0]][p[1]] = true;
        f3.place(0);
        System.out.println("N=8, 8 forbidden squares: " + f3.solutionCount + " solutions, nodes = " + f3.nodes
                + "  (vs 92 solutions / " + all8.nodes + " nodes without)");
    }
}
