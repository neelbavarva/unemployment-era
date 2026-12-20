/* Extra programs for the code → memory stepper (added on the site, not in Notion).
   Same format as the originals: l = line (0-based, -1 = none), q = question, n = note, o = memory ops
   cls · push · pop · var · unvar · new · set · cset · pool · out · delrow */

/* ================= WARM-UP ================= */
{name:`Method chain`,lvl:0,main:`Chain`,tags:[`call order`,`stack frames`,`return values`],
desc:`A call inside a call: the inner one runs first, and the stack never holds more than it needs.`,
code:[`class Chain {`,`    static int mul(int a, int b) { return a * b; }`,`    static int add(int a, int b) { return a + b; }`,`    public static void main(String[] args) {`,`        int r = add(mul(2, 3), 4);`,`        System.out.println(r);`,`    }`,`}`],
s:[
{l:3,q:`main() starts`,n:`Chain loads into Metaspace and main gets a frame.`,o:[[`cls`,`Chain`,[[`methods`,`mul(), add(), main()`]]],[`push`,`main()`,[MAINARGS]]]},
{l:4,q:`add(mul(2, 3), 4) → which method runs first?`,n:`Arguments are worked out before a method can start, left to right. So mul(2, 3) runs first, in its own frame on top of main.`,o:[[`push`,`mul()`,[[`a`,`2`],[`b`,`3`]]]]},
{l:1,q:`mul returns 6`,n:`mul's frame is popped. The 6 is held as add's first argument; main has no variable for it.`,o:[[`pop`]]},
{l:2,q:`add(6, 4) runs`,n:`Now add gets a frame. Its a and b are brand-new variables, not the a and b that mul had.`,o:[[`push`,`add()`,[[`a`,`6`],[`b`,`4`]]]]},
{l:4,q:`add returns → int r = 10`,n:`add's frame is popped and 10 is copied into r. The stack is back to just main.`,o:[[`pop`],[`var`,`r`,`10`]]},
{l:5,q:`System.out.println(r)`,n:`System loads, println goes native → the terminal shows 10.`,o:[[`cls`,`System`,[[`out`,`PrintStream`]]],[`out`,`10\n`]]},
{l:6,q:`main() ends`,n:`The last frame is popped. The stack was never more than two frames deep: depth follows the call chain, not the number of calls.`,o:[[`pop`]]}]},

{name:`Final reference`,lvl:0,main:`Box`,tags:[`final`,`arrays`,`aliasing`],
desc:`final locks the arrow, not the object: the array behind a final variable can still change.`,
code:[`class Box {`,`    public static void main(String[] args) {`,`        final int[] box = {1, 2};`,`        box[0] = 9;`,`        // box = new int[]{5};   ← compile error`,`        int[] other = box;`,`        other[1] = 7;`,`        System.out.println(box[0] + " " + box[1]);`,`    }`,`}`],
s:[
{l:1,q:`main() starts`,n:`Box loads and main gets a frame.`,o:[[`cls`,`Box`,[[`methods`,`main()`]]],[`push`,`main()`,[MAINARGS]]]},
{l:2,q:`final int[] box = {1, 2}`,n:`The array goes on the heap. final applies to the variable box: its ARROW can never be moved. The array itself is not frozen.`,o:[[`new`,`arr #1`,`int[2]`,[[`[0]`,`1`],[`[1]`,`2`]]],[`var`,`box`,`@arr #1`]]},
{l:3,q:`box[0] = 9 → allowed?`,n:`Yes. This goes THROUGH the arrow and changes the array. final never stopped that.`,o:[[`set`,`arr #1`,`[0]`,`9`]]},
{l:4,q:`box = new int[]{5} → allowed?`,n:`No. That would move the arrow itself, so javac rejects it: "cannot assign a value to final variable box". Nothing happens in memory because the line never compiles.`,o:[]},
{l:5,q:`int[] other = box`,n:`other is not final. It gets a copy of the arrow, so both variables point at the same array.`,o:[[`var`,`other`,`@arr #1`]]},
{l:6,q:`other[1] = 7 → does box see it?`,n:`Yes: one array, two arrows. Writing through either one changes the same object.`,o:[[`set`,`arr #1`,`[1]`,`7`]]},
{l:7,q:`println(box[0] + " " + box[1])`,n:`Prints 9 7. For an immutable value you need an immutable object too (List.of, a record), not just a final variable.`,o:[[`cls`,`System`,[[`out`,`PrintStream`]]],[`out`,`9 7\n`]]}]},

