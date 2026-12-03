import java.util.*;

public class QueueTypes {
    record Job(String name, int priority) {}

    public static void main(String[] args) {
        Queue<String> simple = new LinkedList<>();
        simple.add("A");
        simple.add("B");
        simple.add("C");
        System.out.println("Simple queue: " + simple.poll() + " " + simple.poll() + " " + simple.poll());

        Deque<String> deque = new ArrayDeque<>();
        deque.addLast("middle");
        deque.addFirst("front");
        deque.addLast("back");
        System.out.println("Deque: " + deque);
        System.out.println("Removed from back: " + deque.pollLast() + ", from front: " + deque.pollFirst());

        PriorityQueue<Job> pq = new PriorityQueue<>(Comparator.comparingInt(Job::priority));
        pq.add(new Job("backup", 3));
        pq.add(new Job("fix outage", 1));
        pq.add(new Job("update docs", 5));
        pq.add(new Job("deploy", 2));
        StringBuilder order = new StringBuilder("Priority queue: ");
        while (!pq.isEmpty()) order.append(pq.poll().name()).append(" | ");
        System.out.println(order);
    }
}
