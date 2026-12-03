import java.util.Arrays;
import java.util.Stack;

public class StockSpan {
    static int[] span(int[] price) {
        int n = price.length;
        int[] res = new int[n];
        Stack<Integer> st = new Stack<>();
        for (int i = 0; i < n; i++) {
            while (!st.isEmpty() && price[st.peek()] <= price[i]) st.pop();
            res[i] = st.isEmpty() ? i + 1 : i - st.peek();
            st.push(i);
        }
        return res;
    }

    public static void main(String[] args) {
        int[] prices = {100, 80, 60, 70, 60, 75, 85};
        System.out.println(Arrays.toString(span(prices)));
    }
}
