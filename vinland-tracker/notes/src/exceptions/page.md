Here is the result of "fetch" for the Page with URL https://app.notion.com/p/43335d09e1ea8118a351c92cfbb93113 as of 2026-12-17T19:55:52.092Z:
<page url="https://app.notion.com/p/43335d09e1ea8118a351c92cfbb93113" icon="💥">
<ancestor-path></ancestor-path>
<properties>
{"title":"04 · Exceptions ✅"}
</properties>
<iconMetadata>{"type":"emoji","emoji":"💥"}</iconMetadata>
<content>
<callout icon="✅" color="green_bg">
<b>Exceptions: done</b> · finished 15 Dec 2026 · final test 9/10 · last-minute revision → <b>🎯 Test traps</b> at the bottom
</callout>

<callout icon="🪜" color="gray_bg">
<b>How to read each topic</b> → 🟢 TL;DR and why it exists → 🟡 working level (rules, return box, practice) → 🔴 <b>Deep dive · SDE-2</b> (production behaviour FAANG / Rippling-level interviewers probe, verified on Java 21) → 🎤 answer to say out loud
</callout>

<table-of-contents color="gray" />

<callout icon="🧭" color="purple_bg">
<b>The 4 rules that answer almost every question</b>

1. A <code>catch</code> matches its type <b>or any subclass</b> · catches are tried top to bottom · only <b>one</b> runs
2. Caught → <code>finally</code> → the program <b>continues</b> after the try · not caught → <code>finally</code> → the exception moves <b>up the call stack</b> (out of <code>main</code> = crash, nothing after runs)
3. <i><b><code>return</code></b></i><i><b> / </b></i><i><b><code>throw</code></b></i><i><b> fill a return box → </b></i><i><b><code>finally</code></b></i><i><b> runs → then the method leaves · a </b></i><i><b><code>return</code></b></i><i><b> / </b></i><i><b><code>throw</code></b></i><i><b> inside </b></i><i><b><code>finally</code></b></i><i><b> replaces the box</b></i>
4. <b>Checked</b> = under <code>Exception</code> but not <code>RuntimeException</code> → handle or declare · the compiler tracks them both ways
</callout>

---

## 18 · Exception Hierarchy

<callout icon="💡" color="blue_bg">
<b>TL;DR</b> → everything throwable extends <code>Throwable</code> · <b>checked</b> = under <code>Exception</code> but NOT under <code>RuntimeException</code> → compiler forces <b>handle or declare</b> · <b>unchecked</b> = <code>RuntimeException</code> + <code>Error</code> → compiler is silent
</callout>

### 🧠 Why it exists

- ❌ <b>Problem</b> → return codes (<code>-1</code>, <code>null</code>) are easy to ignore and can't carry details or skip several layers
- ✅ <b>Exceptions</b> → a failure becomes an object that jumps up the call stack to the nearest handler, carrying a message, a cause and a stack trace
- 🔑 <b>Three families, three different owners</b>
  - <b>Checked</b> → the outside world failed (file, network, DB, interrupt) → the caller can often recover → the compiler forces you to decide
  - <b>Unchecked</b> (<code>RuntimeException</code>) → a bug (null, bad index, <code>/0</code>) → forcing every caller to catch it would be noise → fix the code
  - <b>Error</b> → the JVM is in trouble (out of memory, stack overflow) → the app can't reliably recover → don't catch

<image source="notion-file-block://43335d09-e1ea-8156-afca-fc1919a036ce/a2d0d273-517e-43a5-8d19-556e689003db?space_id=87eebb4e-e9da-41ee-8abb-fc9e15040afc&name=d-exception-hierarchy.svg">
Throwable → Error / Exception → RuntimeException (unchecked) vs the rest (checked)
</image>

|  | Checked | Unchecked (<code>RuntimeException</code>) | <code>Error</code> |
| --- | --- | --- | --- |
| Means | outside world failed | <b>bug</b> in your code | JVM in trouble |
| Compiler | <b>forces</b> catch or <code>throws</code> | silent | silent |
| Fix by | handling (retry, fallback, report) | fixing the code | let it crash |
| Examples | <code>IOException</code>, <code>SQLException</code>, <code>InterruptedException</code> | <code>NullPointerException</code>, <code>ArrayIndexOutOfBoundsException</code>, <code>ArithmeticException</code>, <code>ClassCastException</code> | <code>OutOfMemoryError</code>, <code>StackOverflowError</code> |

### Handle or declare (checked only)

