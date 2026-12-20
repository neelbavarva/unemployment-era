Here is the result of "fetch" for the Page with URL https://app.notion.com/p/42a35d09e1ea801db4adcfc78c22bcd6 as of 2026-12-17T19:14:50.483Z:
<page url="https://app.notion.com/p/42a35d09e1ea801db4adcfc78c22bcd6" icon="*️⃣">
<ancestor-path></ancestor-path>
<properties>
{"title":"01 · Java Basics ✅"}
</properties>
<iconMetadata>{"type":"emoji","emoji":"*️⃣"}</iconMetadata>
<content>
<table-of-contents color="gray" />

---

## 0 · Big picture: code → memory

<callout icon="💡" color="blue_bg">
<b>TL;DR</b> →
<table header-row="true">
<colgroup>
<col width="195.86647033691406" />
<col />
<col />
</colgroup>
<tr>
<td>
Area
</td>
<td>
What lives there
</td>
<td>
How long
</td>
</tr>
<tr>
<td>
<b>Metaspace</b>
</td>
<td>
class info, <code>static</code> fields, method bytecode
</td>
<td>
once per class
</td>
</tr>
<tr>
<td>
<b>Stack</b>
</td>
<td>
one frame per method call → params + locals
</td>
<td>
gone when the method returns
</td>
</tr>
<tr>
<td>
<b>Heap</b>
</td>
<td>
every <code>new</code> object → header + instance fields
</td>
<td>
until nothing points to it → GC
</td>
</tr>
<tr>
<td>
<b>String pool</b> (inside heap)
</td>
<td>
string literals like <code>"Boss"</code>
</td>
<td>
one copy per distinct literal
</td>
</tr>
</table>
a variable holds either a <b>value</b> (primitive) or an <b>arrow</b> (object)
</callout>

<embed source="notion-file-block://43535d09-e1ea-81bd-bae2-c85a41d9159a/b5e188a1-5664-4ed6-97ac-a95454e687b3?space_id=87eebb4e-e9da-41ee-8abb-fc9e15040afc&name=memory-steppers.html">
Code → memory step-throughs: 23 programs
</embed>


---

## 1 · JDK vs JRE vs JVM

<callout icon="💡" color="blue_bg">
<b>TL;DR</b> → <b>JDK ⊃ JRE ⊃ JVM</b> · JDK to <b>build</b> · JRE to <b>run</b> · JVM <b>executes</b> bytecode
</callout>

<image source="notion-file-block://43235d09-e1ea-817c-a68c-f872a8c0c04e/d11cccf4-09aa-45a2-8cb2-e8135fc3cf47?space_id=87eebb4e-e9da-41ee-8abb-fc9e15040afc&name=d-jdk-jre-jvm.svg">
JDK ⊃ JRE ⊃ JVM
</image>

|  | What it is | You need it to |
| --- | --- | --- |
| <b>JVM</b> | engine → load, verify, run bytecode (interpreter + JIT), GC · <b>OS + CPU specific</b> | — |
| <b>JRE</b> | JVM + standard library (<code>java.lang</code>, <code>java.util</code>…) | <b>run</b> Java |
| <b>JDK</b> | JRE + dev tools (<code>javac</code>, <code>jar</code>, <code>jshell</code>, <code>jstack</code>) | <b>build</b> Java |

### Key points

- Java is <b>compiled and interpreted</b> → <code>javac</code> makes bytecode · JVM interprets it + JIT compiles hot code
- <b>Write once, run anywhere</b> → bytecode is the same everywhere · each OS + CPU gets its own JVM build
- At <b>run time</b> only the JVM works → the JDK's job ends after <code>javac</code>
- Java 11+ → no separate Oracle JRE → use a JDK, a vendor JRE (Temurin), or <code>jlink</code>

<b>Journey of </b><b><code>Hello.java</code></b>

| # | Who | What happens |
| --- | --- | --- |
| 1 | You | write <code>Hello.java</code> (source) |
| 2 | <b>JDK</b> | <code>javac Hello.java</code> → <code>Hello.class</code> (bytecode, a file on disk) |
| 3 | <b>JRE</b> | <code>java Hello</code> (launcher) starts a JVM process |
| 4 | <b>JVM</b> | ClassLoader loads <code>Hello.class</code> and the library classes it uses |
| 5 | <b>JVM</b> | Verifier checks the bytecode |
| 6 | <b>JVM</b> | execution engine runs <code>main()</code> → output |

### What's inside a JDK download

| Part | Written in | Platform-specific? |
| --- | --- | --- |
| HotSpot JVM (<code>libjvm</code>) | C++ (+ a little assembly) | ✅ yes |
| launchers in <code>bin/</code> (<code>java</code>, <code>javac</code>) | C | ✅ yes |
| native libs (<code>libjava</code>, <code>libnio</code>…) | C | ✅ yes |
| standard library (<code>lib/modules</code>) | Java → bytecode | ❌ same everywhere |
| tools themselves (javac compiler, jar) | Java → bytecode | ❌ same everywhere |

- Rule → compiled to <b>bytecode</b> = portable · compiled to <b>machine code</b> = stuck to one OS + CPU
- <code>lib/src.zip</code> = readable source copy → what IntelliJ opens when you Cmd-click <code>System</code>
- <code>native</code> methods → declared in Java, body in C (e.g. <code>registerNatives()</code> in <code>System</code>)

### Compile & run

```bash
javac Main.java          # → Main.class
java Main                # run (NOT java Main.class)
java Main.java           # Java 11+: run a single file, no javac step
java com.neel.Main       # class in a package → run from the root folder
java -cp out com.neel.Main
javap -c Main            # see the real bytecode
```

| <code>javac</code> step | What it does |
| --- | --- |
| Read + parse | splits text into tokens → builds a tree of the program |
| Check | types, names, "local must be assigned", "non-static from static context" |
| Desugar | adds hidden <code>super()</code>, static initializer, autoboxing, string <code>+</code> |
| Generate | writes bytecode for every method into <code>.class</code> |

<callout icon="⚠️" color="yellow_bg">
<b>Gotchas</b>

- <code>Could not find or load main class</code> → wrong folder, typed <code>Main.class</code>, or missing package / <code>-cp</code>
- <code>UnsupportedClassVersionError</code> → compiled with a newer JDK than the runtime (Java 21 = class version 65, 17 = 61) → fix with <code>javac --release 17</code>
- A <code>public class</code> must match its file name
</callout>

### 🔴 Deep dive · SDE-2

