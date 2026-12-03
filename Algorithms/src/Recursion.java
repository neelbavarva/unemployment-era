import java.util.*;

public class Recursion {

    // Fibonacci Number
    public int fib(int n) {
        if (n == 0 || n == 1) {
            return n;
        }
        return fib(n - 1) + fib(n - 2);
    }

    // Reverse String
    public void reverseString(char[] s) {
        reverseString(s, 0, s.length - 1);
    }

    private void reverseString(char[] s, int i, int j) {
        if (i >= j) return;
        char temp = s[i];
        s[i] = s[j];
        s[j] = temp;
        reverseString(s, i + 1, j - 1);
    }

    // Pow(x, n)
    public double myPow(double x, int n) {
        double temp = myPowHelper(x, Math.abs(n));
        return n < 0 ? (1 / temp) : temp;
    }

    private double myPowHelper(double x, int n) {
        if (n == 0) {
            return 1;
        }
        double myPowHelper = myPowHelper(x, n / 2);
        return n % 2 == 0 ? (myPowHelper * myPowHelper) : (x * myPowHelper * myPowHelper);
    }

    // K-th Symbol in Grammar
    public int kthGrammar(int n, int k) {
        if (n == 1) {
            return 0;
        }
        double currentElementsInRow = myPow(2, n - 1);
        if (k > currentElementsInRow / 2) {
            k = (int) (k - currentElementsInRow / 2);
            int currentElement = kthGrammar(n - 1, k);
            if (currentElement == 0) {
                return 1;
            } else {
                return 0;
            }
        }
        return kthGrammar(n - 1, k);
    }

    // Predict the Winner
    private int[][][] predictTheWinnerGlobal;

    public boolean predictTheWinner(int[] nums) {
        int total = 0;
        for (int index = 0; index < nums.length; index++) {
            total += nums[index];
        }

        predictTheWinnerGlobal = new int[nums.length][nums.length][2];
        for (int i = 0; i < predictTheWinnerGlobal.length; i++) {
            for (int j = 0; j < predictTheWinnerGlobal[0].length; j++) {
                for (int k = 0; k < predictTheWinnerGlobal[0][0].length; k++) {
                    predictTheWinnerGlobal[i][j][k] = -1;
                }
            }
        }

        return ((double) total / (double) 2) <= predictTheWinnerHelperMemoized(nums, 0, nums.length - 1, true);
    }

    private int predictTheWinnerHelper(int[] nums, int i, int j, boolean take) {
        if (i > j) {
            return 0;
        }

        if (take) {
            return Math.max(nums[i] + predictTheWinnerHelper(nums, i + 1, j, !take), nums[j] + predictTheWinnerHelper(nums, i, j - 1, !take));
        } else {
            return Math.min(predictTheWinnerHelper(nums, i + 1, j, !take), predictTheWinnerHelper(nums, i, j - 1, !take));
        }

    }

    private int predictTheWinnerHelperMemoized(int[] nums, int i, int j, boolean take) {
        if (i > j) {
            return 0;
        }

        if (take) {
            if (predictTheWinnerGlobal[i][j][1] != -1) {
                return predictTheWinnerGlobal[i][j][1];
            }
            return predictTheWinnerGlobal[i][j][1] = Math.max(nums[i] + predictTheWinnerHelperMemoized(nums, i + 1, j, !take), nums[j] + predictTheWinnerHelperMemoized(nums, i, j - 1, !take));
        } else {
            if (predictTheWinnerGlobal[i][j][0] != -1) {
                return predictTheWinnerGlobal[i][j][0];
            }
            return predictTheWinnerGlobal[i][j][0] = Math.min(predictTheWinnerHelperMemoized(nums, i + 1, j, !take), predictTheWinnerHelperMemoized(nums, i, j - 1, !take));
        }
    }

}