```java
void load() throws InterruptedException { Thread.sleep(1000); }                 // declare → caller's problem
void load() { try { Thread.sleep(1000); } catch (InterruptedException e) { } }    // handle here
int x = 10 / 0;   // compiles → ArithmeticException at runtime (unchecked)
```

- <b>All three travel up the call stack the same way</b> when nobody catches them → the only difference is the <b>compiler</b>: a checked one must be caught or declared (<code>throws</code>) in every method it passes through · unchecked and <code>Error</code> pass through silently

### Name the exception from what the line does

| Line | Exception |
| --- | --- |
| <code>s.length()</code> with <code>s = null</code> | <code>NullPointerException</code> |
| <code>arr[5]</code> on a size-2 array | <code>ArrayIndexOutOfBoundsException</code> |
| <code>10 / 0</code> | <code>ArithmeticException</code> |
| <code>(Integer) obj</code> when it's a String | <code>ClassCastException</code> |
| recursion with no base case | <code>StackOverflowError</code> (an <b>Error</b>) |

### The compiler tracks checked exceptions both ways

| <code>catch</code> around code that can't throw it | Compiles? |
| --- | --- |
| a specific checked one (<code>IOException</code>, <code>InterruptedException</code>) | ❌ "never thrown in body of corresponding try statement" |
| an unchecked one (<code>NullPointerException</code>…) | ✅ |
| <code>Exception</code> / <code>Throwable</code> | ✅ they also cover unchecked, which can come from anywhere |

<callout icon="❌" color="red_bg">
<b>Mistakes I made</b> (from my checks → the correct concept)

<ul>
<li>
Didn't know <code>Thread.sleep</code> → it throws <b><code>InterruptedException</code></b><b> (checked)</b> → without try/catch or <code>throws</code> it does <b>not compile</b>
</li>
<li>
Said <code>arr[5]</code> throws "IndexOutOfBounds <b>and</b> NPE" → only <b><code>ArrayIndexOutOfBoundsException</code></b>. Name it from what the line actually does
</li>
<li>
Said <code>catch (IOException)</code> around <code>println</code> compiles → ❌ compile error, a specific checked catch must be throwable 
</li>
<li>
Missed that <code>catch (Exception e)</code> around harmless code <b>compiles</b> → <code>Exception</code> covers unchecked too
</li>
</ul>
</callout>

### 🧪 Practice: 12 step-throughs

Call stack, exception in flight, output and compile errors, step by step. ✕ = compile-error case.

<embed source="notion-file-block://43335d09-e1ea-811e-b1b1-ee58d51f1dfb/a90e8172-79a7-4d34-bd65-675e36ecf6ba?space_id=87eebb4e-e9da-41ee-8abb-fc9e15040afc&name=ex18-hierarchy-practice.html">
#18 practice: 12 programs
</embed>

<callout icon="⚠️" color="yellow_bg">
<b>Gotchas</b>

- <code>catch (Exception e)</code> also swallows every <code>RuntimeException</code> (your bugs)
- Never <code>catch (Throwable)</code> / <code>catch (Error)</code> in normal code · <code>StackOverflowError</code> slips past <code>catch (Exception)</code>
- Lambdas / streams can't throw checked exceptions → wrap them in a <code>RuntimeException</code>
- An overriding method can't throw new or broader <b>checked</b> exceptions
</callout>

### 🔴 Deep dive · SDE-2

- 💸 <b>Exceptions are not free</b> → the expensive part is <code>fillInStackTrace()</code> (walks the whole stack when the exception is created) → 200k throws: 114 ms vs 14 ms without a trace → never use exceptions for normal control flow
  - stackless exceptions: the 4-arg constructor <code>super(msg, cause, false, false)</code> → for very hot, expected failures only
