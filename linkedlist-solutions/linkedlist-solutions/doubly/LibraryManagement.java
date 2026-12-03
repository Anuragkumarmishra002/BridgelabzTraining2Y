import java.util.ArrayList;
import java.util.List;

public class LibraryManagement {
    static class Book {
        String title;
        String author;
        String genre;
        int id;
        boolean available;
        Book prev, next;

        Book(String title, String author, String genre, int id, boolean available) {
            this.title = title;
            this.author = author;
            this.genre = genre;
            this.id = id;
            this.available = available;
        }

        @Override
        public String toString() {
            return String.format("#%d | %-24s | %-18s | %-9s | %s", id, title, author, genre,
                    available ? "Available" : "Issued");
        }
    }

    private Book head, tail;
    private int size;

    public boolean addAtBeginning(String title, String author, String genre, int id) {
        if (findById(id) != null) return false;
        Book b = new Book(title, author, genre, id, true);
        if (head == null) head = tail = b;
        else {
            b.next = head;
            head.prev = b;
            head = b;
        }
        size++;
        return true;
    }

    public boolean addAtEnd(String title, String author, String genre, int id) {
        if (findById(id) != null) return false;
        Book b = new Book(title, author, genre, id, true);
        if (tail == null) head = tail = b;
        else {
            b.prev = tail;
            tail.next = b;
            tail = b;
        }
        size++;
        return true;
    }

    public boolean addAtPosition(int pos, String title, String author, String genre, int id) {
        if (pos < 1 || pos > size + 1) return false;
        if (pos == 1) return addAtBeginning(title, author, genre, id);
        if (pos == size + 1) return addAtEnd(title, author, genre, id);
        if (findById(id) != null) return false;
        Book cur = head;
        for (int i = 1; i < pos; i++) cur = cur.next;
        Book b = new Book(title, author, genre, id, true);
        b.prev = cur.prev;
        b.next = cur;
        cur.prev.next = b;
        cur.prev = b;
        size++;
        return true;
    }

    public boolean removeById(int id) {
        Book b = findById(id);
        if (b == null) return false;
        if (b.prev != null) b.prev.next = b.next;
        else head = b.next;
        if (b.next != null) b.next.prev = b.prev;
        else tail = b.prev;
        b.prev = null;
        b.next = null;
        size--;
        return true;
    }

    public Book findById(int id) {
        for (Book b = head; b != null; b = b.next)
            if (b.id == id) return b;
        return null;
    }

    public List<Book> searchByTitle(String text) {
        List<Book> found = new ArrayList<>();
        for (Book b = head; b != null; b = b.next)
            if (b.title.toLowerCase().contains(text.toLowerCase())) found.add(b);
        return found;
    }

    public List<Book> searchByAuthor(String text) {
        List<Book> found = new ArrayList<>();
        for (Book b = head; b != null; b = b.next)
            if (b.author.toLowerCase().contains(text.toLowerCase())) found.add(b);
        return found;
    }

    public boolean updateAvailability(int id, boolean available) {
        Book b = findById(id);
        if (b == null) return false;
        b.available = available;
        return true;
    }

    public void displayForward() {
        for (Book b = head; b != null; b = b.next) System.out.println("  " + b);
    }

    public void displayReverse() {
        for (Book b = tail; b != null; b = b.prev) System.out.println("  " + b);
    }

    public int count() { return size; }

    private static void print(List<Book> books) {
        if (books.isEmpty()) System.out.println("  no matches");
        for (Book b : books) System.out.println("  " + b);
    }

    public static void main(String[] args) {
        LibraryManagement lib = new LibraryManagement();
        lib.addAtEnd("Clean Code", "Robert Martin", "Tech", 101);
        lib.addAtEnd("The Pragmatic Programmer", "Andrew Hunt", "Tech", 102);
        lib.addAtBeginning("Wings of Fire", "A.P.J. Abdul Kalam", "Biography", 103);
        lib.addAtPosition(2, "Clean Architecture", "Robert Martin", "Tech", 104);
        lib.addAtEnd("Godaan", "Premchand", "Fiction", 105);

        System.out.println("Forward:");
        lib.displayForward();
        System.out.println("\nReverse:");
        lib.displayReverse();
        System.out.println("\nTotal books: " + lib.count());

        System.out.println("\nSearch title 'clean':");
        print(lib.searchByTitle("clean"));
        System.out.println("\nSearch author 'robert martin':");
        print(lib.searchByAuthor("robert martin"));

        lib.updateAvailability(102, false);
        System.out.println("\nBook 102 issued:");
        System.out.println("  " + lib.findById(102));

        System.out.println("\nRemoved 104 (middle): " + lib.removeById(104));
        System.out.println("Removed 103 (head): " + lib.removeById(103));
        System.out.println("Removed 105 (tail): " + lib.removeById(105));
        System.out.println("Removed 999: " + lib.removeById(999));

        System.out.println("\nForward (" + lib.count() + " books):");
        lib.displayForward();
        System.out.println("Reverse:");
        lib.displayReverse();
    }
}
