# Recursion & Backtracking – Practice Problem Solutions (Java)

Solutions to the three practice problems from the *Recursion and Backtracking – Comprehensive Lecture Content* handout.
Each folder has the working Java code and a `SOLUTION.md` answering parts (a)–(e).

| Folder | Problem | Key idea | Result |
|--------|---------|----------|--------|
| [`problem1_directory_size`](problem1_directory_size/SOLUTION.md) | Recursive directory size calculator | Base case = file, recursive case = sum of children; visited set for symlink cycles | 380 KB |
| [`problem2_word_grid`](problem2_word_grid/SOLUTION.md) | Word puzzle on a 4×4 grid (DREAM) | Backtracking DFS with visited matrix; 8 directions | Found, 3 distinct paths |
| [`problem3_nqueens`](problem3_nqueens/SOLUTION.md) | N-Queens, optimizations, variants | 1D board + diagonal arrays, first-solution mode, forbidden squares | 92 solutions for N = 8 |

## Run
Requires JDK 11+ (single-file source launch):
```bash
cd problem1_directory_size && java DirectorySize.java
cd ../problem2_word_grid   && java WordGridSearch.java
cd ../problem3_nqueens     && java NQueens.java
```
(or `javac File.java && java File` on JDK 8+).
