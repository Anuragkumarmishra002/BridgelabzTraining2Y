import java.util.*;

public class LazyDeletionPQ {
    record Task(int id, int priority, String name) {}

    private final PriorityQueue<Task> heap = new PriorityQueue<>(Comparator.comparingInt(Task::priority));
    private final Set<Integer> deleted = new HashSet<>();

    void add(Task t) { heap.add(t); }

    void remove(int id) { deleted.add(id); }

    Task poll() {
        while (!heap.isEmpty()) {
            Task t = heap.poll();
            if (!deleted.remove(t.id())) return t;
        }
        return null;
    }

    public static void main(String[] args) {
        LazyDeletionPQ pq = new LazyDeletionPQ();
        pq.add(new Task(1, 4, "write tests"));
        pq.add(new Task(2, 1, "fix bug"));
        pq.add(new Task(3, 2, "review PR"));
        pq.add(new Task(4, 3, "deploy"));

        pq.remove(2);
        pq.remove(4);

        Task t;
        while ((t = pq.poll()) != null) System.out.println("Processing: " + t.name());
    }
}