- 🔑 <b>Class file version</b> → every <code>.class</code> records the JDK it targets → the JVM refuses newer ones
  - <code>javac --release 17</code> → checks you only use Java 17 APIs <b>and</b> writes version 61 (better than <code>-source/-target</code>, which don't check APIs)
- 🧱 <b>Modules (JPMS, Java 9+)</b> → the JDK itself is split into modules (<code>java --list-modules</code> → 69 here) → <code>jlink</code> builds a runtime with only the modules your app needs → smaller Docker images
- ⚡ <b>Start-up options beyond the JIT</b>
  - <b>CDS</b> (class data sharing) → pre-parsed JDK classes mapped from an archive → faster start, on by default
  - <b>GraalVM native image</b> → compiles ahead of time to one native binary → ms start-up, low memory, but no JIT at run time (lower peak speed) and reflection needs config → used for serverless / CLIs, Spring Boot supports it
- 🧪 <b>Verification is why bytecode is safe</b> → a forged <code>.class</code> that pops an empty stack or treats an <code>int</code> as a reference is rejected before it runs (<code>VerifyError</code>)

```bash
javac --release 17 D4.java && javap -v D4 | grep major   # major version: 61
javac D4.java              && javap -v D4 | grep major   # major version: 65 (Java 21)
java --list-modules | wc -l                               # 69
```

<callout icon="🎤" color="purple_bg">
<b>Interview answer</b> → the JDK is the JRE plus development tools; the JRE is the JVM plus the class library; the JVM loads, verifies and executes bytecode, interpreting it and JIT-compiling hot code. Bytecode carries a class-file version, so I compile with --release to target the oldest runtime I deploy on. For faster start-up there's CDS, jlink for smaller runtimes, and GraalVM native image when start time matters more than peak throughput.
</callout>

---

## 1.5 · From Code to CPU

<callout icon="💡" color="blue_bg">
<b>TL;DR</b> → the CPU only understands <b>its own machine code</b> · the JVM turns bytecode into machine code at <b>run time</b> (interpreter or JIT)
</callout>

| Stage | <code>int c = a + b;</code> becomes | Who |
| --- | --- | --- |
| Source | <code>int c = a + b;</code> | you |
| Bytecode | <code>iload_1 · iload_2 · iadd · istore_3</code> | <code>javac</code> (compile time) |
| Machine code | ARM <code>add w0, w1, w2</code> | <b>JVM</b> (run time) |
| Execute | fetch → decode → execute → store | CPU |

### How the JVM works

<image source="notion-file-block://43235d09-e1ea-8113-aaa4-f35c913ab4de/f54b4fae-b437-4c33-9717-6a11a12770bf?space_id=87eebb4e-e9da-41ee-8abb-fc9e15040afc&name=d-jvm-architecture.svg">
Class loader brings code in · runtime areas hold data · execution engine runs it · JNI talks to the OS
</image>

- <b>Class loader</b> → load → verify → initialize (<b>static blocks run here</b>)
- <b>Runtime areas</b> → Metaspace (classes, statics) · Heap (objects) · Stack (frames) · PC register (next instruction)
- <b>Execution engine</b> → interpreter · JIT · GC
- <b>JNI</b> → <code>native</code> C code → OS system calls

### Interpreter vs JIT

<image source="notion-file-block://43235d09-e1ea-813d-a2e3-f245a1bf8737/48555e08-3e7f-446d-a005-0076080471db?space_id=87eebb4e-e9da-41ee-8abb-fc9e15040afc&name=d-jit-paths.svg">
Cold code → interpreter every time · hot code → JIT compiles once → native code reused
</image>

|  | Interpreter | JIT |
| --- | --- | --- |
| Does | translates <b>one instruction at a time</b> | compiles a <b>whole hot method</b> to machine code |
| Keeps result? | ❌ redoes it every run | ✅ saved in the <b>code cache</b> |
| Speed | slow, instant start | very fast after warm-up |

- JIT caches <b>compiled code</b>, not results → method still runs fully with new inputs each time
- JIT also optimizes → keeps values in registers, <b>inlines</b> small methods, drops dead branches
- <i><b>Code cache = executable memory the JVM gets from the OS → method entry point switches from interpreter to that address</b></i>
- Side effect → <b>warm-up</b>: first requests after deploy are slower · <code>-XX:ReservedCodeCacheSize</code> (\~240 MB) · "CodeCache is full" → JIT stops
- Why not JIT everything at startup? → compiling costs time; most code runs once

### JIT: how it switches and what it stores

<image source="local://jit?name=d-jit-tiers.svg">
Tiered compilation: code moves up as it gets hot, and drops back when a bet breaks
</image>

| Level | Who runs the method | What happens |
| --- | --- | --- |
| 0 | Interpreter | runs bytecode, bumps the method's counters |
| 3 | C1 compiler | quick native code, still <b>collecting a profile</b> |
| 4 | C2 compiler | slow compile that uses the profile → inlining, specialised code |

- Every method has an <b>invocation counter</b> and a <b>back-edge counter</b> (each jump back to the top of a loop) → the interpreter bumps them
- A counter crosses its threshold → the method goes on a <b>compile queue</b> · roughly 200 calls for C1, thousands plus a good profile for C2 (scaled by how busy the queue is)
- Compiling runs on <b>background compiler threads</b> → your thread keeps interpreting, nothing pauses
- Done → native code goes into the code cache and the method's <b>entry point is switched</b> to it → the <i>next</i> call runs native
- One long-running call (a big loop in <code>main</code>) can't wait for a next call → <b>OSR</b> (on-stack replacement) swaps the running frame to compiled code at a loop back-edge
- Shortcuts: trivial methods (getters) go L0 → L1 (C1, no profiling) and stay · if C2's queue is long, code waits at L2

<image source="local://jit?name=d-jit-memory.svg">
What the JIT keeps: native code in the code cache, plus counters and a profile per method
</image>

| What | Where | Used for |
| --- | --- | --- |
| Compiled native code | <b>code cache</b> (off-heap, split into 3 segments) | reused on every call until thrown away |
| Counters | per method | deciding <b>when</b> to compile |
| Profile (<code>MethodData</code>) | per method | branch frequencies, receiver types seen at each call, nulls seen |
| Dependencies | with the compiled code | the bets C2 made: "Shape has one subclass", "this branch never runs" |

### Deoptimization: switching back

- C2 <b>bets on the profile</b> → only <code>Circle</code> ever seen at <code>shape.area()</code> → inline <code>Circle.area</code> directly, no virtual call
- The bet breaks (a new subclass loads, a "never" branch runs, a <code>null</code> shows up) → <b>uncommon trap</b>
- The JVM rebuilds the frame as an interpreter frame and carries on → the result is still correct, only slower for a while
- The compiled version is <b>made not entrant</b> → the method re-profiles and gets recompiled with the new facts
- So correctness never depends on the JIT, only speed

```bash
java -XX:+PrintCompilation Main
```

```javascript
     87   41       3       Main::sum (20 bytes)
    101   52 %     4       Main::main @ 12 (40 bytes)
    126   58       4       Main::sum (20 bytes)
    127   41       3       Main::sum (20 bytes)   made not entrant
```

- Columns → ms since start · compile id · flags (<code>%</code> = OSR) · tier · method · bytecode size (sample output, numbers vary)
- <code>made not entrant</code> on the tier-3 version after tier 4 arrives is normal: the old code is retired

<callout icon="⚠️" color="yellow_bg">
<b>Gotchas</b>

- Timing a plain loop measures the interpreter and warm-up, not real speed → use <b>JMH</b> for benchmarks
- <code>CodeCache is full. Compiler has been disabled</code> → new hot code stays interpreted and the app slows → raise <code>-XX:ReservedCodeCacheSize</code>
- Methods over 8000 bytes of bytecode are never JIT-compiled (<code>HugeMethodLimit</code>) → keep hot methods small
</callout>

<callout icon="🎤" color="purple_bg">
<b>Interview answer</b> → HotSpot starts by interpreting bytecode and counting calls and loop iterations per method. When a method gets hot it's compiled on a background thread: first by C1, which compiles quickly and keeps profiling, then by C2, which uses that profile to inline and specialise. The native code lives in the code cache and the method's entry point is switched to it, while long-running loops switch mid-flight through on-stack replacement. If one of C2's assumptions breaks, the JVM deoptimizes back to the interpreter and recompiles later with the new profile.
</callout>

### JVM is OS + CPU specific

| Download | OS | CPU |
| --- | --- | --- |
| macOS aarch64 | macOS | ARM (Apple M-chips) |
| Linux x64 | Linux | Intel / AMD |
| Windows x64 | Windows | Intel / AMD |

- <i><b>CPU → JIT emits that chip's machine code (ARM vs x86)</b></i>
- <i><b>OS → JVM asks the OS for files, threads, memory, output via system calls</b></i>

### Inside the CPU

<image source="notion-file-block://43235d09-e1ea-8136-9c31-f3f4f28c4d2d/c48c011a-07ed-4863-8336-5586f801a03c?space_id=87eebb4e-e9da-41ee-8abb-fc9e15040afc&name=d-cpu-cache-ram.svg">
Core + caches + RAM
</image>

| Registers | L1 | L2 | L3 | RAM |
| --- | --- | --- | --- | --- |
| instant | \~1 ns | \~4 ns | \~10 ns | \~100 ns |

- <i><b>Objects live in RAM → CPU copies working data into caches / registers</b></i>
- Arrays (packed together) are cache-friendly → faster than linked lists (scattered)

<b><code>println</code></b><b> → screen</b> → JVM native code → OS <code>write()</code> <b>system call</b> → terminal → GPU pixels · programs can't touch hardware → I/O is slow vs plain maths

---

## 2 · Data Types

<callout icon="💡" color="blue_bg">
<b>TL;DR</b> → 8 primitives hold <b>values</b> · wrappers (<code>Integer</code>…) are <b>objects</b> holding arrows · never compare wrappers with <code>==</code>
</callout>

<image source="notion-file-block://43235d09-e1ea-8170-a953-efc9e17b1537/f6ad3da5-a493-40fb-8b33-d8d7680c20e6?space_id=87eebb4e-e9da-41ee-8abb-fc9e15040afc&name=d-primitive-sizes.svg">
1 cell = 1 byte = 8 bits
</image>

| Type | Size | Example | Range |
| --- | --- | --- | --- |
| <code>byte</code> | 1 B | <code>byte b = 100;</code> | −128 to 127 |
| <code>short</code> | 2 B | <code>short s = 30000;</code> | −32,768 to 32,767 |
| <code>int</code> | 4 B | <code>int i = 2_000_000_000;</code> | ≈ ±2.1 billion |
| <code>long</code> | 8 B | <code>long l = 9_000_000_000L;</code> | ≈ ±9.2 × 10¹⁸ |
| <code>float</code> | 4 B | <code>float f = 3.14f;</code> | ≈ ±3.4 × 10³⁸ · \~7 digits |
| <code>double</code> | 8 B | <code>double d = 3.14;</code> | ≈ ±1.8 × 10³⁰⁸ · \~15–16 digits |
| <code>char</code> | 2 B | <code>char c = 'A';</code> | 0 to 65,535 (unsigned) |
| <code>boolean</code> | JVM | <code>boolean ok = true;</code> | <code>true</code> / <code>false</code> |

### How ranges work

<image source="notion-file-block://43235d09-e1ea-81ed-934b-dd1596dbf7dc/f149e1b0-2b73-4d5b-a52b-abcca062b708?space_id=87eebb4e-e9da-41ee-8abb-fc9e15040afc&name=d-byte-bits.svg">
Leftmost bit = −128, rest positive → overflow wraps: 127 + 1 = −128
</image>

- 1 byte = 8 bits · <code>n</code> bits → <code>2ⁿ</code> values → signed range <b>−2ⁿ⁻¹ to 2ⁿ⁻¹ − 1</b> (0 takes a positive slot)
- <code>float</code> / <code>double</code> = sign + exponent (range) + mantissa (accurate digits)
- Exact limits → <code>Integer.MAX_VALUE</code>, <code>Long.MIN_VALUE</code>

### Primitive vs wrapper

<image source="notion-file-block://43235d09-e1ea-8183-85ea-f35f85c14ca5/49154cfc-ebab-474e-80cc-d51509869412?space_id=87eebb4e-e9da-41ee-8abb-fc9e15040afc&name=d-primitive-vs-wrapper.svg">
Primitive holds the value · wrapper holds an arrow · null = arrow to nothing
</image>

- <b>Primitive</b> → raw value, no null, fast · <b>Wrapper</b> → object, nullable, immutable, needed for collections
- <code>List<int></code> ❌ → generics only take objects → <code>List<Integer></code>
- Autoboxing → <code>Integer a = 5</code> = <code>Integer.valueOf(5)</code> · unboxing → <code>int b = a</code> = <code>a.intValue()</code>
- Defaults (<code>0</code>, <code>false</code>, <code>null</code>) only for <b>fields and array elements</b> → a local has <b>no value</b> → reading it = <b>compile error</b>, even if the method is never called

### Integer cache

<image source="notion-file-block://43235d09-e1ea-81e9-96d2-f2020dbe18e9/da1d7d8b-a8de-4c92-8554-5308c12927f6?space_id=87eebb4e-e9da-41ee-8abb-fc9e15040afc&name=d-integer-cache.svg">
valueOf() reuses cached objects for −128…127 (created once, up front) → outside = new object every call
</image>

- <code>==</code> on objects = <b>same object?</b> · <code>.equals()</code> = <b>same value?</b> → the cache only makes small numbers look equal
- Wrapper <code>==</code> primitive → the wrapper is <b>unboxed</b> → compares values → <code>Integer c = 1000; c == 1000</code> → true · <code>Long e = 127L; e.equals(127)</code> → false (127 boxes to <code>Integer</code>)

<callout icon="⚠️" color="yellow_bg">
<b>Gotchas</b>

- <code>int v = map.get("x")</code> with a missing key → unboxing <code>null</code> → <b>NPE</b>
- <code>Integer 1000 == Integer 1000</code> → <b>false</b> → always <code>.equals()</code>
- <code>list.remove(1)</code> on <code>List<Integer></code> → removes <b>index</b> 1 · value → <code>list.remove(Integer.valueOf(1))</code>
- <code>Long.equals(Integer)</code> → false (different types)
- <code>long x = 9_000_000_000;</code> ❌ needs <code>L</code> · <code>float f = 3.14;</code> ❌ needs <code>f</code> · <code>boolean b = 1;</code> ❌
- Nullable DB column → <code>Integer</code>, not <code>int</code>
</callout>

### 🔴 Deep dive · SDE-2

- 💾 <b>Boxing costs memory</b> → an <code>Integer</code> is a full object (12-byte header + 4-byte value, padded to 16) plus a 4-byte reference in the list → <b>\~5× an </b><b><code>int</code></b>
  - hot paths and big data → <code>int[]</code>, <code>IntStream</code>, or primitive collections (fastutil / Eclipse Collections)
- 🐢 <b>Boxing costs CPU</b> → <code>Long sum += i</code> unboxes, adds, and allocates a new <code>Long</code> every step → \~100× slower below
- 🧮 <b>Floating point edge cases</b>
  - <code>NaN != NaN</code> (IEEE 754) → check with <code>Double.isNaN</code> · but <code>Double.equals</code> treats NaN as equal (so it works as a map key)
  - <code>0.0 == -0.0</code> is true, but <code>Double.compare</code> orders −0.0 first → sorting and <code>equals</code> use <code>compare</code>
  - <code>1.0 / 0</code> → <code>Infinity</code> · <code>1 / 0</code> (ints) → <code>ArithmeticException</code>
  - compare doubles with a tolerance: <code>Math.abs(a − b) &lt; 1e-9</code>
- 💥 <b>Hidden unboxing NPE in a ternary</b> → <code>flag ? integerObj : 0</code> → mixed <code>Integer</code>/<code>int</code> makes the whole expression <code>int</code> → unboxes null
- 🎛️ <b>Integer cache</b> upper bound is tunable (<code>-XX:AutoBoxCacheMax</code>) → one more reason <code>==</code> on wrappers is never correct

```java
double nan = 0.0 / 0.0;
nan == nan;                          // false
Double.valueOf(nan).equals(nan);     // true
Double.compare(0.0, -0.0);           // 1
Integer missing = null;
Integer r = flag ? missing : 0;      // NPE
Long s2 = 0L; for (int i = 0; i < 20_000_000; i++) s2 += i;   // vs long
```

```javascript
NaN == NaN: false · Double.isNaN: true · Double.valueOf(NaN).equals(NaN): true
0.0 == -0.0: true · Double.compare(0.0, -0.0): 1 · 1/-0.0 = -Infinity
1.0 / 0 = Infinity · 1 / 0 → ArithmeticException
0.1 + 0.2 == 0.3: false · Math.abs(diff) < 1e-9: true
flag ? (Integer) null : 0 → NPE (whole ternary becomes int)
sum 20M: long 1 ms vs Long 147 ms (a new Long per step)
127 == 127: true · 128 == 128: false
1M ints: int[] ≈ 4 MB · ArrayList<Integer> ≈ 19 MB
```

<callout icon="🎤" color="purple_bg">
<b>Interview answer</b> → Java has eight primitives that hold raw values and wrapper classes that are immutable objects, needed for generics and nullability. Autoboxing hides real costs: each boxed value is a separate heap object, so a list of a million Integers takes several times the memory of an int array and boxing in a loop allocates constantly. Wrappers must be compared with equals because only -128 to 127 are cached, and a mixed ternary can unbox null into an NPE.
</callout>

---

## 2.5 · BigDecimal & Numeric Precision

<callout icon="🚨" color="red_bg">
<b>Never use </b><b><code>float</code></b><b> / </b><b><code>double</code></b><b> for money</b> → <code>0.1 + 0.2 = 0.30000000000000004</code>
</callout>

<image source="notion-file-block://43235d09-e1ea-8179-90e9-eeb191a39a75/d4ece616-d3c9-4420-b803-c0cf39bb3184?space_id=87eebb4e-e9da-41ee-8abb-fc9e15040afc&name=d-point-one-binary.svg">
0.1 repeats forever in binary → cut at 52 bits → tiny error
</image>

### Key points

- BigDecimal = <b>whole number + scale</b> → <code>12345</code> + scale <code>2</code> = exactly <code>123.45</code>
- Create → <code>new BigDecimal("0.1")</code> ✅ · <code>BigDecimal.valueOf(0.1)</code> ✅ · <code>new BigDecimal(0.1)</code> ❌ (copies the double's error)
- <b>Immutable</b> → <code>total.add(price)</code> alone does nothing → <code>total = total.add(price)</code>
- Divide → <code>a.divide(b, 2, RoundingMode.HALF_EVEN)</code> (2 = digits after the point)

| Value → 2 decimals | <code>HALF_UP</code> | <code>HALF_EVEN</code> (banker's) |
| --- | --- | --- |
| 2.345 | 2.35 (half always up) | 2.34 (to even neighbour) |
| 2.355 | 2.36 | 2.36 |

### Overflow

- <code>int</code> wraps silently → <code>Integer.MAX_VALUE + 1</code> = <code>MIN_VALUE</code>
- Fix → <code>long</code> · <code>Math.addExact</code> (throws) · BigDecimal · payments → <code>long</code> in <b>paise / cents</b>

<callout icon="⚠️" color="yellow_bg">
<b>Gotchas</b>

- Plain <code>divide</code> on 100 / 3 → <code>ArithmeticException</code> ("non-terminating decimal expansion")
- <code>new BigDecimal("2.0").equals(new BigDecimal("2.00"))</code> → <b>false</b> (scale differs) → HashSet keeps both → compare with <code>compareTo() == 0</code>
</callout>

### 🔴 Deep dive · SDE-2

- 🏦 <b>Money in real systems</b> (payroll, payments: Rippling, Stripe, Visa) → store <b>minor units in a </b><b><code>long</code></b> (paise, cents) + a currency code; use <code>BigDecimal</code> only for rates, tax and FX maths
- ➗ <b>Splitting an amount never loses a paisa</b> → divide in minor units, then hand the remainder out one unit at a time
  - naive: round each third → 33.33 × 3 = 99.99 → 1 paisa vanishes
- 🗂️ <b>equals vs compareTo matters in collections</b> → <code>HashSet</code>/<code>HashMap</code> use <code>equals</code> (2.0 ≠ 2.00 → 2 entries) · <code>TreeSet</code>/<code>TreeMap</code> use <code>compareTo</code> (→ 1 entry) → normalise with <code>stripTrailingZeros()</code> or a fixed <code>setScale(2)</code> before using as keys
- 🔢 <b>Integer edge cases interviewers love</b>
  - <code>-7 % 2 = -1</code> (sign follows the dividend) → for array indexes / hashing use <code>Math.floorMod</code> → 1
  - <code>Math.abs(Integer.MIN_VALUE)</code> is still negative → classic bug in <code>Math.abs(hash) % n</code> → use <code>floorMod(hash, n)</code>
  - <code>Math.round(-2.5) = -2</code> (rounds half up toward +∞) · <code>Math.rint(2.5) = 2.0</code> (half-even)
  - <code>Math.addExact / multiplyExact</code> throw on overflow instead of wrapping

```java
long totalPaise = 10_000; int n = 3;
long base = totalPaise / n, rem = totalPaise % n;
for (int i = 0; i < n; i++) parts.add(base + (i < rem ? 1 : 0));
new BigDecimal("100.00").divide(BigDecimal.valueOf(3), 2, RoundingMode.HALF_EVEN).multiply(BigDecimal.valueOf(3));
Math.multiplyExact(3_000_000_000L, 4_000_000_000L);
```

```javascript
equals: false · compareTo: 0 · HashSet size: 2 · TreeSet size: 1
stripTrailingZeros: 2 · scale 2 → 0
new BigDecimal(0.1) = 0.1000000000000000055511151231257827021181583404541015625
split 10000 paise in 3: [3334, 3333, 3333] sum 10000
naive 100/3 rounded ×3 = 99.99 (1 paisa lost)
multiplyExact → long overflow
Integer.MAX_VALUE * 2 = -2
-7 / 2 = -3 · -7 % 2 = -1 · floorDiv = -4 · floorMod = 1
Math.abs(Integer.MIN_VALUE) = -2147483648
Math.round(-2.5) = -2 · Math.round(2.5) = 3 · Math.rint(2.5) = 2.0
```

<callout icon="🎤" color="purple_bg">
<b>Interview answer</b> → binary floating point can't represent most decimals exactly, so money never goes in a double. I store amounts as a long in minor units with a currency, and use BigDecimal built from strings with an explicit RoundingMode for rates and tax. When splitting, I divide in minor units and distribute the remainder so the parts always add up. And I remember BigDecimal's equals includes scale, so in hash-based collections I normalise or compare with compareTo.
</callout>

---

## 3 · Type Casting

<callout icon="💡" color="blue_bg">
<b>TL;DR</b> → small → big is <b>automatic</b> (widening) · big → small needs a <b>cast</b> and can lose data (narrowing) · casting <b>truncates</b>, never rounds
</callout>

<image source="notion-file-block://43235d09-e1ea-812f-9271-c8dea6ca6d90/7483bf27-c7b5-494b-b60b-4a3a57ea7428?space_id=87eebb4e-e9da-41ee-8abb-fc9e15040afc&name=d-widening-chain.svg">
Widening = automatic · dashed long → float may lose digits
</image>

<image source="notion-file-block://43235d09-e1ea-81ae-8d44-cf80d6f0bba5/2c8ab0b4-b81d-4bfd-8ceb-f07d6906d84d?space_id=87eebb4e-e9da-41ee-8abb-fc9e15040afc&name=d-narrowing-int-to-byte.svg">
Narrowing keeps only the last byte → (byte) 200 = −56
</image>

### Key points

| Cast | Result | Why |
| --- | --- | --- |
| <code>(int) 9.99</code> | <code>9</code> | truncates (use <code>Math.round()</code> to round) |
| <code>(int) -7.8</code> | <code>-7</code> | truncates toward zero |
| <code>(byte) 200</code> | <code>-56</code> | keeps last byte <code>11001000</code> |
| <code>(byte) 130</code> | <code>-126</code> | <code>10000010</code> = −128 + 2 |
| <code>long 123456789 → float</code> | <code>123456792</code> | float keeps \~7 digits (precision, not range) |

- <code>byte</code>, <code>short</code>, <code>char</code> become <b><code>int</code></b> in maths → <code>s = s * 2</code> ❌ · <code>s *= 2</code> ✅ (compound assignment casts back)
- <code>char c = 'A'; c + 1</code> → <code>66</code> (int) · <code>5 / 2</code> → <code>2</code> · <code>5 / 2.0</code> → <code>2.5</code>
- <b>Maths first, assignment after</b> → the left side's type never changes the calculation → <code>double d = 7 / 2</code> → <code>3.0</code> (int division already dropped the .5) · <code>long l = Integer.MAX_VALUE + 1</code> → overflows as int first → fix: <code>7 / 2.0</code>, <code>(double) 7 / 2</code>, <code>MAX_VALUE + 1L</code>
- Upcast automatic (<code>Object o = "hi"</code>) · downcast needs a cast → checked at <b>runtime</b>

<callout icon="⚠️" color="yellow_bg">
<b>Gotchas</b>

- <code>Object o = "hi"; Integer i = (Integer) o;</code> → compiles, then <b>ClassCastException</b> at runtime
- Safe → <code>if (o instanceof Integer i) { … }</code> (Java 16+)
</callout>

### 🔴 Deep dive · SDE-2

- 🧯 <b>double → int never throws</b> → it <b>saturates</b>: <code>(int) 1e20</code> = <code>Integer.MAX_VALUE</code>, <code>(long) 1e20</code> = <code>Long.MAX_VALUE</code>, <code>(int) NaN</code> = <code>0</code> → validate before casting external numbers
- 🔁 <b>Narrowing between integers keeps the low bits</b> (no saturation) → <code>(byte) 200 = -56</code> · <code>(int) 3_000_000_000L</code> → negative → use <code>Math.toIntExact</code> to throw instead
- 🫥 <b>Compound assignment casts silently</b> → <code>short s = 10; s += 5.7</code> compiles and gives 15 → same rule as <code>(short)(s + 5.7)</code>
- 🧬 <b>Generics casts are erased</b> → <code>(List&lt;String&gt;) obj</code> is unchecked; the <code>ClassCastException</code> appears later, where an element is read (heap pollution)

```java
(int) Double.NaN;        // 0
(int) 1e20;              // 2147483647
(long) 1e20;             // 9223372036854775807
short s = 10; s += 5.7;  // 15
Math.toIntExact(3_000_000_000L);   // ArithmeticException: integer overflow
```

```javascript
(int) NaN = 0 · (int) 1e20 = 2147483647 · (long) 1e20 = 9223372036854775807
short s = 10; s += 5.7 → 15 (hidden cast)
```

<callout icon="🎤" color="purple_bg">
<b>Interview answer</b> → widening conversions are implicit and safe except long to float or double, which can lose precision. Narrowing needs an explicit cast: between integers it keeps the low bits, and from floating point it truncates toward zero and saturates at the target's limits, with NaN becoming zero. Compound assignments hide a cast, and for values from outside I use Math.toIntExact or validation so overflow fails loudly. Reference downcasts are checked at run time, so I prefer pattern-matching instanceof.
</callout>

---

## 4 · Operators & Control Flow

<callout icon="💡" color="blue_bg">
<b>TL;DR</b> → <code>i++</code> hands out the <b>old</b> value, <code>++i</code> the <b>new</b> one · <code>&&</code> / <code>||</code> stop early · old <code>switch</code> falls through until <code>break</code>
</callout>

<image source="notion-file-block://43235d09-e1ea-81f8-afcb-ecaf1db60e38/eae07cf8-f102-4bbc-834c-f5104e5e4912?space_id=87eebb4e-e9da-41ee-8abb-fc9e15040afc&name=d-post-vs-pre.svg">
i++ → old value · ++i → new value
</image>

- Trace left → right, update <code>i</code> after each → <code>int i = 5; x = i++ + ++i</code> → <code>x = 12</code>, <code>i = 7</code>
- <code>j = j++</code> → <code>j</code> is <b>unchanged</b> → <code>j++</code> hands out the old value, then the assignment writes it back over the increment

| Operator | Stops early when | Example |
| --- | --- | --- |
| <code>&&</code> | left is <b>false</b> | <code>s != null && s.length() > 0</code> ✅ |
| <code>\|\|</code> | left is <b>true</b> | <code>cache.has(k) \|\| loadFromDb(k)</code> |
| <code>&</code> / <code>\|</code> | <b>never</b> | <code>s != null & s.length() > 0</code> 💥 NPE |

### Switch

<image source="notion-file-block://43235d09-e1ea-8138-8cc3-dc8fcf1f2289/b016654c-6916-47c4-a642-77aefc20bc4c?space_id=87eebb4e-e9da-41ee-8abb-fc9e15040afc&name=d-switch-fallthrough.svg">
Old switch falls through · arrow switch runs only its own case
</image>

- A <code>case</code> is an <b>entry point</b>, not a wall → runs <b>down</b> until <code>break</code> or the end → no breaks + <code>x = 2</code> → <code>"BC"</code>
- Fall-through stops at the <b>first</b> <code>break</code> → <code>1: A · 3: C · 4: D; break · default: Z</code> with <code>x = 3</code> → <code>"CD"</code> (default never runs) · <code>default</code> written first still falls into the case below it

```java
// ✅ Modern (Java 14+) — no fall-through, returns a value
String label = switch (x) {
    case 1 -> "A";
    case 3, 4 -> "C or D";
    case 5 -> { log("five"); yield "E"; }   // multi-line → yield
    default -> "Unknown";                    // must be exhaustive
};

// Old style → break in EVERY case + a default
switch (x) {
    case 1: print("A"); break;
    default: print("?");
}
```

- Switch works on <code>byte</code>, <code>short</code>, <code>char</code>, <code>int</code> (+ wrappers), <code>String</code>, enum → <b>not</b> <code>long</code>, <code>float</code>, <code>double</code>, <code>boolean</code>

### Loops

<image source="notion-file-block://43235d09-e1ea-8170-aedd-c6e2e1201daf/dc8a56b4-d3ff-4ff3-862b-f7582caf01d3?space_id=87eebb4e-e9da-41ee-8abb-fc9e15040afc&name=d-labelled-break.svg">
break → inner loop only · break outer → both loops
</image>

- <code>do-while</code> always runs <b>at least once</b> · <code>continue outer;</code> → jump to the next <code>i</code>

### 🔴 Deep dive · SDE-2

- 🧮 <b>Bitwise operators</b> (show up in DSA, hashing, flags, permissions)
  - <code>&amp;</code> AND · <code>|</code> OR · <code>^</code> XOR · <code>~</code> NOT (<code>~x = -x - 1</code>)
  - <code>&lt;&lt;</code> shift left (× 2) · <code>&gt;&gt;</code> arithmetic right (keeps the sign) · <code>&gt;&gt;&gt;</code> logical right (fills with 0)
  - shift distance is taken <b>mod 32</b> for <code>int</code> (mod 64 for <code>long</code>) → <code>1 &lt;&lt; 32 == 1</code>
- 🧠 <b>Bit tricks worth knowing</b> → power of two: <code>(x &amp; (x - 1)) == 0</code> · lowest set bit: <code>x &amp; -x</code> · count bits: <code>Integer.bitCount</code> · <code>HashMap</code> uses <code>hash &amp; (n - 1)</code> instead of <code>%</code> because n is a power of two
- 🐛 <b>Midpoint overflow</b> (the binary-search bug that sat in the JDK for years) → <code>(lo + hi) / 2</code> overflows for large indexes → use <code>lo + (hi - lo) / 2</code> or <code>(lo + hi) &gt;&gt;&gt; 1</code>
- 📐 <b>Precedence</b> → arithmetic > shifts > comparison > <code>&amp;</code> > <code>^</code> > <code>|</code> > <code>&amp;&amp;</code> > <code>||</code> > ternary > assignment → <code>&amp;&amp;</code> binds tighter than <code>||</code>; when unsure, add brackets
- 🔀 <b>Switch on a String</b> compiles to a <code>switch</code> on <code>hashCode()</code> followed by <code>equals()</code> → a <code>null</code> String throws NPE (unless you write <code>case null</code> in Java 21 pattern switch)

```java
12 & 10;  12 | 10;  12 ^ 10;  ~12;
-16 >> 2;  -16 >>> 28;  1 << 31;  1 << 32;
int lo = 2_000_000_000, hi = 2_100_000_000;
(lo + hi) / 2;   lo + (hi - lo) / 2;   (lo + hi) >>> 1;
```

```javascript
12 & 10 = 8 · 12 | 10 = 14 · 12 ^ 10 = 6 · ~12 = -13
-16 >> 2 = -4 · -16 >>> 28 = 15 · 1 << 31 = -2147483648 · 1 << 32 = 1
isPowerOfTwo(64): true · lowest set bit of 12: 4 · bitCount(255): 8
XOR swap → a=9, b=5
(lo+hi)/2 = -97483648 · lo+(hi-lo)/2 = 2050000000 · (lo+hi)>>>1 = 2050000000
precedence: 1 + 2 * 3 << 1 = 14 · true || false && false = true
```

<callout icon="🎤" color="purple_bg">
<b>Interview answer</b> → postfix increment yields the old value and prefix the new one, and && and \|\| short-circuit, which I rely on for null checks. For bit work, >> keeps the sign while >>> shifts in zeros, and shift distances wrap modulo the type width. I compute midpoints as lo + (hi - lo) / 2 to avoid overflow, and I prefer arrow-style switch expressions since they can't fall through and must be exhaustive.
</callout>

---

## 5 · Methods

<callout icon="💡" color="blue_bg">
<b>TL;DR</b> → Java is <b>always pass-by-value</b> · primitives copy the <b>value</b> · objects copy the <b>arrow</b> → change through it = caller sees it · reassign it = caller doesn't
</callout>

<image source="notion-file-block://43235d09-e1ea-8149-b515-c70cf6939190/a8337f57-62c9-4445-8b49-c4f60a29d290?space_id=87eebb4e-e9da-41ee-8abb-fc9e15040afc&name=d-method-stack-frames.svg">
Every call gets its own frame · parameters are copies
</image>

<table header-row="true">
<colgroup>
<col width="143.99147033691406" />
<col />
<col />
</colgroup>
<tr>
<td>
Passed
</td>
<td>
What's copied
</td>
<td>
Caller affected?
</td>
</tr>
<tr>
<td>
Primitive
</td>
<td>
the <b>value</b>
</td>
<td>
❌ never (<code>bump(a)</code> → <code>a</code> unchanged)
</td>
</tr>
<tr>
<td>
Object
</td>
<td>
the <b>arrow</b>
</td>
<td>
✅ through it (<code>arr[0] = 0</code>) · ❌ reassign (<code>arr = new …</code>)
</td>
</tr>
<tr>
<td>
Wrapper / String
</td>
<td>
the arrow, but <b>immutable</b>
</td>
<td>
❌ behaves like a primitive
</td>
</tr>
</table>

### Change it vs replace it

<columns>
<column>
<b>✅ Change through the arrow</b>

```java
void reset(int[] arr) { arr[0] = 0; }
int[] a = {5, 6};
reset(a);   // a[0] → 0
```

<image source="notion-file-block://43235d09-e1ea-8106-b46c-f87115145e46/6a6d464f-9b30-454f-9c7b-02142b67956c?space_id=87eebb4e-e9da-41ee-8abb-fc9e15040afc&name=d-array-param-shared.svg">
arr\[0\] = 0 edits the shared array
</image>
</column>
<column>
<b>❌ Reassign the parameter</b>

```java
void replace(int[] arr) { arr = new int[]{9, 9}; }
int[] a = {5, 6};
replace(a); // a[0] → still 5
```

<image source="notion-file-block://43235d09-e1ea-812b-ab7e-cae54833a37f/c18a2451-3322-468e-a69c-24b60fa33488?space_id=87eebb4e-e9da-41ee-8abb-fc9e15040afc&name=d-array-param-reassign.svg">
arr = new … only moves the copy
</image>
</column>
</columns>

### Overloading

<image source="notion-file-block://43235d09-e1ea-8177-9d92-eaa1270a1c98/4717c643-7bff-492f-a7e7-6327d862b5e7?space_id=87eebb4e-e9da-41ee-8abb-fc9e15040afc&name=d-overload-priority.svg">
Compiler tries these in order, stops at the first that exists
</image>

| Overloads | <code>m(5)</code> calls | Why |
| --- | --- | --- |
| <code>m(long)</code>, <code>m(Integer)</code> | <code>m(long)</code> | widening beats boxing |
| <code>m(double)</code>, <code>m(Integer)</code> | <code>m(double)</code> | widening beats boxing |
| <code>m(Integer)</code>, <code>m(int...)</code> | <code>m(Integer)</code> | <code>int...</code> is really <code>int[]</code> → boxing beats varargs |

- Same name, different parameters · return type alone ❌ (not part of the signature → "already defined")
- Varargs <code>int... nums</code> → an array · only one · must be <b>last</b>
- <code>m('a')</code> → <code>m(int)</code> (char widens) · <code>m(null)</code> → primitives can't hold null → compiler picks the <b>most specific</b> class (<code>Integer</code> over <code>Object</code>) · two unrelated classes (<code>Integer</code>, <code>String</code>) → ambiguous → compile error

### 🔴 Deep dive · SDE-2

- ⚙️ <b>How a call is really made</b> → <code>javap -c</code> shows one of five bytecodes
  - <code>invokestatic</code> → static methods, target fixed at compile time
  - <code>invokespecial</code> → constructors, <code>private</code> and <code>super.</code> calls (no dynamic dispatch)
  - <code>invokevirtual</code> → normal instance methods → picked at run time from the object's class (vtable)
  - <code>invokeinterface</code> → calls through an interface type
  - <code>invokedynamic</code> → lambdas and string <code>+</code> (Java 9+), linked once at first call
- 🔑 <b>Overloading is decided by the compiler, overriding by the JVM</b> → overload choice uses the <b>static</b> (declared) types of arguments; override choice uses the <b>runtime</b> class of the receiver
- ⚡ <b>Why virtual calls are still fast</b> → the JIT sees that a call site only ever gets one class (monomorphic) and inlines it; 3+ classes (megamorphic) blocks inlining → why <code>final</code>/sealed hierarchies and small methods help hot code
- 🪶 <b>Lambdas capture</b> only <b>effectively final</b> locals → the value is copied into the lambda object, so allowing later changes would make the two copies disagree
- 🔁 <b>No tail-call optimisation</b> in Java → deep recursion (e.g. DFS on 100k nodes) hits <code>StackOverflowError</code> → convert to an explicit stack or raise <code>-Xss</code>

```java
static int twice(int x) { return x * 2; }
Shape sh = new Sq(3);
System.out.println(twice(2) + " " + sh.area() + " " + "a".concat("b"));
Runnable r = () -> counter++; r.run();
// javap -c D5
```

```javascript
15: invokestatic  #20      // Method twice:(I)I
19: invokeinterface #26    // InterfaceMethod D5$Shape.area:()D
28: invokevirtual #36      // Method java/lang/String.concat
31: invokedynamic #42      // InvokeDynamic makeConcatWithConstants
39: invokedynamic #52      // InvokeDynamic run:()Ljava/lang/Runnable;
 7: invokespecial #11      // Method D5$Sq."<init>":(D)V
```

<callout icon="🎤" color="purple_bg">
<b>Interview answer</b> → Java is always pass-by-value; for objects the value copied is the reference. Overloads are resolved at compile time from declared argument types, preferring exact match, then widening, then boxing, then varargs, while overrides are resolved at run time from the receiver's class through invokevirtual or invokeinterface. The JIT inlines call sites that only ever see one class, which is why small, final or sealed methods stay fast.
</callout>

---

## 5.5 · References, Pointers & Pass-by-Value

<callout icon="💡" color="blue_bg">
<b>TL;DR</b> → Java has <b>references</b> (arrows), not pointers · <code>x = y</code> copies the arrow · <b>dot</b> (<code>x.f = …</code>) changes the object · <b>no dot</b> (<code>x = …</code>) moves only that arrow
</callout>

<image source="notion-file-block://43235d09-e1ea-818a-b968-f9f6cf61fd5c/17ff9b3a-4a64-44d3-b486-e8d1606baba0?space_id=87eebb4e-e9da-41ee-8abb-fc9e15040afc&name=d-reference-aliasing.svg">
b.val = 5 → a sees it · b = new … → only b moves
</image>

### Linked lists

- <code>curr = curr.next</code> → moves your <b>finger</b> · <code>curr.next = x</code> → <b>rewires</b> the list
- <b>Golden rule</b> → before overwriting <code>.next</code>, make sure something still points to what it pointed to

<image source="notion-file-block://43235d09-e1ea-8142-9e0b-c30db2394706/e38687a4-cd6d-4d4e-90dd-4510285fea4b?space_id=87eebb4e-e9da-41ee-8abb-fc9e15040afc&name=d-linked-list-insert-order.svg">
Insert: grab the rest first, then hook in
</image>

- <b>Delete</b> → <code>head.next = head.next.next</code> → node 2 unreachable → GC collects it
- <code>while (curr != null)</code> → every node · <code>while (curr.next != null)</code> → stops <b>on</b> the last node

### The swap() trap

<image source="notion-file-block://43235d09-e1ea-819e-b452-ebdea1a589d6/bdc762ce-c62b-4265-b796-0670032002ad?space_id=87eebb4e-e9da-41ee-8abb-fc9e15040afc&name=d-swap-trap.svg">
swap's x and y are copies → main's p and q never move
</image>

```java
void swap(ListNode x, ListNode y) { ListNode t = x; x = y; y = t; }               // ❌ copies cross
void swapVals(ListNode x, ListNode y) { int t = x.val; x.val = y.val; y.val = t; } // ✅ dot
```

<callout icon="✏️" color="gray_bg">
Stop pointer bugs → draw 3 boxes + arrows, redraw after <b>every</b> line, before you hit Run
</callout>

### 🔴 Deep dive · SDE-2

- 📄 <b>Shallow vs deep copy</b> → copying an object (<code>clone()</code>, copy constructor, <code>Arrays.copyOf</code>) copies its fields; fields that are references still point at the <b>same</b> inner objects
  - <code>int[]</code> copy → independent (values) · <code>int[][]</code> clone → rows are shared · object with a list field → list shared
  - deep copy = copy every mutable thing reachable → or avoid it by making those things immutable
- 🚫 <b>Why </b><b><code>clone()</code></b><b> is avoided</b> → <code>Cloneable</code> has no method, <code>super.clone()</code> is shallow and skips constructors, checked exception → prefer copy constructors / static factories (<code>List.copyOf</code>)
- 🧹 <b>References and GC</b> → unlinking a node makes it unreachable → collected; a forgotten reference (static list, cache) keeps it alive → that's a Java memory leak (#96)

```java
Box b2 = b1.clone(); b2.data[0] = 99;          // data is an int[] field
int[] copy = Arrays.copyOf(src, 3); copy[0] = 9;
int[][] g2 = grid.clone(); g2[0][0] = 7;
```

```javascript
shallow clone shares the array: b1.data[0] = 99
Arrays.copyOf on int[] → independent: src[0] = 1
clone of 2D array is shallow: grid[0][0] = 7
```

<callout icon="🎤" color="purple_bg">
<b>Interview answer</b> → Java variables of object type hold references, and assignment or parameter passing copies the reference, never the object. So mutating through any alias is visible everywhere, while reassigning a variable only changes that variable. Copies are shallow by default, so nested mutable objects stay shared; I use copy constructors or immutable types rather than clone.
</callout>

---

## 6 · Strings

<callout icon="💡" color="blue_bg">
<b>TL;DR</b> → Strings are <b>immutable</b> · literals are shared from the <b>String pool</b> · compare with <code>.equals()</code>, never <code>==</code>
</callout>

<image source="notion-file-block://43235d09-e1ea-811f-a283-e2fea3394497/ea1b995c-a7d1-4f62-a7a9-b99c3c7dd69a?space_id=87eebb4e-e9da-41ee-8abb-fc9e15040afc&name=d-string-pool.svg">
Literals share one pooled object · new String always makes a fresh one
</image>

<image source="notion-file-block://43235d09-e1ea-8127-bbe5-d2589325f690/0cc77760-9fb8-4469-b391-82d8ee96e373?space_id=87eebb4e-e9da-41ee-8abb-fc9e15040afc&name=d-string-immutability.svg">
concat / trim / toUpperCase return a NEW String → store it: s = s.trim()
</image>

### Key points

| Expression | Result | Why |
| --- | --- | --- |
| <code>"hi" == "hi"</code> | ✅ true | same pooled literal |
| <code>"a" + "b" == "ab"</code> | ✅ true | joined at <b>compile time</b> |
| <code>x + "b" == "ab"</code> (<code>x = "a"</code>) | ❌ false | joined at <b>runtime</b> → new object |
| <code>a + "b" == "ab"</code> (<code>final String a = "a"</code>) | ✅ true | <code>final</code>  • literal = compile-time constant → joined at compile time |
| <code>new String("hi") == "hi"</code> | ❌ false | <code>new</code> always makes a heap copy |
| <code>new String("abc")</code> objects | 2 (or 1 if pooled) | pool literal + heap copy |

- Why immutable → safe pool sharing · thread-safe · cached <code>hashCode</code> · security (paths can't change after checks)
- Great HashMap keys → the hash can never change after insert
- <code>intern()</code> → returns the pooled copy · null-safe compare → <code>"hi".equals(s)</code> / <code>Objects.equals(a, b)</code>

### 🔴 Deep dive · SDE-2

- 🧮 <b>hashCode</b> = <code>s[0]·31^(n-1) + … + s[n-1]</code>, computed once and cached in the String → 31 is an odd prime and <code>31 * h == (h &lt;&lt; 5) - h</code> (cheap)
  - collisions are easy: <code>"Aa"</code> and <code>"BB"</code> both hash to 2112 → why HashMap also calls <code>equals</code>, and why Java 8 turns long buckets into trees
- 📦 <b>Compact strings (Java 9+)</b> → a String stores a <code>byte[]</code> + a coder flag → Latin-1 text uses 1 byte per char instead of 2 → big memory win
- 😀 <b>length() counts UTF-16 units, not characters</b> → an emoji is 2 <code>char</code>s (a surrogate pair) → use <code>codePointCount</code> / <code>codePoints()</code> for user-facing lengths
- ✂️ <b>substring copies</b> (since 7u6) → no more leak of the huge parent string
- 🔗 <b>String </b><b><code>+</code></b> compiles to <code>invokedynamic</code> (<code>StringConcatFactory</code>) → one-line concatenation is efficient; loops still need StringBuilder
- ⚠️ <b>API traps</b> → <code>split</code> takes a <b>regex</b> (<code>"."</code> matches everything) and drops trailing empty strings unless the limit is <code>-1</code> · <code>trim</code> only removes ASCII ≤ space, <code>strip</code> is Unicode-aware · <code>isBlank</code> vs <code>isEmpty</code>
- 🧵 <b>Text blocks</b> (<code>"""</code>, Java 15) → multi-line JSON/SQL with the common indent stripped

```java
"Aa".hashCode(); "BB".hashCode();
"hi😀".length(); "hi😀".codePointCount(0, 4);
"a,b,,".split(",");  "a,b,,".split(",", -1);
"a.b".split(".").length;  "a.b".split("\\.").length;
```

```javascript
"Aa".hashCode() = 2112 · "BB".hashCode() = 2112 → same hash, different strings
"abc".hashCode() = 96354 = 97*31² + 98*31 + 99 = 96354
"hi😀".length() = 4 · codePointCount = 3 · charAt(2) is a surrogate: true
runtime concat == literal: false · after intern: true
strip vs trim: [x] vs [ x ]
isBlank("  "): true · isEmpty("  "): false
split trailing empties: [a, b] vs limit -1: [a, b, , ]
split on "." (regex!): 0 parts · escaped \\.: 2
```

<callout icon="🎤" color="purple_bg">
<b>Interview answer</b> → Strings are immutable, which makes them safe to share through the pool, thread-safe, and good hash keys since the hash is computed once and cached. Since Java 9 they're stored as a byte array with a Latin-1 or UTF-16 coder, and plus-concatenation uses invokedynamic. I compare with equals, remember length counts UTF-16 units so emojis count as two, and watch that split takes a regex and drops trailing empty strings.
</callout>

---

## 7 · StringBuilder vs StringBuffer

<callout icon="💡" color="blue_bg">
<b>TL;DR</b> → building text in a loop → <b>StringBuilder</b> · <code>s += x</code> in a loop is O(n²)
</callout>

<image source="notion-file-block://43235d09-e1ea-8109-a8e3-ce43244c9441/3384ac4b-88cd-4e66-bedc-491545f66aad?space_id=87eebb4e-e9da-41ee-8abb-fc9e15040afc&name=d-string-concat-vs-builder.svg">
String copies everything each round · StringBuilder writes into one buffer
</image>

|  | String | StringBuilder | StringBuffer |
| --- | --- | --- | --- |
| Mutable | ❌ | ✅ | ✅ |
| Thread-safe | ✅ (immutable) | ❌ | ✅ (<code>synchronized</code>) |
| Speed | slow in loops | <b>fastest</b> | slower (locks) |
| Use when | fixed text | <b>default</b> | one builder shared by threads (rare) |

- One-line <code>a + b + c</code> is fine → compiler optimizes it
- Reverse a String → <code>new StringBuilder(s).reverse().toString()</code>
- Handy → <code>append</code>, <code>insert(i, x)</code>, <code>reverse()</code>, <code>deleteCharAt(i)</code>, <code>setCharAt(i, c)</code>

<callout icon="⚠️" color="yellow_bg">
<b>Gotcha</b> → StringBuilder doesn't override <code>equals</code> → compares <b>arrows</b> → two builders with <code>"ab"</code> → false → use <code>sb1.toString().equals(sb2.toString())</code>
</callout>

### 🔴 Deep dive · SDE-2

- 📏 <b>Growth</b> → default capacity 16; when full it allocates <code>old × 2 + 2</code> and copies → appends are amortised O(1) → presize (<code>new StringBuilder(expected)</code>) when you know the size
- 🐢 <b><code>s += x</code></b><b> in a loop is O(n²)</b> → each step copies the whole string so far → measured 71 ms vs 1 ms for 20,000 appends
- 🧵 <b>StringBuilder is not thread-safe</b> → two threads appending lose characters (and can throw); <code>StringBuffer</code> locks every call → but sharing one builder across threads is a design smell; give each thread its own and join at the end
- 🧠 <b>Why StringBuffer is rarely slow in practice</b> → the JIT removes locks on objects that never escape a thread (lock elision) → still prefer StringBuilder; it states intent

```java
StringBuilder sb = new StringBuilder();          // watch capacity() while appending
String s = ""; for (...) s += "x";               // 20,000 times
StringBuilder b = new StringBuilder(20_000); for (...) b.append("x");
// 2 threads × 1,000,000 appends into one StringBuilder and one StringBuffer
```

```javascript
capacity growth: 16 34 70 142  (new = old × 2 + 2)
20,000 appends: String += 71 ms · StringBuilder 1 ms
2 threads × 1,000,000 appends: StringBuilder length 1996139, exceptions 0 · StringBuffer 2000000   ← varies per run
```

<callout icon="🎤" color="purple_bg">
<b>Interview answer</b> → String is immutable, so concatenating in a loop copies the whole string each time and becomes quadratic. StringBuilder keeps one growable buffer, doubling it when full, so appends are amortised constant time; I presize it when I know the length. StringBuffer is the synchronized version, but a builder shared between threads is usually a design problem, so StringBuilder is the default.
</callout>

---

## 8 · Arrays

<callout icon="💡" color="blue_bg">
<b>TL;DR</b> → fixed size, slots <b>side by side</b> on the heap → <code>arr[i]</code> is <b>O(1)</b> · 2D arrays are <b>arrays of arrays</b>
</callout>

<image source="notion-file-block://43235d09-e1ea-8179-9ea1-ff21a4f8e676/441e2cec-385c-47e2-a725-f7a0c32f6107?space_id=87eebb4e-e9da-41ee-8abb-fc9e15040afc&name=d-array-memory-layout.svg">
arr\[i\] = start + i × size → O(1) · object arrays hold arrows (default null)
</image>

<image source="notion-file-block://43235d09-e1ea-8110-91f6-f2013ac2223d/cc1b109f-c359-4304-b0f9-82f18c79c907?space_id=87eebb4e-e9da-41ee-8abb-fc9e15040afc&name=d-two-d-array.svg">
grid\[1\]\[2\] → follow outer slot 1, then index 2
</image>

### Key points

- Index <code>0</code> to <code>length − 1</code> → beyond → <code>ArrayIndexOutOfBoundsException</code>
- Size → array <code>arr.length</code> · String <code>s.length()</code> · List <code>list.size()</code>
- <code>new int[5][8]</code> → <code>grid.length</code> = <b>5</b> rows · <code>grid[0].length</code> = <b>8</b> cols
- Jagged → <code>new int[3][]</code> → rows are <code>null</code> until you create them (any length)

| Doing this | Gives | Use instead |
| --- | --- | --- |
| <code>println(arr)</code> | <code>[I@1b6d…</code> | <code>Arrays.toString()</code> / <code>deepToString()</code> |
| <code>a.equals(b)</code> | compares arrows | <code>Arrays.equals()</code> / <code>deepEquals()</code> |
| sort / fill / copy | — | <code>Arrays.sort</code>, <code>fill</code>, <code>copyOf</code>, <code>copyOfRange</code> |

<callout icon="⚠️" color="yellow_bg">
<b>Gotchas</b>

- <code>String[] names = new String[3]; names[0].length()</code> → <b>NPE</b> (all null)
- <code>Arrays.asList(...)</code> → <b>fixed size</b> → <code>set</code> ✅ · <code>add</code> / <code>remove</code> → <code>UnsupportedOperationException</code> → wrap: <code>new ArrayList<>(Arrays.asList(...))</code>
- <code>Arrays.asList(intArray)</code> → <code>List<int[]></code> of size <b>1</b> (primitives don't box)
</callout>

### 🔴 Deep dive · SDE-2

- 🧮 <b>Arrays.sort uses two algorithms</b>
  - primitives → <b>dual-pivot quicksort</b> (fast, not stable, stability doesn't matter for numbers) → worst case O(n²) is mitigated by switching strategies
  - objects → <b>TimSort</b> (merge-based, <b>stable</b>, O(n log n), very fast on partly sorted data) → sorting by age keeps equal-age people in their original order
- 🧱 <b>Arrays are covariant</b> → <code>String[]</code> is an <code>Object[]</code>, so wrong stores fail only at run time (<code>ArrayStoreException</code>) → generics are invariant precisely to catch this at compile time
- ⚡ <b>Cache locality</b> → a row of <code>int[][]</code> is contiguous; walking column by column jumps between rows → \~6× slower below → loop over the inner index last
- 🔎 <b>binarySearch</b> on a missing value returns <code>-(insertionPoint) - 1</code> → handy for "where would it go"
- 🔑 <b>Arrays as map keys</b> → <code>int[]</code> uses identity <code>equals/hashCode</code> → use <code>List&lt;Integer&gt;</code> or wrap the array, or compare with <code>Arrays.equals</code>

```java
Object[] objs = new String[2]; objs[0] = 1;
Arrays.sort(people, Comparator.comparingInt(P::age));
Arrays.binarySearch(new int[]{10, 20, 30, 40}, 25);
// sum a 4000×4000 int[][] row by row, then column by column
Integer[] boxed = {3, 1, 2}; List<Integer> view = Arrays.asList(boxed); boxed[0] = 99;
```

```javascript
Object[] objs = new String[2]; objs[0] = 1 → ArrayStoreException (arrays are covariant)
object sort is stable (TimSort): [a, d, b, c]
binarySearch 25 → -3 = -(insertion point 2) - 1
4000×4000 sum: row by row 26 ms · column by column 161 ms (cache misses)
Arrays.asList is a view: list.get(0) after changing the array = 99
```

<callout icon="🎤" color="purple_bg">
<b>Interview answer</b> → an array is a fixed-size contiguous block, so indexing is O(1) and iteration is cache-friendly; a 2D array is an array of row arrays. Arrays.sort uses dual-pivot quicksort for primitives and stable TimSort for objects. Arrays are covariant, so bad stores fail at run time with ArrayStoreException, unlike invariant generics, and arrays use identity equals, so I use Arrays.equals or lists when I need value semantics.
</callout>

---

## 9 · static & final

<callout icon="💡" color="blue_bg">
<b>TL;DR</b> → class = <b>blueprint</b> (loaded once), objects = <b>houses</b> · <code>static</code> lives on the blueprint (one copy) · instance members live in each house · <code>final</code> locks the <b>arrow</b>, not the object
</callout>

### static

<image source="notion-file-block://43235d09-e1ea-812b-88d2-f0fd1f5d4cda/de401084-b58a-49b5-ad82-f44c97bbcb36?space_id=87eebb4e-e9da-41ee-8abb-fc9e15040afc&name=d-static-vs-instance.svg">
One shared static count · every object has its own name
</image>

<image source="notion-file-block://43235d09-e1ea-8183-8896-d53055006f62/5b379ce2-cf97-49bd-8d1b-8ae67d54040a?space_id=87eebb4e-e9da-41ee-8abb-fc9e15040afc&name=d-static-access-map.svg">
Instance → static ✅ always · static → instance ❌ unless you give it an object
</image>

| Kind | Example | Use for |
| --- | --- | --- |
| static field | <code>static int count;</code> | shared state / counters |
| <code>static final</code> | <code>static final int MAX = 100;</code> | constants |
| static method | <code>Math.max</code>, <code>Integer.parseInt</code>, <code>List.of</code> | utilities & factories |
| static block | <code>static { loadConfig(); }</code> | one-time setup on class load |
| static nested class | <code>static class Node { }</code> | helper class inside another |

- <b>#1 static mistake</b> → <code>bark();</code> in <code>main</code> → "non-static method cannot be referenced from a static context" → fix: <code>new Dog().bark()</code> or make it static
- Call via the <b>class name</b> → <code>Dog.count</code> (<code>d.count</code> compiles but misleads)
- Static <b>mutable</b> state is shared by every thread and test → bug source

### Hidden, not overridden

<image source="notion-file-block://43235d09-e1ea-8172-9b49-ebaf943219fb/8115fc54-dfcb-4afa-9947-1b9bd873851f?space_id=87eebb4e-e9da-41ee-8abb-fc9e15040afc&name=d-instance-vs-static-dispatch.svg">
Instance → follow the arrow to the real object · static → compiler uses the variable's type
</image>

- <code>Animal a = new Dog(); a.type();</code> → static → <code>"animal"</code> · instance → <code>"dog"</code> · <code>@Override</code> on static → compile error

### Order: static blocks vs constructors

<image source="notion-file-block://43235d09-e1ea-81bf-a904-da959e85096e/041cc48a-17ed-43de-8a7e-9187722da3e4?space_id=87eebb4e-e9da-41ee-8abb-fc9e15040afc&name=d-new-child-trace.svg">
Classes load once, parent first · objects build every new, parent part first
</image>

| Code | Prints |
| --- | --- |
| <code>new Child();</code> | <code>PCpc</code> |
| <code>new Child(); new Child();</code> | <code>PCpcpc</code> |
| <code>new Parent(); new Child();</code> | <code>PpCpc</code> |

- Every constructor's hidden first line = <code>super()</code>
- <code>static int c; int id; Counter() { c++; id = c; }</code> × 3 → <code>Counter.c = 3</code>, 3rd object's <code>id = 3</code>

### final

<image source="notion-file-block://43235d09-e1ea-8123-943f-e5f08c665073/697e40a4-e0a5-4a07-8714-cecb425a01e1?space_id=87eebb4e-e9da-41ee-8abb-fc9e15040afc&name=d-final-reference.svg">
final locks the arrow, not the object
</image>

| On a | <code>final</code> means |
| --- | --- |
| variable | assign once → reassign = <b>compile error</b> |
| method | no override |
| class | no extend (<code>String</code>, <code>Integer</code>) |
| <code>static final</code> | constant |

- Lock contents → <code>List.of()</code> / <code>List.copyOf()</code> (immutable) or <code>Collections.unmodifiableList()</code> (read-only <b>view</b>)

| <code>final</code> | <code>finally</code> | <code>finalize()</code> |
| --- | --- | --- |
| keyword → no reassign / override / extend | block after try/catch that <b>always runs</b> (skipped only on <code>System.exit()</code> / crash) | deprecated → use try-with-resources |

<callout icon="⚠️" color="yellow_bg">
<b>Gotcha</b> → <code>final List<String> l = List.of("a");</code> → <code>l = new ArrayList<>()</code> = <b>compile error</b> · <code>l.add("b")</code> = <b>runtime</b> <code>UnsupportedOperationException</code>
</callout>

### 🔴 Deep dive · SDE-2

- 🧊 <b>Immutable class recipe</b> (asked constantly) → <code>final</code> class · <code>private final</code> fields · no setters · <b>defensive copy</b> mutable inputs in the constructor (<code>List.copyOf</code>) · return unmodifiable views or copies from getters · "changes" return a new object → or just use a <code>record</code> with copied fields
- 🧵 <b>Why </b><b><code>final</code></b><b> fields matter for threads</b> → the Java Memory Model guarantees any thread that sees the object sees its final fields fully set, without locks (#64) → immutable objects are safely shareable
- 💥 <b>A static initialiser that throws</b> → first use: <code>ExceptionInInitializerError</code> → every later use: <code>NoClassDefFoundError</code> → the class is dead for the life of the JVM (classic confusing production error)
- 🧠 <b>Inner vs static nested class</b> → an inner (non-static) class that uses its outer object carries a hidden <code>this$0</code> reference → keeps the outer object alive (leak in callbacks, listeners) → default to <code>static</code> nested classes
- 🔒 <b>static + concurrency</b> → static mutable fields are shared by every thread and every test → guard them or avoid them; class initialisation itself is thread-safe (the holder-singleton idiom relies on it, #78)

```java
static class Bad { static int value = compute(); static int compute() { throw new IllegalStateException("config missing"); } }
final static class Money { private final long paise; private final List<String> tags;
    Money(long paise, List<String> tags) { this.paise = paise; this.tags = List.copyOf(tags); } ... }
int outerField = 1;
class Inner { int read() { return outerField; } }
```

```javascript
1st use → ExceptionInInitializerError, cause: config missing
2nd use → NoClassDefFoundError (class is now unusable)
defensive copy: caller's change not seen → [salary]
getter returns unmodifiable list → UnsupportedOperationException
plus returns a new object: 150, original still 100
inner class fields: [this$0] · static nested: 0
```

<callout icon="🎤" color="purple_bg">
<b>Interview answer</b> → static members belong to the class, initialised once when the class is first used, and shared by all instances and threads; final means assign once for variables, no overriding for methods and no subclassing for classes, but it freezes the reference, not the object. To make a truly immutable class I make it final with private final fields, defensively copy mutable inputs and outputs, and return new objects for changes; final fields also give safe publication across threads.
</callout>

---

</content>
</page>