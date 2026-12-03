# Problem 1 – Recursive Directory Size Calculator

Code: [`DirectorySize.java`](DirectorySize.java) – run with `java DirectorySize.java`

```
project/
├── src/
│   ├── main.java (100 KB)
│   └── utils.java (50 KB)
├── docs/
│   ├── readme.txt (10 KB)
│   └── guides/
│       └── setup.pdf (200 KB)
└── config.xml (20 KB)
```

## a) Recursive function structure

```
function totalSize(node):
    // BASE CASE: a file is a leaf – its size is known directly
    if node is a FILE:
        return node.size

    // RECURSIVE CASE: a directory = sum of everything it contains
    total = 0
    for each child in node.children:
        total = total + totalSize(child)     // each child is a smaller subtree
    return total
```

* **Base case:** the node is a file (a leaf). An empty directory also stops naturally, because the loop body never runs and it returns 0.
* **Recursive case:** the node is a directory; its size is the sum of `totalSize()` of each child. Every call moves one level deeper, so the problem always shrinks toward the leaves.

## b) Trace on the given structure

| Step | Event | Call stack (bottom → top) | Value |
|------|-------|---------------------------|-------|
| 1 | CALL `project` | project | |
| 2 | CALL `src` | project, src | |
| 3 | CALL `main.java` (base case) | project, src, main.java | returns **100** |
| 4 | CALL `utils.java` (base case) | project, src, utils.java | returns **50** |
| 5 | RETURN `src` | project, src | 100 + 50 = **150** |
| 6 | CALL `docs` | project, docs | |
| 7 | CALL `readme.txt` (base case) | project, docs, readme.txt | returns **10** |
| 8 | CALL `guides` | project, docs, guides | |
| 9 | CALL `setup.pdf` (base case) | project, docs, guides, setup.pdf | returns **200** |
| 10 | RETURN `guides` | project, docs, guides | **200** |
| 11 | RETURN `docs` | project, docs | 10 + 200 = **210** |
| 12 | CALL `config.xml` (base case) | project, config.xml | returns **20** |
| 13 | RETURN `project` | project | 150 + 210 + 20 = **380 KB** |

Maximum stack depth = 4 (`project → docs → guides → setup.pdf`). Total calls = 9.

Actual program output (stack grows going down, unwinds on RETURN):

```
CALL   size(project)   stack = [project]
  CALL   size(src)   stack = [project, src]
    CALL   size(main.java)   stack = [project, src, main.java]
    RETURN size(main.java) = 100 KB
    CALL   size(utils.java)   stack = [project, src, utils.java]
    RETURN size(utils.java) = 50 KB
  RETURN size(src) = 150 KB
  CALL   size(docs)   stack = [project, docs]
    ...
RETURN size(project) = 380 KB
```

## c) Time complexity

**O(n)**, where n = number of files + directories (here 5 + 4 = 9). Every node is visited exactly once, and the work per node is O(1) plus one addition per child; the total number of children over all directories is n − 1. So time grows linearly with the number of files and directories.

Space: **O(h)** for the call stack, where h = depth of the tree (4 here). In the worst case, a single deep chain of folders gives O(n).
(Real file systems also pay I/O cost to list each directory, but the number of recursive calls is still n.)

## d) Iterative solution

Yes. Replace the call stack by an **explicit stack** (DFS); a queue also works (BFS):

```
function totalSizeIterative(root):
    total = 0
    stack = [root]
    while stack is not empty:
        node = stack.pop()
        if node is FILE:  total += node.size
        else:             push all node.children onto stack
    return total
```

| | Recursive | Iterative (explicit stack) |
|---|---|---|
| Time | O(n) | O(n) |
| Extra memory | O(h) call stack (system stack) | O(h)–O(n) on the heap |
| Code | Shorter, mirrors the definition | Slightly longer |
| Very deep trees | Risk of `StackOverflowError` | Safe (heap is much larger) |
| Per-directory subtotals | Natural (return value of each call) | Needs extra bookkeeping |

Both give 380 KB.

## e) Symbolic-link cycle

If `guides/loop → project`, then `totalSize(project)` reaches `loop`, follows it back to `project`, and never terminates. The base case is never reached, so the stack grows until `StackOverflowError` (demonstrated in the program output).

**Fix – add a second base case using a visited set (canonical path / inode):**

```
function totalSize(node, visited):
    if node is SYMLINK: node = node.target       // resolve the link
    if node in visited:                          // NEW BASE CASE: already counted / cycle
        return 0
    add node to visited
    if node is FILE: return node.size
    total = 0
    for each child in node.children:
        total += totalSize(child, visited)
    return total
```

Result with the loop present: still **380 KB**. Time stays O(n), with O(n) extra space for the visited set. (The simpler alternative is to *not follow* symlinks at all, which is what `du` does by default.) The visited set also stops hard-linked files from being counted twice.