- 🕵️ <b>Production trap: OmitStackTraceInFastThrow</b> → after the same NPE is thrown many times from one spot, the JIT replaces it with a pre-built exception that has <b>no stack trace and no message</b> → your logs show <code>java.lang.NullPointerException</code> with nothing else → look for the first occurrence, or run with <code>-XX:-OmitStackTraceInFastThrow</code>
- 💬 <b>Helpful NPE messages (Java 14+)</b> → the message names exactly which reference was null in a call chain
- ⏸️ <b>InterruptedException</b> → never swallow it: restore the flag (<code>Thread.currentThread().interrupt()</code>) or rethrow, so code higher up knows a cancel was requested (#61)
- λ <b>Checked exceptions vs lambdas</b> → <code>Function</code>/<code>Consumer</code> can't throw checked exceptions → wrap in <code>UncheckedIOException</code> (keeps the cause) or a domain unchecked exception

```java
o.customer().address().city();                                   // address() returned null
static class Fast extends RuntimeException { Fast() { super("fast", null, false, false); } }
for (200_000 times) try { s.length(); } catch (NullPointerException e) { /* count traces */ }
// run again with -XX:-OmitStackTraceInFastThrow
```

```javascript
helpful NPE: Cannot invoke "E18$Address.city()" because the return value of "E18$Customer.address()" is null
200k throws: with stack trace 114 ms · without 14 ms
stack trace depth captured: 102 frames
InterruptedException: flag restored → true
lambda wraps checked → UncheckedIOException, cause: cannot read b
200k identical NPEs: with stack trace 99326, WITHOUT trace 100674 (JIT fast throw)
with -XX:-OmitStackTraceInFastThrow: with stack trace 200000, WITHOUT trace 0
```

<callout icon="🎤" color="purple_bg">
<b>Interview answer</b> → checked = recoverable conditions outside the program, the compiler forces handling · unchecked = programming bugs · Error = JVM-level failure you shouldn't catch
</callout>

---

## 19 · try / catch / finally

<callout icon="💡" color="blue_bg">
<b>TL;DR</b> → <code>try</code> = the work · <code>catch</code> = handle a failure · <code>finally</code> = cleanup that <b>always</b> runs · a catch matches its type <b>or any subclass</b> · only the <b>first</b> match runs · handled → the program <b>continues</b>
</callout>

### 🧠 Why it exists

- 🔑 <b>Separate the happy path from failure handling</b> → <code>try</code> holds the work, <code>catch</code> the recovery for specific failure types
- 🧹 <b>Cleanup must happen on every exit path</b> (normal return, exception, <code>break</code>) → <code>finally</code> guarantees it, so a lock is released or a file closed even when something throws
- 🧩 <b>Matching by type</b> → catch the most specific type you can actually handle; let everything else travel up to a layer that can

<image source="notion-file-block://43335d09-e1ea-81ee-a662-e90bce03cec5/705ae3b1-5129-4488-b3c3-37105698156d?space_id=87eebb4e-e9da-41ee-8abb-fc9e15040afc&name=d-try-catch-finally-paths.svg">
Three paths: no exception → finally → next line · caught → catch → finally → next line · not caught → finally → thrown to caller
</image>

### How to trace any question

1. Which exception does the line throw? (name it from the line)
2. Go down the catches: does this type <b>or a parent</b> match? First match wins, the rest are skipped
3. <b>Matched</b> → catch → finally → <b>continue after the try</b>
4. <b>No match</b> → finally → the exception goes <b>up</b> to the caller (out of <code>main</code> → crash, nothing after runs)

### Catch order & multi-catch

- <b>Child before parent.</b> Parent first → compile error "has already been caught"
- <code>catch (A | B e)</code> → A and B must <b>not</b> be parent / child (siblings are fine) · <code>e</code> is final

### Rethrow vs wrap

```java
catch (SQLException e) { log.error("save failed", e); throw e; }                  // rethrow as-is
catch (SQLException e) { throw new OrderSaveException("order 42 failed", e); }    // wrap → ALWAYS pass e as the cause
```

- A <code>catch</code> (or <code>finally</code>) that throws a <b>new</b> exception <b>replaces</b> the original. Without the cause it's lost forever

### The return box (finally edge cases)

<code>return X</code> / <code>throw</code> → fill the <b>return box</b> → run <code>finally</code> → then leave with the box

<embed source="notion-file-block://43335d09-e1ea-8105-9358-f1487721dd62/c9735c00-32b5-4dc2-9b46-a227665ddbe8?space_id=87eebb4e-e9da-41ee-8abb-fc9e15040afc&name=finally-return-box-15.html">
finally: the return box, 15 cases
</embed>

| Case | Result | Why |
| --- | --- | --- |
| <code>return 1</code> in try, print in finally | prints, returns <b>1</b> | finally doesn't touch the box |
| <code>return</code> in <b>both</b> | finally's value ❌ | it <b>overwrites</b> the box |
| finally changes a returned <b>primitive</b> | old value | the box holds a <b>copy</b> |
| finally changes a returned <b>object</b> | change is visible | the box holds an <b>arrow</b> to the same object |
| finally <b>reassigns</b> a variable (<code>s = s + "!"</code>, <code>l = null</code>) | no effect | no dot → the box keeps its own arrow |
| exception in try + <code>return</code> / <code>throw</code> in finally | exception <b>lost</b> ❌ | the box is replaced |
| <code>System.exit()</code> in try | finally does <b>not</b> run | the JVM stops |
| <code>break</code> / <code>continue</code> in try | finally runs before the jump | every exit path passes through finally |

<callout icon="❌" color="red_bg">
<b>Mistakes I made</b> (from my checks → the correct concept)

- <code>return x</code> (20) then finally <code>x = 30</code> → I said <code>30 30</code> → <b><code>30 20</code></b>: the box holds a <b>copy</b> of 20
- Exception caught → I said <code>A C</code> → <b><code>ABCD</code></b>: the catch runs (B), finally (C), then the program <b>continues</b> (D
- <code>1 / 0</code> with <code>catch (NullPointerException)</code> → I said <code>ACD</code> → <b><code>AD</code></b><b> + crash</b>: it's an ArithmeticException, so no match → finally → nothing after runs
- I said a catch only matches its exact type → <code>catch (RuntimeException)</code> <b>does</b> catch an NPE → <code>1456</code>, not <code>1 5</code>
- <code>catch (IOException | FileNotFoundException e)</code> → I said it works → ❌ compile error (parent + child in a multi-catch)
</callout>

### 🧪 Practice: 13 step-throughs

<embed source="notion-file-block://43335d09-e1ea-8160-905b-d5e5da712bdd/fd51eb30-4141-41cb-bedb-9627d598c2e3?space_id=87eebb4e-e9da-41ee-8abb-fc9e15040afc&name=ex19-try-catch-finally-practice.html">
#19 practice: 13 programs
</embed>

<callout icon="⚠️" color="yellow_bg">
<b>Gotchas</b>

- Never <code>return</code> / <code>throw</code> from <code>finally</code> · never leave an empty <code>catch</code>
- Only one catch block runs, even if several would match
- Each frame's <code>finally</code> runs as an exception passes through it on the way up
</callout>

### 🔴 Deep dive · SDE-2

- ⚙️ <b>How try/catch compiles</b> → no runtime cost when nothing is thrown: the method gets an <b>exception table</b> (from, to, handler, type) that the JVM searches only when something is thrown
- 📑 <b>finally is copied</b> into every exit path by javac (normal return, each catch, and an "any" handler) → the <code>print("F")</code> appears 3 times in the bytecode below
- 🧵 <b>Exceptions stay on their own thread</b> → an exception in another thread never reaches <code>main</code>'s catch → it ends that thread and goes to its <code>UncaughtExceptionHandler</code> (default: print the trace) → in pools it's stored in the <code>Future</code> (#67)
- 🕳️ <b>throw in finally hides the original even without a resource</b> → nothing is suppressed, the first exception is simply lost
- 📝 <b>Log or rethrow, not both</b> → logging at every layer and rethrowing prints the same stack trace 3–4 times → log once, at the boundary that handles it

```java
static int f(int x) { try { return 10 / x; } catch (ArithmeticException e) { return -1; } finally { System.out.print("F"); } }
Thread t = new Thread(() -> { throw new IllegalStateException("worker died"); });
t.setUncaughtExceptionHandler((th, e) -> System.out.println("handler caught on " + th.getName() + ": " + e.getMessage()));
try { throw new IllegalStateException("original"); } finally { throw new RuntimeException("from finally"); }
// javap -c E19
```

```javascript
FF f(2)=5 f(0)=-1          ← both calls run (printing F) before the line is printed
handler caught on Thread-0: worker died
main still running → an exception never crosses to another thread's stack
caller sees: from finally · suppressed: 0 → original lost

Exception table (f):
   from    to  target type
      0     5    15   Class java/lang/ArithmeticException
      0     5    28   any
     15    18    28   any
invokevirtual print("F") appears 3 times
```

<callout icon="🎤" color="purple_bg">
<b>Interview answer</b> → catch blocks are matched top to bottom by type including subclasses, and only the first runs · finally always runs (except <code>System.exit</code>) and is for cleanup, never for return / throw · uncaught exceptions propagate up the call stack after each frame's finally
</callout>

---

## 20 · try-with-resources

<callout icon="💡" color="blue_bg">
<b>TL;DR</b> → anything you <b>open</b> must be <b>closed</b> · declare it inside <code>try ( )</code> and Java calls <code>close()</code> for you when the block ends, <b>any way it ends</b> · reverse order · <b>before</b> your catch / finally · a failing <code>close()</code> is attached as <b>suppressed</b>, never hiding the real error · the variable is implicitly <b>final</b>
</callout>

### 🧠 Why it exists

- ❌ <b>Problem</b> → files, sockets, DB connections and locks are limited OS/pool resources → every one you open must be closed on every path
- 💥 <b>What went wrong with finally</b> → verbose null checks, and if both the body and <code>close()</code> throw, the close error <b>replaced</b> the real one
- ✅ <b>Fix (Java 7)</b> → declare the resource in <code>try ( )</code> → the compiler generates correct closing code: reverse order, every path, and the close failure attached as <b>suppressed</b> instead of hiding the real error

### The syntax

```java
try (Res a = new Res("A");          // a NORMAL variable declaration, written inside try's ( )
     Res b = new Res("B")) {        // several → separated by ;
    ... use a, b ...                // a, b only exist inside { }
}                                   // ← b.close(), then a.close(), automatically
```

- The class must <b>implement</b> <code>AutoCloseable</code> (one method: <code>close()</code>). Files, streams, <code>Scanner</code>, JDBC <code>Connection</code> / <code>PreparedStatement</code> / <code>ResultSet</code> already do
- <code>AutoCloseable</code> (<code>java.lang</code>) → <code>void close() throws Exception</code> · <code>Closeable</code> (<code>java.io</code>) is its child → <code>close() throws IOException</code> and closing twice must be harmless · both work in <code>try ( )</code>
- <b><code>Res</code></b> = a made-up class used in the examples, which only prints when it opens and closes:

```java
class Res implements AutoCloseable {
    String name;
    Res(String name) { this.name = name; System.out.println("open " + name); }
    @Override public void close() { System.out.println("close " + name); }
}
```

Real code uses real resources in the same spot:

```java
try (BufferedReader br = new BufferedReader(new FileReader("a.txt"))) { ... }
try (Connection con = dataSource.getConnection();
     PreparedStatement ps = con.prepareStatement(sql)) { ... }
```

### The problem it solves

```java
// ❌ no finally → if readLine throws, close() never runs → leak
FileReader fr = new FileReader("a.txt");
String line = readLine(fr);    // 💥
fr.close();                    // never reached

// ❌ with finally → two exceptions, and finally's one REPLACES the real one
FileReader fr = null;
try {
    fr = new FileReader("a.txt");
    readLine(fr);                  // 💥 "work failed"
} finally {
    if (fr != null) fr.close();    // 💥 "close failed" → the caller only sees this one
}
```

### What Java writes for you (every rule comes from this)

```java
Res a = new Res();                    // ① open (if this throws → nothing to close)
Throwable primary = null;
try { body }                          // ② your code
catch (Throwable t) { primary = t; throw t; }          // ③ remember the REAL error
finally {
    if (primary != null) {
        try { a.close(); } catch (Throwable x) { primary.addSuppressed(x); }   // ④ attach, don't replace
    } else a.close();
}
```

| Rule | Why |
| --- | --- |
| close always runs | it's in a generated <code>finally</code> |
| closed <b>before</b> your catch / finally | the generated block sits inside yours |
| several resources → <b>reverse</b> order | each one is nested inside the previous |
| a resource that failed to open is <b>not</b> closed | it never existed |
| the body is fine but close fails → close's error <b>is</b> the main exception | nothing to attach it to |
| the variable is <b>implicitly final</b> | Java must close the object it opened |

### Why the variable is locked

```java
try (Scanner sc = new Scanner(System.in)) {
    sc.nextLine();                 // ✅ USE it (dot)
    sc = new Scanner(System.in);   // ❌ "auto-closeable resource sc may not be assigned"
}
```

```java
open:       sc ──→ [Scanner #1]   ← the one Java opened and must close
reassign:   sc ──→ [Scanner #2]      [Scanner #1] ← nobody points here
auto-close: sc.close() → closes #2 … #1 is NEVER closed → leak
```

### Who can still hide your exception

A plain <code>try { throw A } finally { throw B }</code> → the caller gets <b>B</b>, and A is gone (only one exception can leave a method).

| Who throws the 2nd exception B | A (the real one) |
| --- | --- |
| <code>close()</code> of a <code>try ( )</code> resource | ✅ kept, B is suppressed |
| <b>your own</b> <code>finally { throw B; }</code> (even with try-with-resources) | ❌ lost |
| <b>your own</b> <code>catch { throw B; }</code> | ❌ lost, unless <code>new B("msg", a)</code> keeps it as the cause |

<callout icon="❌" color="red_bg">
<b>Mistakes I made</b> (from my checks → the correct concept)

- Said Box should <b>extend</b> AutoCloseable → it's an interface → a class <b>implements</b> it
- <code>sc = new Scanner(...)</code> inside the block → I said it works because Scanner is Closeable → ❌ <b>compile error</b>: resource variables are implicitly final (it's the reassignment, not the type)
- <code>try (Scanner sc = …) { } finally { sc.close(); }</code> → ❌ <b>cannot find symbol sc</b>: the resource only exists inside the try block · and it's already closed anyway
</callout>

### 🧪 Practice: 13 step-throughs

With a resources panel: open / closed / close failed / never opened.

<embed source="notion-file-block://43335d09-e1ea-818b-907f-e671bb6de245/54086344-e695-4076-a7bc-0b2920d36ee8?space_id=87eebb4e-e9da-41ee-8abb-fc9e15040afc&name=ex20-try-with-resources-practice.html">
#20 practice: 13 programs
</embed>

<callout icon="⚠️" color="yellow_bg">
<b>Gotchas</b>

- Only what's declared in <code>try ( )</code> is auto-closed, not objects created in the body
- Java 9+: <code>try (existingVar)</code> works if it's effectively final
- <code>catch</code> / <code>finally</code> are optional with try-with-resources
- Spring's <code>JdbcTemplate</code> / JPA close connections for you; for raw JDBC / streams, this is the interview answer
</callout>

### 🔴 Deep dive · SDE-2

- 🧺 <b>Several failing closes</b> → all of them are attached as suppressed to the one main exception, in close order (B then A)
- 🚫 <b>null resource</b> is allowed → <code>close()</code> is simply skipped (handy for optional resources)
- 🧩 <b>Wrapped streams</b> → closing the outermost wrapper (<code>PrintWriter → BufferedWriter → OutputStreamWriter</code>) flushes and closes the whole chain → declare only the outer one, or each layer separately if a constructor in the middle can throw
- 🏊 <b>Pools</b> → for pooled resources (DB connections from HikariCP), <code>close()</code> means <b>return to the pool</b>, not disconnect → forgetting it exhausts the pool and every request hangs waiting for a connection
- 🔒 <b>Locks aren't AutoCloseable</b> → <code>ReentrantLock</code> still needs <code>lock(); try { } finally { unlock(); }</code> (#71)

```java
try (Res nothing = null) { ... }
try (Res a = new Res("A", true); Res b = new Res("B", true)) { throw new RuntimeException("work failed"); }
try (PrintWriter w = new PrintWriter(new BufferedWriter(new OutputStreamWriter(raw)))) { w.print("hello"); }
```

```javascript
null resource is allowed → close() skipped
close B
close A
main: work failed · suppressed: [close B failed, close A failed]
closing the outer writer flushed & closed the chain → bytes written: 5
```

<callout icon="🎤" color="purple_bg">
<b>Interview answer</b> → try-with-resources auto-closes every <code>AutoCloseable</code> declared in the header, in reverse order, before catch / finally run · if both the body and close() throw, the body's exception wins and close's is added as suppressed (<code>getSuppressed()</code>), which fixes the old finally problem of losing the real error
</callout>

---

## 21 · Custom Exceptions

<callout icon="💡" color="blue_bg">
<b>TL;DR</b> → built-in exceptions name <b>technical</b> problems · a custom one names a <b>business</b> problem (<code>InsufficientFundsException</code>) and carries its details · usually <b>unchecked</b> · grouped under a domain <b>base</b> class · when wrapping, keep the <b>domain type AND the cause</b>
</callout>

### 🧠 Why it exists

- ❌ <b>Problem</b> → built-in exceptions describe <b>technical</b> failures; <code>IllegalStateException</code> can't tell a caller whether a payment failed for low balance or a blocked account
- ✅ <b>A custom type names the business case</b> → callers can catch it specifically and react differently (top-up prompt vs contact support)
- 📦 <b>Fields carry context</b> (<code>accountId</code>, <code>required</code>, <code>available</code>) → the handler acts on data instead of parsing a message
- 🧱 <b>Layer boundaries</b> → low-level exceptions (<code>SQLException</code>) shouldn't leak into the API → translate them into domain exceptions, keeping the cause

### How to write one

```java
public class InsufficientFundsException extends PaymentException {   // PaymentException extends RuntimeException
    private final String accountId;
    private final long required, available;

    public InsufficientFundsException(String accountId, long required, long available) {
        super("Account " + accountId + ": needs " + required + ", has " + available);   // readable message
        this.accountId = accountId; this.required = required; this.available = available;
    }
    public long shortBy() { return required - available; }   // the catcher can ACT on data
}
```

| Part | Why |
| --- | --- |
| <code>extends RuntimeException</code> / <code>Exception</code> | unchecked vs checked |
| <code>super(msg)</code> / <code>super(msg, cause)</code> | message for logs · keep the original when wrapping |
| <code>final</code> fields | context the catcher can use, never changes |
| name ends in <code>Exception</code> | convention |

### Checked or unchecked?

| Situation | Choose |
| --- | --- |
| a business rule is broken / a bug, the caller can't fix it on the spot | <b>unchecked</b> ✅ (default in real projects) |
| every caller <b>must</b> handle it and can really recover (retry, fallback) | checked |

### A family per domain

<image source="notion-file-block://43335d09-e1ea-8160-b3e9-d267fc5085d0/68db60a9-aaf5-429a-96f9-b5064705d515?space_id=87eebb4e-e9da-41ee-8abb-fc9e15040afc&name=d-custom-exception-family.svg">
PaymentException base → InsufficientFunds / AccountBlocked / PaymentFailed
</image>

```java
try { pay(...); }
catch (InsufficientFundsException e) { askUserToTopUp(e.shortBy()); }   // specific first
catch (PaymentException e)           { showGenericPaymentError(); }     // the rest of the family
```

### Exception translation (wrap at layer boundaries)

```java
catch (SQLException e) {
    throw new PaymentFailedException("could not save payment 42", e);   // ✅ same DOMAIN type + cause
}
// ❌ new PaymentFailedException("…")  → real reason lost (getCause() = null)
// ❌ new Exception("…", e)            → checked (won't compile without throws) + loses the domain type
```

Controller ← <code>PaymentException</code> family (business) · Service ← translates · Repository ← <code>SQLException</code> (technical)

### Spring Boot: one place maps exceptions → HTTP

```java
@RestControllerAdvice
public class ApiErrors {
    @ExceptionHandler(InsufficientFundsException.class)
    public ResponseEntity<String> funds(InsufficientFundsException e) { return ResponseEntity.status(422).body(e.getMessage()); }
    @ExceptionHandler(AccountBlockedException.class)
    public ResponseEntity<String> blocked(AccountBlockedException e) { return ResponseEntity.status(403).body(e.getMessage()); }
}
```

### When NOT to create one

| Situation | Use |
| --- | --- |
| bad argument (<code>amount = -50</code>, null) | <code>IllegalArgumentException("amount must be > 0, got -50")</code> · in Spring → <code>@Positive</code> → 400 |
| wrong state for this call | <code>IllegalStateException</code> |
| not supported | <code>UnsupportedOperationException</code> |
| nothing there | <code>NoSuchElementException</code> |

<callout icon="❌" color="red_bg">
<b>Mistakes I made</b> (from my checks → the correct concept)

- Fixed a lost cause with <code>throw new Exception("…", e)</code> → the cause is kept, but <code>Exception</code> is <b>checked</b> (now it won't compile) and the <b>domain type</b> is gone → <code>new PaymentFailedException("…", e)</code>
- For <code>amount = -50</code> I said "just reject the request" → name it: <b><code>IllegalArgumentException</code></b> with a precise message (no custom class needed)
- Final test: <code>catch (PaymentException)</code> before <code>catch (InsufficientFundsException)</code> → I said it prints <code>P</code> → ❌ <b>compile error</b> "has already been caught": a catch that can never run doesn't compile → <b>child first</b>
</callout>

### 🧪 Practice: 12 step-throughs

<embed source="notion-file-block://43335d09-e1ea-8118-8ace-cb742afae485/8e59d1d8-24fe-4a8f-bdbe-81d4838dbb50?space_id=87eebb4e-e9da-41ee-8abb-fc9e15040afc&name=ex21-custom-exceptions-practice.html">
#21 practice: 12 programs
</embed>

<callout icon="⚠️" color="yellow_bg">
<b>Gotchas</b>

- Parent catch before child → compile error
- Put IDs / amounts in the message · never catch-and-ignore · don't use exceptions for normal flow (slow: each one captures a stack trace)
- A small family per domain, not one class per tiny case, and not one generic <code>MyAppException</code>
</callout>

### 🔴 Deep dive · SDE-2

- 🔁 <b>Retryable vs non-retryable</b> (payments, integrations) → classify failures in the type hierarchy: timeouts / 503 / deadlocks → <code>RetryableException</code> (retry with backoff + idempotency key) · validation / insufficient funds → never retry
- 🏷️ <b>Stable error codes</b> → clients branch on a code (<code>INSUFFICIENT_FUNDS</code>), not on message text → put an enum code in the base exception and in the API response
- 🌱 <b>Spring transactions roll back only on unchecked exceptions by default</b> → a checked exception thrown from a <code>@Transactional</code> method <b>commits</b> → one more reason domain exceptions extend <code>RuntimeException</code> (or set <code>rollbackFor</code>) (see 09 · Data & Transactions)
- 📄 <b>Standard error body</b> → Spring 6 / Boot 3 support RFC 7807 <code>ProblemDetail</code> (type, title, status, detail) in <code>@RestControllerAdvice</code> → consistent errors across services
- 🔐 <b>Security</b> → never put secrets, card numbers or stack traces in API error messages; log the detail server-side with a correlation id and return a generic message
- ⚡ <b>Cost again</b> → business exceptions thrown at high rates (e.g. validation on every request) pay for a stack trace each time → validate first, throw for the exceptional case

<callout icon="🎤" color="purple_bg">
<b>Interview answer</b> → custom exceptions for business errors the caller must react to differently · usually unchecked, under a domain base class, with context fields · translate low-level exceptions at layer boundaries keeping the cause · <code>@RestControllerAdvice</code> maps them to HTTP status codes
</callout>

---

## 🎯 Test traps

<callout icon="🎯" color="red_bg">
<b>Read this before an interview</b> → every row is something I got wrong or hesitated on in my checks and the final test
</callout>

| Code | Answer | Rule |
| --- | --- | --- |
| NPE thrown, <code>catch (RuntimeException)</code> | caught | a catch matches its type <b>or any subclass</b> |
| caught, then code after the try | runs | handled → the program continues |
| <code>1 / 0</code> with only <code>catch (NullPointerException)</code> | finally runs, then it goes <b>up</b> | no match → finally → caller · out of main = crash |
| <code>return x;</code> then finally <code>x = 20</code> (int) | old value | the box holds a <b>copy</b> |
| <code>return sb;</code> then finally <code>sb.append("b")</code> | change visible | the box holds an <b>arrow</b> to the same object |
| <code>throw</code> in try, <code>return 7</code> in finally | <code>7</code>, exception <b>lost</b> | finally replaces the box |
| <code>catch (IOException)</code> around <code>println</code> | ❌ compile error | a specific checked catch must be throwable |
| <code>catch (Exception)</code> around <code>println</code> | ✅ compiles | <code>Exception</code> also covers unchecked |
| <code>catch (IOException \| FileNotFoundException e)</code> | ❌ compile error | multi-catch types can't be parent / child |
| <code>Thread.sleep(10)</code> with no try / <code>throws</code> | ❌ compile error | <code>InterruptedException</code> is checked |
| parent catch before child (incl. custom families) | ❌ compile error | child first |
| try-with-resources A, B + exception in the body | body → close B → close A → catch → finally | reverse order, before your catch |
| body throws <code>work</code>, close throws <code>close</code> | <code>work</code>, 1 suppressed | the real error wins |
| <code>finally { sc.close(); }</code> after <code>try (Scanner sc …)</code> | ❌ cannot find symbol | the resource only lives in the try block |
| <code>sc = new Scanner(…)</code> inside the block | ❌ compile error | resource variables are implicitly final |
| <code>catch (IOException e) { throw new RuntimeException("msg"); }</code> | <code>getCause()</code> = <code>null</code> | always pass <code>e</code> as the cause |
| same NPE thrown 100k times in prod | logs show no stack trace | JIT fast throw → <code>-XX:-OmitStackTraceInFastThrow</code> |
| exception used for normal flow | \~8× slower here | creating the stack trace is the cost |
| exception thrown in another thread | main's catch never sees it | UncaughtExceptionHandler / Future |
| <code>throw</code> in finally, no resources | original lost, 0 suppressed | only try-with-resources suppresses |
| two resources both fail on close | both in <code>getSuppressed()</code> | reverse order |
| <code>try (Res r = null)</code> | allowed | close skipped |
| checked exception from <code>@Transactional</code> | commits by default | rollback only on unchecked |
</content>
</page>