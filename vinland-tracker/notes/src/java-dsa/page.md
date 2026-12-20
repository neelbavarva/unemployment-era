<content>
<callout icon="🧩" color="gray_bg">
<b>Java for DSA</b>: writing DSA code in Java without fighting the language. Every section: ⚡ <b>TL;DR</b> → 🧒 simple version → diagram → 🔍 step by step → 🧪 <b>step-throughs</b> (real Java, traced line by line, nodes drawn with their #id) → ⚠️ <b>Gotchas</b> → 🎤 pattern to remember
</callout>

<table-of-contents color="gray" />

---

## 9.1 · Java DSA Toolkit

<callout icon="💡" color="blue_bg">
<b>TL;DR</b> → stack & queue → <b>ArrayDeque</b> · "always give me the smallest / largest" → <b>PriorityQueue</b> · counting → <b>getOrDefault</b> / <b>merge</b> · grouping into lists → <b>computeIfAbsent</b>
</callout>

### ArrayDeque: one class, two ends

<image source="notion-file-block://43235d09-e1ea-811e-9443-ffbdc4ffcaec/fcc36935-c289-4c62-90fe-6f3ba991b66a?space_id=87eebb4e-e9da-41ee-8abb-fc9e15040afc&name=d-arraydeque-ends.svg">
Stack uses only the head · queue adds at the tail, removes from the head
</image>

```java
Deque<Integer> stack = new ArrayDeque<>();  // stack → declare as Deque
Queue<Integer> q     = new ArrayDeque<>();  // queue → declare as Queue (q.push() won't compile)
```

| Job | Stack | Queue | End | On empty |
| --- | --- | --- | --- | --- |
| add | <code>push(x)</code> = <code>addFirst</code> | <code>offer(x)</code> = <code>offerLast</code> | head / <b>tail</b> | — |
| remove | <code>pop()</code> | <code>poll()</code> | head | <code>pop</code> → <b>NoSuchElementException</b> · <code>poll</code> → <b>null</b> |
| look | <code>peek()</code> | <code>peek()</code> | head | <b>null</b> |

- Inside → circular array, <code>head</code> / <code>tail</code> are indexes that wrap → every op <b>O(1)</b>
- ArrayDeque implements <code>Deque</code> (which extends <code>Queue</code>) → stack and queue are two <b>ways of using</b> the same object
- Not <code>Stack</code> (old, <code>synchronized</code>, extends <code>Vector</code>) · not <code>LinkedList</code> (node per element, cache-unfriendly)

### PriorityQueue: smallest out first

<image source="notion-file-block://43235d09-e1ea-8175-86ac-fbed23eb008e/2f0ca11b-e618-4cc6-b3a6-22ca1af28693?space_id=87eebb4e-e9da-41ee-8abb-fc9e15040afc&name=d-pq-min-heap.svg">
Binary heap: only the root is guaranteed smallest · stored as an array
</image>

| Op | Cost |
| --- | --- |
| <code>offer</code> / <code>poll</code> | O(log n) → bubble up / sink down |
| <code>peek</code> | O(1) → reads <code>[0]</code> |
| <code>contains</code> / <code>remove(x)</code> | O(n) |

```java
new PriorityQueue<>();                                        // min-heap (default)
new PriorityQueue<>((a, b) -> Integer.compare(b, a));         // max-heap
new PriorityQueue<>(Collections.reverseOrder());              // max-heap

// int[] {priority, id} → compare only [0], [1] rides along
new PriorityQueue<int[]>((a, b) -> Integer.compare(a[0], b[0]));

// tie-break: [0] ascending, then [1] descending
new PriorityQueue<int[]>((a, b) -> a[0] != b[0] ? Integer.compare(a[0], b[0])
                                                : Integer.compare(b[1], a[1]));
new PriorityQueue<int[]>(Comparator.comparingInt(a -> a[0]));
```

- Comparator answers "does <code>a</code> come first?" → <b>negative</b> = <code>a</code> first
- <code>compare(a, b)</code> / <code>a - b</code> → <b>ascending</b> · <code>compare(b, a)</code> / <code>b - a</code> → <b>descending</b> (max-heap)
- Common <code>int[]</code> shapes → <code>{dist, node}</code> · <code>{value, row, col}</code> · <code>{start, end}</code> · <code>{count, num}</code>

### Map helpers

<image source="notion-file-block://43235d09-e1ea-81e9-ad75-ce4bd2bee2ca/5bf03e1e-1aff-4814-a7c7-4a9dbcf769e1?space_id=87eebb4e-e9da-41ee-8abb-fc9e15040afc&name=d-getordefault-vs-computeifabsent.svg">
getOrDefault never writes to the map → a default list is lost · computeIfAbsent stores it first
</image>

| Value | Use | Code |
| --- | --- | --- |
| count / sum | <code>getOrDefault</code>  • <code>put</code> | <code>map.put(c, map.getOrDefault(c, 0) + 1)</code> |
| count, shorter | <code>merge</code> | <code>map.merge(c, 1, Integer::sum)</code> |
| list / set | <code>computeIfAbsent</code> | <code>map.computeIfAbsent(k, x -> new ArrayList<>()).add(v)</code> |
| just read | <code>getOrDefault</code> | <code>int n = map.getOrDefault(k, 0)</code> |

### 🧪 Step through it: 6 programs

ArrayDeque as a stack and as a queue, the push+offer mix-up, a PriorityQueue of <code>int[]</code> plus a max-heap, counting with getOrDefault / merge, and computeIfAbsent vs the getOrDefault-list trap.

<embed source="notion-file-block://43635d09-e1ea-817a-bcc4-f7e11c1534eb/27670735-f0f1-4e9b-9baa-846e2ebb8f8e?space_id=87eebb4e-e9da-41ee-8abb-fc9e15040afc&name=d91-toolkit-steppers.html">
9.1 Java DSA Toolkit: 6 step-throughs
</embed>

<callout icon="⚠️" color="yellow_bg">
<b>Gotchas</b>

- <code>push(1); push(2); offer(3)</code> → <code>[2, 1, 3]</code> → pick one style per deque
- ArrayDeque / PriorityQueue → <b>no nulls</b> (<code>offer(null)</code> → NPE) because <code>poll()</code> returns null to mean <b>empty</b>
- <code>(a, b) -> a - b</code> can <b>overflow</b> → use <code>Integer.compare</code>
- Printing / iterating a PQ is <b>not sorted</b> → <code>poll()</code> one by one
- Equal keys come out in <b>any order</b> (heap isn't stable) → add a tie-break
- Changing an object already inside a PQ doesn't re-heapify → remove, change, re-add
- <code>getOrDefault(k, new ArrayList<>()).add(v)</code> → change lost · <code>int n = map.get(k)</code> on a missing key → NPE
</callout>

---

## 9.2 · Linked List Basics

<callout icon="💡" color="blue_bg">
<b>TL;DR</b> → a list is just <code>head</code> + nodes with one arrow each · <code>curr = curr.next</code> <b>moves your finger</b> · <code>curr.next = x</code> <b>rewires</b> · a <b>dummy</b> node in front removes every "what if it's the first node / empty list" special case
</callout>

```java
static class ListNode {
    int val;
    ListNode next;                 // null = end of list
    ListNode(int val) { this.val = val; }
}
```

| Operation | <code>curr</code> stops | Loop condition | Cost |
| --- | --- | --- | --- |
| visit all (print, count) | past the end (<code>null</code>) | <code>curr != null</code> | O(n) |
| insert at head | no walk | — | <b>O(1)</b> |
| insert at tail | <b>on</b> the last node | <code>curr.next != null</code> | O(n) · O(1) with a tail pointer |
| insert after X | <b>on</b> X | <code>curr.val != X</code> | O(n) |
| delete X | <b>one before</b> X | <code>curr.next != null && curr.next.val != X</code> | O(n) |

<image source="notion-file-block://43235d09-e1ea-81c8-88bb-fa4af5f449e9/e38687a4-cd6d-4d4e-90dd-4510285fea4b?space_id=87eebb4e-e9da-41ee-8abb-fc9e15040afc&name=d-linked-list-insert-order.svg">
Insert: grab the rest first ([node.next](http://node.next) = [curr.next](http://curr.next)), then hook in ([curr.next](http://curr.next) = node)
</image>

### The dummy node pattern

```java
ListNode dummy = new ListNode(0);   // fake node in front → NEVER moves
dummy.next = head;
ListNode curr = dummy;              // the walker
// ... walk / rewire with curr ...
return dummy.next;                  // always the real first node, even if it was deleted
```

- Works for empty lists and for changing the first node → no <code>if (head == null)</code> branches
- Any method that can change the first node must <b>return</b> the head → <code>head = delete(head, 2)</code>

### 🧪 Step through it: 6 programs

Each list variable is drawn as its real chain of nodes. The small <b>#id</b> under a value is the node's identity, so you can see when <code>curr</code>, <code>tail</code> and <code>head</code> point at the <b>same</b> node. The programs: build with dummy + tail, print with a moving finger, insert at head, insert after a value, delete the first node using a dummy, and the null-check-order NPE.

<embed source="notion-file-block://43635d09-e1ea-817c-a989-e05e69ebe73f/6efb6fd4-fdc1-419a-8e2b-170e9735f5a8?space_id=87eebb4e-e9da-41ee-8abb-fc9e15040afc&name=d92-linked-list-steppers.html">
9.2 Linked List Basics: 6 step-throughs
</embed>

<callout icon="⚠️" color="yellow_bg">
<b>Gotchas</b> (all hit while writing this)

- <code>print</code> loop without <code>curr = curr.next</code> → <b>infinite loop</b>
- Reading <code>.val</code> before checking <code>!= null</code> → NPE on empty list / value not found → check <code>curr.next != null</code> <b>first</b> (<code>&&</code> stops early)
- Flipped condition (<code>==</code> vs <code>!=</code>) → deletes the wrong node → say the loop out loud: "keep walking <b>while</b> …"
- <code>return head</code> after deleting the first node → returns the removed node → <code>return dummy.next</code>
- Naming: <code>dummy</code> = fixed, <code>curr</code> = walker. Swapping them is how the front of the list gets lost
</callout>

---

## 9.3 · Linked List Rewiring

<callout icon="⚡" color="blue_bg">
<b>TL;DR</b>: Rewiring means changing <code>.next</code> arrows, not values. Rule #1: <b>save the rest before you break an arrow.</b> Reverse = 3 pointers (<code>prev</code>, <code>curr</code>, <code>nxt</code>). Merge/remove = <b>dummy + tail</b>.
</callout>

### 🧒 Simple version

Picture people in a line, each pointing at the person ahead. To reverse the line, you walk along and tell each person "turn round and point at whoever is behind you". The catch: once someone turns round, you can no longer see who they were pointing at. So <b>before</b> they turn, you note down the next person (<code>nxt</code>). That's the whole trick.

<image source="notion-file-block://43635d09-e1ea-81b2-94a4-ec6f30338202/81ab4f86-8132-4e1c-8931-6c39c0340abf?space_id=87eebb4e-e9da-41ee-8abb-fc9e15040afc&name=d-ll-rewiring.svg">
9.3 reverse in place and merge
</image>

### 🔍 Step by step

<b>Reverse (iterative), 4 moves per loop, always in this order:</b>

1. <code>ListNode nxt = curr.next;</code> save the rest
2. <code>curr.next = prev;</code> flip the arrow
3. <code>prev = curr;</code> slide prev
4. <code>curr = nxt;</code> slide curr

When <code>curr</code> becomes <code>null</code>, <code>prev</code> is the new head. O(n) time, O(1) space.

<b>Reverse (recursive):</b> trust that <code>reverse(head.next)</code> reverses the rest and returns the new head. Then <code>head.next.next = head</code> (my old next points back at me) and <code>head.next = null</code> (I'm the new tail). O(n) stack space.

<b>Merge two sorted lists:</b> <code>dummy</code> + <code>tail</code>. While both are non-null, hook the smaller front onto <code>tail.next</code>, advance that list, advance <code>tail</code>. At the end, <code>tail.next = (a != null) ? a : b</code> glues the leftover in one go.

<b>Remove every match:</b> <code>curr</code> starts at <code>dummy</code>, look at <code>curr.next</code>. If it matches, skip it (<code>curr.next = curr.next.next</code>) and <b>don't move</b>. Only move when you keep.

| Task | Pointers | Return |
| --- | --- | --- |
| Reverse | prev, curr, nxt | <code>prev</code> |
| Merge | dummy, tail | <code>dummy.next</code> |
| Remove all | dummy, curr | <code>dummy.next</code> |

### 🧪 Step through it: 5 programs

Iterative reverse, recursive reverse (watch the call depth go 1 → 2 → 3 and back), the "forgot to save next" bug, merge with a dummy, and remove-all. Watch the <b>#id</b> labels: the nodes never change, only the arrows do.

<embed source="notion-file-block://43635d09-e1ea-8140-8663-ce5192299395/9e449f28-cf94-48dc-a616-10cd2dde8c47?space_id=87eebb4e-e9da-41ee-8abb-fc9e15040afc&name=d93-rewiring-steppers.html">
9.3 Linked List Rewiring: 5 step-throughs
</embed>

<callout icon="⚠️" color="yellow_bg">
<b>Gotchas</b>

- Flipping <code>curr.next</code> before saving it loses the rest of the list (program 3 prints <code>1 null</code>).
- Returning <code>head</code> after reversing: the old head is now the <b>tail</b>. Return <code>prev</code>.
- Recursive reverse without <code>head.next = null</code> leaves a 2-node cycle between the first two nodes.
- In remove-all, moving <code>curr</code> after a delete skips a node when two matches are adjacent (<code>7 → 7</code>).
- Return <code>dummy.next</code>, never <code>head</code>: head may have been removed or moved.
</callout>

<callout icon="🎤" color="purple_bg">
<b>Pattern to remember</b>: "Change arrows, not values. Save next, flip, slide, slide. If the head can change, put a dummy in front and return <code>dummy.next</code>." Used in: Reverse List, Reverse in k-groups, Merge Two Sorted Lists, Remove Elements, Partition List, Reorder List.
</callout>

---

## 9.4 · Fast & Slow Pointers

<callout icon="⚡" color="blue_bg">
<b>TL;DR</b>: Two pointers start at <code>head</code>. <code>slow</code> moves 1 step and <code>fast</code> moves 2. The loop guard is always <code>while (fast != null && fast.next != null)</code>. When it stops, <code>slow</code> is the <b>middle</b>. If <code>slow == fast</code> at any point, there's a <b>cycle</b>.
</callout>

### 🧒 Simple version

A tortoise and a hare on a track. On a straight road, by the time the hare reaches the end, the tortoise has gone exactly half as far, so it's standing in the <b>middle</b>. On a circular track, the hare keeps lapping and must eventually <b>bump into</b> the tortoise from behind. Bumping into it means there's a loop.

<image source="notion-file-block://43635d09-e1ea-816e-b6fb-cf92470f353b/f2876afa-dd87-409f-824a-1c5b8dc0cffc?space_id=87eebb4e-e9da-41ee-8abb-fc9e15040afc&name=d-fast-slow.svg">
9.4 fast and slow pointers
</image>

### 🔍 Step by step

<b>Middle of the list</b>

1. <code>slow = head, fast = head</code>
2. While <code>fast != null && fast.next != null</code>: <code>slow = slow.next; fast = fast.next.next;</code>
3. <code>slow</code> is the middle. Odd length (1..5) → 3. Even length (1..4) → <b>second</b> middle, 3.
4. Want the <b>first</b> middle for an even list (needed to split a list in half)? Start <code>fast = head.next</code>.

<b>Detect a cycle</b>: same loop, plus <code>if (slow == fast) return true;</code> after moving. If the loop exits normally, fast hit null, so there's no cycle. Compare with <code>==</code> (same node), never <code>.val</code>.

<b>Find where the cycle starts</b> (Floyd):

1. Phase 1: move until <code>slow == fast</code> (they meet somewhere inside the loop).
2. Phase 2: put <code>p = head</code>. Move <code>p</code> and <code>slow</code> <b>1 step each</b> until <code>p == slow</code>. That node is the start.
3. Why it works: the distance from head to the start equals the distance from the meeting point to the start (going round the loop).

| Question | Loop | Answer |
| --- | --- | --- |
| Middle | until fast can't jump | <code>slow</code> |
| Cycle? | until fast can't jump, or meet | <code>slow == fast</code> |
| Cycle start | meet, then p from head, both +1 | <code>p</code> |

### 🧪 Step through it: 6 programs

Middle of an odd list, middle of an even list (both variants), detect a cycle, no cycle, find the cycle start, and the NPE from a half-written loop guard. A list with a loop shows a green <b>back to #id</b> tag at the end of its chain.

<embed source="notion-file-block://43635d09-e1ea-810f-b49d-d7b9a6928b96/ec1a78c2-397a-4f27-b971-dc0045255179?space_id=87eebb4e-e9da-41ee-8abb-fc9e15040afc&name=d94-fast-slow-steppers.html">
9.4 Fast & Slow Pointers: 6 step-throughs
</embed>

<callout icon="⚠️" color="yellow_bg">
<b>Gotchas</b>

- <code>while (fast.next != null)</code> alone → NPE when <code>fast</code> itself becomes null on an even-length list. Check <code>fast != null</code> <b>first</b>.
- Checking <code>slow == fast</code> <b>before</b> moving: they both start at head, so it's true straight away. Move first, then compare.
- <code>slow.val == fast.val</code> is wrong for cycles: two different nodes can have the same value.
- Even length: the default loop gives the second middle. Know which one the problem wants.
- In phase 2 of Floyd, both pointers move <b>1</b> step, not 1 and 2.
</callout>

<callout icon="🎤" color="purple_bg">
<b>Pattern to remember</b>: "slow +1, fast +2, guard <code>fast != null && fast.next != null</code>. Middle = where slow stops. Cycle = they meet. Cycle start = reset one to head, both +1." O(n) time, O(1) space, which beats a HashSet of visited nodes. Used in: Middle of the Linked List, Linked List Cycle I and II, Palindrome Linked List (middle + reverse second half), Reorder List, Happy Number, Find the Duplicate Number.
</callout>

---

## 9.5 · Tree Basics

<callout icon="⚡" color="blue_bg">
<b>TL;DR</b>: A <code>TreeNode</code> is a list node with <b>two</b> arrows, <code>left</code> and <code>right</code>. Build one from a LeetCode array with a <b>queue</b>. The three DFS orders differ only in <b>where</b> you visit the node: pre = before the children, in = between them, post = after them. Every recursive method starts with <code>if (node == null) return …;</code>
</callout>

### 🧒 Simple version

Think of a family tree printed upside down: one boss at the top (<code>root</code>), each person has at most two people under them. The bottom people (leaves) have nobody under them, so both their arrows are <code>null</code>. To "visit everyone", you go down the left side first, then the right. The only question is <b>when you write down the current person's name</b>: on the way down (pre), when you come back from the left (in), or after both sides are done (post).

<image source="notion-file-block://43635d09-e1ea-8115-8428-f7b4f1f60c0d/8ea45c33-ffb2-4518-bdca-e0797d87adef?space_id=87eebb4e-e9da-41ee-8abb-fc9e15040afc&name=d-tree-basics.svg">
9.5 tree basics and the three DFS orders
</image>

### 🔍 Step by step

```java
class TreeNode {
    int val; TreeNode left, right;
    TreeNode(int val) { this.val = val; }
}
```

<b>Build from a level-order array</b> like <code>[1, 2, 3, null, 4, 5]</code>:

1. Use <code>Integer[]</code>, not <code>int[]</code>, so it can hold <code>null</code>.
2. Make the root from <code>a[0]</code> and put it in a queue. <code>i = 1</code>.
3. Loop: <code>poll</code> a parent. <code>a[i]</code> becomes its left child (if not null, also <code>offer</code> it). <code>i++</code>. <code>a[i]</code> becomes its right child (same rule). <code>i++</code>.
4. A <code>null</code> means "no child here", and nothing gets queued for it.

<b>The three orders</b> (same skeleton, move one line):

```java
void dfs(TreeNode node) {
    if (node == null) return;   // base case, ALWAYS first
    // pre:  visit here
    dfs(node.left);
    // in:   visit here
    dfs(node.right);
    // post: visit here
}
```

| Order | Sequence | Output for the picture | Use it for |
| --- | --- | --- | --- |
| Pre | node, L, R | 1 2 4 5 3 | copy / serialize a tree |
| In | L, node, R | 4 2 5 1 3 | BST → sorted |
| Post | L, R, node | 4 5 2 3 1 | height, size, delete (needs children first) |

### 🧪 Step through it: 6 programs

Build by hand, build from a level-order array (watch the queue hand out parents), preorder, inorder, postorder, and the missing-base-case NPE. Trees are drawn level by level; the <b>call depth</b> in the step header shows how deep the recursion is.

<embed source="notion-file-block://43635d09-e1ea-81c8-a12a-cc0ef3422ae4/376532c2-8e45-418e-b47d-c00b52a5db94?space_id=87eebb4e-e9da-41ee-8abb-fc9e15040afc&name=d95-tree-basics-steppers.html">
9.5 Tree Basics: 6 step-throughs
</embed>

<callout icon="⚠️" color="yellow_bg">
<b>Gotchas</b>

- Forgetting <code>if (node == null) return</code> → NPE on a leaf's empty child. It's the first line of <b>every</b> recursive tree method.
- <code>int[] a = {1, null}</code> doesn't compile. Use <code>Integer[]</code>, and check <code>a[i] != null</code> before unboxing.
- In the builder, check <code>i &lt; a.length</code> before reading the right child; the array may end after a left child.
- Pass the result list down as a parameter (or use a field). Creating a <code>new ArrayList</code> inside the recursive call loses everything.
- "Inorder = sorted" is true only for a <b>BST</b>, not for any binary tree.
</callout>

<callout icon="🎤" color="purple_bg">
<b>Pattern to remember</b>: "Base case first, then trust the recursion on left and right." Choose the order by asking <i>when does this node need its answer?</i> Before the children → pre. Needs the children's results → post. Sorted BST walk → in. Used in: Max Depth, Same Tree, Invert Tree, Symmetric Tree, Path Sum, Diameter, Serialize/Deserialize.
</callout>

---

## 9.6 · Tree Traversals II

<callout icon="⚡" color="blue_bg">
<b>TL;DR</b>: <b>Level order</b> = BFS with a <code>Queue</code>. Freeze <code>int size = q.size()</code> at the start of each level, poll exactly that many. <b>Height</b> = <code>1 + max(left, right)</code> (postorder). <b>Iterative inorder</b> = dive left pushing onto a <code>Deque</code>, pop + visit, turn right.
</callout>

### 🧒 Simple version

<b>Level order</b> is like a school photo taken row by row. Before photographing a row, you count how many kids are standing in it (<code>size</code>). You call exactly that many forward. Each kid who comes forward sends their own kids to the back of the line, and those kids will be the <b>next</b> row.

<b>Iterative inorder</b> is walking down a staircase on the left, leaving a sticky note (<code>push</code>) on every step. At the bottom you walk back up one note at a time (<code>pop</code>), visit that step, and then try the right-hand staircase from there.

<image source="notion-file-block://43735d09-e1ea-81d6-b2be-f497e8e2f3e1/7d96db29-ba14-4ec4-bea8-9899cf9f3ccd?space_id=87eebb4e-e9da-41ee-8abb-fc9e15040afc&name=d-tree-traversals2.svg">
9.6 level order and iterative inorder
</image>

### 🔍 Step by step

<b>Level order (returns rows):</b>

```java
Queue<TreeNode> q = new ArrayDeque<>();
q.offer(root);
while (!q.isEmpty()) {
    int size = q.size();                 // freeze: nodes on THIS level
    List<Integer> row = new ArrayList<>();
    for (int k = 0; k < size; k++) {
        TreeNode n = q.poll();
        row.add(n.val);
        if (n.left != null)  q.offer(n.left);
        if (n.right != null) q.offer(n.right);
    }
    levels.add(row);
}
```

<b>Height:</b> <code>if (node == null) return 0; return 1 + Math.max(height(node.left), height(node.right));</code>. The node needs its children's answers first, so this is postorder.

<b>Iterative inorder</b> (the stack replaces the call stack):

1. While <code>curr != null</code>: <code>push(curr)</code>, <code>curr = curr.left</code>.
2. <code>curr = pop()</code> → visit it.
3. <code>curr = curr.right</code> → repeat while <code>curr != null || !stack.isEmpty()</code>.

<b>Iterative preorder:</b> pop → visit → push <b>right</b> then <b>left</b> (left is pushed last, so it comes out first).

| Want | Tool | Key line |
| --- | --- | --- |
| rows by level | <code>Queue</code> | <code>int size = q.size()</code> before the loop |
| height / depth | recursion | <code>1 + Math.max(l, r)</code> |
| inorder, no recursion | <code>Deque</code> as stack | dive left, pop, go right |
| preorder, no recursion | <code>Deque</code> as stack | push right, then left |

### 🧪 Step through it: 5 programs

Level order with a frozen size, the same loop <b>without</b> freezing it (watch the levels get mixed), height with call depths, iterative inorder (watch the stack grow and shrink), and iterative preorder.

<embed source="notion-file-block://43735d09-e1ea-81ff-bce7-e37ebb75fdae/5aac3ffc-1462-4be9-b2cd-3e2036139ce6?space_id=87eebb4e-e9da-41ee-8abb-fc9e15040afc&name=d96-tree-traversals-steppers.html">
9.6 Tree Traversals II: 5 step-throughs
</embed>

<callout icon="⚠️" color="yellow_bg">
<b>Gotchas</b>

- <code>for (int k = 0; k < q.size(); k++)</code> re-reads the size while you add children → levels mix (<code>[[1, 2], [3, 4], [5]]</code>). Freeze it first.
- Offer only non-null children. <code>ArrayDeque</code> throws a <code>NullPointerException</code> on <code>offer(null)</code>.
- Height of an empty tree is <code>0</code> here. Some problems count <b>edges</b> instead (then a leaf = 0 and null = −1). Read the question.
- Iterative inorder's outer loop needs <b>both</b> conditions: <code>curr != null || !st.isEmpty()</code>.
- Use <code>ArrayDeque</code> with <code>push</code> / <code>pop</code> as the stack, not the old <code>Stack</code> class.
</callout>

<callout icon="🎤" color="purple_bg">
<b>Pattern to remember</b>: "Level-by-level = Queue + frozen size. Anything that needs the children's answers = postorder recursion. No recursion allowed = Deque as stack." Used in: Level Order Traversal, Zigzag Level Order, Right Side View, Average of Levels, Max Depth, Min Depth, Balanced Binary Tree, Kth Smallest in BST (iterative inorder).
</callout>

---

## 9.7 · BST Insert & Search

<callout icon="⚡" color="blue_bg">
<b>TL;DR</b>: In a <b>Binary Search Tree</b>, every node has smaller values on its left and bigger values on its right, so one comparison tells you which <b>one</b> side to go to. Search, insert, min and max cost O(height). Insert is written as <b>a recursion that returns a node</b>: <code>root.left = insert(root.left, x)</code>.
</callout>

### 🧒 Simple version

A BST is a dictionary where every page tells you "your word is earlier → go left" or "later → go right". You never read both halves. To <b>insert</b> a new word, walk the same way until you fall off the edge (<code>null</code>). That empty spot is where the new node goes. The parent then has to <b>grab</b> the new node by storing it in its <code>left</code> or <code>right</code>.

<image source="notion-file-block://43735d09-e1ea-81de-8014-fc08069f5ec7/f2b61fa0-1db6-4f87-ae2f-357bef5e12bb?space_id=87eebb4e-e9da-41ee-8abb-fc9e15040afc&name=d-bst.svg">
9.7 BST rule, search path and insert
</image>

### 🔍 Step by step

<b>Insert</b> (returns the root of the subtree, so the parent can re-link it):

```java
static TreeNode insert(TreeNode root, int x) {
    if (root == null) return new TreeNode(x);        // empty spot found
    if (x < root.val) root.left  = insert(root.left, x);
    else              root.right = insert(root.right, x);
    return root;                                      // same node, link unchanged
}
// caller
root = insert(root, x);   // needed when the tree starts empty
```

<b>Search</b> (a loop is enough, since there's only one path):

```java
while (node != null) {
    if (x == node.val) return true;
    node = (x < node.val) ? node.left : node.right;
}
return false;
```

<b>Min / max:</b> keep going left / keep going right.

<b>Inorder of a BST = sorted</b>, because left \< node \< right holds at every node.

| Operation | How | Cost |
| --- | --- | --- |
| search | one path down | O(h) |
| insert | walk to a null, return a new node | O(h) |
| min / max | leftmost / rightmost | O(h) |
| sorted list | inorder | O(n) |

h = log n when the tree is balanced, but n when values are inserted already sorted (the tree becomes a chain).

### 🧪 Step through it: 5 programs

Insert 5, 3, 8, 1, 4 (watch the tree grow and the call depth reach 2), search for a value that's there and one that isn't, inorder giving a sorted list, the "forgot to store the returned node" bug, and min / max.

<embed source="notion-file-block://43735d09-e1ea-8145-87a9-e32af634ea33/b95129d2-ae2b-40a6-a1b4-6212eef0afd9?space_id=87eebb4e-e9da-41ee-8abb-fc9e15040afc&name=d97-bst-steppers.html">
9.7 BST Insert & Search: 5 step-throughs
</embed>

<callout icon="⚠️" color="yellow_bg">
<b>Gotchas</b>

- <code>insert(root.left, x);</code> without <code>root.left = </code> → the new node is built and thrown away (program 4 prints <code>null null</code>).
- Calling <code>insert(root, x)</code> on an empty tree without <code>root = </code> → root stays <code>null</code>.
- The BST rule is about the <b>whole subtree</b>, not just the direct children. When validating a BST, pass down a min / max range (use <code>long</code> or <code>Integer</code> bounds so <code>Integer.MIN_VALUE</code> nodes still work).
- Sorted input (1, 2, 3, 4…) builds a chain → O(n) per operation. Java's <code>TreeMap</code> / <code>TreeSet</code> stay balanced (red-black tree).
- Decide where duplicates go (this code sends them right) and stay consistent.
</callout>

<callout icon="🎤" color="purple_bg">
<b>Pattern to remember</b>: "Compare, pick one side, recurse. If the tree can change shape, <b>return the node</b> and let the parent re-link it." Used in: Search in a BST, Insert into a BST, Validate BST, Kth Smallest, Lowest Common Ancestor of a BST, Delete Node in a BST, Convert Sorted Array to BST.
</callout>

---

## 9.8 · Graph Building

<callout icon="⚡" color="blue_bg">
<b>TL;DR</b>: Problems hand you an <b>edge list</b> (<code>int[][] edges</code>). Turn it into an <b>adjacency list</b> first: <code>List&lt;List&lt;Integer&gt;&gt;</code> when nodes are <code>0..n-1</code>, <code>Map</code> + <code>computeIfAbsent</code> when they aren't. Undirected → add <b>both</b> ways. Weighted → store <code>int[]{neighbour, weight}</code>.
</callout>

### 🧒 Simple version

An edge list is a pile of "A is friends with B" slips. Before you can visit anyone, you sort the slips into one <b>contact list per person</b>: slot 0 holds 0's friends, slot 1 holds 1's friends, and so on. Friendship goes both ways (undirected), so every slip goes into <b>two</b> contact lists. A one-way follow (directed) goes into only the follower's list.

<image source="notion-file-block://43735d09-e1ea-8116-bb39-c25c33a71c81/c2f1676e-ac44-4b00-a9b7-49b45e6d1100?space_id=87eebb4e-e9da-41ee-8abb-fc9e15040afc&name=d-graph-build.svg">
9.8 edge list to adjacency list
</image>

### 🔍 Step by step

<b>Nodes are 0..n-1 (most problems):</b>

```java
List<List<Integer>> g = new ArrayList<>();
for (int i = 0; i < n; i++) g.add(new ArrayList<>());   // n EMPTY lists first
for (int[] e : edges) {
    g.get(e[0]).add(e[1]);
    g.get(e[1]).add(e[0]);   // drop this line if the graph is directed
}
```

<b>Labels are strings or big / sparse numbers:</b>

```java
Map<String, List<String>> g = new HashMap<>();
for (String[] f : flights)
    g.computeIfAbsent(f[0], k -> new ArrayList<>()).add(f[1]);
g.getOrDefault("BOM", List.of());   // a node with no outgoing edges has no key
```

<b>Weighted:</b> <code>List<List<int[]>> g</code> and <code>g.get(u).add(new int[]{v, w})</code>. Read it back with <code>nb[0]</code> (neighbour) and <code>nb[1]</code> (weight).

<b>Node-based</b> (LeetCode Clone Graph): <code>class Node { int val; List<Node> neighbors; }</code>. Nodes point at other node objects directly.

| Input | Build | Get neighbours |
| --- | --- | --- |
| <code>n</code> and <code>int[][] edges</code> | <code>List&lt;List&lt;Integer&gt;&gt;</code> | <code>g.get(u)</code> |
| string / sparse labels | <code>Map&lt;K, List&lt;K&gt;&gt;</code> | <code>g.getOrDefault(u, List.of())</code> |
| <code>{u, v, w}</code> | <code>List&lt;List&lt;int[]&gt;&gt;</code> | <code>for (int[] nb : g.get(u))</code> |
| <code>Node</code> objects | already built | <code>node.neighbors</code> |
| need in-degrees (topo sort) | <code>int[] indeg</code> | <code>indeg[v]++</code> per edge |

### 🧪 Step through it: 7 programs

Undirected, directed + in-degree, a map-based graph of flights, weighted, node-based, and the two classic setup bugs.

<embed source="notion-file-block://43735d09-e1ea-819a-affd-cb1e9c46375d/414062fa-1049-49c1-9e86-d3ef8e7f7822?space_id=87eebb4e-e9da-41ee-8abb-fc9e15040afc&name=d98-graph-building-steppers.html">
9.8 Graph Building: 7 step-throughs
</embed>

<callout icon="⚠️" color="yellow_bg">
<b>Gotchas</b>

- <code>new ArrayList&lt;&gt;(n)</code> sets a <b>capacity</b>, not a size → <code>g.get(0)</code> throws <code>IndexOutOfBoundsException</code>. Add <code>n</code> empty lists in a loop.
- <code>Collections.nCopies(n, new ArrayList&lt;&gt;())</code> fills every slot with the <b>same</b> list → one <code>add</code> shows up everywhere (<code>[[1], [1], [1]]</code>).
- Undirected but you added only one direction → BFS / DFS misses half the graph.
- Printing <code>List&lt;int[]&gt;</code> shows <code>[I@53d8…</code> (arrays don't override <code>toString</code>, same as in Basics). Print <code>nb[0]</code>, <code>nb[1]</code> yourself.
- Map graph: a node with no outgoing edges has <b>no key</b> → <code>g.get(x)</code> returns <code>null</code>. Use <code>getOrDefault</code>.
</callout>

<callout icon="🎤" color="purple_bg">
<b>Pattern to remember</b>: "Edges in, adjacency list out, before anything else. n empty lists, then each edge once per direction." Used in: Number of Provinces, Course Schedule I & II, Network Delay Time, Find if Path Exists, Reconstruct Itinerary, Graph Valid Tree.
</callout>

---

## 9.9 · BFS & DFS

<callout icon="⚡" color="blue_bg">
<b>TL;DR</b>: Both visit every reachable node once using a <code>visited</code> array. <b>BFS</b> = <code>Queue</code>, spreads out in rings, gives the <b>shortest path</b> in an unweighted graph. Mark visited <b>when you queue</b>. <b>DFS</b> = recursion (or a <code>Deque</code> stack), goes deep first, good for components, cycles and paths. A graph can be disconnected, so loop over every node.
</callout>

### 🧒 Simple version

Drop a stone in a pond: the ripples reach everything 1 step away, then everything 2 steps away, and so on. That's <b>BFS</b>, and because it goes ring by ring, the first time it reaches a node is the shortest way there.

<b>DFS</b> is exploring a maze with one hand on the wall: walk as far as you can down one corridor, and at a dead end back up to the last junction and try the next corridor. The recursion's call stack is your trail of breadcrumbs.

<image source="notion-file-block://43735d09-e1ea-8195-9263-f9013834557e/3981cb5f-58eb-43b2-9860-ff24f81981b6?space_id=87eebb4e-e9da-41ee-8abb-fc9e15040afc&name=d-bfs-dfs.svg">
9.9 BFS vs DFS
</image>

### 🔍 Step by step

<b>BFS:</b>

```java
boolean[] seen = new boolean[n];
Queue<Integer> q = new ArrayDeque<>();
q.offer(start); seen[start] = true;          // mark when you QUEUE
while (!q.isEmpty()) {
    int u = q.poll();
    for (int v : g.get(u)) {
        if (!seen[v]) { seen[v] = true; q.offer(v); }
    }
}
```

<b>Shortest distance:</b> use <code>int[] dist</code> filled with <code>-1</code> instead of <code>seen</code>, and set <code>dist[v] = dist[u] + 1</code> when first reached.

<b>DFS (recursive):</b>

```java
void dfs(int u) {
    seen[u] = true;
    for (int v : g.get(u)) if (!seen[v]) dfs(v);
}
```

<b>DFS (iterative):</b> <code>push(start)</code>. Loop: <code>u = pop()</code>. If already seen, <code>continue</code>. Otherwise mark it and push its unseen neighbours. Neighbours come out in reverse order.

<b>Count components:</b> <code>for (int i = 0; i < n; i++) if (!seen[i]) { count++; dfs(i); }</code>

| Need | Use | Why |
| --- | --- | --- |
| shortest path / fewest steps (unweighted) | BFS | rings: first reach = shortest |
| level by level, "minimum moves" | BFS | same |
| any path, connectivity, components | DFS or BFS | DFS is shorter to write |
| cycle detection, topological order | DFS | needs the "currently on the path" idea (9.91) |
| very deep graphs (10⁵ in a chain) | BFS or iterative DFS | recursion can hit <code>StackOverflowError</code> |

### 🧪 Step through it: 6 programs

BFS order, BFS distances, recursive DFS (watch the call depth go 1 → 2 → 3 and back), iterative DFS with a stack, the "marked too late" bug (node 3 visited twice), and counting components in a disconnected graph.

<embed source="notion-file-block://43735d09-e1ea-815d-af4b-ed68645204e4/47831b19-bad0-4fc1-a326-59643e2db0eb?space_id=87eebb4e-e9da-41ee-8abb-fc9e15040afc&name=d99-bfs-dfs-steppers.html">
9.9 BFS & DFS: 6 step-throughs
</embed>

<callout icon="⚠️" color="yellow_bg">
<b>Gotchas</b>

- BFS: marking visited on <b>poll</b> instead of on <b>offer</b> → the same node is queued several times (program 5 prints <code>[0, 1, 2, 3, 3]</code>).
- Forgetting <code>visited</code> in an undirected graph → 0 → 1 → 0 → 1… forever (or a <code>StackOverflowError</code> in DFS).
- Only starting from node 0 misses the other components. Loop over every node.
- Iterative DFS doesn't give the same order as recursive DFS (the stack reverses the neighbours). Both are valid DFS.
- Grid problems are the same idea: neighbours = the 4 directions, <code>seen</code> = <code>boolean[rows][cols]</code>.
</callout>

<callout icon="🎤" color="purple_bg">
<b>Pattern to remember</b>: "BFS = Queue + mark on offer, gives shortest steps. DFS = recursion + mark on entry, explores and backtracks. Always a visited array, always loop over all nodes for disconnected graphs." Used in: Number of Islands, Number of Provinces, Rotting Oranges, Word Ladder, Shortest Path in Binary Matrix, Find if Path Exists, Keys and Rooms.
</callout>

---

## 9.91 · Clone Graph & Cycle Detection

<callout icon="⚡" color="blue_bg">
<b>TL;DR</b>: <b>Clone</b> = DFS with a <code>Map&lt;Node, Node&gt;</code> (original → copy). Put the copy in the map <b>before</b> visiting neighbours. <b>Undirected cycle</b> = you reach a seen node that isn't your parent. <b>Directed cycle</b> = 3 states (0 unvisited, 1 on my path, 2 finished): meeting a <b>1</b> means a cycle.
</callout>

### 🧒 Simple version

<b>Clone:</b> you're photocopying a web of friends. Keep a register "original → copy". Whenever you reach a person, check the register first. If they're already copied, just point at the copy. Without the register, a friendship circle would make you copy the same people forever.

<b>Undirected cycle:</b> walking a trail and finding a footprint that isn't the one you just made means you've walked in a circle. The step you came from (the parent) doesn't count.

<b>Directed cycle:</b> one-way streets. Seeing a junction you've <b>finished</b> exploring earlier is fine (two roads can lead there). Seeing a junction that's <b>still on your current route</b> means you drove in a loop.

<image source="notion-file-block://43735d09-e1ea-81c1-a72d-faf910722e6b/3965d2a6-d459-4c9b-af4b-477f889974f0?space_id=87eebb4e-e9da-41ee-8abb-fc9e15040afc&name=d-clone-cycle.svg">
9.91 clone with a map, cycle detection
</image>

### 🔍 Step by step

<b>Clone graph:</b>

```java
Node clone(Node n, Map<Node, Node> copies) {
    if (copies.containsKey(n)) return copies.get(n);   // already copied → reuse
    Node c = new Node(n.val);
    copies.put(n, c);                                   // register BEFORE recursing
    for (Node nb : n.neighbors) c.neighbors.add(clone(nb, copies));
    return c;
}
```

<b>Undirected cycle (DFS with parent):</b>

```java
boolean dfs(int u, int parent) {
    seen[u] = true;
    for (int v : g.get(u)) {
        if (v == parent) continue;          // the edge I came in on
        if (seen[v]) return true;           // reached again another way → cycle
        if (dfs(v, u)) return true;
    }
    return false;
}
```

<b>Directed cycle (3 states):</b>

```java
boolean dfs(int u) {
    state[u] = 1;                                      // on my current path
    for (int v : g.get(u)) {
        if (state[v] == 1) return true;                // back into my own path → cycle
        if (state[v] == 0 && dfs(v)) return true;
    }
    state[u] = 2;                                      // finished, safe
    return false;
}
```

For a disconnected graph, call it from every node that is still unvisited (as in 9.9).

| Graph | Cycle rule | Needs |
| --- | --- | --- |
| undirected | seen neighbour ≠ parent | <code>boolean[] seen</code> and the parent |
| directed | neighbour is <b>on the current path</b> (state 1) | <code>int[] state</code> (0 / 1 / 2) |
| directed (BFS alternative) | Kahn's topo sort processes fewer than n nodes | in-degrees + queue |

### 🧪 Step through it: 4 programs

Clone a triangle (watch the map fill up before neighbours are visited), an undirected tree vs a triangle, a directed loop with 3 states, and the diamond graph where plain <code>seen[]</code> wrongly reports a cycle.

<embed source="notion-file-block://43735d09-e1ea-8102-bffa-f6effe47c7cc/a1cf2fac-a6c1-4619-be2b-fcb4d1404bf0?space_id=87eebb4e-e9da-41ee-8abb-fc9e15040afc&name=d991-clone-cycle-steppers.html">
9.91 Clone Graph & Cycle Detection: 4 step-throughs
</embed>

<callout icon="⚠️" color="yellow_bg">
<b>Gotchas</b>

- Clone: putting the copy in the map <b>after</b> the neighbour loop → a cycle recurses forever (<code>StackOverflowError</code>).
- Clone: returning <code>n</code> instead of <code>copies.get(n)</code> mixes old and new nodes. Check: no copy should be <code>==</code> an original.
- Undirected: forgetting the parent check → every edge looks like a cycle (1 → 0 → back to 1).
- Directed: a plain <code>seen[]</code> is <b>wrong</b>. The diamond 0→1→3, 0→2→3 has no cycle but reaches 3 twice (program 4 prints <code>true false</code>).
- Forgetting <code>state[u] = 2</code> at the end leaves nodes "on the path" forever → false cycles.
</callout>

<callout icon="🎤" color="purple_bg">
<b>Pattern to remember</b>: "Copying a graph = DFS + map, registered before recursing. Cycle undirected = seen and not parent. Cycle directed = 3 colours, a back edge to state 1." Used in: Clone Graph, Copy List with Random Pointer (same map idea), Graph Valid Tree, Redundant Connection, Course Schedule I & II, Find Eventual Safe States.
</callout>
</content>
