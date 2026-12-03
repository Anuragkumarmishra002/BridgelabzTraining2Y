import java.util.HashSet;
import java.util.Set;

public class PairWithGivenSum {
    static boolean hasPair(int[] a, int target) {
        Set<Integer> seen = new HashSet<>();
        for (int x : a) {
            if (seen.contains(target - x)) return true;
            seen.add(x);
        }
        return false;
    }

    public static void main(String[] args) {
        int[] a = {8, 7, 2, 5, 3, 1};
        System.out.println(hasPair(a, 10));
        System.out.println(hasPair(a, 100));
    }
}
