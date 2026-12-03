# Stacks, Queues and Hash Maps

My solutions to the sample problems from the CodInClub / BridgeLabz sheet on stacks, queues, hash maps and hash functions. Everything is plain Java with no external libraries, and every file has a small `main` so you can run it and see the answer straight away.

## Stacks and queues

All of these live in `stacks_queues/`.

**Queue using two stacks** (`QueueUsingStacks.java`)
One stack takes everything that gets enqueued. When someone dequeues and the second stack is empty, I pour the first stack into it, which flips the order. Each element moves at most once, so dequeue is O(1) on average.

**Sort a stack with recursion** (`SortStackRecursion.java`)
Pop the top element, sort whatever is left, then slide the popped element back into the right spot. It takes O(n²) time, which is what you'd expect from this approach.

**Stock span** (`StockSpan.java`)
The stack holds the indices of days whose prices haven't been beaten yet. For each new day I pop everything that's less than or equal to today's price, and the distance to whatever is left on top is the span. O(n).

**Sliding window maximum** (`SlidingWindowMaximum.java`)
A deque keeps indices of useful elements, with the biggest value always at the front. Old indices fall off the front and smaller values get dropped from the back. O(n).

**Circular tour** (`CircularTour.java`)
I keep a window of pumps as a queue and track the leftover petrol. If it goes negative, I drop pumps from the front until it recovers. If I run out of starting points, the answer is -1. O(n).

## Hash maps

These live in `hashmaps/`.

**Zero-sum subarrays** (`ZeroSumSubarrays.java`)
I keep a running sum and remember every index where each sum showed up. Whenever a sum repeats, everything between those two positions adds up to zero.

**Pair with a given sum** (`PairWithGivenSum.java`)
For each number, check whether `target - number` has already been seen. If not, remember the number and move on.

**Longest consecutive sequence** (`LongestConsecutiveSequence.java`)
Put everything in a set, then only start counting from numbers that have no `x - 1` in the set. That way each sequence is walked exactly once, so it stays O(n).

**Custom hash map** (`CustomHashMap.java`)
An array of linked lists, with separate chaining to deal with collisions. It supports `put`, `get`, `remove` and `containsKey`, and it doubles in size once it's three quarters full.

**Two sum** (`TwoSum.java`)
Same idea as the pair problem, but the map stores each value's index so I can return both positions.

## Running the code

You'll need JDK 11 or newer:

```bash
cd stacks_queues
java QueueUsingStacks.java
```

On older versions, compile first with `javac QueueUsingStacks.java` and then run `java QueueUsingStacks`. The other files work the same way.

## What you should see

| File | Output |
|------|--------|
| QueueUsingStacks | 1, 2, 3, 4 |
| SortStackRecursion | [3, 23, 31, 34, 92, 98] |
| StockSpan | [1, 1, 1, 2, 1, 4, 6] |
| SlidingWindowMaximum | [3, 3, 5, 5, 6, 7] |
| CircularTour | 1, then -1 |
| ZeroSumSubarrays | [2..4], [2..6], [5..6], [6..9], [0..10] |
| PairWithGivenSum | true, then false |
| LongestConsecutiveSequence | 4 |
| CustomHashMap | 10, 2, true, null, then 101 57 |
| TwoSum | [0, 1] |
