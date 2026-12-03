public class CircularTour {
    static int startingPoint(int[] petrol, int[] dist) {
        int n = petrol.length;
        // pumps between start and end act like a queue: add at the back, drop from the front
        int start = 0, end = 1;
        int surplus = petrol[0] - dist[0];
        while (end != start || surplus < 0) {
            while (surplus < 0 && start != end) {
                surplus -= petrol[start] - dist[start];
                start = (start + 1) % n;
                if (start == 0) return -1;
            }
            surplus += petrol[end] - dist[end];
            end = (end + 1) % n;
        }
        return start;
    }

    public static void main(String[] args) {
        int[] petrol = {4, 6, 7, 4};
        int[] dist   = {6, 5, 3, 5};
        System.out.println(startingPoint(petrol, dist));
        System.out.println(startingPoint(new int[]{1, 2}, new int[]{5, 5}));
    }
}
