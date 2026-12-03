import java.util.ArrayList;
import java.util.List;

public class MovieManagement {
    static class Movie {
        String title;
        String director;
        int year;
        double rating;
        Movie prev, next;

        Movie(String title, String director, int year, double rating) {
            this.title = title;
            this.director = director;
            this.year = year;
            this.rating = rating;
        }

        @Override
        public String toString() {
            return String.format("%-16s | %-18s | %d | %.1f", title, director, year, rating);
        }
    }

    private Movie head, tail;
    private int size;

    public boolean addAtBeginning(String title, String director, int year, double rating) {
        Movie m = new Movie(title, director, year, rating);
        if (head == null) head = tail = m;
        else {
            m.next = head;
            head.prev = m;
            head = m;
        }
        size++;
        return true;
    }

    public boolean addAtEnd(String title, String director, int year, double rating) {
        Movie m = new Movie(title, director, year, rating);
        if (tail == null) head = tail = m;
        else {
            m.prev = tail;
            tail.next = m;
            tail = m;
        }
        size++;
        return true;
    }

    public boolean addAtPosition(int pos, String title, String director, int year, double rating) {
        if (pos < 1 || pos > size + 1) return false;
        if (pos == 1) return addAtBeginning(title, director, year, rating);
        if (pos == size + 1) return addAtEnd(title, director, year, rating);
        Movie cur = head;
        for (int i = 1; i < pos; i++) cur = cur.next;
        Movie m = new Movie(title, director, year, rating);
        m.prev = cur.prev;
        m.next = cur;
        cur.prev.next = m;
        cur.prev = m;
        size++;
        return true;
    }

    public boolean removeByTitle(String title) {
        Movie m = findByTitle(title);
        if (m == null) return false;
        if (m.prev != null) m.prev.next = m.next;
        else head = m.next;
        if (m.next != null) m.next.prev = m.prev;
        else tail = m.prev;
        m.prev = null;
        m.next = null;
        size--;
        return true;
    }

    private Movie findByTitle(String title) {
        for (Movie m = head; m != null; m = m.next)
            if (m.title.equalsIgnoreCase(title)) return m;
        return null;
    }

    public List<Movie> searchByDirector(String director) {
        List<Movie> found = new ArrayList<>();
        for (Movie m = head; m != null; m = m.next)
            if (m.director.equalsIgnoreCase(director)) found.add(m);
        return found;
    }

    public List<Movie> searchByRating(double rating) {
        List<Movie> found = new ArrayList<>();
        for (Movie m = head; m != null; m = m.next)
            if (Double.compare(m.rating, rating) == 0) found.add(m);
        return found;
    }

    public boolean updateRating(String title, double rating) {
        Movie m = findByTitle(title);
        if (m == null) return false;
        m.rating = rating;
        return true;
    }

    public void displayForward() {
        for (Movie m = head; m != null; m = m.next) System.out.println("  " + m);
    }

    public void displayReverse() {
        for (Movie m = tail; m != null; m = m.prev) System.out.println("  " + m);
    }

    public int size() { return size; }

    private static void print(List<Movie> movies) {
        if (movies.isEmpty()) System.out.println("  no matches");
        for (Movie m : movies) System.out.println("  " + m);
    }

    public static void main(String[] args) {
        MovieManagement lib = new MovieManagement();
        lib.addAtEnd("Inception", "Christopher Nolan", 2010, 8.8);
        lib.addAtEnd("Interstellar", "Christopher Nolan", 2014, 8.7);
        lib.addAtBeginning("The Matrix", "Lana Wachowski", 1999, 8.7);
        lib.addAtPosition(2, "Parasite", "Bong Joon-ho", 2019, 8.5);
        lib.addAtEnd("Dunkirk", "Christopher Nolan", 2017, 7.8);

        System.out.println("Forward:");
        lib.displayForward();
        System.out.println("\nReverse:");
        lib.displayReverse();

        System.out.println("\nMovies by Christopher Nolan:");
        print(lib.searchByDirector("Christopher Nolan"));
        System.out.println("\nMovies rated 8.7:");
        print(lib.searchByRating(8.7));

        lib.updateRating("Dunkirk", 8.0);
        System.out.println("\nDunkirk rating updated to 8.0");
        System.out.println("Removed Parasite (middle): " + lib.removeByTitle("Parasite"));
        System.out.println("Removed The Matrix (head): " + lib.removeByTitle("The Matrix"));
        System.out.println("Removed Dunkirk (tail): " + lib.removeByTitle("Dunkirk"));
        System.out.println("Removed 'Missing': " + lib.removeByTitle("Missing"));

        System.out.println("\nForward (" + lib.size() + " movies):");
        lib.displayForward();
        System.out.println("Reverse:");
        lib.displayReverse();
    }
}
