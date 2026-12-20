Here is the result of "fetch" for the Page with URL https://app.notion.com/p/43335d09e1ea81759cc4d06f64c2c617 as of 2026-12-16T20:40:13.003Z:
<page url="https://app.notion.com/p/43335d09e1ea81759cc4d06f64c2c617" icon="📦">
<ancestor-path></ancestor-path>
<properties>
{"title":"05 · Collections & Generics"}
</properties>
<iconMetadata>{"type":"emoji","emoji":"📦"}</iconMetadata>
<content>
<callout icon="🪜" color="gray_bg">
<b>How to read each topic</b> → 🟢 TL;DR and why it exists → 🟡 how it works inside (step-throughs, measured runs) → 🔴 <b>Deep dive · SDE-2</b> (what FAANG / Rippling-level interviewers push on, verified on Java 21) → 🎤 answer to say out loud
</callout>

<table-of-contents color="gray" />

<callout icon="🧪" color="blue_bg">
<b>How to use the step-throughs</b>: pick a program chip, then press Next (or the → key). The highlighted line is the one that just ran. On the right you see every variable, and collections are drawn from their REAL internals (ArrayList capacity, HashMap buckets, heap arrays). An orange border means "changed on this step". Chips with ✕ are programs that don't compile, shown with the real javac error.
</callout>

---

## 22 · Array vs ArrayList

<callout icon="💡" color="blue_bg">
<b>TL;DR</b>

- <b>Array</b>: fixed size forever, can hold primitives (<code>int[]</code>), type-checked at <b>runtime</b>
- <b>ArrayList</b>: a hidden array + a <code>size</code> counter + automatic growth (×1.5). Objects only. Type-checked at <b>compile time</b>
- <code>get(i)</code> O(1) · <code>add</code> at the end amortized O(1) · insert / remove in the middle O(n)
</callout>

### 🧠 Why it exists

- ❌ <b>Problem</b> → an array's size is fixed when it's created, but most real data (orders, results, rows) grows
- 🔑 <b>Insight</b> → keep an array <b>bigger than needed</b> plus a <code>size</code> counter; when it fills, allocate a \~1.5× bigger one and copy
- ✅ <b>Result</b> → O(1) indexed access like an array, and appends that are O(1) <b>on average</b> (each element is copied only a constant number of times overall)
- 🧬 <b>Generics</b> → <code>ArrayList&lt;T&gt;</code> is type-checked at compile time, but holds only objects → <code>int</code> must be boxed

<image source="notion-file-block://43335d09-e1ea-8194-a674-cab342961a2c/add54e17-4dca-4750-9121-6c0d739ce466?space_id=87eebb4e-e9da-41ee-8abb-fc9e15040afc&name=d-arraylist-growth.svg">
ArrayList growth: full at 10 → new array of 15, copy 10, old array → GC · capacity 0 → 10 → 15 → 22 → 33 → 49 → 73
</image>

### 🔍 How ArrayList grows, step by step

1. <code>new ArrayList<>()</code> doesn't even create an array yet. Capacity is <b>0</b>.
2. The <b>first</b> <code>add</code> creates the real array with <b>10</b> slots.
3. Adds 2–10 just drop the item into the next free slot and do <code>size++</code>. That's why <code>add</code> is O(1).
4. Add #11 finds the array full. ArrayList makes a new array of <code>old + old/2 = 15</code>, copies all 10 items across (<code>Arrays.copyOf</code>), then adds the new one. The old array becomes garbage.
5. So capacity goes 10 → 15 → 22 → 33 → 49 → 73 …

<b>Why is </b><b><code>add</code></b><b> still called O(1) if copying is O(n)?</b> Because the expensive copies are <b>rare</b>, and each one buys room for many cheap adds. Spread the copy cost over all the adds and it works out to less than 2 copies per element on average. That's what <b>amortized O(1)</b> means.

💡 If you know the size up front, write <code>new ArrayList<>(1000)</code>. It allocates once and never has to grow.

### Capacity ≠ size

- <b>Capacity</b> = how many slots the hidden array has (seats reserved)
- <b>Size</b> = how many items you actually added (people sitting)
- <code>new ArrayList<>(5)</code> → capacity 5, <b>size 0</b>. <code>get(0)</code> throws <b>IndexOutOfBoundsException</b>, because only indexes below <code>size</code> are valid. An ArrayList never hands you <code>null</code> for an empty seat.

### Side by side

|  | Array <code>int[]</code> / <code>String[]</code> | <code>ArrayList<E></code> |
| --- | --- | --- |
| Size | fixed when created | grows by itself |
| Primitives? | ✅ <code>int[]</code> holds real ints | ❌ objects only → <code>ArrayList<Integer></code> |
| Length | <code>arr.length</code> (a field) | <code>list.size()</code> (a method) |
| Read by index | O(1) | O(1), it's an array inside |
| Add at the end | impossible when full | amortized O(1) |
| Insert / remove in the middle | shift by hand | O(n) shift |
| Type check | at <b>runtime</b> (<code>ArrayStoreException</code>) | at <b>compile time</b> (generics) |
| Memory | lean | spare capacity + every <code>Integer</code> is an object (\~16 bytes vs 4) |

<b>When to use which</b>: an array when the size is fixed or you need primitives in hot loops (DSA: <code>int[] dp</code>, <code>boolean[] visited</code>). An ArrayList for everything else. It's the default.

### int vs Integer: why <code>==</code> lies

- <code>int</code> = a number <b>written directly on paper</b>
- <code>Integer</code> = the number inside a <b>gift box</b> 🎁. The variable only holds an <b>arrow</b> to the box.
- <code>==</code> on two boxes asks <b>"is it the same box?"</b>, not "is it the same number?"

<code>Integer a = 500;</code> really runs <code>Integer.valueOf(500)</code>. For <b>-128 to 127</b>, Java hands out a ready-made box from a <b>shared shelf</b> (the Integer cache), so everyone gets the <i>same</i> box. For any other number you get a <b>brand-new</b> box every time.

```javascript
Is either side a plain int?
├── YES → the box is opened → numbers compared       → always correct
└── NO (both Integer) → arrows compared (same box?)
        ├── value in -128..127 → same shelf box      → true  (by luck)
        └── outside            → two new boxes       → false
```

So: <code>Integer == Integer</code> is only "right" by accident. Always use <code>a.equals(b)</code>.

### Arrays.asList: a window, a photocopy, or a laminated copy

| You make | It's like | Later array changes visible? | <code>set</code> | <code>add</code> / <code>remove</code> |
| --- | --- | --- | --- | --- |
| <code>Arrays.asList(arr)</code> | a <b>window</b> onto the same array | ✅ both ways | ✅ writes into the array | ❌ <code>UnsupportedOperationException</code> |
| <code>new ArrayList<>(Arrays.asList(arr))</code> | a <b>photocopy</b> you own | ❌ | ✅ | ✅ |
| <code>List.of(...)</code> | a <b>laminated</b> photocopy | ❌ | ❌ | ❌ fully immutable, no nulls |

- <code>Arrays.asList</code> returns <code>Arrays$ArrayList</code>, a small fixed-size wrapper, <b>not</b> the normal <code>java.util.ArrayList</code>.
- <code>Arrays.asList(new int[]{1,2,3}).size()</code> is <b>1</b>: generics can't hold <code>int</code>, so the whole <code>int[]</code> becomes one element.
- A copy takes the values present <b>right now</b>, and it's <b>shallow</b>: it copies the arrows, not the objects.

### 🧪 Step through it: 11 programs

Growth 0 → 10 → 15, capacity vs size, array defaults, the Integer cache, <code>remove(int)</code> vs <code>remove(Object)</code>, the asList window, copies, <code>List.of</code>, the <code>int[]</code> trap, <code>ArrayStoreException</code>, and the generics compile error.

<embed source="notion-file-block://43535d09-e1ea-810b-be56-e90b3cd65151/4d8490c1-9a8a-4e13-b31c-c00a270527d3?space_id=87eebb4e-e9da-41ee-8abb-fc9e15040afc&name=c22-array-vs-arraylist-steppers.html">
#22 Array vs ArrayList: 11 step-throughs
</embed>

<callout icon="❌" color="red_bg">
<b>Mistakes I made</b> (what I said → the correct concept)

- <code>new ArrayList<>(5)</code>: I said <code>size()</code> = 5 and <code>get(0)</code> returns null<br />→ <b>size is 0</b> (capacity is only reserved space), and <code>get(0)</code> throws <b>IndexOutOfBoundsException</b>
- <code>Arrays.asList(arr)</code>, then I changed the array and the list: I said they stay separate<br />→ <b>one array, two names</b>: both see every change
- Copying with <code>new ArrayList<>(Arrays.asList(arr))</code>: I thought it starts from the original values<br />→ it copies the <b>current</b> values · and <code>set(1, x)</code> replaces <b>index 1</b>
- <code>Integer</code> 127 == 127 and 1000 == 1000: I said <code>true true</code><br />→ <b><code>true false</code></b>: two boxes are only the same object inside the -128..127 cache
- <code>Integer == int</code> and <code>.equals</code> with 500 / 1000: I said false<br />→ <b>true</b>: an <code>int</code> side opens the box, and <code>equals</code> compares values
</callout>

<callout icon="⚠️" color="yellow_bg">
<b>Gotchas</b>

- <code>list.remove(1)</code> removes <b>index</b> 1 · <code>list.remove(Integer.valueOf(1))</code> removes the <b>value</b> 1
- <code>Object[] o = new Integer[3]; o[0] = "hi";</code> compiles, then 💥 <code>ArrayStoreException</code> at runtime
- <code>List<Object> l = new ArrayList<Integer>();</code> → compile error (generics are stricter than arrays)
- <code>ArrayList<int></code> → compile error (objects only)
- <code>List.of</code> → even <code>set</code> throws · <code>Arrays.asList</code> → <code>set</code> works, but <code>add</code> throws
</callout>

### 🔴 Deep dive · SDE-2

- 🪟 <b>subList is a view</b> → writes go to the parent; a structural change to the parent invalidates it (CME) → <code>list.subList(a, b).clear()</code> is the idiomatic range delete
- 🆕 <b>Java 21 SequencedCollection</b> → <code>getFirst()</code>, <code>getLast()</code>, <code>reversed()</code>, <code>addFirst/addLast</code> on List, Deque, LinkedHashSet/Map → no more <code>list.get(list.size() - 1)</code>
- 📏 <b>Presize</b> when you know the count (<code>new ArrayList&lt;&gt;(n)</code>) → avoids \~log₁.₅(n) copies · <code>trimToSize()</code> frees slack in long-lived lists
- 🧮 <b>removeIf</b> → one O(n) pass that compacts the array, vs O(n²) for repeated <code>remove(i)</code>

```java
List<Integer> sub = list.subList(1, 3); sub.set(0, 99); list.add(6); sub.get(0);
list.subList(0, 2).clear();
seq.getFirst(); seq.getLast(); seq.reversed(); lhm.lastEntry();
```

```javascript
subList is a view: parent now [1, 99, 3, 4, 5]
parent changed structurally → using the subList throws CME
range delete via subList(0,2).clear(): [3, 4, 5, 6]
Java 21 SequencedCollection: getFirst=a getLast=c reversed=[c, b, a] · LinkedHashMap.lastEntry=y=2
```

<callout icon="🎤" color="purple_bg">
<b>Interview answer</b>

- An array is fixed-size and can hold primitives.
- ArrayList wraps an array and tracks its <code>size</code>. When full, it allocates 1.5× and copies, so <code>add</code> is amortized O(1) and <code>get</code> is O(1).
- It holds objects only: there's an autoboxing cost, and you compare with <code>equals</code>, not <code>==</code>.
- Generics catch type errors at compile time. Arrays only check at runtime (<code>ArrayStoreException</code>).
- Use arrays for fixed-size primitive work, and ArrayList by default.
</callout>

---

## 23 · ArrayList vs LinkedList

<callout icon="💡" color="blue_bg">
<b>TL;DR</b>

- <b>ArrayList</b> = one resizable array: <code>get(i)</code> O(1), append amortized O(1), insert / remove in the middle O(n) because of <b>shifting</b>. Compact and cache-friendly.
- <b>LinkedList</b> = a chain of nodes (prev · item · next): O(1) at the <b>ends</b> and at an <b>iterator's position</b>, but <code>get(i)</code> is an O(n) <b>walk</b>, \~24 bytes per node, and scattered in memory.
- In practice ArrayList wins almost everything. For a queue or stack, use <b>ArrayDeque</b>, not LinkedList.
</callout>

### 🧠 Why it exists

- 🔑 <b>Two ways to store a sequence</b> → one contiguous array (ArrayList) or separate nodes linked by references (LinkedList)
- 📐 <b>Array</b> → the address of element i is computed directly → O(1) <code>get(i)</code>, but inserting in the middle shifts every later element
- 🔗 <b>Linked nodes</b> → inserting next to a node you already hold only rewires two references, but reaching element i means walking i nodes
- ⚖️ <b>In practice</b> → CPUs love contiguous memory, and LinkedList pays \~24 extra bytes per node → ArrayList (or ArrayDeque) wins almost every real workload

<image source="notion-file-block://43535d09-e1ea-8149-96e4-df021bdb6f1e/e3d70999-8a2f-432a-bbdf-9f7dc3386026?space_id=87eebb4e-e9da-41ee-8abb-fc9e15040afc&name=d-al-vs-ll-memory.svg">
ArrayList one contiguous Object\[\] vs LinkedList scattered Node\{prev\|item\|next\} objects linked by arrows
</image>

### 🔍 What each operation really does

| Operation | ArrayList | LinkedList |
| --- | --- | --- |
| <code>get(i)</code> / <code>set(i)</code> | <b>O(1)</b>: address = start + i × slot size | O(n): walk from the nearer end (<code>i < size/2</code> → from <code>first</code>, else from <code>last</code>) |
| <code>add(x)</code> at the end | amortized O(1) | O(1) |
| add / remove at the <b>front</b> | O(n): every element shifts one slot | <b>O(1)</b>: relink 2 arrows |
| add / remove in the middle <b>by index</b> | O(n) shift (one fast block copy) | O(n) walk + O(1) relink (slow pointer chasing) |
| <code>it.remove()</code> while iterating | O(n) shift per removal | <b>O(1)</b>: the iterator is already standing on the node |
| Memory per element | \~4 bytes (one arrow) + spare capacity | \~24 bytes (a Node object: header + prev + item + next) |
| CPU cache | contiguous → neighbours already loaded | scattered → a cache miss on almost every hop |

