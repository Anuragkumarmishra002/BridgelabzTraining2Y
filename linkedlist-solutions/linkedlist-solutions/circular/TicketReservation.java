import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class TicketReservation {
    static class Ticket {
        int id;
        String customer;
        String movie;
        String seat;
        LocalDateTime bookedAt;
        Ticket next;

        Ticket(int id, String customer, String movie, String seat, LocalDateTime bookedAt) {
            this.id = id;
            this.customer = customer;
            this.movie = movie;
            this.seat = seat;
            this.bookedAt = bookedAt;
        }

        @Override
        public String toString() {
            return String.format("Ticket %d | %-7s | %-14s | Seat %-3s | %s", id, customer, movie, seat,
                    bookedAt.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")));
        }
    }

    private Ticket tail;
    private int size;

    public boolean book(int id, String customer, String movie, String seat, LocalDateTime time) {
        if (tail != null) {
            Ticket t = tail.next;
            for (int i = 0; i < size; i++, t = t.next)
                if (t.id == id || (t.movie.equalsIgnoreCase(movie) && t.seat.equalsIgnoreCase(seat))) return false;
        }
        Ticket n = new Ticket(id, customer, movie, seat, time);
        if (tail == null) n.next = n;
        else {
            n.next = tail.next;
            tail.next = n;
        }
        tail = n;
        size++;
        return true;
    }

    public boolean cancel(int id) {
        if (tail == null) return false;
        Ticket prev = tail, cur = tail.next;
        for (int i = 0; i < size; i++) {
            if (cur.id == id) {
                if (size == 1) tail = null;
                else {
                    prev.next = cur.next;
                    if (cur == tail) tail = prev;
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

    public List<Ticket> searchByCustomer(String name) {
        List<Ticket> found = new ArrayList<>();
        if (tail == null) return found;
        Ticket t = tail.next;
        for (int i = 0; i < size; i++, t = t.next)
            if (t.customer.equalsIgnoreCase(name)) found.add(t);
        return found;
    }

    public List<Ticket> searchByMovie(String movie) {
        List<Ticket> found = new ArrayList<>();
        if (tail == null) return found;
        Ticket t = tail.next;
        for (int i = 0; i < size; i++, t = t.next)
            if (t.movie.equalsIgnoreCase(movie)) found.add(t);
        return found;
    }

    public void displayAll() {
        if (tail == null) {
            System.out.println("  (no tickets booked)");
            return;
        }
        Ticket t = tail.next;
        do {
            System.out.println("  " + t);
            t = t.next;
        } while (t != tail.next);
    }

    public int totalTickets() { return size; }

    private static void print(List<Ticket> tickets) {
        if (tickets.isEmpty()) System.out.println("  no matches");
        for (Ticket t : tickets) System.out.println("  " + t);
    }

    public static void main(String[] args) {
        TicketReservation res = new TicketReservation();
        res.book(1, "Priya", "Dune", "A1", LocalDateTime.of(2026, 12, 5, 18, 30));
        res.book(2, "Karan", "Interstellar", "B4", LocalDateTime.of(2026, 12, 5, 19, 0));
        res.book(3, "Priya", "Interstellar", "B5", LocalDateTime.of(2026, 12, 5, 19, 5));
        res.book(4, "Neha", "Dune", "A2", LocalDateTime.of(2026, 12, 6, 10, 15));

        System.out.println("Seat A1 for Dune booked again? "
                + res.book(5, "Sam", "Dune", "A1", LocalDateTime.of(2026, 12, 6, 11, 0)));

        System.out.println("\nAll tickets:");
        res.displayAll();
        System.out.println("Total booked: " + res.totalTickets());

        System.out.println("\nTickets for Priya:");
        print(res.searchByCustomer("priya"));
        System.out.println("\nTickets for Interstellar:");
        print(res.searchByMovie("Interstellar"));

        System.out.println("\nCancelled 2 (middle): " + res.cancel(2));
        System.out.println("Cancelled 4 (last): " + res.cancel(4));
        System.out.println("Cancelled 1 (first): " + res.cancel(1));
        System.out.println("Cancelled 99: " + res.cancel(99));
        System.out.println("\nRemaining (" + res.totalTickets() + "):");
        res.displayAll();

        res.cancel(3);
        System.out.println("\nAfter cancelling the last ticket:");
        res.displayAll();
    }
}
