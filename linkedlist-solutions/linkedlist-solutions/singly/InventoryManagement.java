import java.util.Comparator;

public class InventoryManagement {
    static class Item {
        String name;
        int id;
        int quantity;
        double price;
        Item next;

        Item(String name, int id, int quantity, double price) {
            this.name = name;
            this.id = id;
            this.quantity = quantity;
            this.price = price;
        }

        @Override
        public String toString() {
            return String.format("ID %d | %-9s | Qty %3d | Price %8.2f", id, name, quantity, price);
        }
    }

    private Item head, tail;
    private int size;

    public boolean addAtBeginning(String name, int id, int qty, double price) {
        if (searchById(id) != null) return false;
        Item item = new Item(name, id, qty, price);
        item.next = head;
        head = item;
        if (tail == null) tail = item;
        size++;
        return true;
    }

    public boolean addAtEnd(String name, int id, int qty, double price) {
        if (searchById(id) != null) return false;
        Item item = new Item(name, id, qty, price);
        if (head == null) head = tail = item;
        else {
            tail.next = item;
            tail = item;
        }
        size++;
        return true;
    }

    public boolean addAtPosition(int pos, String name, int id, int qty, double price) {
        if (pos < 1 || pos > size + 1) return false;
        if (pos == 1) return addAtBeginning(name, id, qty, price);
        if (pos == size + 1) return addAtEnd(name, id, qty, price);
        if (searchById(id) != null) return false;
        Item prev = head;
        for (int i = 1; i < pos - 1; i++) prev = prev.next;
        Item item = new Item(name, id, qty, price);
        item.next = prev.next;
        prev.next = item;
        size++;
        return true;
    }

    public boolean removeById(int id) {
        if (head == null) return false;
        if (head.id == id) {
            Item old = head;
            head = head.next;
            if (head == null) tail = null;
            old.next = null;
            size--;
            return true;
        }
        Item prev = head;
        while (prev.next != null && prev.next.id != id) prev = prev.next;
        if (prev.next == null) return false;
        Item old = prev.next;
        prev.next = old.next;
        if (old == tail) tail = prev;
        old.next = null;
        size--;
        return true;
    }

    public boolean updateQuantity(int id, int qty) {
        Item item = searchById(id);
        if (item == null) return false;
        item.quantity = qty;
        return true;
    }

    public Item searchById(int id) {
        for (Item i = head; i != null; i = i.next)
            if (i.id == id) return i;
        return null;
    }

    public Item searchByName(String name) {
        for (Item i = head; i != null; i = i.next)
            if (i.name.equalsIgnoreCase(name)) return i;
        return null;
    }

    public double totalValue() {
        double total = 0;
        for (Item i = head; i != null; i = i.next) total += i.price * i.quantity;
        return total;
    }

    public void sortByName(boolean ascending) {
        Comparator<Item> cmp = Comparator.comparing((Item i) -> i.name, String.CASE_INSENSITIVE_ORDER);
        sort(ascending ? cmp : cmp.reversed());
    }

    public void sortByPrice(boolean ascending) {
        Comparator<Item> cmp = Comparator.comparingDouble((Item i) -> i.price);
        sort(ascending ? cmp : cmp.reversed());
    }

    private void sort(Comparator<Item> cmp) {
        head = mergeSort(head, cmp);
        tail = head;
        while (tail != null && tail.next != null) tail = tail.next;
    }

    private Item mergeSort(Item h, Comparator<Item> cmp) {
        if (h == null || h.next == null) return h;
        Item slow = h, fast = h.next;
        while (fast != null && fast.next != null) {
            slow = slow.next;
            fast = fast.next.next;
        }
        Item right = slow.next;
        slow.next = null;
        return merge(mergeSort(h, cmp), mergeSort(right, cmp), cmp);
    }

    private Item merge(Item a, Item b, Comparator<Item> cmp) {
        Item dummy = new Item("", 0, 0, 0);
        Item t = dummy;
        while (a != null && b != null) {
            if (cmp.compare(a, b) <= 0) {
                t.next = a;
                a = a.next;
            } else {
                t.next = b;
                b = b.next;
            }
            t = t.next;
        }
        t.next = (a != null) ? a : b;
        return dummy.next;
    }

    public void display() {
        if (head == null) {
            System.out.println("  (inventory is empty)");
            return;
        }
        for (Item i = head; i != null; i = i.next) System.out.println("  " + i);
    }

    public static void main(String[] args) {
        InventoryManagement inv = new InventoryManagement();
        inv.addAtEnd("Keyboard", 1, 10, 1500.00);
        inv.addAtEnd("Mouse", 2, 25, 600.50);
        inv.addAtBeginning("Monitor", 3, 5, 9800.00);
        inv.addAtPosition(2, "Webcam", 4, 8, 2200.00);
        inv.addAtEnd("Cable", 5, 100, 99.99);
        System.out.println("Inventory:");
        inv.display();

        System.out.println("\nSearch by ID 2: " + inv.searchById(2));
        System.out.println("Search by name 'monitor': " + inv.searchByName("monitor"));

        inv.updateQuantity(2, 40);
        System.out.println("Mouse quantity updated to 40");
        inv.removeById(5);
        System.out.println("Removed item 5");
        System.out.printf("Total inventory value: %.2f%n", inv.totalValue());

        inv.sortByName(true);
        System.out.println("\nSorted by name (ascending):");
        inv.display();
        inv.sortByPrice(false);
        System.out.println("\nSorted by price (descending):");
        inv.display();
        inv.sortByPrice(true);
        System.out.println("\nSorted by price (ascending):");
        inv.display();
    }
}