/* ================= CORE ================= */
{name:`2D grid`,lvl:1,main:`Grid`,tags:[`2D arrays`,`jagged`,`aliasing`],
desc:`new int[2][3] is three objects, not one: an array of arrows to row arrays.`,
code:[`class Grid {`,`    public static void main(String[] args) {`,`        int[][] g = new int[2][3];`,`        g[1][2] = 5;`,`        int[] row = g[0];`,`        row[0] = 8;`,`        g[0] = new int[]{4};`,`        System.out.println(g[0].length + " " + row[0] + " " + g[1][2]);`,`    }`,`}`],
s:[
{l:1,q:`main() starts`,n:`Grid loads and main gets a frame.`,o:[[`cls`,`Grid`,[[`methods`,`main()`]]],[`push`,`main()`,[MAINARGS]]]},
{l:2,q:`new int[2][3] → how many objects?`,n:`Three. The outer array holds 2 ARROWS, and each one points to its own int[3] row, filled with 0. g points to the outer array.`,o:[[`new`,`arr #1`,`int[][2]`,[[`[0]`,`@arr #2`],[`[1]`,`@arr #3`]]],[`new`,`arr #2`,`int[3]`,[[`[0]`,`0`],[`[1]`,`0`],[`[2]`,`0`]]],[`new`,`arr #3`,`int[3]`,[[`[0]`,`0`],[`[1]`,`0`],[`[2]`,`0`]]],[`var`,`g`,`@arr #1`]]},
{l:3,q:`g[1][2] = 5`,n:`Follow g → outer slot [1] → that row → index 2. Only the second row changes.`,o:[[`set`,`arr #3`,`[2]`,`5`]]},
{l:4,q:`int[] row = g[0]`,n:`row copies the arrow stored in slot [0], so row and g[0] now share the first row.`,o:[[`var`,`row`,`@arr #2`]]},
{l:5,q:`row[0] = 8 → does g[0][0] change?`,n:`Yes. It's the same row object, reached two ways.`,o:[[`set`,`arr #2`,`[0]`,`8`]]},
{l:6,q:`g[0] = new int[]{4}`,n:`A new 1-element row is made and slot [0] now points to it. Rows don't need the same length (a jagged array). The old row stays alive because row still points to it.`,o:[[`new`,`arr #4`,`int[1]`,[[`[0]`,`4`]]],[`set`,`arr #1`,`[0]`,`@arr #4`]]},
{l:7,q:`println(…)`,n:`g[0].length is 1 (the new row), row[0] is 8 (the old row), and g[1][2] is 5.`,o:[[`cls`,`System`,[[`out`,`PrintStream`]]],[`out`,`1 8 5\n`]]}]},

