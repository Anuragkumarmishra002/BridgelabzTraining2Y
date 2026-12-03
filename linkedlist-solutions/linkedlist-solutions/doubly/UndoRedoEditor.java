public class UndoRedoEditor {
    static class State {
        String text;
        State prev, next;

        State(String text) { this.text = text; }
    }

    private State head, tail, current;
    private int size;
    private final int maxStates;

    public UndoRedoEditor(int maxStates) {
        this.maxStates = Math.max(1, maxStates);
        head = tail = current = new State("");
        size = 1;
    }

    public void type(String s) { apply(current.text + s); }

    public void backspace(int n) {
        String t = current.text;
        apply(t.substring(0, Math.max(0, t.length() - n)));
    }

    private void apply(String text) {
        dropRedoHistory();
        State s = new State(text);
        s.prev = tail;
        tail.next = s;
        tail = s;
        current = s;
        size++;
        if (size > maxStates) {
            State old = head;
            head = head.next;
            head.prev = null;
            old.next = null;
            size--;
        }
    }

    private void dropRedoHistory() {
        State s = current.next;
        while (s != null) {
            State nxt = s.next;
            s.prev = null;
            s.next = null;
            s = nxt;
            size--;
        }
        current.next = null;
        tail = current;
    }

    public boolean undo() {
        if (current.prev == null) return false;
        current = current.prev;
        return true;
    }

    public boolean redo() {
        if (current.next == null) return false;
        current = current.next;
        return true;
    }

    public String currentText() { return current.text; }

    public int historySize() { return size; }

    public String history() {
        StringBuilder sb = new StringBuilder();
        for (State s = head; s != null; s = s.next) {
            if (sb.length() > 0) sb.append(" <-> ");
            sb.append(s == current ? "[" + s.text + "]" : "'" + s.text + "'");
        }
        return sb.toString();
    }

    private static void show(UndoRedoEditor e, String action) {
        System.out.printf("%-22s -> \"%s\"%n", action, e.currentText());
    }

    public static void main(String[] args) {
        UndoRedoEditor ed = new UndoRedoEditor(5);
        ed.type("Hello");
        show(ed, "type 'Hello'");
        ed.type(" world");
        show(ed, "type ' world'");
        ed.type("!");
        show(ed, "type '!'");
        ed.undo();
        show(ed, "undo");
        ed.undo();
        show(ed, "undo");
        ed.redo();
        show(ed, "redo");
        System.out.println("History: " + ed.history());

        ed.type(" there");
        show(ed, "type ' there'");
        System.out.println("Redo possible after new edit? " + ed.redo());
        System.out.println("History: " + ed.history());

        System.out.println("\nHistory limit is 5 states. Typing 6 more times...");
        for (char c = 'a'; c <= 'f'; c++) ed.type(String.valueOf(c));
        System.out.println("States kept: " + ed.historySize());
        int undos = 0;
        while (ed.undo()) undos++;
        System.out.println("Undo steps possible: " + undos);
        show(ed, "oldest state reached");
    }
}