<b>Why can ArrayList win even when both are O(n)?</b> Big-O counts steps, not how fast each step is. Shifting an array is one tight block copy through memory that's already in the CPU cache. Walking a LinkedList means jumping to a random memory address on every hop, and each jump can wait \~100 ns for RAM. Measured on real Java: 20k inserts in the middle took \~110 ms on ArrayList vs \~2,700 ms on LinkedList.

### Measured (n = 100,000 on real Java)

| Test | ArrayList | LinkedList |
| --- | --- | --- |
| <code>for i</code>  • <code>get(i)</code> over all | \~1–6 ms | <b>\~4,400 ms</b> (O(n²): every get walks) |
| for-each over all | \~1–6 ms | \~2–10 ms |
| 20k × <code>add(0, x)</code> | \~190 ms | \~1 ms |
| 20k × <code>add(mid, x)</code> | <b>\~110 ms</b> | \~2,700 ms |
| 20k × <code>remove(0)</code> | \~235 ms | \~1 ms |

### 🧪 Try it: what each operation touches

<embed source="notion-file-block://43535d09-e1ea-81e2-a38f-d30b3d9e0426/b36a54aa-0105-47d3-94ff-24d85712f2d2?space_id=87eebb4e-e9da-41ee-8abb-fc9e15040afc&name=al-vs-ll-ops.html">
ArrayList vs LinkedList: get / add at end / add(0) / add(mid) / remove(0) with measured timings
</embed>

### Removing many elements while looping

- ArrayList = <b>cinema seats</b>: every person who leaves makes everyone to their right shuffle one seat left. Remove k people → k shuffles → O(n²).
- LinkedList = <b>people holding hands</b>: when someone leaves, the two neighbours just grab each other's hands. O(1) per removal.
- <code>removeIf</code> = an <b>usher</b> who walks the row once and sends every person who stays straight to their final seat. One pass, O(n), on an ArrayList.

| Remove evens from n elements | Cost | n = 200k measured |
| --- | --- | --- |
| ArrayList + <code>it.remove()</code> | O(n²) | \~900 ms |
| LinkedList + <code>it.remove()</code> | O(n) | \~2–6 ms |
| <code>arrayList.removeIf(x -> x % 2 == 0)</code> | O(n) ✅ | \~8–16 ms |

<embed source="notion-file-block://43535d09-e1ea-8196-9e5b-fa4b2fcc6697/f4033a17-da26-480d-a474-84291c6ab71b?space_id=87eebb4e-e9da-41ee-8abb-fc9e15040afc&name=remove-evens-three-ways.html">
Removing evens: ArrayList it.remove() O(n²) vs LinkedList it.remove() O(n) vs removeIf O(n), step by step
</embed>

### When to use which

- <b>ArrayList</b>: the default <code>List</code>, almost always.
- <b>LinkedList</b>: rarely. Only if you add / remove at the ends a lot, or remove many elements in the middle <b>while iterating</b>.
- <b>Queue or stack</b> → <code>ArrayDeque</code>: O(1) at both ends (a circular array), no node per element, cache-friendly. Don't use the legacy <code>Stack</code> class (every method is synchronized).
- <code>LinkedList</code> implements <code>List</code> <b>and</b> <code>Deque</code>, so it has <code>addFirst</code>, <code>pollLast</code>, <code>peek</code>, <code>offer</code>…

### 🧪 Step through it: 10 programs

<code>add</code> vs <code>set</code>, front insert (shift vs relink), the cost of <code>get(i)</code>, LinkedList as a Deque, the evaluation-order trap, for-each + remove crash, safe <code>it.remove()</code>, <code>removeIf</code>, ArrayDeque as a stack, and null handling.

<embed source="notion-file-block://43535d09-e1ea-81f8-a39e-da41184ffbb1/874519ca-648c-4a4b-b42f-41638a50a7a0?space_id=87eebb4e-e9da-41ee-8abb-fc9e15040afc&name=c23-arraylist-vs-linkedlist-steppers.html">
#23 ArrayList vs LinkedList: 10 step-throughs
</embed>

<callout icon="❌" color="red_bg">
<b>Mistakes I made</b> (from my checks → the correct concept)

- Treated <code>add(2, 9)</code> like <code>set(2, 9)</code> → <b><code>add(i, x)</code></b><b> inserts</b> (everything after moves right, size + 1) · <b><code>set(i, x)</code></b><b> replaces</b> (size stays the same, and it returns the <b>old</b> value)
- In <code>ll + " " + ll.peek() + " " + ll.pollLast()</code> → evaluated left to right: the string is built <b>first</b>, then <code>pollLast</code> removes
- Didn't know the cost of <code>it.remove()</code> in a loop → LinkedList <b>O(n)</b> total · ArrayList <b>O(n²)</b> · fix on ArrayList → <code>removeIf</code>
- Picked LinkedList for an undo stack → <b>ArrayDeque</b> for both stacks and queues
- Said "copying beats tracing" without the why → contiguous memory = one block copy + CPU cache · scattered nodes = a cache miss per hop
</callout>

<callout icon="⚠️" color="yellow_bg">
<b>Gotchas</b>