{name:`Reassign & GC`,lvl:1,main:`Node`,tags:[`garbage collection`,`reachability`,`null`],
desc:`An object becomes garbage when nothing reachable points to it, even if it still points to others.`,
code:[`class Node {`,`    int val; Node next;`,`    Node(int v) { val = v; }`,`    public static void main(String[] args) {`,`        Node a = new Node(1);`,`        a.next = new Node(2);`,`        Node b = a.next;`,`        a = new Node(3);`,`        b = null;`,`        System.out.println(a.val);`,`    }`,`}`],
s:[
{l:3,q:`main() starts`,n:`Node loads and main gets a frame.`,o:[[`cls`,`Node`,[[`methods`,`Node(), main()`]]],[`push`,`main()`,[MAINARGS]]]},
{l:4,q:`Node a = new Node(1)`,n:`obj #1 goes on the heap with val 1 and next null. a points to it.`,o:[[`new`,`obj #1`,`Node`,[[`val`,`1`],[`next`,`null`]]],[`var`,`a`,`@obj #1`]]},
{l:5,q:`a.next = new Node(2)`,n:`obj #2 is made and its arrow is stored INSIDE obj #1. No stack variable points at obj #2, but it's reachable: stack → a → obj #1 → next.`,o:[[`new`,`obj #2`,`Node`,[[`val`,`2`],[`next`,`null`]]],[`set`,`obj #1`,`next`,`@obj #2`]]},
{l:6,q:`Node b = a.next`,n:`b copies that arrow, so obj #2 now has two ways in.`,o:[[`var`,`b`,`@obj #2`]]},
{l:7,q:`a = new Node(3) → what becomes garbage?`,n:`a moves to obj #3. Nothing reaches obj #1 any more → eligible for GC. Its arrow to obj #2 doesn't count, because obj #1 itself is unreachable. obj #2 survives thanks to b.`,o:[[`new`,`obj #3`,`Node`,[[`val`,`3`],[`next`,`null`]]],[`var`,`a`,`@obj #3`]]},
{l:8,q:`b = null`,n:`The last arrow into obj #2 is gone, so it's eligible too. GC doesn't run on the spot: the JVM collects when it needs the memory.`,o:[[`var`,`b`,`null`]]},
{l:9,q:`println(a.val)`,n:`Prints 3. Only obj #3 is still reachable from the stack.`,o:[[`cls`,`System`,[[`out`,`PrintStream`]]],[`out`,`3\n`]]}]},

/* ================= TOUGH ================= */
{name:`Exception unwind`,lvl:2,main:`Boom`,tags:[`exceptions`,`stack unwinding`,`try / catch`],
desc:`A throw pops frames one by one until some method's catch matches. The code after each call never runs.`,
code:[`class Boom {`,`    static int c(int x) {`,`        if (x == 0) throw new IllegalArgumentException("zero");`,`        return 10 / x;`,`    }`,`    static int b(int x) { return c(x) + 1; }`,`    public static void main(String[] args) {`,`        try {`,`            int r = b(0);`,`            System.out.println(r);`,`        } catch (IllegalArgumentException e) {`,`            System.out.println("caught " + e.getMessage());`,`        }`,`        System.out.println("done");`,`    }`,`}`],
s:[
{l:6,q:`main() starts`,n:`Boom loads and main gets a frame.`,o:[[`cls`,`Boom`,[[`methods`,`c(), b(), main()`]]],[`push`,`main()`,[MAINARGS]]]},
{l:8,q:`b(0) is called inside the try`,n:`b gets a frame on top of main.`,o:[[`push`,`b()`,[[`x`,`0`]]]]},
{l:5,q:`b calls c(0)`,n:`c gets a frame on top of b. b is paused, waiting for c's result so it can add 1.`,o:[[`push`,`c()`,[[`x`,`0`]]]]},
{l:2,q:`throw new IllegalArgumentException("zero")`,n:`The exception is an ordinary object on the heap. Its constructor also records the stack trace (c ← b ← main) while those frames still exist.`,o:[[`cls`,`IllegalArgumentException`,[[`extends`,`RuntimeException`]]],[`pool`,`str #1`,`"zero"`],[`new`,`obj #1`,`IllegalArgumentException`,[[`message`,`@str #1`],[`stackTrace`,`c ← b ← main`]]],[`var`,`⚡ thrown`,`@obj #1`]]},
{l:2,q:`c has no catch → its frame is thrown away`,n:`The JVM looks for a matching catch in c. There is none, so c's frame is popped and return 10 / x never runs. The exception moves up to b.`,o:[[`pop`],[`var`,`⚡ thrown`,`@obj #1`]]},
{l:5,q:`b has no catch either`,n:`Same in b: its frame is popped and the + 1 never happens. The exception reaches main.`,o:[[`pop`],[`var`,`⚡ thrown`,`@obj #1`]]},
{l:10,q:`catch (IllegalArgumentException e) matches`,n:`main's try has a matching catch, so unwinding stops here. e is an arrow to the same exception object. r was never assigned, and line 10 is skipped.`,o:[[`unvar`,`⚡ thrown`],[`var`,`e`,`@obj #1`]]},
{l:11,q:`println("caught " + e.getMessage())`,n:`getMessage() returns the "zero" passed to the constructor.`,o:[[`cls`,`System`,[[`out`,`PrintStream`]]],[`out`,`caught zero\n`]]},
{l:13,q:`after the catch block`,n:`e only lives inside the catch block, so the exception object is now unreachable → eligible for GC. The program carries on normally.`,o:[[`unvar`,`e`],[`out`,`done\n`]]}]},

