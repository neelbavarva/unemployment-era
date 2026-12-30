import java.util.*;

public class Greedy {

    // Assign Cookies
    public int findContentChildren(int[] g, int[] s) {
        Arrays.sort(g);
        Arrays.sort(s);
        int i = 0;
        int j = 0;
        int count = 0;
        while (i < g.length && j < s.length) {
            if (g[i] <= s[j]) {
                count++;
                i++;
                j++;
            } else {
                j++;
            }
        }

        return count;
    }

    // Lemonade Change
    public boolean lemonadeChange(int[] bills) {
        return true;
    }

    // Best Time to Buy and Sell Stock II
    public int maxProfit(int[] prices) {
        int count = 0;
        for (int i = 0; i < prices.length - 1; i++) {
            count += Math.max(prices[i + 1] - prices[i], 0);
        }
        return count;
    }

    // Jump Game
    public boolean canJump(int[] nums) {
        int i = 0;
        int fuel = nums[0];
        if (nums.length == 1) {
            return true;
        }
        while (fuel > 0) {
            if (i >= nums.length - 1) {
                return true;
            }
            fuel = Math.max(fuel - 1, nums[i++]);
        }
        return false;
    }

}