- <code>for (int i …) ll.get(i)</code> → <b>O(n²)</b> on a LinkedList · use for-each or an iterator
- <code>while (!al.isEmpty()) al.remove(0)</code> → O(n²) on an ArrayList · use a deque, or remove from the end
- for-each + <code>list.remove(x)</code> → <code>ConcurrentModificationException</code> (details in #31)
- <code>ArrayDeque</code> refuses <code>null</code> (it uses null to mean "empty slot")
</callout>

### 🔴 Deep dive · SDE-2

- 💾 <b>Memory</b> → each LinkedList element is a <code>Node</code> object (header + item + next + prev ≈ 24 bytes) on top of the element → \~4× the memory of ArrayList for the same 1M Integers (verified below)
- 🧭 <b>get(i) on LinkedList is O(n)</b> → it walks from the nearer end → a <code>for (int i…) list.get(i)</code> loop is O(n²) · <code>RandomAccess</code> marks lists where indexed loops are fine
- ✅ <b>Where LinkedList is still OK</b> → removing/adding through a <code>ListIterator</code> you're already holding (O(1)) · but <code>ArrayDeque</code> beats it as a queue/stack
- ⚡ <b>Iteration speed</b> → measured equal here because the nodes were allocated back-to-back; in long-running apps nodes scatter across the heap and every hop risks a cache miss

```java
List<Integer> al = new ArrayList<>(); List<Integer> ll = new LinkedList<>();   // 1M small Integers each
for (int x : al) s += x;   for (int x : ll) s += x;
al instanceof RandomAccess;  ll instanceof RandomAccess;
```

```javascript
1M small Integers (cached, shared): ArrayList ≈ 5 MB · LinkedList ≈ 22 MB (24-byte Node each)
iterate 1M: ArrayList 19 ms · LinkedList 18 ms
RandomAccess marker: ArrayList true · LinkedList false
```

<callout icon="🎤" color="purple_bg">
<b>Interview answer</b> → ArrayList is backed by a resizable array: O(1) random access, amortized O(1) append, O(n) insert or remove because of shifting, compact and cache-friendly. LinkedList is a doubly linked list: O(1) at the ends and at an iterator's position, but O(n) access, \~24 bytes of node overhead per element and poor cache locality. In practice ArrayList wins for almost everything, and ArrayDeque beats LinkedList as a queue or stack.
</callout>

---

## 24 · Collections Hierarchy

<callout icon="💡" color="blue_bg">
<b>TL;DR</b>

- Two separate roots: <b><code>Collection</code></b> (single items, extends <code>Iterable</code>) and <b><code>Map</code></b> (key → value pairs, <b>not</b> a Collection)
- <code>Collection</code> → <code>List</code> (ordered, indexed, duplicates OK) · <code>Set</code> (unique) · <code>Queue</code> → <code>Deque</code> (processing order)
- Name prefix tells you the order: <code>Hash*</code> = no order · <code>LinkedHash*</code> = insertion order · <code>Tree*</code> = sorted, O(log n)
- Defaults: <code>ArrayList</code>, <code>HashSet</code>, <code>HashMap</code>, <code>ArrayDeque</code>
</callout>

### 🧠 Why it exists

- 🔑 <b>Interfaces describe what you can do</b>, classes decide how → code against <code>List</code>/<code>Set</code>/<code>Map</code> so the implementation can change without touching callers
- 🧭 <b>Four access patterns</b> → by position (<code>List</code>), by uniqueness (<code>Set</code>), by arrival/priority (<code>Queue</code>/<code>Deque</code>), by key (<code>Map</code>)
- 🧱 <b>Map is not a Collection</b> → it stores pairs, so it has its own root; its <code>keySet()</code>, <code>values()</code>, <code>entrySet()</code> are collection <b>views</b>
- 🎯 <b>Choosing</b> = which operation must be fast (lookup, order, ends, sorting) and whether you need duplicates, nulls or thread safety

<image source="notion-file-block://43535d09-e1ea-8105-a1e7-c3270582b409/d6adc0dd-9b0b-4102-9b54-08a78b897d8c?space_id=87eebb4e-e9da-41ee-8abb-fc9e15040afc&name=d-collections-hierarchy.svg">
Iterable → Collection → List / Set / Queue → Deque with implementations, plus the separate Map tree
</image>

### 🧭 Interactive explorer

Click any box to open its detailed view: how it's built, its rules, and the <b>best / average / worst</b> cost of every operation. The <b>Cheat matrix</b> tab compares all of them on one screen.

<embed source="notion-file-block://43535d09-e1ea-81e3-9f15-f7de7ab46712/b1efdacd-1186-437b-b266-ae1c270fc137?space_id=87eebb4e-e9da-41ee-8abb-fc9e15040afc&name=collections-explorer.html">
Java Collections explorer: clickable hierarchy with best / average / worst complexity per operation
</embed>

### 🔍 How to pick a collection: 3 questions

1. <b>Are you storing pairs (key → value)?</b> → a <b>Map</b>. No order needed → <code>HashMap</code> · insertion order → <code>LinkedHashMap</code> · sorted by key → <code>TreeMap</code> · shared between threads → <code>ConcurrentHashMap</code>
2. <b>Must every item be unique?</b> → a <b>Set</b>. Same three flavours: <code>HashSet</code> · <code>LinkedHashSet</code> · <code>TreeSet</code>
3. <b>Are items processed in a special order?</b> First-in-first-out or last-in-first-out → <code>ArrayDeque</code> · smallest / largest first → <code>PriorityQueue</code>
4. None of the above → a <b>List</b> → <code>ArrayList</code>

### Cheat sheet (all verified on real Java)

| Class | Order | Duplicates | <code>null</code> | Main cost |
| --- | --- | --- | --- | --- |
| <code>ArrayList</code> | insertion | ✅ | ✅ | get O(1) |
| <code>HashSet</code> / <code>HashMap</code> | none | ❌ (keys) | one ✅ | O(1) avg |
| <code>LinkedHashSet</code> / <code>LinkedHashMap</code> | insertion | ❌ (keys) | ✅ | O(1) avg |
| <code>TreeSet</code> / <code>TreeMap</code> | sorted | ❌ (keys) | ❌ NPE on keys (values OK) | O(log n) |
| <code>PriorityQueue</code> | only the head | ✅ | ❌ NPE | O(log n) offer / poll |
| <code>ArrayDeque</code> | both ends | ✅ | ❌ NPE | O(1) at the ends |
| <code>ConcurrentHashMap</code> / <code>Hashtable</code> | none | ❌ | ❌ NPE, keys AND values | thread-safe |

<b>Why those null rules?</b> Ask "does the class need to <b>touch</b> the key?"

- <code>Tree*</code> must <b>compare</b> every key with <code>compareTo</code>. <code>null.compareTo(...)</code> → NPE. Values are never compared, so null values are fine.
- <code>HashMap</code> special-cases a null key: hash 0 → bucket 0.
- <code>ConcurrentHashMap</code> / <code>Hashtable</code> forbid all nulls so that <code>get()</code> returning null can only mean "absent" (more in #26).

### Rules worth saying in an interview

- <b>Program to the interface</b>: <code>List<Integer> l = new ArrayList<>();</code> Then swapping to another List is one line.
- <b><code>Collection</code></b><b> vs </b><b><code>Collections</code></b>: the root interface vs the utility class (<code>Collections.sort</code>, <code>reverse</code>, <code>max</code>, <code>unmodifiableList</code>, <code>synchronizedList</code>).
- <b>Map isn't a Collection</b> and isn't <code>Iterable</code>, so <code>for (String k : map)</code> won't compile. Loop over one of its 3 views:

```java
for (String k : map.keySet()) { }                         // keys
for (Integer v : map.values()) { }                        // values
for (Map.Entry<String, Integer> e : map.entrySet()) {     // pairs
    e.getKey(); e.getValue();
}
```

The views are <b>live</b>: change the map and the views change too.

### 🧪 Step through it: 10 programs

The same input in HashSet / LinkedHashSet / TreeSet, duplicates, Map not being Iterable, the 3 live views, programming to the interface, FIFO queues, why a PriorityQueue prints unsorted, null rules, the <code>Collections</code> toolbox, and O(1) <code>contains</code>.

<embed source="notion-file-block://43535d09-e1ea-8197-9a43-ee0841c17387/d1576c42-4461-4be3-991e-ed863a51ea3f?space_id=87eebb4e-e9da-41ee-8abb-fc9e15040afc&name=c24-collections-hierarchy-steppers.html">
#24 Collections hierarchy: 10 step-throughs
</embed>

<callout icon="❌" color="red_bg">
<b>Mistakes I made</b> (from my checks → the correct concept)

- Unsure how the same input prints in HashSet / LinkedHashSet / TreeSet → <b>no promised order / first-arrival order / sorted</b> · size counts unique items · <code>add</code> of an existing item → <code>false</code>
- Unsure which <code>put(null…)</code> calls throw → ask "does the class need to <b>touch</b> the key?" → <code>TreeMap</code> null <b>key</b> → NPE (null value OK) · <code>ConcurrentHashMap</code> any null → NPE · <code>HashMap</code> null key OK
- Picking a class felt confusing → use the 3 questions: pairs → Map · unique → Set · special order → Queue/Deque · then Hash / LinkedHash / Tree by the order you need
- Wrote <code>Stack/ArrayDeque</code> for undo → <b>ArrayDeque</b> only (<code>Stack</code> is legacy and synchronized)
</callout>

<callout icon="⚠️" color="yellow_bg">
<b>Gotchas</b>

- Printing a <code>PriorityQueue</code> is <b>not</b> sorted (<code>[1, 2, 4, 5, 3]</code>). Only <code>poll()</code> / <code>peek()</code> guarantee the smallest.
- <code>Vector</code>, <code>Stack</code> and <code>Hashtable</code> are legacy: every method is synchronized, so they're slow. Not for new code.
- <code>Collections.unmodifiableList(l)</code> is a read-only <b>view</b>: changes to <code>l</code> still show through it.
</callout>

### 🔴 Deep dive · SDE-2

- 🆕 <b>Java 21 adds a layer</b> → <code>SequencedCollection</code> / <code>SequencedSet</code> / <code>SequencedMap</code> for anything with a defined order (List, Deque, LinkedHashSet/Map, TreeSet/Map)
- 🚫 <b>null support differs</b> → HashMap/ArrayList allow null · TreeMap keys, ConcurrentHashMap, <code>List.of</code>/<code>Map.of</code>, ArrayDeque, PriorityQueue don't → a common production NPE
- 🔒 <b>Three kinds of "can't change"</b> → unmodifiable <b>view</b> (<code>Collections.unmodifiableList</code>, sees later changes) · immutable <b>copy</b> (<code>List.copyOf</code>) · thread-safe (<code>Concurrent*</code>, <code>CopyOnWrite*</code>, <code>Collections.synchronized*</code>)
- 🧵 <b>Concurrent picks</b> → map: <code>ConcurrentHashMap</code> · sorted map: <code>ConcurrentSkipListMap</code> · queue: <code>ArrayBlockingQueue</code>/<code>LinkedBlockingQueue</code> · read-mostly list: <code>CopyOnWriteArrayList</code> (#74)
- 🎯 <b>Specialised ones worth naming</b> → <code>EnumMap</code>/<code>EnumSet</code> (array / bit set, fastest for enum keys) · <code>IdentityHashMap</code> (== instead of equals) · <code>WeakHashMap</code> (#95)

<callout icon="🎤" color="purple_bg">
<b>Interview answer</b> → There are two roots: <code>Collection</code> (extends <code>Iterable</code>) for single elements and <code>Map</code> for key-value pairs. Collection splits into <code>List</code> (ordered, indexed, duplicates), <code>Set</code> (unique) and <code>Queue</code>/<code>Deque</code> (processing order). Implementations trade ordering for speed: hash → O(1) with no order, linked-hash → insertion order, tree → sorted at O(log n). Defaults: ArrayList, HashSet, HashMap, ArrayDeque.
</callout>

---

## 25 · HashMap Internals

<callout icon="💡" color="blue_bg">
<b>TL;DR</b>

- A HashMap is an <b>array of buckets</b>: 16 at first, load factor <b>0.75</b> → resize threshold <b>12</b>
- <code>put</code> / <code>get</code>: <code>hashCode()</code> → <b>spread</b> <code>h ^ (h >>> 16)</code> → bucket index <code>(n-1) & hash</code> → open <b>one</b> bucket
- Two keys in one bucket (a collision) → a linked chain. A chain longer than <b>8</b> in a table of <b>≥ 64</b> buckets → a <b>red-black tree</b>
- <code>size > capacity × 0.75</code> → <b>double</b> the table; each node stays at <code>i</code> or moves to <code>i + oldCap</code>
- O(1) on average, IF <code>hashCode</code> is good, <code>equals</code> is consistent with it, and keys never change
</callout>

### 🧠 Why it exists

- ❌ <b>Problem</b> → finding a key in a list or tree costs O(n) or O(log n)
- 🔑 <b>Insight</b> → turn the key into a number (<code>hashCode</code>) and use it as an <b>array index</b> → jump straight to one bucket → O(1) on average
- 💥 <b>Collisions</b> → different keys can land in the same bucket → keep a chain there and confirm the right key with <code>equals</code>
- 🌳 <b>Bad hashes</b> → a long chain becomes a red-black tree (Java 8) so the worst case is O(log n), not O(n)
- 📈 <b>Growth</b> → when entries exceed 75% of the buckets, double the array so chains stay short

<image source="notion-file-block://43535d09-e1ea-8184-978f-e8a89265fe0e/cf6d10ea-1e3f-4e80-932b-0147c4ccb047?space_id=87eebb4e-e9da-41ee-8abb-fc9e15040afc&name=d-hashmap-internals.svg">
HashMap put pipeline: hashCode → spread → (n-1) & hash, a 16-bucket table with collision chains, plus the resize / treeify / contract rules
</image>

### 🔍 put(k, v), step by step

```java
Node<K,V>[] table;                                   // the lockers, always a power of 2
class Node { int hash; K key; V value; Node next; }  // one parcel + an arrow to the next one in the chain

static final int hash(Object key) {                  // the real JDK code
    int h;
    return (key == null) ? 0 : (h = key.hashCode()) ^ (h >>> 16);
}
```

1. The table is created <b>lazily</b>: <code>new HashMap<>()</code> has no array until the first <code>put</code>.
2. <code>h = key.hashCode()</code>.
3. <b>Spread</b>: <code>hash = h ^ (h >>> 16)</code>. This number is <b>saved inside the node</b>, so <code>hashCode()</code> is never called again for this entry.
4. <b>Bucket</b> = <code>(n - 1) & hash</code>.
5. Empty bucket → put the node there. Otherwise walk the chain: a node with the <b>same hash AND </b><b><code>equals()</code></b> → replace its value (and <code>put</code> returns the old value) · no match → add a new node at the <b>end</b> of the chain.
6. <code>if (++size > threshold)</code> → <b>resize</b>.

<code>get(k)</code> repeats steps 2–4, then walks that <b>one</b> bucket's chain, comparing the stored hash first (cheap) and then <code>equals()</code>.

A <code>null</code> key → hash 0 → always bucket 0. Only one null key can exist.

### Why the bucket count is a power of 2

- <code>n - 1</code> in binary is all ones: 16 − 1 = <code>1111</code>.
- So <code>(n - 1) & hash</code> just <b>keeps the last 4 bits</b> of the hash. That gives the same answer as <code>hash % 16</code>, but a bitwise AND is far cheaper than a division.
- It also makes the resize trick below work.

### Why the spread <code>h ^ (h >>> 16)</code>?

With 16 buckets only the <b>last 4 bits</b> pick the bucket. It's like sorting people into lockers by the <b>last digit of their phone number</b>: people whose numbers differ only at the start all end up in the same locker.

<code>h >>> 16</code> slides the top 16 bits down to the bottom, and <code>^</code> mixes them in. Now the top bits also influence the bucket.

```javascript
65536  → no spread: last 4 bits 0000 → bucket 0  · spread: 65536 ^ 1  = 65537  → bucket 1
131072 → no spread: last 4 bits 0000 → bucket 0  · spread: 131072 ^ 2 = 131074 → bucket 2
196608 → no spread: bucket 0                     · spread: 196608 ^ 3 = 196611 → bucket 3
```

⚠️ Small hashCodes (\< 65536) have an empty top half, so <code>h >>> 16</code> is 0 and the spread changes nothing.

### Resize: double, and each node moves at most once

When <code>size > capacity × 0.75</code>, capacity and threshold both double:

```javascript
put #1   → array created: 16 buckets, threshold 12   (creation, not a doubling)
put #13  → 13 > 12 → 32 buckets,  threshold 24        ← doubling 1
put #25  → 25 > 24 → 64 buckets,  threshold 48        ← doubling 2
put #49  → 49 > 48 → 128 buckets, threshold 96        ← doubling 3
```

Doubling means the index reads <b>one more bit</b> of the hash. If that new bit is 0, the node <b>stays at </b><b><code>i</code></b>. If it's 1, it <b>moves to </b><b><code>i + oldCap</code></b>. Nothing else is possible, so no hashing is redone.

```javascript
              16 buckets → mask 1111     32 buckets → mask 11111
37 = 100101   →  0101 = 5                →  00101 = 5     (new bit 0 → stays)
53 = 110101   →  0101 = 5                →  10101 = 21    (new bit 1 → moves +16)
```

A resize costs O(n) but happens rarely, so <code>put</code> is <b>amortized O(1)</b>, the same idea as ArrayList. <code>new HashMap<>(100)</code> gets <b>128</b> buckets (rounded up to a power of 2).

### Collisions → tree (treeify)

- A chain is a linked list, so searching it is O(length).
- Chain longer than <b>8</b> AND table <b>≥ 64</b> buckets → that bucket becomes a <b>red-black tree</b> of <code>TreeNode</code>s → O(log n).
- Table <b>\< 64</b> → Java <b>resizes instead</b>, hoping the keys spread out. A tree turns back into a list when it shrinks to <b>6</b>.
- Measured with a key whose <code>hashCode()</code> always returns 42: puts 1–8 → one chain in 16 buckets · put 9 → resize to 32 · put 10 → resize to 64 · put 11 → the bucket becomes a tree.

### The equals / hashCode contract

1. <code>a.equals(b)</code> ⇒ <code>a.hashCode() == b.hashCode()</code> <b>must</b> hold.
2. The same hashCode does <b>not</b> have to mean equal. That's just a collision (<code>"Aa"</code> and <code>"BB"</code> both hash to 2112).
3. Override <b>both</b> or <b>neither</b>.
4. <b>Never mutate a key</b> after <code>put</code>. The node keeps the old hash, so lookups go to the wrong bucket. Strings and Integers are great keys because they're immutable.

| Bug | What happens | Result |
| --- | --- | --- |
| <code>equals</code> without <code>hashCode</code> | default hashCodes differ → different buckets → <code>equals</code> is never even called | size 2, <code>get</code> → null |
| <code>hashCode</code> without <code>equals</code> | same bucket, but <code>Object.equals</code> means "same object?" → no | size 2, <code>get</code> → null |
| key mutated after <code>put</code> | stored under the old hash, no longer equal | <code>get</code> → null, but size 1 and <code>containsValue</code> → true |

### 🧪 Step through it: 11 programs

Each program draws the <b>real bucket table</b> from inside the JVM: bucket indexes, chains, the bucket count, and the <b>tree</b> badge when a bucket treeifies.

<embed source="notion-file-block://43535d09-e1ea-818f-9aa4-ea549fcc5765/921e974a-4a9e-4921-992c-8f0e0d1009ad?space_id=87eebb4e-e9da-41ee-8abb-fc9e15040afc&name=c25-hashmap-internals-steppers.html">
#25 HashMap internals: 11 step-throughs
</embed>

<callout icon="❌" color="red_bg">
<b>Mistakes I made</b> (what I said → the correct concept)

- Resizes for 30 puts: I said "75%, so 3 times"<br />→ count the thresholds: doublings at <b>#13 and #25</b> → 2 doublings, capacity <b>64</b>, threshold <b>48</b> (creating the array at #1 isn't a doubling)
- I said a long chain becomes a <code>TreeMap</code><br />→ it becomes a red-black tree of <b><code>TreeNode</code></b><b>s inside that bucket</b>, not a TreeMap
- I knew a node moves by 16 on resize, but not why<br />→ doubling reads <b>one more hash bit</b>, worth <code>oldCap</code> · bit 1 → <code>i + oldCap</code>, bit 0 → stays
- I couldn't explain why it's a power of 2 or why the spread exists<br />→ power of 2: <code>(n-1) & h</code> = a fast <code>h % n</code> · spread: only the last bits pick the bucket, so fold the top 16 bits in
- I skipped the <code>equals</code>-without-<code>hashCode</code> question<br />→ <code>2 null</code>: different default hashCodes mean different buckets, so <code>equals</code> is never called
- I didn't know where <code>h ^ (h >>> 16)</code> happens<br />→ right after <code>hashCode()</code>, in <code>HashMap.hash(key)</code> · the result is saved in <code>Node.hash</code>
</callout>

<callout icon="⚠️" color="yellow_bg">
<b>Gotchas</b>

- Override <code>equals</code> → you <b>must</b> override <code>hashCode</code> (and the other way round)
- Mutable keys break the map · use immutable keys
- A constant <code>hashCode</code> → everything lands in one bucket → resizes, then a tree → slow
- <code>int n = map.get("missing")</code> → unboxing null → NPE · use <code>getOrDefault</code>
- HashMap is not thread-safe (#26)
</callout>

### 🔴 Deep dive · SDE-2

- 📏 <b>Size it right</b> → <code>new HashMap&lt;&gt;(1000)</code> means 1000 <b>buckets</b> (→ 1024), and the threshold is 75% → it still resizes once you pass 768 entries · Java 19+ <code>HashMap.newHashMap(1000)</code> sizes for 1000 <b>entries</b> (→ 2048 buckets)
- 🔀 <b>Iteration order can change after a resize</b> → same 4 keys, different order (verified) → never rely on HashMap order, use LinkedHashMap
- ↔️ <b>Resize split</b> → doubling adds one bit to the index → each entry stays at <code>i</code> or moves to <code>i + oldCap</code>, nothing else → that's why resize is a cheap linear pass
- 🛡️ <b>Hash flooding</b> → an attacker sending many keys with equal hashes (e.g. crafted String keys) would make chains O(n); treeifying (needs ≥ 8 in a bucket and ≥ 64 buckets) caps it at O(log n), best when keys are <code>Comparable</code>
- 🧵 <b>Not thread-safe</b> → concurrent writes lose entries (Java 7 could even loop forever during a concurrent resize) → ConcurrentHashMap (#26, #74)

```java
HashMap<Integer, Integer> a = new HashMap<>(1000), b = HashMap.newHashMap(1000);   // read table.length via reflection
// put 4 keys, grow past the threshold with 20 temp keys, remove them, print keySet again
static int bucket(Object k, int n) { int h = k.hashCode(); return (h ^ (h >>> 16)) & (n - 1); }
```

```javascript
buckets: new HashMap<>(1000) → 1024, newHashMap(1000) → 2048 · after 1000 puts → 2048 (resized) vs 2048
same 4 keys before/after a resize: [bravo, alpha, delta, charlie] → [delta, bravo, alpha, charlie]
bucket of "alpha": in 16 → 7, in 32 → 23 (stays or moves by +16, never elsewhere)
```

<callout icon="🎤" color="purple_bg">
<b>Interview answer</b>

- HashMap is an array of buckets (default 16, load factor 0.75).
- <code>put</code> computes <code>hashCode()</code>, spreads the high bits with <code>h ^ (h >>> 16)</code>, and picks the bucket with <code>(n-1) & hash</code>, which is why capacity is always a power of 2.
- Collisions chain in a linked list. A bucket becomes a red-black tree once it passes 8 nodes and the table has at least 64 buckets.
- When size exceeds capacity × 0.75 the table doubles, and every node either stays at <code>i</code> or moves to <code>i + oldCap</code>.
- O(1) on average. Correctness depends on the <code>equals</code>/<code>hashCode</code> contract and on immutable keys.
</callout>

---

## 26 · HashMap vs Hashtable vs ConcurrentHashMap

<callout icon="💡" color="blue_bg">
<b>TL;DR</b>

- <b>HashMap</b>: no locks → fast, but <b>unsafe</b> with threads (entries get lost, size goes wrong)
- <b>Hashtable</b>: <b>one lock</b> for the whole table → safe, but everyone waits, even readers · legacy
- <b>ConcurrentHashMap</b>: reads take <b>no lock</b>, writes lock just <b>one bucket</b> (or use CAS) → safe and fast
- ⚠️ Thread-safe <b>methods</b> ≠ thread-safe <b>code</b>: <code>put(k, get(k) + 1)</code> loses updates on ALL three → use <code>merge</code> / <code>compute</code> / <code>putIfAbsent</code>
</callout>

### 🧠 Why it exists

- ❌ <b>HashMap is not thread-safe</b> → concurrent <code>put</code>s lose entries or corrupt the table
- 🐌 <b>Hashtable (Java 1.0)</b> → fixed it with <code>synchronized</code> on <b>every</b> method → one lock for the whole map → all threads queue, even readers
- ✅ <b>ConcurrentHashMap</b> → locks only the one bucket being written (and uses CAS for empty buckets); reads take no lock → scales with cores
- 🔑 <b>Atomic compound operations</b> (<code>merge</code>, <code>compute</code>, <code>putIfAbsent</code>) → because two separately safe calls are still a race

<image source="notion-file-block://43535d09-e1ea-812e-8f0d-e7da4573474d/555b7469-3b03-4df8-8718-85b6a71eab83?space_id=87eebb4e-e9da-41ee-8abb-fc9e15040afc&name=d-concurrent-maps.svg">
HashMap no lock (writers collide) vs Hashtable one lock (everyone queues) vs ConcurrentHashMap per-bucket locks (parallel unless same bucket)
</image>

### 🔍 Why each one behaves that way

<b>HashMap loses entries, even with different keys.</b> Inside <code>put</code>, HashMap does <code>if (table[i] == null) table[i] = newNode(...)</code>. That's a <b>check-then-act</b> with no lock:

1. Two different keys can land in the <b>same bucket</b> (a normal collision).
2. Thread A checks: bucket empty. Thread B checks: bucket empty.
3. A writes its node. B writes its node <b>over</b> A's. A's entry is gone.
4. <code>size++</code> is really <b>read → add → write</b>. Both read 10, both write 11, so the size is wrong too.
5. During a resize, threads moving nodes can lose whole chains. (In Java 7 a concurrent resize could even create a <b>cycle</b> → an infinite loop at 100% CPU.)

<b>Hashtable is safe but slow.</b> Every method is <code>synchronized</code> on the table object itself. One thread inside → every other thread waits, for any key, even for <code>get</code>.

<b>ConcurrentHashMap is safe and fast.</b>

- <code>get</code> is a <b>volatile read with no lock</b>, so all readers run at the same time.
- <code>put</code> into an <b>empty</b> bucket uses <b>CAS</b> (compare-and-swap: "write only if it's still empty", done in one CPU instruction).
- <code>put</code> into a <b>non-empty</b> bucket locks <b>only that bucket</b> (<code>synchronized</code> on its first node). Other buckets stay free.

### 🧪 Locking simulator (4 scenarios)

Pick a scenario and a map, then press Tick. The table at the bottom compares how many ticks each map needs.

<embed source="notion-file-block://43535d09-e1ea-8108-89c2-c845126cf70b/c1da1146-ad09-4215-bb6a-f6641b127749?space_id=87eebb4e-e9da-41ee-8abb-fc9e15040afc&name=lock-sim.html">
Locking simulator: 4 threads on HashMap / Hashtable / ConcurrentHashMap across mixed, read-heavy, hot-key and spread-writes scenarios
</embed>

| Scenario | HashMap | Hashtable | ConcurrentHashMap | Why |
| --- | --- | --- | --- | --- |
| Mixed | 3 ticks, 💥 1 race | 12 ticks | 4 ticks | CHM runs everything except two writers on the same bucket |
| Read-heavy | 3 ticks | 12 ticks | <b>3 ticks</b> | reads never lock in CHM, but they lock the whole table in Hashtable |
| Hot key (all write bucket 2) | 3 ticks, 💥 every tick | 12 ticks | 12 ticks | one bucket = one lock → nobody can be parallel · real fix: split the counter (<code>LongAdder</code>) |
| Writes spread out | 3 ticks, no clash | 12 ticks | <b>3 ticks</b> | different buckets = different locks → fully parallel |

### The biggest lesson: thread-safe methods ≠ thread-safe code

A counter written as <code>map.put(k, map.get(k) + 1)</code> is <b>two separate calls</b>:

1. T1 calls <code>get</code> → reads 5. The lock (if any) is released.
2. T2 calls <code>get</code> → also reads 5.
3. T1 calls <code>put(6)</code>. T2 calls <code>put(6)</code>.
4. Two increments happened, but the value only went up by 1 → a <b>lost update</b>.

Hashtable and ConcurrentHashMap make each <b>single call</b> safe. They can't protect the <b>gap between two calls</b>. Measured on real Java with 4 threads × 250k increments:

| Code | Result (should be 1,000,000) |
| --- | --- |
| HashMap, <code>put(k, get(k) + 1)</code> | 582,040 ❌ |
| Hashtable, <code>put(k, get(k) + 1)</code> | 389,838 ❌ even though it's "thread-safe" |
| ConcurrentHashMap, <code>put(k, get(k) + 1)</code> | 359,993 ❌ same reason |
| ConcurrentHashMap, <code>merge(k, 1, Integer::sum)</code> | <b>1,000,000 ✅</b> |
| Hashtable + your own <code>synchronized (table) { … }</code> | 1,000,000 ✅ but slower (one lock for everything) |

<b>The fix</b>: use one <b>atomic</b> call that does read + change + write while holding the bucket's lock.

| Instead of (2 calls, racy) | Use (1 atomic call) |
| --- | --- |
| <code>put(k, get(k) + 1)</code> | <code>merge(k, 1, Integer::sum)</code> |
| <code>if (!containsKey(k)) put(k, v)</code> | <code>putIfAbsent(k, v)</code> |
| <code>if (get(k) == null) put(k, new ArrayList<>())</code> | <code>computeIfAbsent(k, x -> new ArrayList<>())</code> |
| update based on the old value | <code>compute(k, (key, old) -> …)</code> |

### 🔬 Race replays (from the real 4-thread runs)

Step through each experiment: both threads, the shared value, and who holds the lock.

<embed source="notion-file-block://43535d09-e1ea-8111-b0dd-d4de2e2e3bdb/5dddf6e9-88ae-4339-baa2-d94efa943791?space_id=87eebb4e-e9da-41ee-8abb-fc9e15040afc&name=race-replay.html">
Race replay: step-by-step two-thread timelines explaining each experiment's result
</embed>

### Why does ConcurrentHashMap ban null?

With threads, <code>get(k)</code> returning <code>null</code> must mean exactly one thing: <b>"absent"</b>. If null values were allowed, you'd have to call <code>containsKey(k)</code> and then <code>get(k)</code> to tell them apart, which is two calls with a gap, the same race as above. So <code>put(k, null)</code> and <code>put(null, v)</code> → <b>NullPointerException</b>.

### Iterating while the map changes

- <b>HashMap / Hashtable</b> are <b>fail-fast</b>: they keep a <code>modCount</code>, and the iterator checks it on every <code>next()</code>. A change during a for-each → <code>ConcurrentModificationException</code>.
- <b>ConcurrentHashMap</b> is <b>weakly consistent</b>: changes during the loop never throw. You may or may not see the new entries.

### Side by side

|  | HashMap | Hashtable | ConcurrentHashMap |
| --- | --- | --- | --- |
| Thread-safe? | ❌ | ✅ | ✅ |
| How it locks | no locks | <b>one lock</b> on the whole table | reads: none · writes: CAS or a lock on that bucket |
| Do reads block? | — | yes | almost never |
| <code>null</code> key / value | 1 null key, null values ✅ | ❌ NPE | ❌ NPE |
| Modify while iterating | <code>ConcurrentModificationException</code> | fail-fast | ✅ no exception |
| Long chains → tree | ✅ | ❌ | ✅ |
| Use | single-threaded code (the default) | legacy, don't use | maps shared between threads |

<b>Java 7 vs Java 8 CHM</b> (an older interview question): Java 7 split the table into <b>16 segments</b>, each with its own lock, so at most 16 writers at once. Java 8+ locks <b>per bucket</b> (CAS + <code>synchronized</code> on the first node), has lock-free reads and tree buckets.

### 🧪 Step through it: 11 programs

Null rules on all three maps, <code>putIfAbsent</code> returning the old value, lazy <code>computeIfAbsent</code>, grouping, <code>merge</code> counters, <code>compute</code> removing a key, fail-fast vs weakly consistent iteration, and the two-call gap.

<embed source="notion-file-block://43535d09-e1ea-81a1-98fc-cd8960d71cc5/61fe50a7-966f-4790-91d7-0b7ff1c139d1?space_id=87eebb4e-e9da-41ee-8abb-fc9e15040afc&name=c26-concurrent-maps-steppers.html">
#26 HashMap vs Hashtable vs ConcurrentHashMap: 11 step-throughs
</embed>

<callout icon="❌" color="red_bg">
<b>Mistakes I made</b> (what I said → the correct concept)

- Which statements about <code>Collections.synchronizedMap</code> are true: I picked b, c, d<br />→ only <b>b and c</b>. It locks <b>each call separately</b> (one lock, like Hashtable), so a <code>get</code> followed by a <code>put</code> is still a race
- <code>putIfAbsent</code> / <code>computeIfAbsent</code> output: I said "true, false, 1, a6 b99"<br />→ <b><code>null 1 1</code></b> then <b><code>{a=6, b=10}</code></b>. <code>putIfAbsent</code> returns the <b>previous value</b> (null if it was missing), not a boolean. <code>computeIfAbsent</code> does <b>not run</b> the function when the key already exists
</callout>

<callout icon="⚠️" color="yellow_bg">
<b>Gotchas</b>

- "Thread-safe" collection + <code>get</code> then <code>put</code> = still a race → use <code>merge</code> / <code>compute</code> / <code>putIfAbsent</code> / <code>computeIfAbsent</code>
- <code>Collections.synchronizedMap</code> = one lock, just as slow as Hashtable · to iterate it you must also wrap the loop in <code>synchronized (map)</code>
- CHM <code>size()</code> is only an estimate while other threads are writing
- Hot key: even CHM serializes writes to the same bucket → for counters use <code>LongAdder</code> (later, in concurrency)
</callout>

### 🔴 Deep dive · SDE-2

- ⚙️ <b>ConcurrentHashMap internals (Java 8+)</b> → empty bucket: insert with a <b>CAS</b> (no lock) · non-empty: <code>synchronized</code> on the bucket's first node · reads: volatile reads, no lock · size: striped counters (like <code>LongAdder</code>), so <code>size()</code> is an estimate while writers run
- 🔁 <b>Recursive </b><b><code>computeIfAbsent</code></b><b> is illegal</b> → a mapping function that updates the same map throws <code>IllegalStateException: Recursive update</code> in CHM and CME in HashMap → classic memoised-recursion bug (fib below)
- 🐢 <b>Keep compute functions short</b> → they run while holding the bucket lock → a slow DB call inside <code>computeIfAbsent</code> blocks every other writer to that bucket
- 📊 <b><code>mappingCount()</code></b> returns a <code>long</code> for maps above <code>Integer.MAX_VALUE</code> entries

```java
static long fib(Map<Integer, Long> memo, int n) {
    if (n < 2) return n;
    return memo.computeIfAbsent(n, k -> fib(memo, k - 1) + fib(memo, k - 2));
}
fib(new ConcurrentHashMap<>(), 30);   fib(new HashMap<>(), 30);
```

```javascript
CHM.computeIfAbsent calling itself → IllegalStateException: Recursive update
HashMap.computeIfAbsent calling itself → ConcurrentModificationException
CHM putIfAbsent → null, then 1
```

<callout icon="🎤" color="purple_bg">
<b>Interview answer</b>

- HashMap isn't thread-safe: concurrent puts lose entries and corrupt the size (Java 7 resizes could even loop forever).
- Hashtable is thread-safe through one lock on every method, so even reads wait. It's legacy.
- ConcurrentHashMap reads without locks and writes with CAS or a lock on just one bucket, so threads on different buckets run in parallel. It forbids nulls so <code>get</code> returning null always means "absent", and its iterators are weakly consistent.
- Thread-safe methods don't make compound actions safe: use atomic methods like <code>merge</code>, <code>compute</code> and <code>putIfAbsent</code>.
</callout>

---

## 27 · LinkedHashMap & TreeMap

<callout icon="💡" color="blue_bg">
<b>TL;DR</b>

- <b>LinkedHashMap</b> = a HashMap + a <b>doubly linked list</b> through all entries → predictable order (insertion order by default, or <b>access order</b>), still O(1)
- Access order + <code>removeEldestEntry</code> = an <b>LRU cache</b> in a few lines
- <b>TreeMap</b> = a <b>red-black tree</b> → keys always <b>sorted</b>, O(log n), plus nearest-key lookups (<code>floorKey</code>, <code>ceilingKey</code>…) and range views
- TreeMap compares keys → keys must be <code>Comparable</code> (or you pass a <code>Comparator</code>), and a null key → NPE
</callout>

### 🧠 Why it exists

- ❌ <b>HashMap gives no order</b> → iteration follows bucket positions, which change when it resizes
- 🔗 <b>LinkedHashMap</b> → a HashMap plus a doubly linked list through the entries → predictable insertion order, or <b>access order</b> (most recently used last) → the basis of an LRU cache
- 🌳 <b>TreeMap</b> → keys kept sorted in a red-black tree → O(log n) operations, but ordered iteration and range queries (<code>floorKey</code>, <code>headMap</code>, <code>subMap</code>)
- 🎯 <b>Pick by the question you'll ask</b> → "find by key" (HashMap), "in arrival order" (LinkedHashMap), "nearest / range / sorted" (TreeMap)

<image source="notion-file-block://43535d09-e1ea-81c4-a409-dafedc77fdf9/68dbb899-bb14-400e-8b0a-e726469428d9?space_id=87eebb4e-e9da-41ee-8abb-fc9e15040afc&name=d-linked-tree-maps.svg">
LinkedHashMap: HashMap buckets plus a linked list through entries (LRU = access order + removeEldestEntry) · TreeMap: a red-black tree, always sorted
</image>

### 🔍 LinkedHashMap, step by step

1. Every entry is a normal HashMap node <b>plus</b> two extra arrows: <code>before</code> and <code>after</code>. The map also keeps <code>head</code> and <code>tail</code>.
2. <code>put</code> of a <b>new</b> key → the node goes into its bucket as usual, <b>and</b> is linked at the <b>tail</b>.
3. <code>put</code> of an <b>existing</b> key (insertion-order mode) → only the value changes. Its position in the list stays.
4. <b>Access order</b> (<code>new LinkedHashMap<>(16, 0.75f, true)</code>): every <code>get</code> or <code>put</code> moves that entry to the <b>tail</b>. So the <b>head</b> is always the <b>least recently used</b> entry.
5. After each insert, the map calls <code>removeEldestEntry(head)</code>. It returns <code>false</code> by default. Override it to return <code>true</code> when the map is too big, and the head is evicted.

```java
// LRU cache that keeps at most 100 entries
Map<K, V> cache = new LinkedHashMap<>(16, 0.75f, true) {
    protected boolean removeEldestEntry(Map.Entry<K, V> eldest) {
        return size() > 100;
    }
};
```

Iteration walks the linked list, so it costs O(size). A HashMap's iteration walks every bucket, so it costs O(capacity + size).

### 🔍 TreeMap, step by step

1. A <b>binary search tree</b>: everything in the left subtree is smaller, everything in the right is bigger.
2. <code>put</code> / <code>get</code> walk from the root, going left or right by <code>compareTo</code> (or your <code>Comparator</code>). That's O(height).
3. <b>Red-black</b> colouring rules plus rotations after each insert / delete keep the tree balanced: height ≈ log n. So every operation is O(log n), even for sorted input that would turn a plain BST into a linked list.
4. Because it's sorted, it can answer questions a HashMap can't:

| Method | Returns |
| --- | --- |
| <code>firstKey()</code> / <code>lastKey()</code> | smallest / largest key |
| <code>floorKey(x)</code> | largest key <b>≤</b> x (or null) |
| <code>ceilingKey(x)</code> | smallest key <b>≥</b> x |
| <code>lowerKey(x)</code> / <code>higherKey(x)</code> | strictly <b>\<</b> x / strictly <b>></b> x |
| <code>headMap(x)</code> / <code>tailMap(x)</code> / <code>subMap(a, b)</code> | <b>live</b> views of a key range |
| <code>pollFirstEntry()</code> / <code>descendingMap()</code> | remove the smallest / view in reverse |

<b>Equality in a TreeMap means </b><b><code>compare(a, b) == 0</code></b>, not <code>equals</code>. With a case-insensitive comparator, "Neel" and "NEEL" are the same key.

### Which map when?

| Need | Use |
| --- | --- |
| Just fast lookups | <code>HashMap</code> |
| Remember insertion order (e.g. JSON-like output) | <code>LinkedHashMap</code> |
| LRU cache | <code>LinkedHashMap</code> with access order |
| Sorted keys, ranges, "nearest key" | <code>TreeMap</code> |

### 🧪 Step through it: 10 programs

HashMap vs LinkedHashMap order, re-putting a key, access order, an LRU cache, sorted keys, floor / ceiling / lower / higher, live range views, a reverse comparator, non-comparable keys, and null keys.

<embed source="notion-file-block://43535d09-e1ea-8123-a643-d539065d0b7c/fa0960ff-dcab-4af2-97ed-693d5646fdf8?space_id=87eebb4e-e9da-41ee-8abb-fc9e15040afc&name=c27-linkedhashmap-treemap-steppers.html">
#27 LinkedHashMap & TreeMap: 10 step-throughs
</embed>

<callout icon="⚠️" color="yellow_bg">
<b>Gotchas</b>

- <code>new TreeMap<>()</code> with a key class that isn't <code>Comparable</code> compiles, then throws <b>ClassCastException</b> on the first <code>put</code>
- TreeMap null key → NPE (null values are fine)
- In access-order mode even <code>get</code> is a structural change → iterating while calling <code>get</code> throws <code>ConcurrentModificationException</code>
- <code>headMap</code> / <code>tailMap</code> are <b>live views</b>: changes to the map show through
</callout>

### 🔴 Deep dive · SDE-2

- 🧭 <b>TreeMap navigation is the real reason to use it</b> → <code>floorKey/ceilingKey/lowerKey/higherKey</code>, <code>firstEntry/lastEntry</code>, <code>headMap/tailMap/subMap</code> views → tax slabs, rate cards, time-series lookups, interval scheduling
- 🌳 <b>Red-black tree</b> → O(log n) get/put/remove, height ≤ 2·log₂(n+1) → no worst-case blow-up
- 🧵 <b>Concurrent sorted map</b> → <code>ConcurrentSkipListMap</code> (lock-free skip list), not a synchronized TreeMap
- 🗑️ <b>LRU</b> → <code>LinkedHashMap(cap, 0.75f, true)</code> + <code>removeEldestEntry</code> (#82) · <code>get</code> reorders in access mode, so even reads are structural changes

```java
TreeMap<Integer, String> slabs = new TreeMap<>(Map.of(0, "0%", 300_000, "5%", 700_000, "10%", 1_000_000, "15%", ...));
slabs.floorEntry(850_000);  slabs.ceilingKey(850_000);  slabs.headMap(700_000).keySet();
```

```javascript
tax slab for 850000 → floorEntry = 700000=10% · ceilingKey(850000) = 1000000 · headMap(700000) = [0, 300000]
```

<callout icon="🎤" color="purple_bg">
<b>Interview answer</b> → LinkedHashMap extends HashMap and threads a doubly linked list through the entries, so iteration follows insertion order, or access order if you pass <code>accessOrder = true</code>. With access order and <code>removeEldestEntry</code> it becomes an LRU cache. TreeMap is a red-black tree: keys stay sorted by <code>compareTo</code> or a Comparator, every operation is O(log n), and it supports navigation like floor/ceiling and range views. It needs comparable keys and rejects null keys.
</callout>

---

## 28 · HashSet & TreeSet

<callout icon="💡" color="blue_bg">
<b>TL;DR</b>

- Every Set is a <b>Map in disguise</b>: your element is the <b>key</b>, and one shared dummy object (<code>PRESENT</code>) is the value
- <code>HashSet</code> → a HashMap → O(1), no order, uses <code>hashCode</code> + <code>equals</code> · <code>LinkedHashSet</code> → insertion order · <code>TreeSet</code> → a TreeMap → sorted, O(log n), uses <code>compareTo</code> / a Comparator
- <code>add</code> returns <code>false</code> when the element is already there
- TreeSet decides "duplicate" with <code>compare(a, b) == 0</code>, <b>not</b> <code>equals</code>
</callout>

### 🧠 Why it exists

- 🔑 <b>A Set answers "is it there?" and keeps no duplicates</b> → that's exactly a Map's key set
- ♻️ <b>So the JDK reuses maps</b> → <code>HashSet</code> is a <code>HashMap</code> with a dummy value, <code>LinkedHashSet</code> a <code>LinkedHashMap</code>, <code>TreeSet</code> a <code>TreeMap</code>
- ⚖️ <b>Uniqueness is decided by</b> <code>equals/hashCode</code> (Hash\*) or by the <b>comparator</b> (Tree\*) → if those disagree, the set behaves differently from what you expect

<image source="notion-file-block://43535d09-e1ea-8194-8dcb-e2180175859f/db6af36b-1f01-474b-87f7-cd844e943b7a?space_id=87eebb4e-e9da-41ee-8abb-fc9e15040afc&name=d-sets-backed-by-maps.svg">
HashSet wraps a HashMap, LinkedHashSet wraps a LinkedHashMap, TreeSet wraps a TreeMap · set.add(x) = map.put(x, PRESENT)
</image>

### 🔍 What really happens inside

```java
// inside java.util.HashSet (simplified)
private transient HashMap<E, Object> map;
private static final Object PRESENT = new Object();

public boolean add(E e) {
    return map.put(e, PRESENT) == null;   // put returns the OLD value: null means "e was new"
}
public boolean contains(Object o) { return map.containsKey(o); }
```

So everything you learned in #25 applies to HashSet directly: buckets, resize at 75%, treeify, and above all the <b>equals / hashCode contract</b>.

1. <code>set.add(x)</code> → <code>x.hashCode()</code> → spread → bucket.
2. Walk that bucket: same hash <b>and</b> <code>equals</code> → it's already there → <code>put</code> returns PRESENT → <code>add</code> returns <b>false</b>.
3. Otherwise → new node → <code>put</code> returns null → <code>add</code> returns <b>true</b>.

<b>Why your own class needs </b><b><code>equals</code></b><b> AND </b><b><code>hashCode</code></b>: without them, two <code>new User("neel")</code> objects have different default hashCodes (≈ memory identity) and <code>equals</code> means "same object", so the set stores <b>both</b>.

### TreeSet: the comparator is the judge

TreeSet stores elements in a red-black tree, ordered by <code>compareTo</code> or your <code>Comparator</code>. It never calls <code>equals</code>:

- <code>new TreeSet<>(Comparator.comparing(String::length))</code> → <code>"hi"</code> and <code>"yo"</code> both have length 2 → <code>compare</code> = 0 → <b>"yo" is treated as a duplicate and silently dropped</b>.
- So make your comparator break ties (e.g. <code>.thenComparing(Comparator.naturalOrder())</code>) unless you really want that.

Navigation (same as TreeMap): <code>first()</code>, <code>last()</code>, <code>floor(x)</code> ≤, <code>ceiling(x)</code> ≥, <code>lower</code> \<, <code>higher</code> >, <code>headSet</code>, <code>tailSet</code>, <code>subSet</code>, <code>pollFirst()</code>, <code>descendingSet()</code>.

### Set algebra (these change the set you call them on)

| Operation | Method | <code>{1,2,3,4}</code> with <code>{3,4,5}</code> |
| --- | --- | --- |
| Union | <code>a.addAll(b)</code> | \{1, 2, 3, 4, 5\} |
| Intersection | <code>a.retainAll(b)</code> | \{3, 4\} |
| Difference | <code>a.removeAll(b)</code> | \{1, 2\} |

Copy first (<code>new TreeSet<>(a)</code>) if you need to keep <code>a</code>.

### Side by side

|  | HashSet | LinkedHashSet | TreeSet |
| --- | --- | --- | --- |
| Backed by | HashMap | LinkedHashMap | TreeMap |
| Order | none | insertion | sorted |
| add / contains / remove | O(1) avg | O(1) avg | O(log n) |
| Duplicate test | <code>hashCode</code>  • <code>equals</code> | same | <code>compare == 0</code> |
| <code>null</code> | one allowed | one allowed | ❌ NPE |

### 🧪 Step through it: 10 programs

HashSet's real buckets, missing vs proper equals/hashCode, LinkedHashSet dedupe, TreeSet navigation, the comparator-duplicate trap, nulls, set algebra, a mutated element getting lost, and <code>Set.of</code> rejecting duplicates.

<embed source="notion-file-block://43535d09-e1ea-81b7-b64e-d6199101bec4/b609f674-75f2-4e52-9b95-49545c48bcf9?space_id=87eebb4e-e9da-41ee-8abb-fc9e15040afc&name=c28-hashset-treeset-steppers.html">
#28 HashSet & TreeSet: 10 step-throughs
</embed>

<callout icon="⚠️" color="yellow_bg">
<b>Gotchas</b>

- Mutating an element after adding it → it stays in its old bucket → <code>contains</code> returns false
- TreeSet with a non-Comparable class and no Comparator → <code>ClassCastException</code> on the first add
- <code>Set.of("a", "a")</code> → <code>IllegalArgumentException</code> (duplicates are rejected at creation)
- Printing a HashSet shows bucket order. Never rely on it.
</callout>

### 🔴 Deep dive · SDE-2

- ⚖️ <b>TreeSet uses only the comparator</b> → a case-insensitive comparator treats Neel / neel / NEEL as one element → two are silently dropped (verified) → "consistent with equals" matters
- 🧮 <b>EnumSet</b> → a single <code>long</code> used as a bit set (for ≤ 64 constants) → <code>contains</code>/<code>add</code> are bit operations → always prefer it for sets of enums
- 💾 <b>HashSet memory</b> = a whole HashMap entry per element → for millions of ints use a <code>BitSet</code> or primitive set
- 🔑 <b>Mutable elements</b> → changing a field used in <code>hashCode</code> after adding "loses" the element (#16)

```java
Set<String> ci = new TreeSet<>(String.CASE_INSENSITIVE_ORDER); ci.addAll(List.of("Neel", "neel", "NEEL"));
EnumSet.of(DayOfWeek.SATURDAY, DayOfWeek.SUNDAY).contains(DayOfWeek.MONDAY);
```

```javascript
TreeSet(CASE_INSENSITIVE) of Neel/neel/NEEL → [Neel] (comparator says equal → dropped)
EnumSet (one long as a bit set): [SATURDAY, SUNDAY] contains MONDAY? false
```

<callout icon="🎤" color="purple_bg">
<b>Interview answer</b> → HashSet is backed by a HashMap: each element is a key mapped to a shared dummy value, so <code>add</code> is <code>map.put(e, PRESENT) == null</code>. That gives O(1) operations and makes uniqueness depend on <code>hashCode</code> and <code>equals</code>. LinkedHashSet adds insertion order. TreeSet is backed by a TreeMap: elements are sorted, operations are O(log n), and uniqueness is decided by <code>compareTo</code>/the Comparator, not <code>equals</code>, so the comparator must be consistent with equals.
</callout>

---

## 29 · PriorityQueue & ArrayDeque

<callout icon="💡" color="blue_bg">
<b>TL;DR</b>

- <code>PriorityQueue</code> = a <b>binary heap stored in an array</b>. <code>peek</code> O(1), <code>offer</code>/<code>poll</code> O(log n). Min-heap by default; pass <code>Comparator.reverseOrder()</code> for a max-heap.
- Only the <b>root</b> is guaranteed to be smallest. Printing or iterating a PQ is <b>not</b> sorted.
- <code>ArrayDeque</code> = a <b>circular array</b> with head and tail indexes. O(1) at both ends. Use it as your <b>queue AND your stack</b>, never <code>Stack</code>/<code>LinkedList</code>.
- Neither allows <code>null</code>.
</callout>

### 🧠 Why it exists

- 🔑 <b>PriorityQueue</b> → you need "the smallest (or most urgent) next" repeatedly, not a fully sorted list → a binary heap gives O(log n) insert and remove-min, O(1) peek, with no full sort
- 🧱 <b>Stored in an array</b> → children of i at 2i+1 and 2i+2 → no node objects, cache-friendly
- 🔁 <b>ArrayDeque</b> → a circular array with head and tail indexes → O(1) add/remove at both ends → the right Stack <b>and</b> Queue (faster than <code>Stack</code> and <code>LinkedList</code>)

<image source="notion-file-block://43535d09-e1ea-81e9-86e0-da035c0bd05b/a807d6e4-07be-4486-be40-72330f5d6e1c?space_id=87eebb4e-e9da-41ee-8abb-fc9e15040afc&name=d-heap-deque.svg">
Left: the heap array \[1,2,5,8,3\] and the same data drawn as a tree. Right: ArrayDeque's circular array with head and tail wrapping around.
</image>

### 🔍 How the heap works

The tree is never stored as nodes; it lives in a plain array:

- children of index <code>i</code> → <code>2i+1</code>, <code>2i+2</code> · parent → <code>(i-1)/2</code>
- <b>Heap rule</b>: every parent ≤ its children. Siblings can be in any order, which is why the array isn't sorted.

<b><code>offer(x)</code></b><b> — bubble up</b>

1. Put x at the end of the array (the next free spot in the tree).
2. While x \< its parent → swap. Stop when the parent is smaller or x reaches the root.
3. At most one swap per level → O(log n).

<b><code>poll()</code></b><b> — sift down</b>

1. Save the root (the answer).
2. Move the <b>last</b> element into the root.
3. While it's bigger than its smaller child → swap with that child.
4. Return the saved root. O(log n).

Polling repeatedly gives sorted order. That's heapsort, and it's why "top-K" problems use a PQ.

### 🔍 How ArrayDeque works

- An array plus <code>head</code> and <code>tail</code> indexes that <b>wrap around</b> the end (circular), so adding at the front never shifts anything.
- Full → doubles the array and copies (amortised O(1), like ArrayList).
- No node objects → much less memory and better cache use than LinkedList.

| You want | Methods on <code>Deque<T> d = new ArrayDeque<>()</code> |
| --- | --- |
| Queue (FIFO) | <code>offer</code> → tail · <code>poll</code> / <code>peek</code> ← head |
| Stack (LIFO) | <code>push</code> / <code>pop</code> / <code>peek</code> all at the head |
| Both ends | <code>offerFirst</code>, <code>offerLast</code>, <code>pollFirst</code>, <code>pollLast</code>, <code>peekFirst</code>, <code>peekLast</code> |

### Two families of methods

|  | Throws when it fails | Returns a special value |
| --- | --- | --- |
| Insert | <code>add</code> | <code>offer</code> → false |
| Remove | <code>remove</code> → NoSuchElementException | <code>poll</code> → null |
| Look | <code>element</code> → NoSuchElementException | <code>peek</code> → null |

### 🧪 Step through it: 10 programs

The real heap array (drawn as a tree) during offer and poll, a max-heap, why printing isn't sorted, the <code>int[]</code> pair pattern for DSA, empty-queue behaviour, ArrayDeque as a queue, a stack and both ends, and why <code>Stack</code> is legacy.

<embed source="notion-file-block://43535d09-e1ea-81c9-b6bf-f8cab19ba263/88da41f4-14d3-4a95-a45d-928662861a54?space_id=87eebb4e-e9da-41ee-8abb-fc9e15040afc&name=c29-priorityqueue-arraydeque-steppers.html">
#29 PriorityQueue & ArrayDeque: 10 step-throughs
</embed>

<callout icon="⚠️" color="yellow_bg">
<b>Gotchas</b>

- <code>System.out.println(pq)</code> or a for-each over a PQ → heap order, not sorted. Use <code>poll()</code> in a loop.
- <code>remove(Object)</code> and <code>contains</code> on a PQ are O(n) (linear scan)
- Changing an element's priority while it's inside the PQ breaks the heap. Remove it and re-add it.
- Comparator <code>(a, b) -> a - b</code> can overflow for big values. Use <code>Integer.compare(a, b)</code>.
- <code>Stack</code> extends <code>Vector</code>: synchronized (slow) and exposes <code>get(i)</code>. <code>Deque</code> is the modern stack.
- <code>ArrayDeque</code> / <code>PriorityQueue</code> reject <code>null</code> (null is how <code>poll</code> says "empty")
</callout>

### 🔴 Deep dive · SDE-2

- 👀 <b>Printing or iterating a PriorityQueue is NOT sorted</b> → it shows the heap array; only repeated <code>poll()</code> gives sorted order
- 🏆 <b>Top-K pattern</b> → keep a min-heap of size k → O(n log k) time, O(k) memory → streams of millions of events
- 🧱 <b>Building from a collection</b> → the constructor heapifies in O(n), faster than n <code>offer</code>s (O(n log n))
- 🐢 <b><code>remove(Object)</code></b><b> / </b><b><code>contains</code></b><b> are O(n)</b> → for "update priority" use remove + re-add, or a TreeSet / indexed heap
- 🧵 <b>Not thread-safe</b> → <code>PriorityBlockingQueue</code> or <code>DelayQueue</code> for scheduled work · ties are not FIFO → add a sequence number to the comparator if order matters

```java
new PriorityQueue<>(List.of(5, 1, 4, 2, 3));           // print it, then poll everything
for (int n : nums) { top.offer(n); if (top.size() > 3) top.poll(); }
```

```javascript
PQ toString/iteration is heap order, NOT sorted: [1, 2, 4, 5, 3] · poll order: [1, 2, 3, 4, 5]
top-3 with a size-3 MIN-heap (O(n log k)): [8, 9, 11]
```

<callout icon="🎤" color="purple_bg">
<b>Interview answer</b> → PriorityQueue is a binary min-heap stored in an array, with children at 2i+1 and 2i+2. offer adds at the end and sifts up, poll moves the last element to the root and sifts down, both O(log n), and peek is O(1). Ordering comes from Comparable or a Comparator, and iteration order is not sorted. ArrayDeque is a resizable circular array with O(1) add and remove at both ends. It's the recommended implementation for both queues and stacks, faster than LinkedList and the legacy synchronized Stack.
</callout>

---

## 30 · Comparable vs Comparator

<callout icon="💡" color="blue_bg">
<b>TL;DR</b>

- <code>Comparable<T></code> → <b>inside</b> the class, one method <code>compareTo(T o)</code> → the class's <b>one natural order</b>
- <code>Comparator<T></code> → <b>outside</b> the class, <code>compare(T a, T b)</code> → <b>as many orders as you like</b>, even for classes you can't edit
- Both return negative (a first) / 0 (equal) / positive (b first). Only the <b>sign</b> matters.
- Build comparators with <code>comparing</code>, <code>thenComparing</code>, <code>reversed</code>, <code>nullsFirst</code>. Never write <code>a - b</code>.
</callout>

### 🧠 Why it exists

- 🔑 <b>Sorting needs a rule</b> for "which comes first"
- 🏠 <b>Comparable</b> → the class defines its one natural order (<code>compareTo</code>) → <code>String</code>, <code>Integer</code>, <code>LocalDate</code>
- 🧰 <b>Comparator</b> → a separate object with any order you want, as many as you need, even for classes you can't change → built fluently with <code>Comparator.comparing(...).thenComparing(...)</code>
- 📏 <b>Contract</b> → negative / zero / positive, and it must be consistent (transitive) or sorting can throw <code>Comparison method violates its general contract</code>

<image source="notion-file-block://43535d09-e1ea-81b7-8bfd-eb250d3668de/2b3a08cb-8e5a-430e-9108-ad011a389d02?space_id=87eebb4e-e9da-41ee-8abb-fc9e15040afc&name=d-comparable-comparator.svg">
Comparable lives inside the class (one natural order). Comparator lives outside (any number of orders). Return value: negative / 0 / positive.
</image>

### 🔍 How it's used, step by step

<b>1. Comparable: the class decides</b>

```java
class Emp implements Comparable<Emp> {
    public int compareTo(Emp o) { return Integer.compare(age, o.age); }
}
Collections.sort(team);           // uses compareTo
new TreeSet<Emp>();               // uses compareTo
```

If the class does <b>not</b> implement Comparable, <code>Collections.sort(list)</code> doesn't even compile, and <code>new TreeSet<>()</code> compiles but throws <code>ClassCastException</code> on the first add.

<b>2. Comparator: you decide, from outside</b>

```java
list.sort(Comparator.comparing(Person::name));                       // by name
list.sort(Comparator.comparingInt(Person::age).reversed());          // by age, oldest first
list.sort(Comparator.comparing(String::length)
                    .thenComparing(Comparator.naturalOrder()));      // tie-break
new TreeMap<String, Integer>(String.CASE_INSENSITIVE_ORDER);         // custom key order
new PriorityQueue<int[]>((x, y) -> Integer.compare(x[0], y[0]));     // DSA pairs
```

<b>3. Reading a comparator</b>: <code>compare(a, b) < 0</code> → a goes first. So <code>Integer.compare(a, b)</code> is ascending and <code>Integer.compare(b, a)</code> is descending.

### Side by side

|  | Comparable | Comparator |
| --- | --- | --- |
| Package | <code>java.lang</code> | <code>java.util</code> |
| Method | <code>compareTo(T o)</code> | <code>compare(T a, T b)</code> |
| Where | inside the class | separate object / lambda |
| How many orders | one (natural) | unlimited |
| Needs to edit the class | yes | no |
| Used by | <code>Collections.sort(list)</code>, <code>TreeSet<>()</code>, <code>PriorityQueue<>()</code> | <code>list.sort(c)</code>, <code>new TreeSet<>(c)</code>, <code>new PriorityQueue<>(c)</code> |

### "Consistent with equals"

Sorted collections use <code>compare == 0</code> to mean "same element"; hash collections use <code>equals</code>. If they disagree, the two behave differently on the same data:

- <code>new BigDecimal("2.0")</code> vs <code>"2.00"</code> → <code>equals</code> false, <code>compareTo</code> 0 → HashSet keeps <b>2</b>, TreeSet keeps <b>1</b>
- <code>CASE_INSENSITIVE_ORDER</code> TreeMap → <code>put("NEEL", 2)</code> overwrites <code>"Neel"</code>'s value, and the key keeps its original spelling

### 🧪 Step through it: 10 programs

Natural order, the compile error with no Comparable, several Comparators on the same list, tie-breaking, the <code>a - b</code> overflow bug, BigDecimal's equals/compareTo mismatch, case-insensitive keys, nulls in a sort, why uppercase sorts first, and the sign contract.

<embed source="notion-file-block://43535d09-e1ea-811c-bf12-e9ed010920e7/23a10155-ed08-41e3-b605-77d34fd11fba?space_id=87eebb4e-e9da-41ee-8abb-fc9e15040afc&name=c30-comparable-comparator-steppers.html">
#30 Comparable vs Comparator: 10 step-throughs
</embed>

<callout icon="⚠️" color="yellow_bg">
<b>Gotchas</b>

- <code>(a, b) -> a - b</code> overflows (e.g. <code>1 - Integer.MIN_VALUE</code>) → wrong order. Use <code>Integer.compare</code> or <code>Comparator.comparingInt</code>.
- A comparator that returns 0 for different objects makes TreeSet/TreeMap <b>drop</b> one silently
- <code>naturalOrder()</code> on a list containing null → NPE. Wrap it in <code>Comparator.nullsFirst(...)</code> / <code>nullsLast(...)</code>.
- String natural order is by char code: <code>"Zebra"</code> sorts before <code>"apple"</code>
- <code>.reversed()</code> on a chain reverses the <b>whole</b> chain so far, not just the last key
</callout>

### 🔴 Deep dive · SDE-2

- 💥 <b>Never compare by subtraction</b> → <code>(a, b) -> a - b</code> overflows for large values and sorts wrongly (verified) → <code>Integer.compare</code> / <code>Comparator.comparingInt</code>
- 🔗 <b>Fluent comparators</b> → <code>comparingInt(..).reversed().thenComparing(.., nullsLast(naturalOrder()))</code> → readable, null-safe multi-key sorts
- ⚠️ <b><code>reversed()</code></b><b> applies to the whole chain built so far</b> → put it right after the key it should reverse
- 🧨 <b>Broken contracts</b> (not transitive, random, inconsistent) → TimSort may throw <code>IllegalArgumentException: Comparison method violates its general contract!</code> on larger inputs

```java
xs.sort((a, b) -> a - b);     // [MAX_VALUE, -10, MIN_VALUE, 0]
xs.sort(Integer::compare);
ts.sort(Comparator.comparingInt(Task::priority).reversed()
        .thenComparing(Task::name, Comparator.nullsLast(Comparator.naturalOrder())));
```

```javascript
(a, b) -> a - b on extreme ints: [0, 2147483647, -2147483648, -10] ← wrong, subtraction overflowed
Integer::compare: [-2147483648, -10, 0, 2147483647]
comparingInt(priority).reversed().thenComparing(name, nullsLast): [a:2, b:2, null:1]
```

<callout icon="🎤" color="purple_bg">
<b>Interview answer</b> → Comparable is implemented by the class itself (<code>compareTo</code>) and defines its single natural ordering, which <code>Collections.sort</code> and TreeSet use by default. Comparator is a separate strategy object (<code>compare</code>) that defines an external ordering, so you can have many orders and sort classes you don't own. Java 8 added factory methods like <code>comparing</code>, <code>thenComparing</code>, <code>reversed</code> and <code>nullsFirst</code>. Both return a negative, zero or positive int, and sorted collections treat 0 as "duplicate", so the ordering should be consistent with equals.
</callout>

---

## 31 · Iterators: fail-fast vs fail-safe

<callout icon="💡" color="blue_bg">
<b>TL;DR</b>

- <code>for (x : list)</code> is shorthand for an <code>Iterator</code>: <code>hasNext()</code> → <code>next()</code> → repeat
- <b>Fail-fast</b> (ArrayList, HashMap, HashSet…): change the collection during the loop (except through the iterator) → <code>ConcurrentModificationException</code>, detected with <code>modCount</code>
- <b>Fail-safe / weakly consistent</b> (CopyOnWriteArrayList, ConcurrentHashMap): never throws while you modify
- To remove while looping: <code>it.remove()</code> or <code>removeIf</code>
</callout>

### 🧠 Why it exists

- 🔑 <b>An iterator walks a collection without knowing its internals</b> (array, nodes, buckets) → one <code>for-each</code> works for all
- 💥 <b>Problem</b> → if the collection changes structurally while you walk it, positions shift and you'd silently skip or repeat elements
- 🚨 <b>Fail-fast</b> (java.util) → a <code>modCount</code> check throws <code>ConcurrentModificationException</code> as soon as it notices, instead of returning garbage · <code>it.remove()</code> updates the iterator's own count, so it's allowed
- 📸 <b>Fail-safe / weakly consistent</b> (concurrent collections) → iterate a snapshot or tolerate changes, never throw → needed when other threads write

<image source="notion-file-block://43535d09-e1ea-81e4-b6ef-e48a6e06a8ba/903ed4de-9bfd-475e-99c0-62f29c78c995?space_id=87eebb4e-e9da-41ee-8abb-fc9e15040afc&name=d-iterators.svg">
Fail-fast: modCount vs expectedModCount → CME. Fail-safe: snapshot (COW) or a weakly consistent walk (CHM). Safe removal: it.remove() / removeIf.
</image>

### 🔍 How fail-fast works

1. The list keeps an int <code>modCount</code>. Every <b>structural</b> change (add/remove, not <code>set</code>) does <code>modCount++</code>.
2. <code>list.iterator()</code> copies it: <code>expectedModCount = modCount</code>.
3. Every <code>next()</code> checks <code>modCount != expectedModCount</code> → throws CME.
4. <code>it.remove()</code> removes the element <b>and</b> resets <code>expectedModCount</code> → safe.

<b>The sneaky case</b>: in <code>[a, b, c]</code>, removing <code>"b"</code> inside a for-each doesn't throw. After the removal, size = 2 and the cursor = 2, so <code>hasNext()</code> (cursor != size) is false and the loop just <b>ends</b>. <code>"c"</code> is silently never visited. The check only happens inside <code>next()</code>.

"Fail-fast" is <b>best effort</b>: it's there to catch bugs, not to make code thread-safe.

### 🔍 How fail-safe works

| Collection | What the iterator does | Sees changes made during the loop? |
| --- | --- | --- |
| <code>CopyOnWriteArrayList</code> | iterates a <b>snapshot</b> array; every write copies the whole array | no |
| <code>ConcurrentHashMap</code> | walks the live table, <b>weakly consistent</b> | maybe |

COW is great when reads vastly outnumber writes (listener lists). Every write is O(n).

### Iterator toolbox

| Method | Does |
| --- | --- |
| <code>hasNext()</code> / <code>next()</code> | check / take the next element (<code>next</code> past the end → <code>NoSuchElementException</code>) |
| <code>remove()</code> | removes what the last <code>next()</code> returned. Twice in a row → <code>IllegalStateException</code>. |
| <code>ListIterator</code> | adds <code>hasPrevious</code>/<code>previous</code>, <code>set(e)</code>, <code>add(e)</code>, indexes |
| <code>removeIf(pred)</code> | the cleanest way (also on <code>map.values()</code>, <code>map.keySet()</code>, <code>map.entrySet()</code>) |

### 🧪 Step through it: 10 programs

What for-each really is, CME from modCount, the second-to-last trap, <code>it.remove()</code>, <code>remove()</code> twice, ListIterator <code>set</code> and <code>previous</code>, CopyOnWriteArrayList's snapshot, ConcurrentHashMap removal mid-loop, removing from a Map safely, and <code>next()</code> past the end.

<embed source="notion-file-block://43535d09-e1ea-81e8-b092-ce926757db95/94cd0112-e409-4d91-9bc3-f2f0c73ac866?space_id=87eebb4e-e9da-41ee-8abb-fc9e15040afc&name=c31-iterators-steppers.html">
#31 Iterators: 10 step-throughs
</embed>

<callout icon="⚠️" color="yellow_bg">
<b>Gotchas</b>

- CME also happens in <b>one thread</b>. It's about modifying while iterating, not about concurrency.
- <code>list.set(i, x)</code> during a for-each is fine (not structural); <code>add</code>/<code>remove</code> are not
- <code>map.put(existingKey, v)</code> during iteration doesn't change the structure; putting a <b>new</b> key does
- An index loop <code>for (int i…) list.remove(i)</code> doesn't throw but skips the element after each removal. Loop backwards or use <code>removeIf</code>.
</callout>

### 🔴 Deep dive · SDE-2

- 🎲 <b>CME is best-effort, not guaranteed</b> → removing the <b>second-to-last</b> element inside a for-each throws nothing: <code>hasNext()</code> sees <code>cursor == size</code> and the loop just ends, silently skipping the last element (verified) → never rely on CME to find bugs
- ✅ <b>Correct ways to remove while looping</b> → <code>iterator.remove()</code> · <code>removeIf(pred)</code> (one O(n) pass) · collect then <code>removeAll</code> · iterate a copy
- 🧵 <b>CME is not about threads</b> → it fires in single-threaded code; in multi-threaded code a plain collection can corrupt without any CME → use concurrent collections
- 🧭 <b>Weakly consistent iterators</b> (ConcurrentHashMap) → may or may not show changes made during iteration, never throw, never return an element twice

```java
for (String x : q) if (x.equals("b")) q.remove(x);   // [a, b, c] → removes the second-to-last
for (String x : r) if (x.equals("a")) r.remove(x);   // removes the first
r.removeIf(x -> x.equals("b"));
```

```javascript
for-each remove of the SECOND-TO-LAST element: no CME, list = [a, c] (hasNext() saw size == cursor and stopped)
removing the first element → CME
removeIf (one pass, O(n)): [a, c]
```

<callout icon="🎤" color="purple_bg">
<b>Interview answer</b> → Iterators in java.util collections are fail-fast. The collection keeps a modCount that each structural change increments; the iterator stores expectedModCount and throws ConcurrentModificationException on next() if they differ. It's a best-effort bug detector, not a thread-safety guarantee. Removing through <code>iterator.remove()</code> or <code>removeIf</code> is safe. The concurrent collections are fail-safe: CopyOnWriteArrayList iterates an immutable snapshot, and ConcurrentHashMap's iterators are weakly consistent. Neither throws, but they may not reflect changes made during iteration.
</callout>

---

## 32 · Generics basics

<callout icon="💡" color="blue_bg">
<b>TL;DR</b>

- Generics = <b>type parameters</b> (<code>T</code>, <code>K</code>, <code>V</code>, <code>E</code>) so one class or method works for many types <b>with compile-time checking</b>
- Benefits: wrong types are caught by <code>javac</code>, not at runtime, and there are <b>no casts</b> on the way out
- Three places: generic <b>class</b> <code>Box<T></code>, generic <b>method</b> <code><T> T first(List<T>)</code>, <b>bounded</b> <code><T extends Comparable<T>></code>
- Generics are <b>invariant</b>: <code>List<Integer></code> is not a <code>List<Number></code>. Type arguments must be <b>objects</b> (<code>Integer</code>, not <code>int</code>).
</callout>

### 🧠 Why it exists

- ❌ <b>Before Java 5</b> → collections held <code>Object</code> → every <code>get</code> needed a cast, and a wrong element crashed far away at run time
- 🔑 <b>Type parameters</b> → <code>List&lt;String&gt;</code> lets <code>javac</code> check every <code>add</code> and insert the cast for you → bugs move from run time to compile time
- ♻️ <b>Reuse</b> → one <code>Box&lt;T&gt;</code> / <code>max(List&lt;T&gt;)</code> works for every type, with bounds (<code>T extends Comparable&lt;T&gt;</code>) when it needs certain methods

<image source="notion-file-block://43535d09-e1ea-8169-8370-dd41ad98aa05/1598a9bf-cc8a-4615-882f-9a3be4290134?space_id=87eebb4e-e9da-41ee-8abb-fc9e15040afc&name=d-generics.svg">
Raw list → ClassCastException at runtime. List\<String> → compile error instead, no casts. T in a generic class, a generic method, and a bounded type.
</image>

### 🔍 Step by step

<b>1. Generic class</b>: the type parameter goes after the class name.

```java
class Box<T> {
    private T value;
    void put(T v) { value = v; }
    T get() { return value; }
}
Box<String> s = new Box<>();   // <> = diamond: T inferred from the left side
s.put("hi");
String x = s.get();            // no cast
```

<b>2. Generic method</b>: <code><T></code> goes <b>before the return type</b>. T is inferred from the arguments at each call.

```java
static <T> T first(List<T> list) { return list.get(0); }
String s  = first(List.of("a", "b"));   // T = String
Integer n = first(List.of(5, 6));       // T = Integer
```

<b>3. Bounded type</b>: restrict what T can be, so you can call its methods.

```java
static <T extends Comparable<T>> T max(List<T> list) { … x.compareTo(best) … }
static <T extends Number & Comparable<T>> …   // multiple bounds: class first, then interfaces
```

In bounds, <code>extends</code> means "is a subtype of", for classes <b>and</b> interfaces.

<b>4. Invariance</b>: why <code>List<Number> nums = ints;</code> fails

```java
List<Integer> ints = new ArrayList<>();
List<Number> nums = ints;   // ✗ if allowed...
nums.add(3.14);             // ...a Double would land inside ints
```

Arrays <i>are</i> covariant (<code>Number[] a = new Integer[1]</code> compiles), and that same mistake throws <code>ArrayStoreException</code> at runtime. Generics move the check to compile time. To accept "any list of numbers", use a wildcard (#33).

### Naming conventions

| Letter | Usually means |
| --- | --- |
| <code>T</code> | Type |
| <code>E</code> | Element (collections) |
| <code>K</code>, <code>V</code> | Key, Value |
| <code>R</code> | Return type (e.g. <code>Function<T, R></code>) |

### 🧪 Step through it: 10 programs

The raw-type crash, the same bug caught at compile time, a generic class, a generic method, a bounded max, a bound violation, two type parameters, invariance, no primitives, and multiple bounds.

<embed source="notion-file-block://43535d09-e1ea-8141-bc60-e3313c5b44a2/04462ae2-4481-4a5f-a1fd-3263030979f6?space_id=87eebb4e-e9da-41ee-8abb-fc9e15040afc&name=c32-generics-steppers.html">
#32 Generics basics: 10 step-throughs
</embed>

<callout icon="⚠️" color="yellow_bg">
<b>Gotchas</b>

- <code>List<int></code> ✗ → use <code>List<Integer></code> (autoboxing does the rest)
- Raw types (<code>List</code> with no <code><></code>) still compile for backward compatibility. You lose all checks and get "unchecked" warnings.
- <code>static</code> fields/methods <b>can't</b> use the class's <code>T</code> (T belongs to each instance's use); a static method declares its own <code><T></code>
- <code>new T()</code>, <code>new T[10]</code>, <code>x instanceof T</code> are all ✗ because of type erasure (#34)
</callout>

### 🔴 Deep dive · SDE-2

- 📏 <b>Recursive bounds</b> → <code>&lt;T extends Comparable&lt;? super T&gt;&gt;</code> = "T can be compared to itself or a supertype" → the signature of <code>Collections.max</code> and <code>sort</code>; the <code>? super</code> lets <code>java.sql.Date</code> (Comparable via <code>java.util.Date</code>) work
- 🧠 <b>Inference</b> → the compiler infers <code>T</code> from arguments and target type (<code>List&lt;String&gt; l = List.of()</code>, diamond <code>&lt;&gt;</code>, <code>var</code>)
- 🚫 <b>No generic arrays</b> → <code>new T[n]</code> / <code>new List&lt;String&gt;[n]</code> don't compile (arrays check types at run time, generics are erased) → use <code>List&lt;T&gt;</code> or <code>(T[]) new Object[n]</code> internally like ArrayList does
- 🔤 <b>Primitives aren't type arguments</b> → <code>List&lt;int&gt;</code> ❌ → boxing cost (Basics #2); Project Valhalla aims to fix this

```java
static <T extends Comparable<? super T>> T max(List<? extends T> xs) { ... }
max(List.of(3, 9, 4));  max(List.of("pear", "apple"));
```

```javascript
max with <T extends Comparable<? super T>>: 9, pear
```

<callout icon="🎤" color="purple_bg">
<b>Interview answer</b> → Generics let classes and methods take type parameters, so collections and utilities are type-safe at compile time and need no casts. You can declare generic classes like <code>Box<T></code>, generic methods with <code><T></code> before the return type (the type is inferred per call), and bounded types like <code><T extends Comparable<T>></code> to call methods of the bound. Generics are invariant, so <code>List<Integer></code> isn't a <code>List<Number></code>, which prevents heap pollution. Wildcards add flexibility. Type arguments must be reference types, and generics are implemented by type erasure.
</callout>

---

## 33 · Wildcards & PECS

<callout icon="💡" color="blue_bg">
<b>TL;DR</b>

- <code>?</code> = "some type, I don't know which". It's used in <b>parameters / variables</b>, never when you write <code>new</code>.
- <code>? extends T</code> → any T or <b>subtype</b> → you can <b>read</b> T out, but can't add (only <code>null</code>)
- <code>? super T</code> → any T or <b>supertype</b> → you can <b>add</b> T in, but reads come out as <code>Object</code>
- <b>PECS</b>: <b>P</b>roducer <b>E</b>xtends, <b>C</b>onsumer <b>S</b>uper. If you both read and write, use a plain <code>T</code>.
</callout>

### 🧠 Why it exists

- ❌ <b>Generics are invariant</b> → <code>List&lt;Integer&gt;</code> is not a <code>List&lt;Number&gt;</code> → otherwise you could add a <code>Double</code> into a list of Integers through the Number view
- 🔑 <b>Wildcards add safe flexibility</b> where a method only reads or only writes
  - <code>? extends T</code> → you can <b>read</b> Ts out (a producer), but not add
  - <code>? super T</code> → you can <b>add</b> Ts in (a consumer), but reading gives only <code>Object</code>
- 📏 <b>PECS</b> → Producer Extends, Consumer Super

<image source="notion-file-block://43535d09-e1ea-818a-afab-c7e15cca4761/afd2754d-06fc-4373-93bc-7bd195f3bc45?space_id=87eebb4e-e9da-41ee-8abb-fc9e15040afc&name=d-wildcards.svg">
? extends T = producer (read ✓, add ✗) · ? super T = consumer (add ✓, read only as Object) · PECS copy(dest, src)
</image>

### 🔍 Why the rules are what they are

<b>1. The problem</b>: generics are invariant, so <code>sum(List<Number> l)</code> <b>rejects</b> a <code>List<Integer></code>. Too strict.

<b>2. </b><b><code>? extends Number</code></b> accepts <code>List<Integer></code>, <code>List<Double></code>, <code>List<Number></code>…

- Read: every element IS-A Number → <code>Number n = l.get(0)</code> ✓
- Add: javac doesn't know if it's really a <code>List<Double></code>, so <code>l.add(1)</code> ✗ (the error mentions <code>CAP#1</code>, the compiler's name for "that unknown type")
- <code>remove</code> / <code>clear</code> ✓ because nothing new goes in

<b>3. </b><b><code>? super Integer</code></b> accepts <code>List<Integer></code>, <code>List<Number></code>, <code>List<Object></code>

- Add an Integer: every one of those lists can hold an Integer ✓
- Read: it could be a <code>List<Object></code> holding a String → only <code>Object x = l.get(0)</code> is safe

<b>4. </b><b><code>List<?></code></b> = <code>? extends Object</code>: read as Object, add only <code>null</code>. Use it for "I don't care about the type" code: <code>size</code>, printing, <code>clear</code>.

### PECS in the JDK

```java
// Collections.copy
static <T> void copy(List<? super T> dest, List<? extends T> src)
//                     consumer → super      producer → extends

// List.sort / TreeSet / PriorityQueue take a Comparator<? super T>
Comparator<Number> byDouble = …;
List<Integer> l = …;
l.sort(byDouble);     // ✓ a Number comparator can CONSUME Integers

// Collections.max
static <T extends Object & Comparable<? super T>> T max(Collection<? extends T> c)
```

| You want to… | Use |
| --- | --- |
| only <b>read</b> T from it | <code>? extends T</code> |
| only <b>write</b> T into it | <code>? super T</code> |
| read <b>and</b> write | <code>T</code> (no wildcard) |
| neither (size, clear, print) | <code>?</code> |

### 🧪 Step through it: 10 programs

<code>? extends</code> summing Integers and Doubles, why it can't add, <code>? super</code> filling Number and Object lists, why its reads are Object, the too-strict <code>List<Number></code> parameter, unbounded <code>?</code>, its null-only add, a PECS copy, <code>Comparator<? super T></code>, and reading and removing through an extends view.

<embed source="notion-file-block://43535d09-e1ea-81cb-a16a-c4beb76f0218/e1ea2be8-9a17-4c20-b7d6-77a105b35c3d?space_id=87eebb4e-e9da-41ee-8abb-fc9e15040afc&name=c33-wildcards-steppers.html">
#33 Wildcards: 10 step-throughs
</embed>

<callout icon="⚠️" color="yellow_bg">
<b>Gotchas</b>

- <code>new ArrayList<?>()</code> ✗: wildcards are for <b>references</b>, not for creating objects
- <code>List<?></code> ≠ raw <code>List</code>: <code>List<?></code> is still type-checked (no adds); raw <code>List</code> turns checking off
- Don't use wildcards in <b>return types</b>: callers then have to deal with <code>?</code> everywhere
- <code>? extends T</code> makes the list effectively read-only for adds, but it's <b>not</b> immutable (remove still works)
</callout>

### 🔴 Deep dive · SDE-2

- 🎯 <b>Wildcard capture</b> → a <code>List&lt;?&gt;</code> can't even put back an element it just read (the compiler only knows "some unknown type") → fix with a private generic helper <code>&lt;T&gt; helper(List&lt;T&gt;)</code> that "captures" the type
- 📚 <b>PECS in the JDK</b> → <code>Collections.copy(List&lt;? super T&gt; dest, List&lt;? extends T&gt; src)</code>, <code>addAll(Collection&lt;? super T&gt;, T...)</code>, <code>Stream.map(Function&lt;? super T, ? extends R&gt;)</code>
- 🧭 <b>Rule of thumb for APIs</b> → wildcards in <b>parameters</b> (flexible for callers), never in <b>return types</b> (forces callers to deal with wildcards)

```java
static void swapFirstLast(List<?> l) { l.set(0, l.get(l.size() - 1)); }   // ❌
static void swapFirstLast(List<?> l) { helper(l); }
private static <T> void helper(List<T> l) { T first = l.get(0); l.set(0, l.get(l.size() - 1)); l.set(l.size() - 1, first); }
Collections.copy(dst /* List<Number> */, List.of(1, 2));
```

```javascript
W1.java:3: error: incompatible types: Object cannot be converted to CAP#1
wildcard capture helper: [z, y, x]
Collections.copy(List<? super T> dest, List<? extends T> src): Integers into List<Number> → [1, 2]
```

<callout icon="🎤" color="purple_bg">
<b>Interview answer</b> → Generics are invariant, so wildcards add flexibility at use sites. <code>? extends T</code> accepts T and its subtypes; you can safely read elements as T but can't add, because the exact type is unknown. <code>? super T</code> accepts T and its supertypes; you can safely add T but reads only give Object. The rule of thumb is PECS (Producer Extends, Consumer Super), as in <code>Collections.copy(List<? super T> dest, List<? extends T> src)</code> or sort taking <code>Comparator<? super T></code>. Use a plain type parameter when you need to both read and write, and unbounded <code>?</code> when the type doesn't matter.
</callout>

---

## 34 · Type erasure

<callout icon="💡" color="blue_bg">
<b>TL;DR</b>

- Generics exist <b>only at compile time</b>. <code>javac</code> checks the types, then <b>erases</b> them: <code>T</code> → <code>Object</code> (or its bound), <code>List<String></code> → <code>List</code>, and it <b>inserts casts</b> where you read values.
- So at runtime <code>List<String></code> and <code>List<Integer></code> are the <b>same class</b>
- Things you therefore can't do: <code>new T()</code>, <code>new T[]</code>, <code>new List<String>[3]</code>, <code>instanceof List<String></code>, overloads that differ only in type arguments, and using <code>T</code> in static members
- Why: <b>backward compatibility</b> with pre-Java-5 bytecode
</callout>

### 🧠 Why it exists

- 🔑 <b>Backward compatibility</b> → generics arrived in Java 5, and code had to keep running with old, non-generic libraries on the same JVM
- ✅ <b>Erasure</b> → type parameters exist only at compile time; javac checks them, inserts the casts, and emits plain <code>List</code> bytecode → that's why a polluted list crashes at the <b>get</b>, not at the add
- 💸 <b>Cost of that choice</b> → no <code>new T()</code>, no <code>T[]</code>, no <code>instanceof List&lt;String&gt;</code>, and two overloads differing only in type arguments clash
- 🧩 <b>Some type info survives</b> in class metadata (superclass, field and method signatures) → frameworks read it via reflection

<image source="notion-file-block://43535d09-e1ea-8131-a06e-d425cf1b5182/65713693-906f-4a45-9f21-97d0e300852a?space_id=87eebb4e-e9da-41ee-8abb-fc9e15040afc&name=d-type-erasure.svg">
What you write vs what the JVM runs after erasure (cast inserted). The things you can't do because T is gone, and the workarounds.
</image>

### 🔍 What erasure does, step by step

1. <b>Check</b>: javac uses the type arguments to reject wrong adds and wrong assignments.
2. <b>Replace</b> each type parameter with its <b>erasure</b>: unbounded <code>T</code> → <code>Object</code>; <code>T extends Comparable<T></code> → <code>Comparable</code>; <code>T extends Number & Comparable<T></code> → <code>Number</code> (the first bound).
3. <b>Insert casts</b> at reads: <code>String s = names.get(0)</code> becomes <code>String s = (String) names.get(0)</code>.
4. <b>Add bridge methods</b> where needed: <code>compareTo(Ver)</code> also gets a hidden <code>compareTo(Object)</code> that casts and calls yours, so overriding still works after erasure.

### Consequences (and workarounds)

| ✗ Can't | Why | ✓ Instead |
| --- | --- | --- |
| <code>new T()</code> | the JVM doesn't know what T is | pass a <code>Class<T></code> token or a <code>Supplier<T></code> |
| <code>new T[10]</code>, <code>new List<String>[3]</code> | arrays check element types at runtime, but T is erased | use <code>List<T></code> |
| <code>o instanceof List<String></code> | only <code>List</code> exists at runtime | <code>instanceof List<?></code> |
| <code>f(List<String>)</code>  • <code>f(List<Integer>)</code> | both erase to <code>f(List)</code> (name clash) | different method names |
| <code>static T value</code> | one class shared by every T | instance fields |
| <code>catch (T e)</code>, generic exception classes | the catch needs a real class at runtime | — |

<b>Heap pollution</b>: a raw reference can sneak an Integer into a <code>List<String></code>. Nothing complains at the add (at runtime it's just a List of Object); the crash comes at the hidden <code>(String)</code> cast on <code>get</code>. Always heed "unchecked" warnings.

<b>Static is shared</b>: <code>Counter<String></code> and <code>Counter<Integer></code> are the same class, so a <code>static int made</code> counts both.

### 🧪 Step through it: 10 programs

Same class at runtime, the overload name clash, <code>new T()</code>, the Class-token workaround, <code>instanceof</code> with and without <code><?></code>, heap pollution crashing at the hidden cast, generic array creation, a static field shared across all T, and finding the real bridge method with reflection.

<embed source="notion-file-block://43535d09-e1ea-81dd-8ebc-f2c393b90a9d/e559d4a3-5b72-446b-b3c5-22136e432b5a?space_id=87eebb4e-e9da-41ee-8abb-fc9e15040afc&name=c34-type-erasure-steppers.html">
#34 Type erasure: 10 step-throughs
</embed>

<callout icon="⚠️" color="yellow_bg">
<b>Gotchas</b>

- <code>@SuppressWarnings("unchecked")</code> hides the warning, not the bug
- Some generic info <b>does</b> survive in class metadata (field and method signatures, <code>extends ArrayList<String></code>), readable via reflection. That's how Jackson's / Gson's <code>TypeToken</code> tricks work. Instances, though, carry no type argument.
- Arrays are <b>reified</b> (they know their element type at runtime → <code>ArrayStoreException</code>); generics are not. That mismatch is why they don't mix.
</callout>

### 🔴 Deep dive · SDE-2

- 🧪 <b>Recovering a type at run time</b> → subclass a generic abstract class anonymously and read <code>getGenericSuperclass()</code> → the full <code>Map&lt;String, List&lt;Integer&gt;&gt;</code> survives in class metadata → exactly how Jackson's <code>TypeReference</code> and Spring's <code>ParameterizedTypeReference</code> work
- ☣️ <b>Heap pollution</b> → a raw-type or unchecked cast lets an <code>Integer</code> into a <code>List&lt;String&gt;</code>; the <code>ClassCastException</code> appears only at the hidden cast on <code>get</code>, far from the bug → never ignore unchecked warnings
- 🏷️ <b><code>@SafeVarargs</code></b> → generic varargs create a <code>T[]</code> (erased to <code>Object[]</code>) → annotate methods that only read the array
- 🌉 <b>Bridge methods</b> → overriding <code>compareTo(T)</code> from a generic interface makes javac add <code>compareTo(Object)</code> that casts and forwards (same mechanism as covariant returns, OOP #14)

```java
static abstract class TypeRef<T> { Type type() { return ((ParameterizedType) getClass().getGenericSuperclass()).getActualTypeArguments()[0]; } }
new TypeRef<Map<String, List<Integer>>>() { }.type();
List raw = s; raw.add(42); String bad = s.get(0);
```

```javascript
erasure: List<String>.getClass() == List<Integer>.getClass() → true
type reference trick recovers: java.util.Map<java.lang.String, java.util.List<java.lang.Integer>>
heap pollution: add via raw type OK, CCE only at get → class java.lang.Integer cannot be cast to class java.lang.String
@SafeVarargs generic varargs: [a, b]
```

<callout icon="🎤" color="purple_bg">
<b>Interview answer</b> → Java implements generics by type erasure. The compiler uses type arguments for checking, then replaces type parameters with their bounds (Object if unbounded), inserts casts where values are read, and generates bridge methods to preserve polymorphism. This kept bytecode compatible with pre-generics code, but type arguments aren't available at runtime. So you can't create <code>new T()</code> or generic arrays, can't use <code>instanceof</code> with a parameterized type, can't overload on type arguments alone, and static members are shared across all parameterizations. Workarounds include passing <code>Class<T></code> tokens or suppliers, and using lists instead of arrays.
</callout>

---

## 🎯 Traps

<callout icon="🎯" color="red_bg">
<b>Read this before an interview</b> → the collections and generics questions that catch people, all verified on Java 21
</callout>

| Code / question | Answer | Rule |
| --- | --- | --- |
| <code>Arrays.asList(1, 2).add(3)</code> | <code>UnsupportedOperationException</code> | fixed-size view over the array |
| <code>Arrays.asList(new int[]{1, 2}).size()</code> | <code>1</code> | primitives don't box → <code>List&lt;int[]&gt;</code> |
| <code>list.remove(1)</code> on <code>List&lt;Integer&gt;</code> | removes <b>index</b> 1 | value → <code>remove(Integer.valueOf(1))</code> |
| use a <code>subList</code> after adding to the parent | CME | subList is a view |
| <code>linkedList.get(i)</code> in a for loop | O(n²) | no RandomAccess → iterate instead |
| <code>new HashMap&lt;&gt;(1000)</code>, then 1000 puts | resizes once | that's buckets, not entries → <code>HashMap.newHashMap(1000)</code> |
| HashMap iteration order after more puts | can change | use LinkedHashMap for order |
| treeify a HashMap bucket | needs ≥ 8 entries and ≥ 64 buckets | otherwise it resizes first |
| <code>ConcurrentHashMap.put(k, null)</code> | NPE | no null keys or values |
| <code>map.get(k)</code> then <code>map.put(k, v)</code> on CHM | race | <code>merge</code> / <code>compute</code> |
| recursive <code>computeIfAbsent</code> (memoised fib) | <code>IllegalStateException: Recursive update</code> | never modify the map inside the function |
| <code>TreeSet(CASE_INSENSITIVE_ORDER)</code>  • "Neel", "neel" | size 1 | comparator decides equality |
| print a <code>PriorityQueue</code> | heap order, not sorted | only <code>poll()</code> is ordered |
| top-K largest of n | min-heap of size k | O(n log k) |
| <code>(a, b) -> a - b</code> comparator | wrong for large values | overflow → <code>Integer.compare</code> |
| for-each, remove the second-to-last element | no CME, last element skipped | CME is best-effort |
| remove inside for-each (other positions) | CME | <code>it.remove()</code> / <code>removeIf</code> |
| <code>List&lt;Integer&gt;</code> passed as <code>List&lt;Number&gt;</code> | compile error | generics are invariant → <code>? extends Number</code> |
| add to a <code>List&lt;? extends Number&gt;</code> | compile error | producer: read only |
| <code>new T()</code> / <code>new T[n]</code> | compile error | erased → pass <code>Class&lt;T&gt;</code> / <code>Supplier&lt;T&gt;</code> |
| <code>List&lt;String&gt;.class == List&lt;Integer&gt;.class</code> (via getClass) | true | erasure |
| raw-type add of an Integer into <code>List&lt;String&gt;</code> | CCE at the <b>get</b>, not the add | heap pollution |
</content>
</page>