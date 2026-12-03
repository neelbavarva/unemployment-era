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
}
