public class CircularQueue {
    private final int[] data;
    private int head = 0;
    private int size = 0;

    public CircularQueue(int capacity) { data = new int[capacity]; }

    public boolean isEmpty() { return size == 0; }
    public boolean isFull() { return size == data.length; }

    public void enqueue(int value) {
        if (isFull()) throw new IllegalStateException("Queue overflow");
        data[(head + size) % data.length] = value;
        size++;
    }

    public int dequeue() {
        if (isEmpty()) throw new IllegalStateException("Queue underflow");
        int value = data[head];
        head = (head + 1) % data.length;
        size--;
        return value;
    }

    public static void main(String[] args) {
        CircularQueue q = new CircularQueue(3);
        q.enqueue(10);
        q.enqueue(20);
        q.enqueue(30);
        try {
            q.enqueue(40);
        } catch (IllegalStateException e) {
            System.out.println("Caught: " + e.getMessage());
        }
        System.out.println(q.dequeue());
        System.out.println(q.dequeue());
        q.enqueue(40);
        q.enqueue(50);
        System.out.println("After wrap-around: " + q.dequeue() + " " + q.dequeue() + " " + q.dequeue());
        try {
            q.dequeue();
        } catch (IllegalStateException e) {
            System.out.println("Caught: " + e.getMessage());
        }
    }
}
