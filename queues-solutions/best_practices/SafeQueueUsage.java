import java.util.*;

public class SafeQueueUsage {
    public static void main(String[] args) {
        Queue<String> queue = new ArrayDeque<>();

        System.out.println("poll() on empty queue: " + queue.poll());
        System.out.println("peek() on empty queue: " + queue.peek());

        try {
            queue.remove();
        } catch (NoSuchElementException e) {
            System.out.println("remove() on empty queue threw NoSuchElementException");
        }

        queue.add("first");
        queue.add("second");
        while (!queue.isEmpty()) System.out.println("Processed: " + queue.poll());
    }
}
