import java.util.*;

public class ZeroSumSubarrays {
    static List<int[]> findAll(int[] a) {
        List<int[]> result = new ArrayList<>();
        Map<Integer, List<Integer>> map = new HashMap<>();
        map.computeIfAbsent(0, k -> new ArrayList<>()).add(-1);
        int sum = 0;
        for (int i = 0; i < a.length; i++) {
            sum += a[i];
            if (map.containsKey(sum))
                for (int start : map.get(sum)) result.add(new int[]{start + 1, i});
            map.computeIfAbsent(sum, k -> new ArrayList<>()).add(i);
        }
        return result;
    }

    public static void main(String[] args) {
        int[] a = {6, 3, -1, -3, 4, -2, 2, 4, 6, -12, -7};
        for (int[] r : findAll(a)) System.out.println("Subarray [" + r[0] + ".." + r[1] + "]");
    }
}
