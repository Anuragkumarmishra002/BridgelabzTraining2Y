# Queues

Working Java examples for the queue section of the CodInClub / BridgeLabz sheet. There are two parts: one small program for each of the seven queue best practices, and the three sample problems that are built on queues. No external libraries are needed.

## Best practices, one example each

All of these live in `best_practices/`.

**1. Use queues for FIFO problems** (`TaskScheduler.java`)
Tasks run in the order they arrived, and a breadth-first search finds the shortest path through a small grid by exploring cells level by level. The example grid gives a shortest path of 6 steps.

**2. Pick the right type of queue** (`QueueTypes.java`)
A plain queue for simple first-in-first-out, a deque when you need to add or remove at both ends, and a priority queue when urgent work should jump the line. The priority queue serves "fix outage" before "backup" even though it was added later.

**3. Use memory well with a circular queue** (`CircularQueue.java`)
A fixed-size array where the head wraps around to the start instead of leaving unused space behind. The demo fills it up, empties a couple of slots, and reuses them without any shifting.

**4. Handle concurrency with thread-safe queues** (`ProducerConsumer.java`)
A producer and a consumer share a bounded `ArrayBlockingQueue`. The producer waits when it's full and the consumer waits when it's empty. A second test has two threads adding to a `ConcurrentLinkedQueue` at once and still ends up with exactly 2000 items.

**5. Validate underflow and overflow** (`CircularQueue.java`)
The same circular queue throws a clear error if you add to a full queue or take from an empty one, and the demo catches both.

**6. Use lazy deletion in priority queues** (`LazyDeletionPQ.java`)
Removing from the middle of a heap is expensive, so deleted tasks are only marked and get skipped when they reach the front. After deleting "fix bug" and "deploy", only "review PR" and "write tests" are processed.

**7. Don't poll empty queues blindly** (`SafeQueueUsage.java`)
Shows that `poll()` and `peek()` return `null` on an empty queue while `remove()` throws, and loops with `isEmpty()` so neither is a surprise.

## Sample problems that use queues

These are in `sample_problems/`.

- **Queue using stacks** (`QueueUsingStacks.java`): two stacks, with a lazy transfer on dequeue, so dequeue is O(1) on average.
- **Sliding window maximum** (`SlidingWindowMaximum.java`): a deque of indices keeps the current maximum at the front. O(n).
- **Circular tour** (`CircularTour.java`): a moving window of pumps acts as the queue while the leftover petrol is tracked. O(n).

## Running the code

You'll need JDK 11 or newer:

```bash
cd best_practices
java CircularQueue.java
```

On older versions, compile with `javac CircularQueue.java` and then run `java CircularQueue`.
