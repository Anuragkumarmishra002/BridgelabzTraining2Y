public class StudentRecords {
    static class Student {
        int rollNo;
        String name;
        int age;
        String grade;
        Student next;

        Student(int rollNo, String name, int age, String grade) {
            this.rollNo = rollNo;
            this.name = name;
            this.age = age;
            this.grade = grade;
        }

        @Override
        public String toString() {
            return String.format("Roll %d | %-6s | Age %d | Grade %s", rollNo, name, age, grade);
        }
    }

    private Student head, tail;
    private int size;

    public boolean addAtBeginning(int rollNo, String name, int age, String grade) {
        if (search(rollNo) != null) return false;
        Student s = new Student(rollNo, name, age, grade);
        s.next = head;
        head = s;
        if (tail == null) tail = s;
        size++;
        return true;
    }

    public boolean addAtEnd(int rollNo, String name, int age, String grade) {
        if (search(rollNo) != null) return false;
        Student s = new Student(rollNo, name, age, grade);
        if (head == null) head = tail = s;
        else {
            tail.next = s;
            tail = s;
        }
        size++;
        return true;
    }

    public boolean addAtPosition(int pos, int rollNo, String name, int age, String grade) {
        if (pos < 1 || pos > size + 1) return false;
        if (pos == 1) return addAtBeginning(rollNo, name, age, grade);
        if (pos == size + 1) return addAtEnd(rollNo, name, age, grade);
        if (search(rollNo) != null) return false;
        Student prev = head;
        for (int i = 1; i < pos - 1; i++) prev = prev.next;
        Student s = new Student(rollNo, name, age, grade);
        s.next = prev.next;
        prev.next = s;
        size++;
        return true;
    }

    public boolean deleteByRoll(int rollNo) {
        if (head == null) return false;
        if (head.rollNo == rollNo) {
            Student old = head;
            head = head.next;
            if (head == null) tail = null;
            old.next = null;
            size--;
            return true;
        }
        Student prev = head;
        while (prev.next != null && prev.next.rollNo != rollNo) prev = prev.next;
        if (prev.next == null) return false;
        Student old = prev.next;
        prev.next = old.next;
        if (old == tail) tail = prev;
        old.next = null;
        size--;
        return true;
    }

    public Student search(int rollNo) {
        for (Student s = head; s != null; s = s.next)
            if (s.rollNo == rollNo) return s;
        return null;
    }

    public boolean updateGrade(int rollNo, String grade) {
        Student s = search(rollNo);
        if (s == null) return false;
        s.grade = grade;
        return true;
    }

    public void display() {
        if (head == null) {
            System.out.println("  (no students)");
            return;
        }
        for (Student s = head; s != null; s = s.next) System.out.println("  " + s);
    }

    public int size() { return size; }

    public static void main(String[] args) {
        StudentRecords list = new StudentRecords();
        list.addAtEnd(101, "Aarav", 20, "A");
        list.addAtEnd(102, "Meera", 21, "B");
        list.addAtBeginning(100, "Rohan", 19, "C");
        list.addAtPosition(3, 103, "Isha", 22, "A");
        System.out.println("After adding four students:");
        list.display();

        System.out.println("\nDuplicate roll 101 added? " + list.addAtEnd(101, "Copy", 18, "D"));
        System.out.println("Search 102: " + list.search(102));
        System.out.println("Search 999: " + list.search(999));

        list.updateGrade(102, "A+");
        System.out.println("\nAfter updating grade of 102:");
        list.display();

        System.out.println("\nDeleted 100 (head): " + list.deleteByRoll(100));
        System.out.println("Deleted 102 (tail): " + list.deleteByRoll(102));
        System.out.println("Deleted 999: " + list.deleteByRoll(999));
        System.out.println("\nFinal list (" + list.size() + " students):");
        list.display();
    }
}
