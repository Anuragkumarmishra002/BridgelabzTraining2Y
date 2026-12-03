import java.util.ArrayList;
import java.util.List;

public class FriendConnections {
    static class FriendNode {
        int id;
        FriendNode next;

        FriendNode(int id) { this.id = id; }
    }

    static class User {
        int userId;
        String name;
        int age;
        FriendNode friends;
        int friendCount;
        User next;

        User(int userId, String name, int age) {
            this.userId = userId;
            this.name = name;
            this.age = age;
        }

        boolean hasFriend(int id) {
            for (FriendNode f = friends; f != null; f = f.next)
                if (f.id == id) return true;
            return false;
        }

        boolean addFriend(int id) {
            if (hasFriend(id)) return false;
            FriendNode node = new FriendNode(id);
            node.next = friends;
            friends = node;
            friendCount++;
            return true;
        }

        boolean removeFriend(int id) {
            if (friends == null) return false;
            if (friends.id == id) {
                friends = friends.next;
                friendCount--;
                return true;
            }
            FriendNode prev = friends;
            while (prev.next != null && prev.next.id != id) prev = prev.next;
            if (prev.next == null) return false;
            prev.next = prev.next.next;
            friendCount--;
            return true;
        }
    }

    private User head, tail;

    public boolean addUser(int id, String name, int age) {
        if (findById(id) != null) return false;
        User u = new User(id, name, age);
        if (head == null) head = tail = u;
        else {
            tail.next = u;
            tail = u;
        }
        return true;
    }

    public User findById(int id) {
        for (User u = head; u != null; u = u.next)
            if (u.userId == id) return u;
        return null;
    }

    public User findByName(String name) {
        for (User u = head; u != null; u = u.next)
            if (u.name.equalsIgnoreCase(name)) return u;
        return null;
    }

    public boolean connect(int a, int b) {
        User ua = findById(a), ub = findById(b);
        if (ua == null || ub == null || a == b) return false;
        boolean added = ua.addFriend(b);
        ub.addFriend(a);
        return added;
    }

    public boolean disconnect(int a, int b) {
        User ua = findById(a), ub = findById(b);
        if (ua == null || ub == null) return false;
        boolean removed = ua.removeFriend(b);
        ub.removeFriend(a);
        return removed;
    }

    public List<String> mutualFriends(int a, int b) {
        List<String> result = new ArrayList<>();
        User ua = findById(a), ub = findById(b);
        if (ua == null || ub == null) return result;
        for (FriendNode f = ua.friends; f != null; f = f.next) {
            if (ub.hasFriend(f.id)) {
                User friend = findById(f.id);
                result.add(friend.name + " (" + friend.userId + ")");
            }
        }
        return result;
    }

    public void showFriends(int id) {
        User u = findById(id);
        if (u == null) {
            System.out.println("  User not found");
            return;
        }
        StringBuilder sb = new StringBuilder();
        for (FriendNode f = u.friends; f != null; f = f.next) {
            if (sb.length() > 0) sb.append(", ");
            sb.append(findById(f.id).name);
        }
        System.out.println("  " + u.name + "'s friends: " + (sb.length() == 0 ? "none" : sb));
    }

    public void showFriendCounts() {
        for (User u = head; u != null; u = u.next)
            System.out.println("  " + u.name + " (" + u.userId + "): " + u.friendCount);
    }

    public static void main(String[] args) {
        FriendConnections net = new FriendConnections();
        net.addUser(1, "Aanya", 22);
        net.addUser(2, "Bilal", 24);
        net.addUser(3, "Chitra", 21);
        net.addUser(4, "Dev", 23);
        net.addUser(5, "Esha", 25);

        net.connect(1, 2);
        net.connect(1, 3);
        net.connect(1, 4);
        net.connect(2, 3);
        net.connect(2, 4);
        net.connect(4, 5);

        System.out.println("Friends:");
        net.showFriends(1);
        net.showFriends(4);

        System.out.println("\nMutual friends of Aanya and Bilal: " + net.mutualFriends(1, 2));
        System.out.println("Mutual friends of Chitra and Dev: " + net.mutualFriends(3, 4));

        System.out.println("\nSearch by name 'dev': " + net.findByName("dev").userId);
        System.out.println("Search by ID 5: " + net.findById(5).name);

        net.disconnect(1, 3);
        System.out.println("\nAfter removing Aanya-Chitra:");
        net.showFriends(1);
        net.showFriends(3);

        System.out.println("\nFriend counts:");
        net.showFriendCounts();
    }
}
