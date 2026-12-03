import java.util.*;

/**
 * Problem 1 - Recursive directory size calculator.
 *  - size()          : plain recursion (base case = file, recursive case = directory)
 *  - sizeTraced()    : same logic, prints the call stack for every call / return
 *  - sizeIterative() : explicit-stack version
 *  - sizeSafe()      : cycle-safe version (visited set) for symbolic links
 */
public class DirectorySize {

    enum Type { FILE, DIR, SYMLINK }

    static class Node {
        final String name;
        final Type type;
        final int sizeKB;                       // only meaningful for files
        final List<Node> children = new ArrayList<>();
        Node target;                            // only for symlinks

        Node(String name, Type type, int sizeKB) {
            this.name = name; this.type = type; this.sizeKB = sizeKB;
        }
        static Node file(String name, int kb) { return new Node(name, Type.FILE, kb); }
        static Node dir(String name, Node... kids) {
            Node d = new Node(name, Type.DIR, 0);
            d.children.addAll(Arrays.asList(kids));
            return d;
        }
        static Node link(String name) { return new Node(name, Type.SYMLINK, 0); }
    }

    // ---------- (a) plain recursive solution ----------
    static int size(Node n) {
        if (n.type == Type.FILE) return n.sizeKB;          // BASE CASE: a file is a leaf
        if (n.type == Type.SYMLINK) return size(n.target); // follow the link (can loop forever!)
        int total = 0;                                     // RECURSIVE CASE: directory
        for (Node child : n.children) total += size(child);
        return total;
    }

    // ---------- (b) traced version ----------
    static int calls = 0;

    static int sizeTraced(Node n, Deque<String> stack) {
        calls++;
        stack.push(n.name);
        String indent = "  ".repeat(stack.size() - 1);
        System.out.println(indent + "CALL   size(" + n.name + ")   stack = " + show(stack));
        int result;
        if (n.type == Type.FILE) {
            result = n.sizeKB;                                  // base case
        } else {
            result = 0;
            for (Node c : n.children) result += sizeTraced(c, stack);
        }
        System.out.println(indent + "RETURN size(" + n.name + ") = " + result + " KB");
        stack.pop();
        return result;
    }

    private static String show(Deque<String> stack) {           // bottom -> top
        List<String> l = new ArrayList<>();
        Iterator<String> it = stack.descendingIterator();
        while (it.hasNext()) l.add(it.next());
        return l.toString();
    }

    // ---------- (d) iterative version with an explicit stack ----------
    static int sizeIterative(Node root) {
        int total = 0;
        Deque<Node> stack = new ArrayDeque<>();
        stack.push(root);
        while (!stack.isEmpty()) {
            Node n = stack.pop();
            if (n.type == Type.FILE) total += n.sizeKB;
            else for (Node c : n.children) stack.push(c);
        }
        return total;
    }

    // ---------- (e) cycle-safe version ----------
    static int sizeSafe(Node n, Set<Node> visited) {
        if (n.type == Type.SYMLINK) n = n.target;              // resolve link
        if (!visited.add(n)) return 0;                         // NEW BASE CASE: already counted
        if (n.type == Type.FILE) return n.sizeKB;
        int total = 0;
        for (Node c : n.children) total += sizeSafe(c, visited);
        return total;
    }

    public static void main(String[] args) {
        Node guides = Node.dir("guides", Node.file("setup.pdf", 200));
        Node docs   = Node.dir("docs", Node.file("readme.txt", 10), guides);
        Node src    = Node.dir("src", Node.file("main.java", 100), Node.file("utils.java", 50));
        Node project = Node.dir("project", src, docs, Node.file("config.xml", 20));

        System.out.println("=== Traced recursive run ===");
        int total = sizeTraced(project, new ArrayDeque<>());
        System.out.println("\nTotal size (recursive) = " + total + " KB, calls made = " + calls);
        System.out.println("Total size (iterative) = " + sizeIterative(project) + " KB");

        System.out.println("\n=== Symbolic link cycle: guides/loop -> project ===");
        Node loop = Node.link("loop");
        loop.target = project;
        guides.children.add(loop);
        try {
            System.out.println(size(project));
        } catch (StackOverflowError e) {
            System.out.println("Plain recursion: StackOverflowError (infinite recursion)");
        }
        System.out.println("Cycle-safe recursion = "
                + sizeSafe(project, Collections.newSetFromMap(new IdentityHashMap<>())) + " KB");
    }
}
