public class LinkedLists {

    public class ListNode {
        int val;
        ListNode next;

        ListNode() {
        }

        ListNode(int val) {
            this.val = val;
        }

        ListNode(int val, ListNode next) {
            this.val = val;
            this.next = next;
        }
    }

    // Get Size
    public int getSize(ListNode head) {
        int count = 0;
        while (head != null) {
            count++;
            head = head.next;
        }
        return count;
    }

    // Reverse Linked List
    public ListNode reverseList(ListNode head) {
        ListNode prev = null;
        ListNode curr = head;
        ListNode next = null;

        while (curr != null) {
            next = curr.next;
            curr.next = prev;
            prev = curr;
            curr = next;
        }
        return prev;
    }

    // Merge Two Sorted Lists
    public ListNode mergeTwoLists(ListNode list1, ListNode list2) {
        ListNode dummyNode = new ListNode(Integer.MIN_VALUE);
        ListNode head = dummyNode;
        while (list1 != null || list2 != null) {
            if (list1 == null) {
                dummyNode.next = list2;
                list2 = list2.next;
            } else if (list2 == null) {
                dummyNode.next = list1;
                list1 = list1.next;
            } else if (list1.val < list2.val) {
                dummyNode.next = list1;
                list1 = list1.next;
            } else {
                dummyNode.next = list2;
                list2 = list2.next;
            }
            dummyNode = dummyNode.next;
        }
        return head.next;
    }

    // Middle of the Linked List
    public ListNode middleNode(ListNode head) {
        ListNode first = head;
        ListNode second = head;
        while (second != null && second.next != null) {
            first = first.next;
            second = second.next.next;
        }
        return first;
    }

    // Linked List Cycle
    public boolean hasCycle(ListNode head) {
        if (head == null || head.next == null) {
            return false;
        }
        ListNode first = head;
        ListNode second = head.next;

        while (second != null && second.next != null) {
            if (first == second) {
                return true;
            }
            first = first.next;
            second = second.next.next;
        }

        return false;
    }

    // Palindrome Linked List
    public boolean isPalindrome(ListNode head) {
        ListNode curr1 = head;
        ListNode curr2 = reverseList(middleNode(head));
        while (curr1 != null && curr2 != null) {
            if (curr1.val != curr2.val) {
                return false;
            }
            curr1 = curr1.next;
            curr2 = curr2.next;
        }
        return true;
    }

    // Remove Nth Node From End of List
    public ListNode removeNthFromEnd(ListNode head, int n) {
        int nthNode = getSize(head) - n;
        ListNode curr = new ListNode(0);
        ListNode returnNode = curr;
        curr.next = head;
        while (nthNode-- > 0) {
            curr = curr.next;
        }
        curr.next = curr.next.next;
        return returnNode.next;
    }

    // Linked List Cycle II
    public ListNode detectCycle(ListNode head) {
        ListNode prev = new ListNode(Integer.MAX_VALUE);
        prev.next = head;
        while (head != null && head.val != Integer.MAX_VALUE) {
            prev.val = Integer.MAX_VALUE;
            prev = head;
            head = head.next;
        }
        return head;
    }

}
