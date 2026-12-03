# Linked Lists

Solutions to the nine linked list problems from the CodInClub / BridgeLabz sheet. Every list is built by hand from nodes and pointers, with no `java.util.LinkedList` anywhere, and each file has a `main` that walks through all the operations so you can run it and see what happens.

A few habits I stuck to throughout, based on the best practices on the sheet:

- Lists keep a tail pointer (or a tail that points back to the head in circular lists) so adding at the end doesn't mean walking the whole list.
- Every operation checks for an empty list first, and deleting the head, the tail, the middle or the only node each get handled explicitly.
- Positions are 1-based, so position 1 is the front. A position outside the list is rejected instead of crashing.
- Removed nodes get their pointers cleared.
- Circular traversals count nodes or stop when they get back to the start, so they can't loop forever.
- IDs are treated as unique, so adding a duplicate just returns `false`.

## Singly linked lists (`singly/`)

**Student records** (`StudentRecords.java`)
Add at the beginning, end or any position, delete or search by roll number, update a grade, and display everything. Deleting the last node moves the tail back, which is the easy one to forget.

**Inventory management** (`InventoryManagement.java`)
The same add, remove and search operations, plus quantity updates and the total stock value (price times quantity, summed). Sorting by name or price, ascending or descending, uses merge sort on the list itself. It's stable, runs in O(n log n), and doesn't need any extra array.

**Friend connections** (`FriendConnections.java`)
Users sit in a singly linked list, and each user has their own small linked list of friend IDs. Friendships are mutual, so connecting two people updates both of them. Mutual friends are found by walking one person's friend list and checking each ID against the other's.

## Doubly linked lists (`doubly/`)

**Movies** (`MovieManagement.java`)
Add, remove by title, search by director or exact rating, update a rating, and display forward or in reverse. The reverse display just starts at the tail and follows `prev`.

**Library** (`LibraryManagement.java`)
Books can be added anywhere, removed by ID, found by title or author (partial matches work, ignoring case), marked available or issued, and counted. Both `next` and `prev` are fixed up on every removal.

**Undo/redo editor** (`UndoRedoEditor.java`)
Each node is a snapshot of the text. Undo moves back one node and redo moves forward. The history is capped (5 in the demo, 10 would be the sheet's example), and when it fills up the oldest state falls off the front. If you undo a few times and then type something new, the old redo states are thrown away, which is how real editors behave.

## Circular linked lists (`circular/`)

**Task scheduler** (`TaskScheduler.java`)
Tasks can be added at the start, end or a position and removed by ID. "View current and move next" steps around the circle forever, wrapping from the last task back to the first. The current-task pointer stays where it was when tasks are added, and moves forward if the current task gets removed.

**Round robin scheduling** (`RoundRobinScheduler.java`)
Processes sit in a circle and each gets a turn of at most one quantum. Finished processes are removed, and the queue is printed after each round. With three processes (bursts 10, 5 and 8) and a quantum of 3, the average waiting time comes out at 12.00 and the average turnaround at 19.67. All processes are assumed to arrive at time 0, and priority is stored and shown but doesn't change the order, since plain round robin doesn't use it.

**Ticket reservation** (`TicketReservation.java`)
Tickets are booked at the end of the circle and cancelled by ID. You can search by customer or movie, and the total is tracked. I also reject a booking if the same seat is already taken for the same movie.

## Running the code

You'll need JDK 11 or newer:

```bash
cd singly
java StudentRecords.java
```

On older versions, compile with `javac StudentRecords.java` and run `java StudentRecords`. The other files work the same way.