{name:`HashMap put`,lvl:2,main:`Freq`,tags:[`HashMap`,`buckets`,`hashCode / equals`],
desc:`What put() really builds: a table of buckets, and a Node object per entry that points to its key and value.`,
code:[`import java.util.*;`,`class Freq {`,`    public static void main(String[] args) {`,`        Map<String, Integer> m = new HashMap<>();`,`        m.put("a", 1);`,`        m.put("b", 2);`,`        m.put("a", 5);`,`        System.out.println(m.get("a") + " " + m.size());`,`    }`,`}`],
s:[
{l:2,q:`main() starts`,n:`Freq loads and main gets a frame.`,o:[[`cls`,`Freq`,[[`methods`,`main()`]]],[`push`,`main()`,[MAINARGS]]]},
{l:3,q:`new HashMap<>()`,n:`Only the map object is made. Its bucket table stays null until the first put: the table is created lazily.`,o:[[`cls`,`HashMap`,[[`methods`,`put(), get(), resize(), …`]]],[`new`,`obj #1`,`HashMap`,[[`table`,`null`],[`size`,`0`],[`threshold`,`0`]]],[`var`,`m`,`@obj #1`]]},
{l:4,q:`m.put("a", 1) → first, a table`,n:`The first put calls resize(), which builds a table of 16 buckets. threshold = 16 × 0.75 = 12: the table doubles when a 13th entry arrives.`,o:[[`new`,`arr #1`,`Node[16]`,[[`[0]`,`null`],[`[1]`,`null`],[`[2]`,`null`],[`[3 … 15]`,`null`]]],[`set`,`obj #1`,`table`,`@arr #1`],[`set`,`obj #1`,`threshold`,`12`]]},
{l:4,q:`… then a Node in bucket [1]`,n:`"a".hashCode() is 97, and 97 & 15 = 1, so the entry goes in bucket [1]. It's a Node object holding the hash, an arrow to the key, the value (Integer 1, from the Integer cache) and next for collisions.`,o:[[`pool`,`str #1`,`"a"`],[`new`,`obj #2`,`HashMap.Node`,[[`hash`,`97`],[`key`,`@str #1`],[`value`,`Integer 1`],[`next`,`null`]]],[`set`,`arr #1`,`[1]`,`@obj #2`],[`set`,`obj #1`,`size`,`1`]]},
{l:5,q:`m.put("b", 2)`,n:`"b".hashCode() is 98 → 98 & 15 = 2 → bucket [2]. A different bucket, so no collision and no chain.`,o:[[`pool`,`str #2`,`"b"`],[`new`,`obj #3`,`HashMap.Node`,[[`hash`,`98`],[`key`,`@str #2`],[`value`,`Integer 2`],[`next`,`null`]]],[`set`,`arr #1`,`[2]`,`@obj #3`],[`set`,`obj #1`,`size`,`2`]]},
{l:6,q:`m.put("a", 5) → a third entry?`,n:`No. Bucket [1] already holds a Node with the same hash, and equals() on the keys is true, so only its value is replaced. size stays 2. This is why keys need consistent hashCode() and equals().`,o:[[`set`,`obj #2`,`value`,`Integer 5`]]},
{l:7,q:`m.get("a") + " " + m.size()`,n:`get hashes "a" again → bucket [1] → equals() matches → 5. size is a stored field, so size() is O(1).`,o:[[`cls`,`System`,[[`out`,`PrintStream`]]],[`out`,`5 2\n`]]}]},
