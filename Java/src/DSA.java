import java.util.*;

public class DSA {
    public void main(String[] args) {
        ArrayDeque<Integer> arrayDeque = new ArrayDeque<>();
        Deque<Integer> stack = new ArrayDeque<>();   // stack → declare as Deque
        Queue<Integer> queue = new ArrayDeque<>();   // queue → declare as Queue (only queue methods show up)

        arrayDeque.push(1);
        arrayDeque.offer(2);

        queue.offer(0);
        stack.push(0);

        Map<Integer, List<Integer>> graph = new HashMap<>();
        graph.computeIfAbsent(0, k -> new ArrayList<>()).add(1);   // grouping / adjacency list
    }

    static class ListNode {
        int val;
        ListNode next;

        ListNode(int val) {
            this.val = val;
        }
    }

    // {1,2,3} → 1 → 2 → 3 → null, return head
    static ListNode build(int[] arr) {
        // TODO
        return null;
    }

    // prints: 1 → 2 → 3 → null
    static void print(ListNode head) {
        // TODO
    }

    // returns the new head
    static ListNode insertAtHead(ListNode head, int val) {
        // TODO
        return null;
    }

    // returns the head (think: what if head is null?)
    static ListNode insertAtTail(ListNode head, int val) {
        // TODO
        return null;
    }

    // removes the first node with val, returns the head
    static ListNode delete(ListNode head, int val) {
        // TODO
        return null;
    }

    // call this from main to check your linked list code
    static void testLinkedList() {
        print(build(new int[]{1, 2, 3}));                     // 1 → 2 → 3 → null
        print(build(new int[]{}));                            // null

        print(insertAtHead(build(new int[]{1, 2, 3}), 0));    // 0 → 1 → 2 → 3 → null
        print(insertAtHead(null, 0));                         // 0 → null

        print(insertAtTail(build(new int[]{1, 2, 3}), 4));    // 1 → 2 → 3 → 4 → null
        print(insertAtTail(null, 4));                         // 4 → null

        print(delete(build(new int[]{1, 2, 3}), 2));          // 1 → 3 → null
        print(delete(build(new int[]{1, 2, 3}), 1));          // 2 → 3 → null
        print(delete(build(new int[]{1, 2, 3}), 3));          // 1 → 2 → null
        print(delete(build(new int[]{1, 2, 3}), 7));          // 1 → 2 → 3 → null  (not found, no crash)
        print(delete(null, 5));                               // null              (empty, no crash)
    }
}
