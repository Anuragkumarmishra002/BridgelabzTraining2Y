import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class RoundRobinScheduler {
    static class Process {
        int pid;
        int burst;
        int remaining;
        int priority;
        int completion;
        Process next;

        Process(int pid, int burst, int priority) {
            this.pid = pid;
            this.burst = burst;
            this.remaining = burst;
            this.priority = priority;
        }
    }

    private Process tail, current;
    private int size;
    private final List<Process> finished = new ArrayList<>();

    public void addProcess(int pid, int burst, int priority) {
        Process p = new Process(pid, burst, priority);
        if (tail == null) {
            p.next = p;
            tail = current = p;
        } else {
            p.next = tail.next;
            tail.next = p;
            tail = p;
        }
        size++;
    }

    public boolean removeProcess(int pid) {
        if (tail == null) return false;
        Process prev = tail, cur = tail.next;
        for (int i = 0; i < size; i++) {
            if (cur.pid == pid) {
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

    private String queueString() {
        if (size == 0) return "empty";
        StringBuilder sb = new StringBuilder();
        Process p = current;
        for (int i = 0; i < size; i++, p = p.next) {
            if (i > 0) sb.append(" -> ");
            sb.append("P").append(p.pid).append("(").append(p.remaining).append(" left)");
        }
        return sb.toString();
    }

    public void run(int quantum) {
        int time = 0, round = 1;
        while (size > 0) {
            System.out.println("Round " + round);
            int turns = size;
            for (int i = 0; i < turns; i++) {
                Process p = current;
                int slice = Math.min(quantum, p.remaining);
                p.remaining -= slice;
                time += slice;
                System.out.printf("  t=%2d  P%d ran for %d, %d left%n", time, p.pid, slice, p.remaining);
                if (p.remaining == 0) {
                    p.completion = time;
                    finished.add(p);
                    removeProcess(p.pid);
                } else {
                    current = current.next;
                }
            }
            System.out.println("  Queue after round " + round + ": " + queueString());
            round++;
        }
        report();
    }

    private void report() {
        finished.sort(Comparator.comparingInt(p -> p.pid));
        System.out.println("\nPID | Burst | Priority | Turnaround | Waiting");
        double totalWait = 0, totalTurn = 0;
        for (Process p : finished) {
            int turnaround = p.completion;
            int waiting = turnaround - p.burst;
            totalWait += waiting;
            totalTurn += turnaround;
            System.out.printf("P%-2d | %5d | %8d | %10d | %7d%n", p.pid, p.burst, p.priority, turnaround, waiting);
        }
        System.out.printf("Average waiting time:    %.2f%n", totalWait / finished.size());
        System.out.printf("Average turnaround time: %.2f%n", totalTurn / finished.size());
    }

    public static void main(String[] args) {
        RoundRobinScheduler rr = new RoundRobinScheduler();
        rr.addProcess(1, 10, 2);
        rr.addProcess(2, 5, 1);
        rr.addProcess(3, 8, 3);
        System.out.println("Time quantum = 3, all processes arrive at t=0\n");
        rr.run(3);
    }
}
