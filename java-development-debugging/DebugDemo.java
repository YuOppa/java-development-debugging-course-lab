public class DebugDemo {
    public static void main(String[] args) {
        int total = sumUpTo(10);
        System.out.println("The sum is: " + total);
    }

    public static int sumUpTo(int n) {
        int sum = 0;
        for (int i = 1; i <= n; i++) {
            sum = sum + i;
        }
        return sum;
    }
}
