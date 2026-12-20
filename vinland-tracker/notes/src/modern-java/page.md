<content>
<callout icon="⚡" color="gray_bg">
<b>Modern Java</b>: roadmap section 06 (#35–#40). Every topic goes easy → deep → 🟢 💡 <b>TL;DR</b> and 🧠 <b>Why it exists</b> → 🖼️ picture → 🟡 🔍 <b>How it works, step by step</b> + 🧪 <b>Step-throughs</b> (real Java 21) → ⚠️ <b>Gotchas</b> → 🔴 <b>Deep dive · SDE-2</b> (what FAANG / Rippling-level interviewers push on, verified) → 🎤 <b>Interview answer</b>
</callout>

<callout icon="🧪" color="blue_bg">
<b>How to use the step-throughs</b>: pick a program chip, then press Next (or the → key). The highlighted line is the one that just ran. On the right you see every variable: lambdas show which functional interface they are (Function, Predicate…), streams show whether they're still lazy or already used up, and collections are drawn from their real internals. An orange border means "changed on this step". Chips with ✕ are programs that don't compile, shown with the real javac error.
</callout>

<table-of-contents color="gray" />

---

## 35 · Lambdas & Functional Interfaces

<callout icon="💡" color="blue_bg">
<b>TL;DR</b>

- A <b>lambda</b> is a short way to write "an object with one method": <code>(params) -> body</code>
- It can only be used where a <b>functional interface</b> is expected: an interface with <b>exactly one abstract method</b> (default and static methods don't count). <code>@FunctionalInterface</code> makes javac check that.
- The big four in <code>java.util.function</code>: <b>Function</b> <code>T → R</code> (apply), <b>Predicate</b> <code>T → boolean</code> (test), <b>Supplier</b> <code>() → T</code> (get), <b>Consumer</b> <code>T → ()</code> (accept)
- A lambda can read local variables only if they're <b>effectively final</b> (never reassigned)
</callout>

### 🧠 Why it exists

- ❌ <b>Problem</b> → before Java 8, passing behaviour ("sort by name", "keep only evens") meant writing an anonymous class: 5 lines of ceremony around 1 line of logic
- 🔑 <b>Insight</b> → most of those interfaces have exactly one abstract method, so the compiler can infer everything except the parameters and the body
- ✅ <b>Lambda</b> → just <code>(params) -> body</code>; the <b>target type</b> (a functional interface) tells the compiler which method it implements
- 🚀 <b>What it unlocked</b> → the Streams API, <code>Comparator.comparing</code>, <code>CompletableFuture</code> chains, callbacks everywhere

<image source="notion-file-block://43535d09-e1ea-81e3-b23e-ffbba52f25d1/2543d1e1-f17f-4c65-82ee-5a95877aa989?space_id=87eebb4e-e9da-41ee-8abb-fc9e15040afc&name=d-lambdas.svg">
Anonymous class vs lambda (same object). The big four functional interfaces: Function, Predicate, Supplier, Consumer.
</image>

### 🔍 How it works, step by step

<b>1. Syntax</b>

```java
() -> "hi"                          // no params
s -> s.length()                     // one param: no brackets needed
(a, b) -> a + b                     // two params
(String a, String b) -> a.compareTo(b)   // explicit types (optional)
x -> { int y = x * 2; return y + 1; }    // block body: needs return
```

<b>2. Target typing</b>: a lambda has no type of its own. Java figures out which interface it is from where you put it.

```java
Predicate<String> p = s -> s.isEmpty();   // here it's a Predicate
Function<String, Boolean> f = s -> s.isEmpty();   // same text, now it's a Function
```

<b>3. The shapes you'll use most</b>

| Interface | Shape | Method | Example |
| --- | --- | --- | --- |
| <code>Function<T, R></code> | T → R | <code>apply</code> | <code>s -> s.length()</code> |
| <code>Predicate<T></code> | T → boolean | <code>test</code> | <code>n -> n % 2 == 0</code> |
| <code>Supplier<T></code> | () → T | <code>get</code> | <code>() -> new ArrayList<>()</code> |
| <code>Consumer<T></code> | T → () | <code>accept</code> | <code>s -> System.out.println(s)</code> |
| <code>BiFunction<T, U, R></code> | (T, U) → R | <code>apply</code> | <code>(s, k) -> s.repeat(k)</code> |
| <code>UnaryOperator<T></code> | T → T | <code>apply</code> | <code>s -> s.trim()</code> |
| <code>BinaryOperator<T></code> | (T, T) → T | <code>apply</code> | <code>(a, b) -> a + b</code> |
| <code>Runnable</code> | () → () | <code>run</code> | <code>() -> work()</code> |
| <code>Comparator<T></code> | (T, T) → int | <code>compare</code> | <code>(a, b) -> a.compareTo(b)</code> |

Primitive versions (<code>IntPredicate</code>, <code>IntUnaryOperator</code>, <code>ToIntFunction<T></code>, <code>IntBinaryOperator</code>…) work on raw <code>int</code> and avoid creating <code>Integer</code> objects.

<b>4. Composing</b>: <code>f.andThen(g)</code> = f first, then g · <code>f.compose(g)</code> = g first, then f · <code>p.and(q)</code>, <code>p.or(q)</code>, <code>p.negate()</code>

<b>5. Capturing variables</b>: a lambda gets a <b>copy</b> of local variables it uses. If Java let you change the original later, the copy and the original would disagree, so the variable must never change after it's set ("effectively final"). Fields and array contents <i>can</i> change. Only the local variable itself can't be reassigned.

<b>6. Laziness</b>: the body runs only when the method (<code>get</code>, <code>apply</code>…) is called. That's why <code>Supplier</code> is used for expensive defaults and log messages.

### 🧪 Step through it: 10 programs

Anonymous class vs lambda, the big four, Bi/Unary/BinaryOperator, composing, your own <code>@FunctionalInterface</code>, the two-abstract-methods compile error, the effectively-final compile error, primitive versions, Supplier laziness, and lambdas stored in a Map as a strategy table.

<embed source="notion-file-block://43535d09-e1ea-818e-b39b-c5ba12fa940b/52321250-18b4-4369-a7f2-c39ca3acc7a7?space_id=87eebb4e-e9da-41ee-8abb-fc9e15040afc&name=c35-lambdas-steppers.html">
#35 Lambdas & Functional Interfaces: 10 step-throughs
</embed>

<callout icon="⚠️" color="yellow_bg">
<b>Gotchas</b>

- <code>this</code> inside a lambda means the <b>enclosing</b> object; inside an anonymous class it means the anonymous object itself
- A lambda can't throw a <b>checked</b> exception unless the interface method declares it (<code>Function.apply</code> doesn't). Wrap it, or write your own functional interface.
- <code>count++</code> inside a lambda on a local <code>int</code> won't compile. Use an <code>int[] box = {0}</code>, an <code>AtomicInteger</code>, or better, a stream <code>count()</code>.
- Lambdas don't get their own scope for names: <code>int x = 1; Function<Integer,Integer> f = x -> x;</code> is a compile error (x already defined)
</callout>

### 🔴 Deep dive · SDE-2

- ⚙️ <b>How lambdas compile</b> → no <code>Outer$1.class</code>; the body becomes a private method, and an <code>invokedynamic</code> call site asks <code>LambdaMetafactory</code> to spin a hidden class on first use → non-capturing lambdas are cached singletons, capturing ones allocate per evaluation (verified in OOP #15)
- 🧱 <b>Checked exceptions</b> → <code>Function.apply</code> declares none → define your own <code>ThrowingFunction</code> and an adapter that wraps into an unchecked exception (keep the cause)
- 🧮 <b>Primitive specialisations</b> (<code>IntPredicate</code>, <code>ToIntFunction</code>, <code>IntStream</code>) avoid boxing in hot paths → e.g. <code>comparingInt</code> instead of <code>comparing</code> for int keys
- 🧠 <b>Lambdas are objects</b> → store them in maps as strategy tables (payment method → handler), return them from methods, compose them with <code>andThen</code>/<code>and</code>

```java
@FunctionalInterface interface ThrowingFunction<T, R> { R apply(T t) throws Exception;
    static <T, R> Function<T, R> unchecked(ThrowingFunction<T, R> f) {
        return t -> { try { return f.apply(t); } catch (Exception e) { throw new RuntimeException(e); } }; } }
Function<String, Integer> parse = ThrowingFunction.unchecked(s -> { if (s.isBlank()) throw new IOException("blank"); return s.length(); });
```

```javascript
ThrowingFunction adapter: 3
checked exception wrapped, cause = java.io.IOException: blank
```

<callout icon="🎤" color="purple_bg">
<b>Interview answer</b> → A lambda is an anonymous function that implements a functional interface, an interface with a single abstract method, so it can be passed around as data. The compiler infers which interface from the target type. The core interfaces in java.util.function are Function, Predicate, Supplier and Consumer, plus Bi-, Unary/BinaryOperator and primitive specializations that avoid boxing. Lambdas can capture only effectively final local variables, <code>this</code> refers to the enclosing instance, and under the hood they're compiled with invokedynamic rather than generating an anonymous class file.
</callout>

---

## 36 · Method References

<callout icon="💡" color="blue_bg">
<b>TL;DR</b>

- A method reference is a <b>shorter lambda</b> for when the lambda only calls one existing method: <code>s -> s.length()</code> → <code>String::length</code>
- 4 kinds: <b>static</b> <code>Integer::parseInt</code> · <b>bound instance</b> <code>greeting::concat</code> · <b>unbound instance</b> <code>String::toUpperCase</code> · <b>constructor</b> <code>ArrayList::new</code>
- The functional interface decides which overload / constructor is used
- Bound refs grab their object <b>when created</b>: later reassignment doesn't matter, and a null object throws NPE right away
</callout>

### 🧠 Why it exists

- 🔑 <b>Many lambdas only forward their arguments to one existing method</b> (<code>s -> s.length()</code>, <code>x -> System.out.println(x)</code>)
- ✅ <b>A method reference names that method instead</b> → less noise, and the intent ("call this method") is obvious
- 🧩 <b>The functional interface still decides the shape</b> → which overload or constructor is picked, and whether the first argument becomes the receiver (unbound) or the receiver was fixed up front (bound)

<image source="notion-file-block://43535d09-e1ea-819f-a596-fd825da489d6/15b1e917-66e7-4db5-82f8-05edb17a2639?space_id=87eebb4e-e9da-41ee-8abb-fc9e15040afc&name=d-method-refs.svg">
The 4 kinds of method reference and the lambda each one stands for.
</image>

### 🔍 How to read each kind

<b>1. Static</b>: <code>ClassName::staticMethod</code>. Arguments go straight in.

```java
Function<String, Integer> f = Integer::parseInt;   // s -> Integer.parseInt(s)
```

<b>2. Bound instance</b>: <code>object::method</code>. The object is already chosen; the arguments go to its method.

```java
String greeting = "Hello, ";
Function<String, String> hi = greeting::concat;    // x -> greeting.concat(x)
list.forEach(System.out::println);                 // x -> System.out.println(x)
```

<b>3. Unbound instance</b>: <code>ClassName::instanceMethod</code>. No object yet: the <b>first argument becomes the object</b>, the rest become parameters.

```java
Function<String, String> up = String::toUpperCase;           // s -> s.toUpperCase()
BiFunction<String, String, Boolean> sw = String::startsWith; // (s, p) -> s.startsWith(p)
list.sort(String::compareToIgnoreCase);                      // (a, b) -> a.compareToIgnoreCase(b)
```

<b>4. Constructor</b>: <code>ClassName::new</code> (or <code>Type[]::new</code> for arrays). The interface's shape picks the constructor.

```java
Supplier<List<String>> mk = ArrayList::new;          // () -> new ArrayList<>()
BiFunction<String, Integer, Emp> e = Emp::new;       // (n, a) -> new Emp(n, a)
String[] arr = list.toArray(String[]::new);          // n -> new String[n]
```

<b>Telling bound and unbound apart</b>: left of <code>::</code> is a <b>variable/expression</b> → bound. Left of <code>::</code> is a <b>class name</b> and the method isn't static → unbound.

### Lambda vs method reference

|  | Lambda | Method reference |
| --- | --- | --- |
| Can do extra work | ✓ any body | ✗ only forwards to one method |
| Captured local must be effectively final | yes | no: the object is captured once |
| Null receiver | NPE when <b>called</b> | NPE when <b>created</b> |
| Readability | better for small logic | better when it's just a call |

### 🧪 Step through it: 9 programs

Static, bound (including <code>System.out::println</code>), unbound (including as a Comparator), constructor refs picking different constructors, array constructors with <code>toArray</code>, all four kinds in one stream, the ambiguous <code>Integer::toString</code> compile error, the receiver captured once, and the null receiver failing immediately.

<embed source="notion-file-block://43535d09-e1ea-814b-9658-e9196c637083/b3036365-de7c-4817-b2ff-32e162c16687?space_id=87eebb4e-e9da-41ee-8abb-fc9e15040afc&name=c36-method-refs-steppers.html">
#36 Method References: 9 step-throughs
</embed>

<callout icon="⚠️" color="yellow_bg">
<b>Gotchas</b>

- <code>Integer::toString</code> as a <code>Function<Integer, String></code> is <b>ambiguous</b> (static <code>toString(int)</code> vs instance <code>toString()</code>). Use <code>String::valueOf</code> or a lambda.
- <code>this::method</code> and <code>super::method</code> are bound references too
- Overloaded methods are resolved by the target interface's parameter types. If the result is confusing, write the lambda.
</callout>

### 🔴 Deep dive · SDE-2

- ⚙️ <b>Same machinery as lambdas</b> → compiled to <code>invokedynamic</code>; a method reference doesn't need a synthetic body method, it points straight at the target
- 📌 <b>Bound receivers are evaluated once</b> → <code>getService()::handle</code> calls <code>getService()</code> when the reference is created, not on each call (and fails right then if it returns null) → different from <code>x -> getService().handle(x)</code>
- 💧 <b><code>this::method</code></b><b> captures </b><b><code>this</code></b> → registering it as a long-lived listener keeps the whole object alive (same leak as inner classes)
- 🧮 <b>Boxing in comparators</b> → <code>comparing(Person::age)</code> boxes every age into an <code>Integer</code>; <code>comparingInt(Person::age)</code> doesn't

<callout icon="🎤" color="purple_bg">
<b>Interview answer</b> → A method reference is shorthand for a lambda that just calls an existing method. There are four kinds: static (<code>Class::staticMethod</code>), bound instance (<code>obj::method</code>, where the receiver is evaluated once when the reference is created), unbound instance (<code>Class::instanceMethod</code>, where the first argument becomes the receiver, e.g. <code>String::length</code>), and constructor references (<code>Class::new</code>, <code>Type[]::new</code>). The target functional interface determines which overload or constructor is chosen. Use one when it reads more clearly than the equivalent lambda.
</callout>

---

## 37 · Streams API

<callout icon="💡" color="blue_bg">
<b>TL;DR</b>

- A stream is a <b>pipeline</b> over data: <b>source</b> → zero or more <b>intermediate</b> ops → one <b>terminal</b> op
- Intermediate ops (<code>filter</code>, <code>map</code>, <code>flatMap</code>, <code>sorted</code>, <code>distinct</code>, <code>limit</code>, <code>peek</code>) are <b>lazy</b>: they only build the pipeline. Nothing runs until the terminal op (<code>collect</code>, <code>forEach</code>, <code>reduce</code>, <code>count</code>, <code>findFirst</code>, <code>anyMatch</code>…).
- Elements flow <b>one at a time</b> through the whole pipeline. Short-circuit ops stop early.
- A stream is <b>single-use</b> and doesn't change its source. <code>parallel()</code> splits work across cores and is only safe with no shared mutable state.
</callout>

### 🧠 Why it exists

- ❌ <b>Problem</b> → loops mix <b>what</b> you want (filter, transform, group) with <b>how</b> to iterate, temporary lists and counters
- 🔑 <b>Insight</b> → describe the pipeline declaratively and let the library run it → it can then be lazy, short-circuit, and split across cores
- 💤 <b>Lazy</b> → intermediate ops only build the pipeline; the terminal op pulls elements through → work is done only for elements actually needed
- ⬇️ <b>One element at a time</b> through every stage (fused) → no intermediate collections, and <code>findFirst</code>/<code>limit</code> can stop early
- 🧵 <b>Parallel</b> for free (in principle) → the same pipeline can be split by a <code>Spliterator</code> and run on the ForkJoin common pool

<image source="notion-file-block://43535d09-e1ea-81e2-af26-f984a1017e0f/3bc3c67d-6f71-4cef-b60b-410ada5ee4aa?space_id=87eebb4e-e9da-41ee-8abb-fc9e15040afc&name=d-streams.svg">
Pipeline: source → lazy intermediate ops → terminal. Elements flow one at a time. Short-circuit, single use, parallel.
</image>

### 🔍 How it works, step by step

<b>1. Build a source</b>: <code>list.stream()</code>, <code>Arrays.stream(arr)</code>, <code>Stream.of(a, b, c)</code>, <code>IntStream.range(0, n)</code>, <code>Stream.iterate(seed, f)</code>, <code>str.chars()</code>

<b>2. Chain intermediate ops</b> (each returns a new Stream, nothing runs yet)

| Op | Does | Note |
| --- | --- | --- |
| <code>filter(pred)</code> | keep matches |  |
| <code>map(fn)</code> | transform each | 1 in → 1 out |
| <code>flatMap(fn)</code> | each → a stream, then join | 1 in → 0..n out |
| <code>distinct()</code> | drop duplicates | uses equals/hashCode, stateful |
| <code>sorted()</code> / <code>sorted(cmp)</code> | sort | stateful: must see all elements first |
| <code>limit(n)</code> / <code>skip(n)</code> | first n / drop n | limit short-circuits |
| <code>takeWhile</code> / <code>dropWhile</code> | prefix while true | Java 9 |
| <code>peek(fn)</code> | look without changing | for debugging only |
| <code>mapToInt</code> / <code>boxed()</code> | object ↔ primitive stream | avoid boxing |

<b>3. One terminal op</b> starts the work and gives a result

| Op | Returns |
| --- | --- |
| <code>collect(Collectors…)</code> / <code>toList()</code> | a collection / map (#38) |
| <code>forEach(fn)</code> | nothing (side effect) |
| <code>reduce(identity, op)</code> / <code>reduce(op)</code> | one value / Optional |
| <code>count()</code>, <code>sum()</code>, <code>average()</code>, <code>max()</code>, <code>min()</code> | numbers / Optionals |
| <code>findFirst()</code>, <code>findAny()</code> | Optional, short-circuits |
| <code>anyMatch</code>, <code>allMatch</code>, <code>noneMatch</code> | boolean, short-circuits |

<b>4. Execution</b>: the terminal op pulls element 1 through every stage, then element 2, and so on ("vertical"). Stateful ops like <code>sorted</code> are the exception: they collect everything first, then pass it on.

<b>5. Parallel</b>: <code>.parallel()</code> splits the source into chunks processed on the common ForkJoinPool. It helps only for big, CPU-heavy, easily-split work (arrays, ranges). It hurts for small data, I/O, or <code>LinkedList</code> sources. Never mutate a shared list from inside a parallel stream; use <code>collect</code> instead.

### 🧪 Step through it: 12 programs

Loop vs stream, laziness (nothing prints before the terminal op, and the stream variable shows "used up" afterwards), one-element-at-a-time order, short-circuiting, reduce, single use, IntStream, flatMap, sorted/distinct/skip/limit, infinite streams with limit/takeWhile, <code>toList()</code> being unmodifiable, and parallel sums.

<embed source="notion-file-block://43535d09-e1ea-814f-9606-e58c2792cdc5/6a5883c9-8a38-474c-8e58-f46b65b3ad88?space_id=87eebb4e-e9da-41ee-8abb-fc9e15040afc&name=c37-streams-steppers.html">
#37 Streams API: 12 step-throughs
</embed>

<callout icon="⚠️" color="yellow_bg">
<b>Gotchas</b>

- No terminal op = nothing happens (a common "why didn't my peek print?" bug)
- Reusing a stream → <code>IllegalStateException: stream has already been operated upon or closed</code>
- <code>stream.toList()</code> (Java 16) is <b>unmodifiable</b>. <code>Collectors.toList()</code> happens to give an ArrayList, but the spec doesn't promise it.
- <code>forEach</code> with side effects into an outside list is a smell. In parallel it's a <b>race condition</b>.
- <code>Stream.iterate</code> / <code>generate</code> are infinite: always add <code>limit</code> or <code>takeWhile</code>
- Checked exceptions can't escape a lambda in <code>map</code>: wrap them
</callout>

### 🔴 Deep dive · SDE-2

- 🧵 <b>Parallel streams share one JVM-wide pool</b> → <code>ForkJoinPool.commonPool()</code> has <b>cores − 1</b> workers (1 on this 2-core box) plus the calling thread → one request doing blocking I/O in a parallel stream starves every other parallel stream and CompletableFuture in the app → never do I/O in parallel streams on a server
- 💥 <b>Shared mutable state breaks silently</b> → <code>parallel().forEach(list::add)</code> into an ArrayList gave the wrong size in 19 of 20 runs, with no exception → use <code>collect</code>/<code>toList()</code>, which merge per-thread results safely and even keep encounter order
- 📏 <b>When parallel helps</b> → large, CPU-bound, cheaply splittable sources (arrays, <code>IntStream.range</code>) with cheap merging → measured 16 → 8 ms for a 50M sum after warm-up; small data, <code>LinkedList</code>/<code>iterate</code> sources, <code>sorted</code>/<code>limit</code>/<code>findFirst</code> (order constraints) usually get slower
- 🔀 <b>findAny vs findFirst</b> → in parallel, <code>findFirst</code> must respect encounter order (more coordination); use <code>findAny</code> or <code>unordered()</code> when order doesn't matter
- 🆕 <b>Newer ops</b> → <code>mapMulti</code> (16) for cheap 1→n expansion without creating inner streams · <code>toList()</code> (16) unmodifiable · <code>takeWhile/dropWhile/iterate(seed, hasNext, next)</code> (9)

```java
ForkJoinPool.commonPool().getParallelism();
IntStream.range(0, 200_000).parallel().forEach(unsafe::add);     // ArrayList, 20 runs
IntStream.range(0, 10_000).parallel().boxed().toList();
LongStream.rangeClosed(1, 50_000_000).sum();   // vs .parallel().sum(), after warm-up
nested.stream().<Integer>mapMulti((l, sink) -> l.forEach(sink)).toList();
```

```javascript
common pool parallelism = 1 (cores - 1), cores = 2
parallel forEach into an ArrayList, 20 runs of 200,000: wrong size in 19 runs, exceptions in 0
parallel ... .toList(): size 10000, still in encounter order: [0, 1, 2, 3, 4]
parallel work runs on: [ForkJoinPool.commonPool-worker-N, main]
sum 1..50M: sequential 16 ms, parallel 8 ms (2 cores)
mapMulti (Java 16) flatten: [1, 2, 3]
```

<callout icon="🎤" color="purple_bg">
<b>Interview answer</b> → A stream is a lazy, single-use pipeline: a source, zero or more intermediate operations that each return a new stream, and one terminal operation that triggers execution and produces a result. Intermediate ops are lazy and fused, so elements are processed one at a time through the whole pipeline, which enables short-circuiting with findFirst, anyMatch and limit. Stateful ops like sorted and distinct must buffer. Streams don't modify their source and can't be reused. Primitive streams avoid boxing. Parallel streams use the common ForkJoinPool and pay off only for large, CPU-bound, easily splittable data with no shared mutable state.
</callout>

---

## 38 · Collectors

<callout icon="💡" color="blue_bg">
<b>TL;DR</b>

- <code>collect(Collector)</code> is the terminal op that turns a stream into a <b>container or summary</b>
- <code>groupingBy(key)</code> → <code>Map<K, List<T>></code> (like SQL GROUP BY). Add a <b>downstream</b> collector to change what's in each bucket: <code>counting()</code>, <code>summingInt()</code>, <code>mapping()</code>, <code>toSet()</code>…
- <code>partitioningBy(pred)</code> → <code>Map<Boolean, List<T>></code> with <b>both</b> keys always present
- <code>toMap(keyFn, valueFn)</code> → throws <code>IllegalStateException</code> on a <b>duplicate key</b> unless you pass a merge function
- Word count: <code>groupingBy(Function.identity(), counting())</code>
</callout>

### 🧠 Why it exists

- 🔑 <b>A terminal op needs a recipe for building the result</b> → a <code>Collector</code> bundles it: create a container, add one element, merge two partial containers (for parallel), finish
- 🧱 <b>Composable</b> → <code>groupingBy</code> takes a <b>downstream</b> collector for each group (count, sum, map, set), so SQL-style GROUP BY queries become one expression
- ⚠️ <b>Explicit choices</b> → <code>toMap</code> makes you decide what a duplicate key means (merge function) instead of silently overwriting

<image source="notion-file-block://43535d09-e1ea-810e-8de9-e8fdaca79ef1/d2625a24-32b3-421e-8b8f-d858e8ea455d?space_id=87eebb4e-e9da-41ee-8abb-fc9e15040afc&name=d-collectors.svg">
The same list of employees collected three ways: groupingBy, partitioningBy, toMap.
</image>

### 🔍 The collectors you need

<b>1. Basic containers</b>

```java
.collect(Collectors.toList())            // ArrayList in practice
.collect(Collectors.toSet())             // HashSet: no duplicates, no order
.collect(Collectors.toCollection(TreeSet::new))   // pick the exact type
.collect(Collectors.joining(", ", "[", "]"))      // one String
.toList()                                // Java 16+: unmodifiable list
```

<b>2. groupingBy</b>: 1, 2 or 3 arguments

```java
groupingBy(Emp::dept)                                  // Map<String, List<Emp>>
groupingBy(Emp::dept, counting())                      // Map<String, Long>
groupingBy(Emp::dept, summingInt(Emp::salary))         // Map<String, Integer>
groupingBy(Emp::dept, mapping(Emp::name, toList()))    // Map<String, List<String>>
groupingBy(Emp::dept, TreeMap::new, counting())        // sorted keys
```

The default map is a HashMap (no order). The middle argument picks the map type.

<b>3. partitioningBy</b>: like groupingBy with a boolean key, but <code>true</code> and <code>false</code> <b>always</b> exist. It accepts the same downstream collectors.

<b>4. toMap</b>

```java
toMap(Emp::name, Emp::salary)                          // crash on duplicate name
toMap(Emp::dept, Emp::salary, Integer::sum)            // merge: add salaries
toMap(k, v, (a, b) -> a, LinkedHashMap::new)           // keep first, keep order
```

<b>5. Numbers</b>: <code>counting()</code>, <code>summingInt</code>, <code>averagingInt</code>, <code>minBy(cmp)</code> / <code>maxBy(cmp)</code> (return Optional), <code>summarizingInt</code> (count, sum, min, max, average in one pass)

<b>6. Finishing touch</b>: <code>collectingAndThen(toList(), Collections::unmodifiableList)</code>

### groupingBy vs partitioningBy vs toMap

|  | groupingBy | partitioningBy | toMap |
| --- | --- | --- | --- |
| Key | anything | <code>Boolean</code> only | anything |
| Value | List (or downstream) | List (or downstream) | your value function |
| Duplicate keys | grouped together | grouped together | 💥 unless merge fn |
| Missing keys | absent | both always present | absent |

### 🧪 Step through it: 10 programs

toList/toSet/joining, groupingBy by length and first letter, groupingBy with counting/summingInt/mapping into a TreeMap, word frequency, partitioningBy (including the always-present empty bucket), toMap, the duplicate-key crash, merge functions, averaging/summarizing, and collectingAndThen.

<embed source="notion-file-block://43535d09-e1ea-81b6-bfe4-e10c90e1e01d/d82780c1-3acc-4152-99ab-a5d7b5ca4627?space_id=87eebb4e-e9da-41ee-8abb-fc9e15040afc&name=c38-collectors-steppers.html">
#38 Collectors: 10 step-throughs
</embed>

<callout icon="⚠️" color="yellow_bg">
<b>Gotchas</b>

- <code>toMap</code> with a null <b>value</b> throws NPE (it uses <code>HashMap.merge</code>). Filter nulls first.
- <code>groupingBy</code> result order is HashMap order. Pass <code>TreeMap::new</code> / <code>LinkedHashMap::new</code> if order matters.
- <code>counting()</code> returns <code>Long</code>, not <code>Integer</code>
- <code>maxBy</code> / <code>minBy</code> downstream give <code>Optional<T></code> per group. Wrap with <code>collectingAndThen(..., Optional::get)</code> if you're sure groups aren't empty.
</callout>

### 🔴 Deep dive · SDE-2

- 🧱 <b>Anatomy of a Collector</b> → <code>supplier</code> (new container), <code>accumulator</code> (add one element), <code>combiner</code> (merge two partial results, used in parallel), <code>finisher</code>, plus characteristics (<code>CONCURRENT</code>, <code>UNORDERED</code>, <code>IDENTITY_FINISH</code>) → <code>Collector.of(...)</code> builds a custom one
- 🆕 <b>Lesser-known but asked</b> → <code>teeing</code> (12): two collectors in one pass, then combine (min and max together) · <code>filtering</code> / <code>flatMapping</code> (9) as downstream collectors · <code>groupingByConcurrent</code> for parallel streams
- 📌 <b>partitioningBy always has both keys</b>, even with zero matches → safe to <code>get(true)</code> without null checks
- 🧮 <b>Order of results</b> → groupingBy uses a HashMap by default → pass <code>TreeMap::new</code> as the map factory for sorted keys

```java
Stream.of(5, 1, 9).collect(Collectors.teeing(minBy(Integer::compare), maxBy(Integer::compare), (a, b) -> a.get() + ".." + b.get()));
ps.stream().collect(groupingBy(p -> p.age() >= 18 ? "adult" : "minor", TreeMap::new,
        filtering(p -> p.age() > 16, mapping(Person::name, toList()))));
ps.stream().collect(partitioningBy(p -> p.age() > 100, counting()));
```

```javascript
Collectors.teeing (Java 12) min..max in one pass: 1..9
groupingBy + filtering (Java 9): {adult=[a, c], minor=[b]}
partitioningBy with no matches still has both keys: {false=4, true=0}
```

<callout icon="🎤" color="purple_bg">
<b>Interview answer</b> → Collectors are the strategies passed to the terminal <code>collect</code> op. <code>toList</code>/<code>toSet</code>/<code>toCollection</code>/<code>joining</code> build containers. <code>groupingBy</code> classifies elements into a Map of lists, and a downstream collector such as counting, summingInt, mapping or toSet transforms each group, with an optional map factory for ordering. <code>partitioningBy</code> is the boolean special case and always has both keys. <code>toMap</code> builds a map from key and value functions, throws on duplicate keys unless you supply a merge function, and can take a map supplier. <code>collectingAndThen</code> applies a finisher, e.g. making the result unmodifiable.
</callout>

---

## 39 · Optional

<callout icon="💡" color="blue_bg">
<b>TL;DR</b>

- <code>Optional<T></code> is a <b>box that holds a value or nothing</b>. Use it as a <b>return type</b> that says "this might find nothing" so callers can't forget the empty case.
- Make: <code>Optional.of(x)</code> (x must not be null → NPE), <code>Optional.ofNullable(x)</code>, <code>Optional.empty()</code>
- Use: <code>map</code> / <code>filter</code> / <code>flatMap</code> to transform, <code>orElse</code> / <code>orElseGet</code> / <code>orElseThrow</code> to get the value out, <code>ifPresent</code> / <code>ifPresentOrElse</code> to act
- <code>orElse(x)</code> <b>always</b> evaluates x. <code>orElseGet(() -> x)</code> only does when empty.
- Don't: <code>get()</code> blindly, <code>isPresent()</code> + <code>get()</code>, Optional fields / parameters / collections of Optional
</callout>

### 🧠 Why it exists

- ❌ <b>Problem</b> → a method that may find nothing returns <code>null</code>, and nothing in its signature warns the caller → NPEs far from the source
- ✅ <b>Optional as a return type</b> → "might be empty" is written in the type, so callers must handle the empty case to get the value
- 🔗 <b>map / flatMap / filter</b> → chain steps that each run only if a value is present, replacing nested <code>if (x != null)</code> blocks
- 🎯 <b>Scope</b> → designed for return values only, not for fields, parameters or collections

<image source="notion-file-block://43535d09-e1ea-81f1-8a28-d7865c23541f/fa94284c-3a57-4091-b782-9f8f44e54386?space_id=87eebb4e-e9da-41ee-8abb-fc9e15040afc&name=d-optional.svg">
Optional as a box: of / empty / ofNullable, a map chain replacing nested null checks, and the do / don't lists.
</image>

### 🔍 How to use it, step by step

<b>1. Create</b>

```java
Optional.of("Neel")          // sure it's not null (null → NullPointerException)
Optional.ofNullable(maybe)   // null → empty box
Optional.empty()             // nothing, on purpose
```

<b>2. Transform without unwrapping</b>: each step runs only if there's a value. An empty box passes straight through.

```java
String city = findUser(id)                 // Optional<User>
    .map(User::address)                    // Optional<Address>  (null address → empty)
    .map(Address::city)                    // Optional<String>
    .filter(c -> c.startsWith("B"))        // keep only if it matches
    .orElse("unknown");                    // String
```

Use <code>flatMap</code> when your function <b>already returns an Optional</b>, otherwise you get <code>Optional<Optional<T>></code>.

<b>3. Get the value out</b>

| Method | When empty | Note |
| --- | --- | --- |
| <code>orElse(x)</code> | x | x is computed <b>even when not needed</b> |
| <code>orElseGet(() -> x)</code> | calls the supplier | lazy: use for anything expensive |
| <code>orElseThrow()</code> | <code>NoSuchElementException</code> | Java 10+, same as <code>get()</code> but honest about it |
| <code>orElseThrow(() -> new MyEx())</code> | your exception |  |
| <code>get()</code> | <code>NoSuchElementException</code> | avoid |

<b>4. Act</b>: <code>ifPresent(v -> …)</code>, <code>ifPresentOrElse(v -> …, () -> …)</code>, <code>isPresent()</code> / <code>isEmpty()</code>

<b>5. Where Optionals come from</b>: <code>stream.findFirst()</code>, <code>max()</code>, <code>min()</code>, <code>reduce(op)</code>, and primitive versions <code>OptionalInt</code> / <code>OptionalDouble</code>.

### ✓ Right vs ✗ wrong

| ✗ Don't | ✓ Do |
| --- | --- |
| <code>if (o.isPresent()) x = o.get(); else x = d;</code> | <code>x = o.orElse(d);</code> |
| <code>o.orElse(loadFromDb())</code> | <code>o.orElseGet(() -> loadFromDb())</code> |
| <code>Optional<String> name;</code> as a <b>field</b> | a nullable field, and return <code>Optional</code> from the getter |
| method parameter <code>Optional<User> u</code> | overload, or accept null |
| <code>Optional<List<T>></code> | return an empty list |
| <code>return null;</code> from a method returning Optional | <code>return Optional.empty();</code> |

### 🧪 Step through it: 10 programs

Three ways to make one, <code>of(null)</code> blowing up, <code>get()</code> on empty, orElse/orElseGet/orElseThrow, orElse running its argument eagerly, a map/filter chain through nested records, flatMap vs map, ifPresent/ifPresentOrElse, wrong vs right style, and Optionals from streams.

<embed source="notion-file-block://43535d09-e1ea-8145-aa59-e855839f6455/daab825d-f03b-427f-bfb8-93ee4fb13507?space_id=87eebb4e-e9da-41ee-8abb-fc9e15040afc&name=c39-optional-steppers.html">
#39 Optional: 10 step-throughs
</embed>

<callout icon="⚠️" color="yellow_bg">
<b>Gotchas</b>

- Optional isn't Serializable, which is one reason it's not meant for fields or DTOs
- A method returning <code>Optional</code> must <b>never</b> return null itself
- <code>Optional.of(x).map(f)</code>: if f returns null, the result is <code>empty</code>, not <code>Optional[null]</code>
- Don't compare Optionals with <code>==</code>; use <code>equals</code>, or better, unwrap
</callout>

### 🔴 Deep dive · SDE-2

- 💸 <b>Optional is an object</b> → every <code>Optional.of</code> allocates (the JIT can often remove it via escape analysis, but don't count on it in hot loops) → use <code>OptionalInt</code>/<code>OptionalLong</code> for primitives, plain null checks in performance-critical internals
- 🧰 <b>Java 9+ helpers</b> → <code>or(() -> otherOptional)</code> for fallbacks that are themselves optional · <code>stream()</code> to flatten a list of Optionals · <code>ifPresentOrElse</code>
- 🌱 <b>Where you meet it in Spring</b> → <code>repository.findById(id)</code> returns <code>Optional&lt;T&gt;</code> → idiom: <code>.orElseThrow(() -> new OrderNotFoundException(id))</code> mapped to 404 by <code>@RestControllerAdvice</code>
- ⏱️ <b>orElse is eager</b> → the argument runs even when a value is present (verified: 1 call vs 0 for <code>orElseGet</code>) → matters when the default hits a DB or creates objects

```java
opts.stream().flatMap(Optional::stream).toList();
Optional.empty().or(() -> Optional.of("fallback"));
Optional.of("v").orElse(expensive(counter));  Optional.of("v").orElseGet(() -> expensive(counter));
```

```javascript
Optional.stream() flattening: [x, y] · or(): fallback
expensive() calls: orElse 1, orElseGet 0 → total 1
```

<callout icon="🎤" color="purple_bg">
<b>Interview answer</b> → Optional is a container that may or may not hold a non-null value. It's meant as a method return type to make "no result" explicit and avoid NullPointerExceptions. Create it with of, ofNullable or empty. Transform it with map, filter and flatMap, which skip when it's empty. Extract with orElse, orElseGet (lazy), or orElseThrow. Common mistakes are calling get without checking, using isPresent+get as a glorified null check, using orElse with an expensive argument, and using Optional for fields, parameters or collections.
</callout>

---

## 40 · Modern Java Features

<callout icon="💡" color="blue_bg">
<b>TL;DR</b>

- <code>var</code> (10): the compiler infers a <b>local</b> variable's type from the right-hand side. Still static typing, still fixed forever.
- <code>record</code> (16): a one-line immutable data class: constructor, accessors <code>x()</code>, <code>equals</code>/<code>hashCode</code>/<code>toString</code> generated. Use a compact constructor to validate.
- <code>sealed</code> (17): <code>permits</code> lists exactly which classes may extend/implement
- Pattern matching: <code>instanceof String s</code> (16), <code>switch</code> on types + record patterns (21). With a sealed type, the switch needs no <code>default</code>.
- Switch expressions (14): <code>-></code> cases, multiple labels, no fall-through, <code>yield</code>. Text blocks (15): <code>""" … """</code> multi-line strings.
</callout>

### 🧠 Why it exists

- 🧹 <b>var</b> → removes repeated type names in long generic declarations; the type is still fixed at compile time
- 📦 <b>record</b> → data carriers (DTOs, keys, value objects) needed \~50 lines of constructor/getters/equals/hashCode/toString → the compiler generates them from the component list
- 🔒 <b>sealed</b> → lets a type list its exact subtypes → a closed set of cases (like an enum, but each case can carry different data)
- 🧩 <b>Pattern matching</b> → test type + extract fields in one step, and with a sealed type the compiler proves the switch handles every case → adding a new subtype turns every incomplete switch into a compile error ("algebraic data types" in Java)

<image source="notion-file-block://43535d09-e1ea-8121-8f34-f3e1304c885f/820c8595-709e-4b66-b846-79f7af7dc9fe?space_id=87eebb4e-e9da-41ee-8abb-fc9e15040afc&name=d-modern-java.svg">
var, record, sealed + pattern switch, and switch expressions / text blocks / instanceof patterns.
</image>

### 🔍 Each feature, step by step

<b>1. </b><b><code>var</code></b><b> (Java 10)</b>

```java
var name = "Neel";                              // String
var scores = new HashMap<String, List<Integer>>();
for (var e : scores.entrySet()) { … }           // Map.Entry<String, List<Integer>>
```

Only for <b>local variables with an initializer</b> (and loop variables). Not for fields, parameters or return types. ✗ <code>var x;</code> ✗ <code>var n = null;</code> ✗ <code>var f = () -> 1;</code>. And <code>var list = new ArrayList<>();</code> becomes <code>ArrayList<Object></code>, so give the type argument.

<b>2. </b><b><code>record</code></b><b> (Java 16)</b>

```java
record Point(int x, int y) { }
// generates: private final int x, y; Point(int x, int y); x(); y(); equals; hashCode; toString

record Money(long paise, String currency) {
    Money {                                       // compact constructor: runs before fields are set
        if (paise < 0) throw new IllegalArgumentException("negative");
        currency = currency.toUpperCase();        // normalise the parameter
    }
}
```

Records are implicitly <code>final</code>, can't extend another class (they already extend <code>java.lang.Record</code>), but <b>can</b> implement interfaces and add methods / static members. They're great for DTOs, map keys and value objects.

<b>3. </b><b><code>sealed</code></b><b> (Java 17)</b>

```java
sealed interface Shape permits Circle, Square { }
record Circle(double r) implements Shape { }      // records are final already
final class Square implements Shape { … }        // each subclass must be final, sealed, or non-sealed
```

<b>4. Pattern matching</b>

```java
if (o instanceof String s && s.length() > 5) { … s.toUpperCase() … }   // Java 16

double area = switch (shape) {                   // Java 21
    case Circle c       -> Math.PI * c.r() * c.r();
    case Square(double s) -> s * s;              // record pattern: pulls the field out
};                                               // no default: sealed → compiler knows it's exhaustive
```

<b>5. Switch expressions (14) and text blocks (15)</b>

```java
int hours = switch (day) {
    case "SAT", "SUN" -> 0;                      // several labels, no break, no fall-through
    default -> { int base = 8; yield base + 1; } // block → yield the value
};

String json = """
    { "name": "Neel" }
    """;                                         // indentation up to the closing """ is stripped
```

### Record vs normal class vs Lombok

|  | record | class | Lombok <code>@Data</code> |
| --- | --- | --- | --- |
| Boilerplate | none | all by hand | annotation |
| Mutable | ✗ | your choice | ✓ (setters) |
| Can extend a class | ✗ | ✓ | ✓ |
| equals/hashCode | all components | <code>Object</code> identity by default | all fields |
| JPA entity | ✗ (needs no-arg ctor + mutability) | ✓ | ✓ |

### 🧪 Step through it: 12 programs

var inference, the no-initializer and changed-type compile errors, records (equals/hashCode/toString, one entry in a HashSet), compact constructor validation, assigning a record field (compile error), sealed hierarchies, a class not on the permits list (compile error), pattern-matching switch with record patterns, instanceof patterns, switch expressions with yield, and text blocks.

<embed source="notion-file-block://43535d09-e1ea-818c-83b3-f311936fb2ae/debe6caf-49d1-46a6-8faf-be4be2789cfd?space_id=87eebb4e-e9da-41ee-8abb-fc9e15040afc&name=c40-modern-java-steppers.html">
#40 Modern Java Features: 12 step-throughs
</embed>

<callout icon="⚠️" color="yellow_bg">
<b>Gotchas</b>

- <code>var</code> + diamond: <code>var l = new ArrayList<>();</code> → <code>ArrayList<Object></code>
- A record's "immutability" is <b>shallow</b>: <code>record Team(List<String> names)</code> still lets someone mutate the list. Copy it with <code>List.copyOf</code> in the compact constructor.
- Record accessors are <code>name()</code>, not <code>getName()</code>, so some old frameworks / JavaBeans tools miss them
- Pattern switch without <code>sealed</code> (e.g. on <code>Object</code>) needs a <code>default</code> (or <code>case Object o</code>)
- Old <code>case X:</code> switches still fall through. Only the arrow form is safe by default.
</callout>

### 🔴 Deep dive · SDE-2

- 🛡️ <b>Guards</b> → <code>case Card c when c.amount() &gt; 100_000 -&gt;</code> (Java 21) refines a pattern with a condition → business routing rules read like a decision table
- 🪆 <b>Nested record patterns</b> → <code>case Line(String sku, Money(long paise, String ccy))</code> deconstructs several levels in one line
- 🚫 <b>Dominance</b> → a broader case before a narrower one (<code>CharSequence</code> before <code>String</code>) is a compile error; order cases specific → general
- ✅ <b>Exhaustiveness is checked</b> → a switch over a sealed type that misses a permitted subtype doesn't compile → adding a new payment type forces you to update every switch
- 0️⃣ <b><code>case null</code></b> (Java 21) → handle null inside the switch instead of an NPE before it
- 🔑 <b>Records as keys and DTOs</b> → value-based <code>equals/hashCode</code> make them ideal map keys; local records can be declared inside a method; they're poor JPA entities (no no-arg constructor, immutable)

```java
sealed interface Payment permits Card, Upi, Wallet {}
static String route(Payment p) { return switch (p) {
    case Card c when c.amount() > 100_000 -> "card, needs 3-D Secure";
    case Card c -> "card";
    case Upi(String vpa, long amt) -> "upi to " + vpa;
    case Wallet w -> "wallet"; }; }
case Line(String sku, Money(long paise, String ccy)) when paise > 0 -> ...
switch (o) { case CharSequence cs -> "cs"; case String s -> "s"; default -> "x"; }   // ❌
switch (s) { case A a -> 1; }    // sealed S permits A, B   ❌
```

```javascript
card, needs 3-D Secure | card | upi to neel@okaxis
pen costs 1500 INR | null handled | int 7
Dom.java:1: error: this case label is dominated by a preceding case label
Exh.java:2: error: the switch expression does not cover all possible input values
```

<callout icon="🎤" color="purple_bg">
<b>Interview answer</b> → Modern Java adds concise, safer data modelling. <code>var</code> gives local type inference while keeping static typing. Records are transparent, shallowly immutable data carriers that generate the constructor, accessors, equals, hashCode and toString, with compact constructors for validation. Sealed classes and interfaces restrict which types can extend them. Together with pattern matching (instanceof patterns, record patterns and pattern-matching switch in Java 21), the compiler can check that a switch over a sealed hierarchy is exhaustive without a default. Switch expressions remove fall-through and return values, and text blocks make multi-line strings readable.
</callout>

---

## 🎯 Traps

<callout icon="🎯" color="red_bg">
<b>Read this before an interview</b> → the Modern Java questions that catch people, all verified on Java 21
</callout>

| Code / question | Answer | Rule |
| --- | --- | --- |
| <code>count++</code> on a local inside a lambda | compile error | captured locals must be effectively final |
| <code>this</code> inside a lambda | the enclosing object | lambdas don't create a new scope object |
| lambda that throws <code>IOException</code> in <code>map</code> | compile error | wrap it, or a custom functional interface |
| <code>Integer::toString</code> as <code>Function&lt;Integer, String&gt;</code> | ambiguous, compile error | use <code>String::valueOf</code> |
| bound ref on a null object | NPE when the reference is created | lambda would fail only when called |
| stream with <code>peek</code> but no terminal op | prints nothing | intermediate ops are lazy |
| reuse a stream | <code>IllegalStateException</code> | single use |
| <code>stream.toList().add(x)</code> | <code>UnsupportedOperationException</code> | unmodifiable |
| <code>parallel().forEach(list::add)</code> into ArrayList | wrong size, no exception | use collect / toList |
| blocking I/O inside a parallel stream | starves the common pool | pool has cores − 1 threads |
| <code>toMap</code> with a duplicate key | <code>IllegalStateException</code> | pass a merge function |
| <code>toMap</code> with a null value | NPE | filter nulls first |
| <code>counting()</code> result type | <code>Long</code> | not Integer |
| <code>partitioningBy</code> with no matches | both keys present | <code>{false=n, true=0}</code> |
| <code>Optional.of(null)</code> | NPE | use <code>ofNullable</code> |
| <code>orElse(expensive())</code> when present | <code>expensive()</code> still runs | use <code>orElseGet</code> |
| <code>var l = new ArrayList&lt;&gt;();</code> | <code>ArrayList&lt;Object&gt;</code> | give the type argument |
| <code>case CharSequence</code> before <code>case String</code> | compile error | dominated case label |
| sealed switch missing a subtype | compile error | exhaustiveness check |
| record with a <code>List</code> component | shallowly immutable | <code>List.copyOf</code> in the compact constructor |
</content>
