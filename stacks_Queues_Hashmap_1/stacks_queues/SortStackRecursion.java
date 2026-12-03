import java.util.Stack;

public class SortStackRecursion {
    static void sort(Stack<Integer> s) {
        if (s.isEmpty()) return;
        int top = s.pop();
        sort(s);
        insertSorted(s, top);
    }

    private static void insertSorted(Stack<Integer> s, int x) {
        if (s.isEmpty() || s.peek() <= x) { s.push(x); return; }
        int top = s.pop();
        insertSorted(s, x);
        s.push(top);
    }

    public static void main(String[] args) {
        Stack<Integer> s = new Stack<>();
        for (int x : new int[]{34, 3, 31, 98, 92, 23}) s.push(x);
        sort(s);
        System.out.println(s);
    }
}
