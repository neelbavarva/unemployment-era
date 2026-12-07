import java.util.*;

public class Tree {

    class Node {
        int data;
        Node left, right;

        Node(int val) {
            this.data = val;
            this.left = null;
            this.right = null;
        }
    }

    static class Pair {
        int x, y, z, w;

        Pair(int x, int y) {
            this.x = x;
            this.y = y;
        }

        Pair(int x, int y, int z) {
            this.x = x;
            this.y = y;
            this.z = z;
        }

        Pair(int x, int y, int z, int w) {
            this.x = x;
            this.y = y;
            this.z = z;
            this.w = w;
        }
    }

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

    private boolean isBalancedIterative(TreeNode root) {
        boolean res = true;
        ArrayDeque<TreeNode> stack = new ArrayDeque<>();


        return res;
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

    // Binary Tree Inorder Traversal (iterative)
    public List<Integer> inorderTraversal(TreeNode root) {
        ArrayDeque<TreeNode> stack = new ArrayDeque<>();
        List<Integer> list = new ArrayList<>();
        if (root == null) {
            return list;
        }

        stack.push(root);
        while (!stack.isEmpty()) {
            TreeNode curr = stack.peek();
            if (curr.left != null) {
                stack.push(curr.left);
            } else {
                stack.pop();
                list.add(curr.val);
                while (!stack.isEmpty() && curr.right == null) {
                    curr = stack.pop();
                    list.add(curr.val);
                }
                if (curr.right != null) {
                    stack.push(curr.right);
                }
            }

        }

        return list;
    }

    // Binary Tree Level Order Traversal
    public List<List<Integer>> levelOrder(TreeNode root) {
        List<List<Integer>> res = new ArrayList<>();
        if (root == null) {
            return res;
        }

        Queue<TreeNode> queue = new ArrayDeque<>();
        queue.add(root);

        while (!queue.isEmpty()) {
            List<Integer> list = new ArrayList<>();
            Queue<TreeNode> levelElements = new ArrayDeque<>();
            while (!queue.isEmpty()) {
                TreeNode curr = queue.remove();
                list.add(curr.val);
                if (curr.left != null) {
                    levelElements.add(curr.left);
                }
                if (curr.right != null) {
                    levelElements.add(curr.right);
                }
            }
            queue.addAll(levelElements);
            res.add(list);
        }

        return res;
    }

    // Binary Tree Zigzag Level Order Traversal
    public List<List<Integer>> zigzagLevelOrder(TreeNode root) {
        List<List<Integer>> res = new ArrayList<>();
        if (root == null) {
            return res;
        }

        boolean left = true;
        Stack<TreeNode> stack = new Stack<>();
        stack.add(root);
        while (!stack.isEmpty()) {
            int size = stack.size();
            List<TreeNode> levelElements = new ArrayList<>();
            List<Integer> levelElementsValue = new ArrayList<>();
            for (int i = 0; i < size; i++) {
                levelElements.add(stack.peek());
                levelElementsValue.add(stack.pop().val);
            }

            res.add(levelElementsValue);

            if (!left) {
                for (int i = 0; i < size; i++) {
                    if (levelElements.get(i).right != null) {
                        stack.push(levelElements.get(i).right);
                    }

                    if (levelElements.get(i).left != null) {
                        stack.push(levelElements.get(i).left);
                    }
                }
                left = true;
            } else {
                for (int i = 0; i < size; i++) {
                    if (levelElements.get(i).left != null) {
                        stack.push(levelElements.get(i).left);
                    }

                    if (levelElements.get(i).right != null) {
                        stack.push(levelElements.get(i).right);
                    }

                }
                left = false;
            }
        }

        return res;
    }

    // Binary Tree Right Side View
    public List<Integer> rightSideView(TreeNode root) {
        Map<Integer, TreeNode> map = new TreeMap<>();
        List<Integer> list = new ArrayList<>();
        rightSideViewHelper(root, map, 0);
        for (var e : map.entrySet()) {
            list.add(e.getValue().val);
        }
        return list;
    }

    private void rightSideViewHelper(TreeNode root, Map<Integer, TreeNode> map, int level) {
        if (root == null) {
            return;
        }

        map.put(level, root);
        rightSideViewHelper(root.left, map, level + 1);
        rightSideViewHelper(root.right, map, level + 1);
    }

    // Top View of Binary Tree
    public ArrayList<Integer> topView(Node root) {
        TreeMap<Integer, Pair> map = new TreeMap<>();
        ArrayList<Integer> list = new ArrayList<>();
        topView(root, map, 0, 0);
        for (var e : map.entrySet()) {
            list.add(e.getValue().x);
        }
        return list;
    }

    private void topView(Node root, TreeMap<Integer, Pair> map, int level, int height) {
        if (root == null) {
            return;
        }

        if (!map.containsKey(level)) {
            map.put(level, new Pair(root.data, height));
        } else {
            if (map.get(level).y > height) {
                map.put(level, new Pair(root.data, height));
            }
        }
        topView(root.left, map, level - 1, height + 1);
        topView(root.right, map, level + 1, height + 1);
    }
}
