# Problem 3 – N-Queens Optimization and Variants

Code: [`NQueens.java`](NQueens.java) – run with `java NQueens.java`
(contains the basic lecture version, the optimized version, a bitmask version, first-solution mode and forbidden squares; all counts below come from this program).

## a) Search-space sizes for 8×8

| Approach | Search space |
|---|---|
| Pure brute force – any 8 of the 64 squares | C(64, 8) = **4,426,165,368** |
| One queen per row, any column (this is the lecture's "N^N") | 8⁸ = **16,777,216** |
| One queen per row **and** distinct columns (permutations; the lecture quotes N! for the "one queen per row" case) | 8! = **40,320** |
| **Backtracking** (prune as soon as a placement conflicts) | **2,056 queen placements** to enumerate all 92 solutions (2,057 states counting the empty board) |

*Note:* strictly, "one queen per row" alone gives N^N; N! is reached once the column constraint is also applied, as the lecture's search-space figures imply.

**Reasoning for the estimate.** Backtracking only continues from placements that are safe. The number of safe partial boards per row (measured) is:

| Row | 0 | 1 | 2 | 3 | 4 | 5 | 6 | 7 |
|---|---|---|---|---|---|---|---|---|
| Nodes | 8 | 42 | 140 | 344 | 568 | 550 | 312 | 92 |

Sum = 2,056 – only ~0.012 % of 8⁸ and ~5 % of 8!. The tree is narrow at the top (strong pruning from the first queens), widest around rows 4–5, then shrinks to the 92 complete solutions. To find only the **first** solution it places just **113** queens (`[0,4,7,5,2,6,1,3]`).

## b) Optimized solution – 1D array + diagonal tracking arrays

Representation: `board[row] = col`; three boolean arrays:
* `cols[col]` – column taken
* `d1[row − col + n − 1]` – "\" diagonal taken (`row − col` is constant)
* `d2[row + col]` – "/" diagonal taken (`row + col` is constant)

```
function solve(n):
    board = array[n]
    cols  = boolean[n]      all false
    d1    = boolean[2n-1]   all false
    d2    = boolean[2n-1]   all false
    place(0)

function place(row):
    if row == n:  record(board); return
    for col in 0 .. n-1:
        a = row - col + n - 1
        b = row + col
        if cols[col] or d1[a] or d2[b]:  continue       // O(1) conflict test
        board[row] = col                                // make choice
        cols[col] = d1[a] = d2[b] = true
        place(row + 1)                                  // recurse
        cols[col] = d1[a] = d2[b] = false               // undo
```

**Improvements over the basic version**

| | Basic (2D board + `isSafe`) | Optimized |
|---|---|---|
| Conflict check | O(N) – scans column and both diagonals | **O(1)** – three array look-ups |
| Memory | O(N²) board | **O(N)** arrays |
| Solution output | board must be copied (N²) | `board[]` is already the answer (N) |
| Search tree | identical (same pruning) | identical, but each node is cheaper |

Both versions return identical counts (verified: N = 1…10 → 1, 0, 0, 2, 10, 4, 40, 92, 352, 724). A bitmask version (columns/diagonals as bits) is also in the code and is faster still.

## c) Trace for N = 4

Format: `board` array (`-` = no queen yet, shown as −1), `cols` (4 bits), `d1` and `d2` (7 bits each, index 0…6).

| # | Action | board | cols | d1 | d2 |
|---|---|---|---|---|---|
| 1 | PLACE (0,0) | [0,−1,−1,−1] | 1000 | 0001000 | 1000000 |
| 2 | row 1: col 0 ✗ (column), col 1 ✗ (diag \\) → PLACE (1,2) | [0,2,−1,−1] | 1010 | 0011000 | 1001000 |
| 3 | row 2: cols 0,1,2,3 all ✗ → **BACKTRACK**, UNDO (1,2) | [0,−1,−1,−1] | 1000 | 0001000 | 1000000 |
| 4 | PLACE (1,3) | [0,3,−1,−1] | 1001 | 0101000 | 1000100 |
| 5 | row 2: col 0 ✗ → PLACE (2,1) | [0,3,1,−1] | 1101 | 0101100 | 1001100 |
| 6 | row 3: cols 0,1,2,3 all ✗ → **BACKTRACK**, UNDO (2,1) | [0,3,−1,−1] | 1001 | 0101000 | 1000100 |
| 7 | row 2: col 2 ✗, col 3 ✗ → row exhausted, UNDO (1,3); row 1 exhausted, UNDO (0,0) | [−1,−1,−1,−1] | 0000 | 0000000 | 0000000 |
| 8 | PLACE (0,1) | [1,−1,−1,−1] | 0100 | 0010000 | 0100000 |
| 9 | row 1: col 0 ✗ (diag /), col 1 ✗, col 2 ✗ (diag \\) → PLACE (1,3) | [1,3,−1,−1] | 0101 | 0110000 | 0100100 |
| 10 | row 2: PLACE (2,0) | [1,3,0,−1] | 1101 | 0110010 | 0110100 |
| 11 | row 3: col 0 ✗, col 1 ✗ → PLACE (3,2) | [1,3,0,2] | 1111 | 0110110 | 0110110 |
| 12 | row == 4 → **first solution found** | [1,3,0,2] | | | |

Backtracking occurs in steps 3, 6 and 7 (2 dead-end rows, 4 undone placements). 8 queens were placed in total to reach the first solution:

```
. Q . .
. . . Q
Q . . .
. . Q .
```

## d) Finding just ONE solution as fast as possible

1. **Stop propagating after the first success:** make `place()` return a boolean and exit the whole recursion immediately:
   ```
   if row == n: return true
   ...
   if place(row + 1): return true      // do NOT undo, just unwind
   ```
   Result for 8×8: **113** placements instead of 2,056 (4 → 8 placements for N = 4 instead of enumerating both solutions).
2. Don't copy/store every solution – keep only `board[]`.
3. Use the O(1) array/bitmask checks from part b.
4. For very large N, skip search entirely: closed-form **O(N) constructions** exist for every N ≥ 4, or use a randomized *min-conflicts* heuristic. Plain left-to-right backtracking can still be uneven (measured: N = 12 needs 261 placements, N = 20 needs 199,635), which is why constructive formulas are used when only one answer is needed.
5. (Only for *counting* all solutions) symmetry lets you try just half of the first-row columns and double the result – not useful when stopping at the first solution.

## e) N-Queens with forbidden squares

**Change:** only the candidate filter. Add a boolean matrix `forbidden[row][col]` and skip those cells:

```
for col in 0 .. n-1:
    if forbidden[row][col]:               // NEW
        continue
    if cols[col] or d1[...] or d2[...]:  continue
    ... (make choice / recurse / undo unchanged)
```
(With bitmasks: `avail = all & ~(cols | ld | rd) & ~forbiddenMask[row]`.)

**Impact on complexity**
* Worst case stays **O(N!)** – the algorithm is the same, and no better general bound is known. Each safety check is still O(1); extra memory is O(N²) for the matrix (or O(F) with a hash set of F forbidden cells).
* In practice the search is *smaller*: fewer candidates per row means more pruning. Measured: 8×8 with 8 forbidden squares → **41 solutions, 1,123 placements** (vs 92 solutions, 2,056 placements).
* The number of solutions can only drop, and a solution may not exist at all: N = 4 with (0,1) forbidden → **1** solution; with (0,1) and (0,2) forbidden → **0** solutions (proved after only 8 placements). So "find one solution" may need an exhaustive search to prove none exists.
* The symmetry shortcut (only half of the first row) is no longer valid unless the forbidden pattern is itself symmetric.
* Optional speed-up: process the row with the fewest allowed squares first (any row order works because one queen per row is still required).
