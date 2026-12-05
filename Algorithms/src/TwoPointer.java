import java.util.*;

public class TwoPointer {

    // Two Sum II - Input Array Is Sorted
    public int[] twoSum(int[] numbers, int target) {
        int i = 0;
        int j = numbers.length - 1;

        while (i < j) {
            if (numbers[i] + numbers[j] == target) {
                break;
            } else if (numbers[i] + numbers[j] > target) {
                j--;
            } else {
                i++;
            }
        }

        int[] ans = new int[2];
        ans[0] = i + 1;
        ans[1] = j + 1;
        return ans;
    }

    // Container With Most Water
    public int maxArea(int[] height) {
        int max = 0;
        int left = 0;
        int right = height.length - 1;
        while (left < right) {
            max = Math.max(max, Math.min(height[left], height[right]) * (right - left));
            if (height[left] < height[right]) {
                left++;
            } else {
                right--;
            }
        }

        return max;
    }

    // Sort Colors
    public void sortColors(int[] nums) {
        if (nums.length == 1) {
            return;
        }
        if (nums.length == 2) {
            int min = Math.min(nums[0], nums[1]);
            int max = Math.max(nums[0], nums[1]);
            nums[0] = min;
            nums[1] = max;
            return;
        }
        int i = 0;
        int j = 1;
        int k = nums.length - 1;

        while (j <= k) {
            sort(i, j, k, nums);
            if (nums[i] != 0 && nums[k] != 2) {
                j++;
            }
            if (nums[i] == 0) {
                i++;
            }
            if (nums[k] == 2) {
                k--;
            }
            if (i == j) {
                j++;
            }
        }
    }

    private void sort(int i, int j, int k, int[] nums) {
        if (i == j && j == k) {
            return;
        }
        if (i == j) {
            sort(i, k, nums);
            return;
        }
        if (j == k || i == k) {
            sort(i, j, nums);
            return;
        }

        int one = nums[i];
        int two = nums[j];
        int three = nums[k];

        int min = Math.min(one, Math.min(two, three));
        int max = Math.max(one, Math.max(two, three));

        nums[i] = min;
        nums[j] = one + two + three - min - max;
        nums[k] = max;
    }

    private void sort(int i, int j, int[] nums) {
        if (nums[i] > nums[j]) {
            int temp = nums[i];
            nums[i] = nums[j];
            nums[j] = temp;
        }
    }

    // 3Sum
    public List<List<Integer>> threeSum(int[] nums) {
        Arrays.sort(nums);
        List<List<Integer>> res = new ArrayList<>();

        int target = Integer.MIN_VALUE;
        for (int i = 0; i < nums.length; i++) {
            if (target == 0 - nums[i]) {
                continue;
            }
            target = 0 - nums[i];

            int left = i + 1;
            int right = nums.length - 1;

            while (left < right) {
                if (nums[left] + nums[right] == target) {
                    List<Integer> list = new ArrayList<>();
                    list.add(nums[left]);
                    list.add(nums[i]);
                    list.add(nums[right]);
                    res.add(list);
                    int leftCurr = left;
                    int rightCurr = right;
                    while (left < right && nums[left] == nums[leftCurr]) {
                        left++;
                    }

                    while (left < right && nums[right] == nums[rightCurr]) {
                        right--;
                    }
                } else if (nums[left] + nums[right] > target) {
                    right--;
                } else {
                    left++;
                }
            }
        }

        return res;
    }

}
