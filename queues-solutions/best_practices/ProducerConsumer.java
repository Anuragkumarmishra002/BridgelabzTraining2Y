import java.util.*;
import java.util.concurrent.*;

public class ProducerConsumer {
    public static void main(String[] args) throws Exception {
        BlockingQueue<Integer> buffer = new ArrayBlockingQueue<>(3);
        List<Integer> consumed = Collections.synchronizedList(new ArrayList<>());
        final int DONE = -1;

        Thread producer = new Thread(() -> {
            try {
                for (int i = 1; i <= 8; i++) buffer.put(i);
                buffer.put(DONE);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        });

        Thread consumer = new Thread(() -> {
            try {
                int item;
                while ((item = buffer.take()) != DONE) consumed.add(item);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        });

        producer.start();
        consumer.start();
        producer.join();
        consumer.join();
        System.out.println("Consumed in order: " + consumed);

        Queue<Integer> shared = new ConcurrentLinkedQueue<>();
        Runnable adder = () -> { for (int i = 0; i < 1000; i++) shared.offer(i); };
        Thread a = new Thread(adder), b = new Thread(adder);
        a.start();
        b.start();
        a.join();
        b.join();
        System.out.println("ConcurrentLinkedQueue size: " + shared.size());
    }
}
