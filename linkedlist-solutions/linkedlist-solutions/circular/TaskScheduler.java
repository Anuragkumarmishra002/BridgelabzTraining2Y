import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class TaskScheduler {
    static class Task {
        int id;
        String name;
        int priority;
        LocalDate dueDate;
        Task next;

        Task(int id, String name, int priority, LocalDate dueDate) {
            this.id = id;
            this.name = name;
            this.priority = priority;
            this.dueDate = dueDate;
        }

        @Override
        public String toString() {
            return String.format("Task %d | %-16s | Priority %d | Due %s", id, name, priority, dueDate);
        }
    }

    private Task tail, current;
    private int size;

    private Task head() { return tail == null ? null : tail.next; }

    public boolean addAtBeginning(int id, String name, int priority, LocalDate due) {
        if (find(id) != null) return false;
        Task t = new Task(id, name, priority, due);
        if (tail == null) {
            t.next = t;
            tail = current = t;
        } else {
            t.next = tail.next;
            tail.next = t;
        }
        size++;
        return true;
    }

    public boolean addAtEnd(int id, String name, int priority, LocalDate due) {
        if (!addAtBeginning(id, name, priority, due)) return false;
        if (size > 1) tail = tail.next;
        return true;
    }

    public boolean addAtPosition(int pos, int id, String name, int priority, LocalDate due) {
        if (pos < 1 || pos > size + 1) return false;
        if (pos == 1) return addAtBeginning(id, name, priority, due);
        if (pos == size + 1) return addAtEnd(id, name, priority, due);
        if (find(id) != null) return false;
        Task prev = head();
        for (int i = 1; i < pos - 1; i++) prev = prev.next;
        Task t = new Task(id, name, priority, due);
        t.next = prev.next;
        prev.next = t;
        size++;
        return true;
    }

    public boolean removeById(int id) {
        if (tail == null) return false;
        Task prev = tail, cur = tail.next;
        for (int i = 0; i < size; i++) {
            if (cur.id == id) {
                if (size == 1) {
                    tail = null;
                    current = null;
                } else {
                    prev.next = cur.next;
                    if (cur == tail) tail = prev;
                    if (cur == current) current = cur.next;
                }
                cur.next = null;
                size--;
                return true;
            }
            prev = cur;
            cur = cur.next;
        }
        return false;
    }

    public Task find(int id) {
        if (tail == null) return null;
        Task t = tail.next;
        for (int i = 0; i < size; i++, t = t.next)
            if (t.id == id) return t;
        return null;
    }

    public Task viewCurrentAndMoveNext() {
        if (current == null) return null;
        Task shown = current;
        current = current.next;
        return shown;
    }

    public List<Task> searchByPriority(int priority) {
        List<Task> found = new ArrayList<>();
        if (tail == null) return found;
        Task t = tail.next;
        for (int i = 0; i < size; i++, t = t.next)
            if (t.priority == priority) found.add(t);
        return found;
    }

    public void displayAll() {
        if (tail == null) {
            System.out.println("  (no tasks)");
            return;
        }
        Task t = tail.next;
        do {
            System.out.println("  " + t);
            t = t.next;
        } while (t != tail.next);
    }

    public int size() { return size; }

    public static void main(String[] args) {
        TaskScheduler s = new TaskScheduler();
        s.addAtEnd(1, "Write report", 2, LocalDate.of(2026, 12, 10));
        s.addAtEnd(2, "Review code", 1, LocalDate.of(2026, 12, 8));
        s.addAtBeginning(3, "Team meeting", 3, LocalDate.of(2026, 12, 5));
        s.addAtPosition(3, 4, "Deploy build", 1, LocalDate.of(2026, 12, 12));

        System.out.println("All tasks from head:");
        s.displayAll();

        System.out.println("\nStepping through the circle (5 steps over 4 tasks):");
        for (int i = 0; i < 5; i++) {
            TaskScheduler.Task t = s.viewCurrentAndMoveNext();
            System.out.println("  current -> " + t);
        }

        System.out.println("\nTasks with priority 1:");
        for (Task t : s.searchByPriority(1)) System.out.println("  " + t);

        System.out.println("\nRemoved 3 (head): " + s.removeById(3));
        System.out.println("Removed 2 (tail): " + s.removeById(2));
        System.out.println("Removed 99: " + s.removeById(99));
        System.out.println("\nRemaining (" + s.size() + "):");
        s.displayAll();
        System.out.println("Next up: " + s.viewCurrentAndMoveNext());

        s.removeById(1);
        s.removeById(4);
        System.out.println("\nAfter removing everything:");
        s.displayAll();
    }
}
