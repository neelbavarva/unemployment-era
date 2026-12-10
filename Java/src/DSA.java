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
        ListNode dummy = new ListNode(0);
        ListNode curr = dummy;
        for (int i = 0; i < arr.length; i++) {
            curr.next = new ListNode(arr[i]);
            curr = curr.next;
        }
        return dummy.next;
    }

    // prints: 1 → 2 → 3 → null
    static void print(ListNode head) {
        ListNode curr = head;
        while (curr != null) {
            System.out.print(curr.val + " -> ");
            curr = curr.next;
        }
        System.out.print("null");
    }

    // returns the new head
    static ListNode insertAtHead(ListNode head, int val) {
        ListNode dummy = new ListNode(val);
        dummy.next = head;
        return dummy;
    }

    // returns the head (think: what if head is null?)
    static ListNode insertAtTail(ListNode head, int val) {
        ListNode dummy = new ListNode(0);
        dummy.next = head;
        ListNode curr = dummy;
        while (dummy.next != null) {
            dummy = dummy.next;
        }

        dummy.next = new ListNode(val);

        return curr.next;
    }

    // removes the first node with val, returns the head
    static ListNode delete(ListNode head, int val) {
        ListNode dummy = new ListNode(0);
        dummy.next = head;
        ListNode curr = dummy;
        while (dummy.next != null && dummy.next.val != val) {
            dummy = dummy.next;
        }

        if (dummy.next != null) {
            dummy.next = dummy.next.next;
        }

        return curr.next;
    }

    // call this from main to check your linked list code
    static void testLinkedList() {
        print(build(new int[]{1, 2, 3}));                         // 1 → 2 → 3 → null
        print(build(new int[]{}));                                // null

        print(insertAtHead(build(new int[]{1, 2, 3}), 0));    // 0 → 1 → 2 → 3 → null
        print(insertAtHead(null, 0));                   // 0 → null

        print(insertAtTail(build(new int[]{1, 2, 3}), 4));    // 1 → 2 → 3 → 4 → null
        print(insertAtTail(null, 4));                   // 4 → null

        print(delete(build(new int[]{1, 2, 3}), 2));          // 1 → 3 → null
        print(delete(build(new int[]{1, 2, 3}), 1));          // 2 → 3 → null
        print(delete(build(new int[]{1, 2, 3}), 3));          // 1 → 2 → null
        print(delete(build(new int[]{1, 2, 3}), 7));          // 1 → 2 → 3 → null  (not found, no crash)
        print(delete(null, 5));                         // null              (empty, no crash)
    }

    // ===== 9.3 Linked List Rewiring =====

    // reverse with prev / curr / nxt, returns the new head
    static ListNode reverseIterative(ListNode head) {
        // TODO
        return null;
    }

    // reverse with recursion, returns the new head
    static ListNode reverseRecursive(ListNode head) {
        // TODO
        return null;
    }

    // merge two sorted lists into one sorted list (rewire, don't create new nodes)
    static ListNode mergeSorted(ListNode a, ListNode b) {
        // TODO
        return null;
    }

    // call this from main to check 9.3
    static void testRewiring() {
        print(reverseIterative(build(new int[]{1, 2, 3})));                          // 3 -> 2 -> 1 -> null
        print(reverseIterative(build(new int[]{1})));                                // 1 -> null
        print(reverseIterative(null));                                               // null

        print(reverseRecursive(build(new int[]{1, 2, 3})));                          // 3 -> 2 -> 1 -> null
        print(reverseRecursive(build(new int[]{1})));                                // 1 -> null
        print(reverseRecursive(null));                                               // null

        print(mergeSorted(build(new int[]{1, 4, 6}), build(new int[]{2, 3, 7})));    // 1 -> 2 -> 3 -> 4 -> 6 -> 7 -> null
        print(mergeSorted(build(new int[]{1, 2}), build(new int[]{3, 4, 5})));      // 1 -> 2 -> 3 -> 4 -> 5 -> null
        print(mergeSorted(null, build(new int[]{1, 2})));                            // 1 -> 2 -> null
        print(mergeSorted(null, null));                                              // null
    }
}
