import java.util.*;

public class Tree {

    public class TreeNode {
        int val;
        TreeNode left;
        TreeNode right;

        TreeNode() {
        }

        TreeNode(int val) {
            this.val = val;
        }

        TreeNode(int val, TreeNode left, TreeNode right) {
            this.val = val;
            this.left = left;
            this.right = right;
        }
    }

    // Maximum Depth of Binary Tree
    public int maxDepth(TreeNode root) {
        if (root == null) {
            return 0;
        }
        return 1 + Math.max(maxDepth(root.left), maxDepth(root.right));
    }

    // Invert Binary Tree
    public TreeNode invertTree(TreeNode root) {
        if (root == null) {
            return root;
        }

        TreeNode temp = invertTree(root.right);
        root.right = invertTree(root.left);
        root.left = temp;
        return root;
    }

    // Same Tree
    public boolean isSameTree(TreeNode p, TreeNode q) {
        if (p == null || q == null) {
            return p == null && q == null ? true : false;
        }

        return p.val == q.val && isSameTree(p.left, q.left) && isSameTree(p.right, q.right);
    }

    // Symmetric Tree
    public boolean isSymmetric(TreeNode root) {
        return isSameTree(root.left, invertTree(root.right));
    }

    // Balanced Binary Tree
    private boolean isBalancedGlobal;

    public boolean isBalanced(TreeNode root) {
        isBalancedGlobal = true;
        isBalancedN(root, 0);
        return isBalancedGlobal;
    }

    private boolean isBalancedN2(TreeNode root) {
        if (root == null) {
            return true;
        }

        int leftDepth = maxDepth(root.left);
        int rightDepth = maxDepth(root.right);

        return Math.abs(leftDepth - rightDepth) <= 1 && isBalancedN2(root.left) && isBalancedN2(root.right);
    }

    private int isBalancedN(TreeNode root, int level) {
        if (root == null) {
            return level;
        }

        int left = isBalancedN(root.left, level + 1);
        int right = isBalancedN(root.right, level + 1);
        if (Math.abs(right - left) > 1) {
            isBalancedGlobal = false;
        }

        return Math.max(left, right);
    }

    // Minimum Depth of Binary Tree
    public int minDepth(TreeNode root) {
        if (root == null) {
            return 0;
        }
        if (root.left == null && root.right == null) {
            return 1;
        }

        if (root.left != null && root.right != null) {
            return 1 + Math.min(minDepth(root.left), minDepth(root.right));
        } else {
            if (root.left == null) {
                return 1 + minDepth(root.right);
            } else {
                return 1 + minDepth(root.left);
            }
        }
    }

    // Path Sum
    public boolean hasPathSum(TreeNode root, int targetSum) {
        if (root == null) {
            return false;
        }
        return hasPathSumHelper(root, targetSum);
    }

    private boolean hasPathSumHelper(TreeNode root, int targetSum) {
        if (root == null && targetSum == 0) {
            return true;
        }

        if (root == null) {
            return false;
        }

        if (root.left != null && root.right != null) {
            return hasPathSumHelper(root.left, targetSum - root.val)
                    || hasPathSumHelper(root.right, targetSum - root.val);
        } else {
            if (root.left == null) {
                return hasPathSumHelper(root.right, targetSum - root.val);
            } else {
                return hasPathSumHelper(root.left, targetSum - root.val);
            }
        }
    }

    // Subtree of Another Tree
    public boolean isSubtree(TreeNode root, TreeNode subRoot) {
        if (root == null) {
            return false;
        }

        if (root.val == subRoot.val && isSameTree(root, subRoot)) {
            return true;
        }

        return isSubtree(root.left, subRoot) || isSubtree(root.right, subRoot);
    }

    // Merge Two Binary Trees
    public TreeNode mergeTrees(TreeNode root1, TreeNode root2) {
        if (root1 == null && root2 == null) {
            return null;
        }

        TreeNode node = root1 == null ? new TreeNode(root2.val)
                : root2 == null ? new TreeNode(root1.val) : new TreeNode(root1.val + root2.val);

        node.left = mergeTrees(root1 != null ? root1.left : null, root2 != null ? root2.left : null);
        node.right = mergeTrees(root1 != null ? root1.right : null, root2 != null ? root2.right : null);

        return node;
    }

    // Binary Tree Tilt
    private int findTiltGlobal;

    public int findTilt(TreeNode root) {
        findTiltGlobal = 0;
        findTiltHelper(root);
        return findTiltGlobal;
    }

    private int findTiltHelper(TreeNode root) {
        if (root == null) {
            return 0;
        }

        int left = findTiltHelper(root.left);
        int right = findTiltHelper(root.right);
        findTiltGlobal += Math.abs(left - right);

        return root.val + left + right;
    }

    // Diameter of Binary Tree
    private int diameterOfBinaryTreeGlobal;

    public int diameterOfBinaryTree(TreeNode root) {
        diameterOfBinaryTreeGlobal = 0;
        diameterOfBinaryTreeHelper(root);
        return diameterOfBinaryTreeGlobal;
    }

    private int diameterOfBinaryTreeHelper(TreeNode root) {
        if (root == null) {
            return 0;
        }

        int left = diameterOfBinaryTreeHelper(root.left) + (root.left == null ? 0 : 1);
        int right = diameterOfBinaryTreeHelper(root.right) + (root.right == null ? 0 : 1);
        diameterOfBinaryTreeGlobal = Math.max(diameterOfBinaryTreeGlobal, left + right);

        return Math.max(left, right);
    }
}
