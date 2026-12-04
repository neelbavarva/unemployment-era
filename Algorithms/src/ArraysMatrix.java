import java.util.*;

public class ArraysMatrix {

    // Best Time to Buy and Sell Stock
    public int maxProfit(int[] prices) {
        int ans = 0;
        int max = 0;
        for (int i = prices.length - 1; i >= 0; i--) {
            max = Math.max(max, prices[i]);
            ans = Math.max(max - prices[i], ans);
        }
        return ans;
    }

    // Majority Element
    public int majorityElement(int[] nums) {
        int count = 0;
        int element = 0;
        for (int i = 0; i < nums.length; i++) {
            if (count == 0) {
                element = nums[i];
            }

            if (element == nums[i]) {
                count++;
            } else {
                count--;
            }
        }
        return element;
    }

    // Rotate Array
    public void rotate(int[] nums, int k) {
        k = k % nums.length;
        reverse(0, nums.length - 1, nums);
        reverse(0, k - 1, nums);
        reverse(k, nums.length - 1, nums);
    }

    private void reverse(int i, int j, int nums[]) {
        while (i < j) {
            int temp = nums[i];
            nums[i] = nums[j];
            nums[j] = temp;
            i++;
            j--;
        }
    }

    private void reverse(int i, int j, StringBuilder sb) {
        while (i < j) {
            char temp = sb.charAt(i);
            sb.setCharAt(i, sb.charAt(j));
            sb.setCharAt(j, temp);
            i++;
            j--;
        }
    }

    private void reverse(int i, int j, char arr[]) {
        while (i < j) {
            char temp = arr[i];
            arr[i] = arr[j];
            arr[j] = temp;
            i++;
            j--;
        }
    }

    // Maximum Subarray
    public int maxSubArray(int[] nums) {
        int ans = Integer.MIN_VALUE / 2;
        int max = Integer.MIN_VALUE / 2;
        for (int i = 0; i < nums.length; i++) {
            max = Math.max(max + nums[i], nums[i]);
            ans = Math.max(ans, max);
        }
        return ans;
    }

    // Maximum Sum Circular Subarray
    public int maxSubarraySumCircular(int[] nums) {
        int max = Integer.MIN_VALUE / 2;
        int sum = Integer.MAX_VALUE / 2;
        int total = 0;
        for (int i = 0; i < nums.length; i++) {
            total += nums[i];
        }


        for (int i = 0; i < nums.length; i++) {
            sum = Math.min(nums[i], sum + nums[i]);
            if (sum != total) {
                max = Math.max(max, total - sum);
            }
        }
        return Math.max(max, maxSubArray(nums));
    }

    // Increasing Triplet Subsequence
    public boolean increasingTriplet(int[] nums) {
        int first = Integer.MAX_VALUE;
        int second = Integer.MAX_VALUE;

        for (int i = 0; i < nums.length; i++) {
            if (nums[i] <= first) {
                first = nums[i];
            } else if (nums[i] <= second) {
                second = nums[i];
            } else {
                return true;
            }
        }
        return false;
    }

    // Reverse Words in a String
    public String reverseWords(String s) {
        StringBuilder sb = new StringBuilder(s.trim()).reverse();
        int i = 0;
        int j = 0;

        while (j <= sb.length()) {
            if (j == sb.length() || sb.charAt(j) == ' ') {
                reverse(i, j - 1, sb);
                j++;
                while (j < sb.length() && sb.charAt(j) == ' ') {
                    sb.deleteCharAt(j);
                }
                i = j;
                if (j == sb.length()) {
                    break;
                }
            } else {
                j++;
            }
        }

        return sb.toString().trim();
    }

    // Spiral Matrix
    public List<Integer> spiralOrder(int[][] matrix) {
        List<Integer> list = new ArrayList<>();
        int counter = 1;

        return list;
    }
}
