# Problem 2 – Word Puzzle (Backtracking on a 4×4 Grid)

Code: [`WordGridSearch.java`](WordGridSearch.java) – run with `java WordGridSearch.java`

```
      c0 c1 c2 c3
r0:    C  A  T  S
r1:    O  R  E  A
r2:    D  E  A  M
r3:    E  L  L  S
```
Target word: **DREAM** (moves: horizontal, vertical, diagonal – 8 directions; each cell used once).

## a) Backtracking algorithm

| Framework element | In this problem |
|---|---|
| **State** | current cell `(r, c)`, index `idx` of the letter being matched, `visited[][]` matrix, current `path` |
| **Choices** | the 8 neighbouring cells `(r+dr, c+dc)` |
| **Constraints** | inside the grid · not already visited · `grid[r][c] == word[idx]` |
| **Goal** | `idx == len(word) − 1` has been matched (all letters placed) |

```
function exists(grid, word):
    for each cell (r, c) in grid:
        if grid[r][c] == word[0] and dfs(r, c, 0): return true
    return false

function dfs(r, c, idx):
    // constraints (prune)
    if r or c out of bounds:            return false
    if visited[r][c]:                   return false
    if grid[r][c] != word[idx]:         return false

    // MAKE CHOICE
    visited[r][c] = true

    // GOAL
    if idx == len(word) - 1:            return true

    // EXPLORE
    for each of the 8 directions (dr, dc):
        if dfs(r + dr, c + dc, idx + 1): return true

    // UNDO CHOICE (backtrack)
    visited[r][c] = false
    return false
```

## b) Decision tree for DREAM

The only `D` is at (2,0). Its neighbours are O, R, E, E, L → only **R(1,1)** continues the word. R's neighbours are C, A, T, O, E(1,2), D (used), E(2,1), A(2,2) → two `E` choices.

```
D(2,0)
└── R(1,1)
    ├── E(1,2)
    │   ├── A(0,1)  ── needs M: neighbours C,T,O,R*,E*  → ✗ DEAD END  (backtrack)
    │   ├── A(1,3)  ── M(2,3)  ✔ SUCCESS   (path 1)
    │   └── A(2,2)  ── M(2,3)  ✔ SUCCESS   (path 2)
    └── E(2,1)
        └── A(2,2)  ── M(2,3)  ✔ SUCCESS   (path 3)
                                                 (* = already used in this path)
```

Successful paths:
1. D(2,0) → R(1,1) → E(1,2) → A(1,3) → M(2,3)
2. D(2,0) → R(1,1) → E(1,2) → A(2,2) → M(2,3)
3. D(2,0) → R(1,1) → E(2,1) → A(2,2) → M(2,3)

Backtracking points: A(0,1) (dead end, undone), and after each success when we continue to look for other paths (see part e). Every other cell in the grid is pruned immediately by the letter-match constraint.

## c) Execution trace (decision version, stops at first success)

Directions are tried in the order ↖ ↑ ↗ ← → ↙ ↓ ↘. Output of the program:

```
PLACE  D at (2,0)                              ← choice made, visited[2][0] = true
  PLACE  R at (1,1)
    PLACE  E at (1,2)
      PLACE  A at (0,1)
      DEAD END at (0,1) - no neighbour gives 'M'
      UNDO   A at (0,1)                        ← BACKTRACK: visited[0][1] = false, path.pop()
      PLACE  A at (1,3)
        PLACE  M at (2,3)
        GOAL reached -> path D(2,0) -> R(1,1) -> E(1,2) -> A(1,3) -> M(2,3)
```

| Step | Action | State after the step |
|---|---|---|
| 1 | choose D(2,0) | path = [D] |
| 2 | choose R(1,1) | path = [D,R] |
| 3 | choose E(1,2) (first E found) | path = [D,R,E] |
| 4 | try A(0,1) – no M neighbour → **dead end** | path = [D,R,E,A] |
| 5 | **undo** A(0,1) | path = [D,R,E] (visited[0][1] restored to false) |
| 6 | choose A(1,3) | path = [D,R,E,A] |
| 7 | choose M(2,3) → goal | path = [D,R,E,A,M] ✔ |

6 states visited, 1 backtrack. State restoration = `visited[r][c] = false` plus removing the cell from `path` on the way back, so the next branch starts from a clean state.

## d) Worst-case time complexity

* Start cells: up to N·M.
* Each step has at most 8 neighbours; after the first step one neighbour is always the cell we came from (already used), so at most 7 choices.
* The depth is the word length L.

**T = O(N·M · 8 · 7^(L−1)) ⊆ O(N·M · 8^L)**.

Space: **O(L)** recursion depth/path, plus O(N·M) for the `visited` matrix (or O(1) extra if cells are temporarily overwritten).

For this grid (N·M = 16, L = 5) the bound is large on paper, but letter-matching prunes almost everything: only **6** states were visited to find one path and **11** to enumerate all paths. Brute force would try all 16·15·14·13·12 = 524,160 five-cell arrangements.

## e) Finding ALL ways to form a word

Changes:
1. Make `dfs` return nothing (or a count) instead of returning `true` at the first success – **no early return**.
2. When the goal is reached, **copy** the current path into a result list, then still undo the choice and continue.
3. Always undo (`visited[r][c] = false`) before returning.

```
function dfsAll(r, c, idx):
    if invalid(r, c, idx): return
    visited[r][c] = true;  path.add((r,c))
    if idx == len(word) - 1:
        results.add(copy of path)                 // save solution, keep searching
    else:
        for each direction: dfsAll(r+dr, c+dc, idx+1)
    path.removeLast();  visited[r][c] = false      // always backtrack
```

**Additional data structures:** a `path` list/deque holding the current route (to copy at the goal) and a `results` list of paths (`List<List<Cell>>`). If only the *number* of ways is needed, a simple counter is enough.

Result for DREAM – **3 ways** (listed in part b), 11 states visited. Worst-case time is the same order as before, plus O(K·L) to store K paths of length L.
