<callout icon="✅" color="green_bg">
<b>OOP in Java: done</b> · finished 15 Dec 2026 · #11, #13–#17 · last-minute revision → <b>🎯 Traps</b> at the bottom
</callout>

<callout icon="🪜" color="gray_bg">
<b>How to read each topic</b> → 🟢 TL;DR and why it exists → 🟡 working level (rules, verified tables, practice) → 🔴 <b>Deep dive · SDE-2</b> (what FAANG / Rippling-level interviewers push on, verified on Java 21) → 🎤 answer to say out loud
</callout>

<table-of-contents color="gray" />

---

## 11 · Access Modifiers

<callout icon="💡" color="blue_bg">
<b>TL;DR</b>

- 4 levels, from most closed to most open: <code>private</code> → <i>(none)</i> package-private → <code>protected</code> → <code>public</code>
- No keyword = <b>package-private</b>, NOT public
- <code>protected</code> = same package <b>+</b> subclasses (and from another package, only through the subclass's own type)
</callout>

<image source="notion-file-block://43435d09-e1ea-81e0-a442-ef1ecf4ad22b/e8e1395c-8c55-4e83-b987-b4815f71c870?space_id=87eebb4e-e9da-41ee-8abb-fc9e15040afc&name=d-access-modifiers.svg">
Access modifiers as nested rings: private inside package-private inside protected inside public, with the access table and the protected trap
</image>

| Modifier | Same class | Same package | Subclass (other package) | Everywhere |
| --- | --- | --- | --- | --- |
| <code>private</code> | ✅ | ❌ | ❌ | ❌ |
| <i>(none)</i> package-private | ✅ | ✅ | ❌ | ❌ |
| <code>protected</code> | ✅ | ✅ | ✅ | ❌ |
| <code>public</code> | ✅ | ✅ | ✅ | ✅ |

### protected, clearly (verified)

<callout icon="📏" color="blue_bg">
<b>The one rule</b>

- <b>Same package</b> → everyone can use it, family or not
- <b>Other package</b> → only a subclass, and only through <b>its own type</b>: <code>this</code> / <code>x</code>, or a variable declared as <code>Child</code>
- Checked at <b>compile time</b> from the <b>declared</b> type, not the real object
</callout>

Setup: <code>a.Parent</code> has <code>protected int x</code> · <code>a.Neighbour</code> (same package, not a subclass) · <code>b.Child extends Parent</code> · <code>b.Outsider</code> (not a subclass) · <code>c.Stranger extends Parent</code> (another subclass). Click each case 👇

<embed source="notion-file-block://43435d09-e1ea-8185-b89b-e2eacc87f743/1e24d270-9148-4d4a-82fa-f7a98da0e529?space_id=87eebb4e-e9da-41ee-8abb-fc9e15040afc&name=oop11-protected-checker.html">
#11 protected checker: who can read protected x
</embed>

<b>Why the rule exists</b> → a <code>Parent</code>-typed variable might hold a <b>Stranger</b> object. Without the rule, Child could reach into another subclass's inherited state just by passing it in as a <code>Parent</code>.

<b>Bonus</b>: <code>int pkg</code> with no keyword is package-private → Child in package b gets ❌ "pkg is not public in Parent; cannot be accessed from outside package". So <code>protected</code> is <b>more</b> open than no keyword.

### Rules

- A top-level class can only be <code>public</code> or package-private (only <b>nested</b> classes can be <code>private</code> / <code>protected</code>)
- One <code>public</code> top-level class per file, and the file name must match it
- Interface methods are <code>public</code> automatically (fields are <code>public static final</code>)
- <b>Private constructor</b> → no <code>new</code> from outside → singletons and utility classes (<code>Math</code>, <code>Collections</code>)
- Overriding can't make access <b>narrower</b> (see #14)

### 🧪 Practice: 11 step-throughs

Variables, heap objects, output and compile errors, step by step. Multi-file programs show each package. ✕ = compile-error case · ← → keys work.

<embed source="notion-file-block://43435d09-e1ea-8151-a901-e8ebba863b40/0c181e74-c5df-4504-b5d5-7f8b780c3dbc?space_id=87eebb4e-e9da-41ee-8abb-fc9e15040afc&name=oop11-access-modifiers-practice.html">
#11 Access Modifiers practice: 11 programs
</embed>

<callout icon="⚠️" color="yellow_bg">
<b>Gotchas</b>

- Missing keyword ≠ public
- <code>protected</code> is MORE open than package-private, not less
- Other-package subclass: <code>this.x</code> ✅, <code>new Parent().x</code> ❌
</callout>

### 🔴 Deep dive · SDE-2

- 🔓 <b>Access modifiers are a compile-time rule</b> → reflection with <code>setAccessible(true)</code> can read and write <code>private</code> fields of classes on the classpath → how Jackson, Hibernate and Spring inject into private fields
- 🧱 <b>JPMS (Java 9+) closes that door for modules</b> → the JDK's own internals are strongly encapsulated → <code>InaccessibleObjectException</code> unless the module is opened (<code>--add-opens</code>) → the reason old libraries broke on Java 17
- 🤝 <b>Nestmates (Java 11)</b> → a class and its nested classes form one "nest" and may access each other's <code>private</code> members directly (no hidden accessor methods any more)
- 🕳️ <b>Encapsulation leaks through mutable getters</b> → <code>Collections.unmodifiableList(internal)</code> is a read-only <b>view</b>; the internal list can still change underneath → return <code>List.copyOf</code> when callers must get a stable snapshot
- 🏛️ <b>Design rule</b> → start everything as <code>private</code> / package-private and widen only when needed → package-private is ideal for classes that are internal to a feature package

```java
Field f = Account.class.getDeclaredField("balance"); f.setAccessible(true); f.set(a, 1_000_000L);
Field v = String.class.getDeclaredField("value"); v.setAccessible(true);
new Outer.Peer().peek(new Outer());          // nested class reads Outer's private field
List<Integer> exposed = Collections.unmodifiableList(internal); internal.add(3);
```

```javascript
reflection + setAccessible on our own class → balance = 1000000 (private is a compile-time rule)
String.value from java.base → InaccessibleObjectException (JPMS strong encapsulation)
nestmates: Peer reads Outer's private field → 42 · same nest? true
encapsulation leak: unmodifiable VIEW still shows internal change → [1, 2, 3]
```

<callout icon="🎤" color="purple_bg">
<b>Interview answer</b> → private (class only), package-private (default, same package), protected (package + subclasses), public (everyone). Keep fields private and expose behaviour, which is encapsulation. Protected from another package only works through the subclass's own references.
</callout>

---

## 13 · Interface default & static methods (Java 8+)

<callout icon="💡" color="blue_bg">
<b>TL;DR</b>

- <code>default</code> = a method <b>with a body</b> in an interface → implementors inherit it, and can override it
- <code>static</code> = a helper that belongs to the interface → call it as <code>Interface.m()</code>, it is <b>not inherited</b>
- <code>private</code> (Java 9+) = a helper shared by the default methods
- Two interfaces with the same default → <b>compile error</b> until you override and pick one with <code>X.super.m()</code>
- A class method always beats an interface default ("<b>class wins</b>")
</callout>

### 🧠 Why it exists

- ❌ <b>Problem</b> → before Java 8 an interface was only a contract; adding a method to <code>List</code> would force <b>every</b> implementation in every library to add it
- 💥 <b>What goes wrong</b> → old compiled classes that don't have the new method fail at run time (<code>AbstractMethodError</code>, verified in the deep dive)
- ✅ <b>Fix</b> → <code>default</code> methods ship a body with the interface → the JDK could add <code>List.sort</code>, <code>forEach</code>, <code>stream()</code> without breaking anyone
- 🔑 <b>static</b> methods → factory/helper code that belongs to the type (<code>List.of</code>, <code>Comparator.comparing</code>) instead of a separate utility class
- 🧹 <b>private</b> methods (Java 9) → share code between defaults without exposing it

<image source="notion-file-block://43435d09-e1ea-8103-a2e6-df28611c2eb8/90cfe88a-69e7-41e1-b750-6de554bd73a1?space_id=87eebb4e-e9da-41ee-8abb-fc9e15040afc&name=d-interface-defaults.svg">
The diamond: Walker and Swimmer both give Duck a default move(), plus the three resolution rules
</image>

### Verified example

```java
interface Walker  { default String move() { return "walk"; }  static String info() { return "Walker.info"; } }
interface Swimmer { default String move() { return "swim"; } }
interface Logger  { default void log(String m) { System.out.println(prefix() + m); }
                    private String prefix() { return "[LOG] "; } }        // Java 9 private helper

class Duck implements Walker, Swimmer {
    public String move() { return Walker.super.move() + " + " + Swimmer.super.move(); }   // must resolve
}
class Base { public String move() { return "class wins"; } }
class Robot extends Base implements Walker {}      // Base.move beats Walker's default

new Duck().move()    // walk + swim
new Robot().move()   // class wins
Walker.info()        // Walker.info
new App().log("hello")  // [LOG] hello
```

### The 3 resolution rules (diamond problem)

1. <b>Class wins</b>: a method from the class or its superclasses beats any interface default
2. <b>More specific interface wins</b>: if B extends A and both have a default, B's wins
3. Otherwise → <b>compile error</b> "types Walker and Swimmer are incompatible" → you must override, and can call <code>Walker.super.move()</code>

### Abstract class vs interface (now that interfaces have code)

|  | Interface | Abstract class |
| --- | --- | --- |
| State (instance fields) | ❌ only <code>public static final</code> constants | ✅ |
| Constructors | ❌ | ✅ |
| Multiple inheritance | ✅ a class implements many | ❌ extends only one |
| Method access | public (+ private helpers) | any |
| Use for | a <b>capability</b> ("can fly", <code>Comparable</code>) | a <b>shared base</b> with state ("is a vehicle") |

### 🧪 Practice: 11 step-throughs

<embed source="notion-file-block://43435d09-e1ea-81c5-91c5-d8089d236e4d/2b082d1e-70d3-458c-8be3-df3b448664f2?space_id=87eebb4e-e9da-41ee-8abb-fc9e15040afc&name=oop13-interface-defaults-practice.html">
#13 Interface default & static methods practice: 11 programs
</embed>

<callout icon="⚠️" color="yellow_bg">
<b>Gotchas</b>

- Static interface methods aren't inherited: <code>info()</code> or <code>obj.info()</code> inside an implementor → "cannot find symbol" · call <code>Walker.info()</code>
- A default method can't override <code>equals</code> / <code>hashCode</code> / <code>toString</code> (Object's methods always win)
- Defaults can't touch instance state: interfaces have no fields
</callout>

### 🔴 Deep dive · SDE-2

- 🧩 <b>Binary compatibility</b> → adding an <b>abstract</b> method to a published interface breaks already-compiled implementors at run time; adding a <b>default</b> one doesn't (verified below with separately compiled classes)
- λ <b>Functional interfaces + defaults</b> → one abstract method, so a lambda fits; defaults add combinators (<code>Predicate.and</code>, <code>Comparator.thenComparing</code>, <code>Function.andThen</code>) → this is how the JDK's fluent APIs are built
- 🔒 <b>Sealed interfaces (Java 17)</b> → <code>sealed ... permits A, B</code> lists every implementation → the compiler can check a <code>switch</code> covers all cases, no <code>default</code> needed → great for domain states (PaymentResult = Success \| Failure \| Pending)
- ⚖️ <b>Interface vs abstract class today</b> → interface for a capability or type you want many unrelated classes to have; abstract class only when you need shared <b>state</b> or constructor logic
- 🚫 <b>Defaults can't</b> be <code>synchronized</code> or <code>final</code>, and can't override <code>Object</code> methods

```java
// v1: interface Payer { String pay(); }          → compile Impl against it
// v2: interface Payer { String pay(); String refund(); }   (Impl NOT recompiled)
// v3: interface Payer { String pay(); default String refund() { return "refund not supported"; } }
sealed interface Shape permits Circle, Square {}
static double area(Shape s) { return switch (s) { case Circle c -> Math.PI * c.r() * c.r(); case Square q -> q.s() * q.s(); }; }
Rule both = Rule.positive().and(v -> v % 2 == 0);
```

```javascript
v2: new ABSTRACT method, old Impl.class → AbstractMethodError
v3: refund not supported
default method composes lambdas: 4 → true, -4 → false, 3 → false
sealed + exhaustive switch (no default needed): 3.14, 4.0
Shape is sealed: true, permits [Circle, Square]
```

<callout icon="🎤" color="purple_bg">
<b>Interview answer</b> → Java 8 added default methods (bodies in interfaces) for backward-compatible API evolution, static methods as interface-level helpers (not inherited), and Java 9 added private methods to share code between defaults. Conflicts: a class method wins, then the more specific interface, otherwise the class must override and pick one with <code>X.super.m()</code>.
</callout>

---

## 14 · Overriding Rules

<callout icon="💡" color="blue_bg">
<b>TL;DR</b>

- <b>Overriding</b> = same signature in a subclass → chosen at <b>runtime</b> by the <b>object</b> (polymorphism)
- <b>Overloading</b> = same name, different parameters → chosen at <b>compile time</b> by the <b>reference type</b>
- Rules: same name + parameters · return type same or a <b>subtype</b> (covariant) · access <b>same or wider</b> · checked exceptions <b>same, narrower or none</b>
- <code>static</code>, <code>private</code>, <code>final</code> methods and <b>fields</b> are NOT overridden
- Always add <code>@Override</code>
</callout>

### 🧠 Why it exists

- ❌ <b>Problem</b> → code that works with <code>Animal</code> should not need an <code>if</code> for every kind of animal
- 🔑 <b>Insight</b> → every variable has two types: the <b>declared</b> (static) type the compiler sees, and the <b>runtime</b> class of the object it points to
- ✅ <b>Overridden instance methods</b> are dispatched on the <b>runtime</b> class (<code>invokevirtual</code> looks up the object's method table) → <code>animal.sound()</code> → "woof"
- 📌 <b>Everything else</b> (fields, static methods, which overload) is fixed at <b>compile time</b> from the declared type → no dispatch
- 📏 <b>The rules</b> (access can't narrow, checked exceptions can't widen, return can only narrow) all protect callers that only know the parent type

<image source="notion-file-block://43435d09-e1ea-8178-93dc-f7b1b509dc17/031c5804-6394-4d8c-bbbf-4a3d5f6ad189?space_id=87eebb4e-e9da-41ee-8abb-fc9e15040afc&name=d-overriding.svg">
Overriding: the reference (door label) vs the object; what is decided at runtime vs compile time, and the override rules
</image>

### What runs? (verified, <code>Animal x = new Dog();</code>)

| Call | Result | Why |
| --- | --- | --- |
| <code>x.sound()</code> | <code>woof</code> | overridden → <b>runtime</b>, the object decides |
| <code>x.name</code> (field in both) | <code>animal</code> | fields are <b>hidden</b>, not overridden → the reference type decides |
| <code>x.kind()</code> (static in both) | <code>Animal.kind</code> | static methods are <b>hidden</b> → the reference type decides |
| <code>x.callSecret()</code> (private <code>secret()</code> in both) | <code>Animal.secret</code> | private isn't inherited → Dog's <code>secret()</code> is a new, unrelated method |
| <code>new Dog().self()</code> declared to return <code>Dog</code> | <code>Dog</code> | <b>covariant return</b>: an override may return a subtype |
| <code>x.feed("hi")</code> with <code>feed(Object)</code> in Animal, <code>feed(String)</code> in Dog | <code>feed(Object)</code> | <b>overloading</b> is chosen at compile time from the reference type <code>Animal</code>, which only knows <code>feed(Object)</code> |
| <code>((Dog) x).feed("hi")</code> | <code>feed(String)</code> | now the compiler sees Dog's overloads and picks the most specific |

### The rules, with the real compile errors

```java
class P { public void a(){}  void b() throws IOException {}  final void c(){}  static void d(){}  void f() throws Exception {} }
class C extends P {
    void a(){}                         // ❌ "cannot override": public → package-private narrows access
    void b() throws Exception {}       // ❌ "cannot override": wider checked exception
    void c(){}                         // ❌ "cannot override": final
    void d(){}                         // ❌ "cannot override": an instance method can't override a static one
    @Override void ee(){}              // ❌ "method does not override…": @Override caught the typo
    void f() throws RuntimeException, FileNotFoundException {}   // ✅ narrower checked + any unchecked is fine
}
```

| Rule | Why |
| --- | --- |
| Same name + same parameter types | otherwise it's an overload, a different method |
| Return type same or a subtype | callers expecting the parent's type still get something that fits |
| Access same or <b>wider</b> | code allowed to call the parent's method must still be allowed to call it |
| Checked exceptions same / narrower / none | callers only handle what the parent declared |
| Unchecked exceptions: anything | the compiler doesn't track them |
| <code>final</code> → can't override · <code>static</code> → hidden · <code>private</code> → not inherited | they aren't dispatched at runtime |
| Constructors are never inherited or overridden | each class defines its own |

### 🧪 Practice: 11 step-throughs

<embed source="notion-file-block://43435d09-e1ea-81c9-b324-c80b5df10cb0/fba6ee6d-137b-41df-9aae-db14d060f509?space_id=87eebb4e-e9da-41ee-8abb-fc9e15040afc&name=oop14-overriding-practice.html">
#14 Overriding Rules practice: 11 programs
</embed>

<callout icon="⚠️" color="yellow_bg">
<b>Gotchas</b>

- Fields are never polymorphic → keep them private and use getters
- Calling an overridable method from a constructor runs the subclass version <b>before</b> the subclass's fields are set (they're still 0 / null)
- <code>equals(Point p)</code> instead of <code>equals(Object o)</code> is an <b>overload</b>, not an override → HashSet won't use it → <code>@Override</code> catches this
</callout>

### 🔴 Deep dive · SDE-2

- 🧪 <b>Overridable call in a constructor</b> → the subclass override runs before the subclass's field initialisers → non-constant fields are still <code>null</code>/<code>0</code> (a <code>final String</code> constant shows its value only because the compiler inlined it) → never call overridable methods from constructors
- 📏 <b>Liskov Substitution</b> → an override must keep the parent's promises, not just its signature → <code>Square extends Rect</code> compiles fine but breaks callers that set width and height separately → prefer composition or separate types
- 🌉 <b>Bridge methods</b> → a covariant return (or a generic override) makes javac emit a hidden method with the parent's signature that forwards to yours → <code>javap -p</code> shows both <code>Dog self()</code> and <code>Animal self()</code>
- ⚡ <b>Cost of dispatch</b> → a virtual call is a method-table lookup; the JIT inlines it when a call site only sees one or two classes → <code>final</code>/<code>sealed</code> helps reasoning more than speed
- 🔒 <b>Controlling overriding</b> → <code>final</code> method/class, <code>sealed</code> hierarchies, or private constructors + factories → design for inheritance or prohibit it (Effective Java)

```java
static class Base { Base() { init(); } void init() { } }
static class Child extends Base { private final String name = "neel"; private List<String> tags = new ArrayList<>();
    @Override void init() { System.out.println("name = " + name + ", tags = " + tags); } }
static int resize(Rect r) { r.setW(5); r.setH(4); return r.area(); }   // Square forces w == h
// javap -p 'O14$Dog'
```

```javascript
init() from Base constructor: name = neel, tags = null
Liskov: resize(new Rect()) = 20 · resize(new Square()) = 16 → subclass broke the parent's contract
  O14$Dog self();
  O14$Animal self();        ← bridge method generated by javac
```

<callout icon="🎤" color="purple_bg">
<b>Interview answer</b> → overriding is runtime polymorphism: the same signature, dispatched on the actual object. The return can be covariant, access can't narrow, and checked exceptions can't widen. Static, private and final methods and fields aren't overridden (static and fields are hidden and resolved by the reference type). Overloading is resolved at compile time from the declared types. Always use @Override.
</callout>

---

## 15 · Nested Classes

<callout icon="💡" color="blue_bg">
<b>TL;DR</b>

- <b>static nested</b> → no outer object needed · <code>new Outer.SNested()</code> · good for helpers like <code>Map.Entry</code>, builders
- <b>inner</b> (non-static) → tied to an outer object · <code>outer.new Inner()</code> · can read the outer's private fields via <code>Outer.this.x</code>
- <b>local</b> → a class inside a method · can use <b>effectively final</b> locals
- <b>anonymous</b> → a one-off class with no name · mostly replaced by lambdas
</callout>

### 🧠 Why it exists

- 🔑 <b>Grouping</b> → a class used only by one other class (a <code>Node</code>, a <code>Builder</code>, an <code>Entry</code>) lives inside it → tighter encapsulation and clearer names (<code>Map.Entry</code>)
- 🧱 <b>static nested</b> → just a namespaced class; no link to an outer object → the safe default
- 🔗 <b>inner</b> → compiled with a hidden field (<code>this$0</code>) pointing to the outer object → can use the outer's fields directly, but keeps it alive
- 📍 <b>local / anonymous</b> → a class needed in one method only; they copy the locals they use → which is why those locals must be effectively final
- ⚡ <b>Lambdas</b> replaced most anonymous classes for single-method interfaces → no extra class file, no new <code>this</code>

<image source="notion-file-block://43435d09-e1ea-81bc-8478-f159eda72f7d/158a2af9-36c8-4b3b-8a23-9af6f1ec4b72?space_id=87eebb4e-e9da-41ee-8abb-fc9e15040afc&name=d-nested-classes.svg">
Four kinds of nested classes inside Outer: static nested, inner with its hidden Outer.this link, local and anonymous
</image>

### Verified example

```java
class Outer {
    private int x = 10;
    static class SNested { int get(Outer o) { return o.x; } }               // needs an Outer passed in
    class Inner {
        int x = 20;
        String show() { int x = 30; return x + " " + this.x + " " + Outer.this.x; }   // "30 20 10"
    }
    Runnable local(int base) {
        int add = 5;
        class Adder implements Runnable { public void run() { System.out.println(base + add + x); } }  // 115
        return new Adder();
    }
}
new Outer.SNested();                  // ✅ no Outer object
Outer o = new Outer();
Outer.Inner in = o.new Inner();       // ✅ needs an Outer object
new Outer.Inner();                    // ❌ "an enclosing instance that contains Outer.Inner is required"
```

|  | static nested | inner | local | anonymous |
| --- | --- | --- | --- | --- |
| Needs an outer object | ❌ | ✅ (holds a hidden <code>Outer.this</code>) | if declared in an instance method | if created in an instance method |
| Can access outer private members | static ones directly · instance ones via a reference | ✅ all | ✅ | ✅ |
| Can use local variables | — | — | effectively final only | effectively final only |
| Compiled file | <code>Outer$SNested.class</code> | <code>Outer$Inner.class</code> | <code>Outer$1Adder.class</code> | <code>Outer$1.class</code> |
| Typical use | Builder, <code>Map.Entry</code>, <code>Node</code> in a LinkedList | iterators over the outer's data | rare | one-off callbacks (now lambdas) |

### Anonymous class vs lambda (verified)

- <code>this</code> inside an <b>anonymous class</b> = the anonymous object (<code>Outer$1</code>)
- <code>this</code> inside a <b>lambda</b> = the enclosing object (<code>Outer</code>) → a lambda is not a new class instance
- A lambda only works for a <b>functional interface</b> (one abstract method). An anonymous class can implement any interface or extend a class, and have state.

### 🧪 Practice: 10 step-throughs

<embed source="notion-file-block://43435d09-e1ea-817b-8754-d9e62acacbb6/f529a3b8-d158-4ccd-9211-66ca2b7f24e6?space_id=87eebb4e-e9da-41ee-8abb-fc9e15040afc&name=oop15-nested-classes-practice.html">
#15 Nested Classes practice: 10 programs
</embed>

<callout icon="⚠️" color="yellow_bg">
<b>Gotchas</b>

- An inner class silently holds a reference to its outer object → <b>memory leak</b> if it outlives the outer (e.g. listeners, Android handlers) → prefer <b>static</b> nested unless you need the outer
- Captured locals must be effectively final: <code>n++</code> after capturing it → "local variables referenced from a lambda expression must be final or effectively final"
- LinkedList's <code>Node</code> and HashMap's <code>Node</code> are <b>static</b> nested classes
</callout>

### 🔴 Deep dive · SDE-2

- 📦 <b>Anonymous class vs lambda at the bytecode level</b> → an anonymous class is a real <code>Outer$1.class</code> file, a new object every time · a lambda has no class file; <code>invokedynamic</code> spins a hidden class at first use
- ♻️ <b>Allocation</b> → a lambda that captures nothing is created once and reused; a capturing lambda is a new object per evaluation (it has to store the captured values)
- 🧠 <b>this</b> → inside a lambda it's the enclosing object (verified) · inside an anonymous class it's the anonymous object
- 💧 <b>Leaks</b> → inner classes, anonymous classes and lambdas that use the outer object all keep it reachable → registering one as a long-lived listener keeps the whole outer object (and everything it references) alive
- 🧾 <b>Serialization</b> → serializing an inner class also drags in the outer object → another reason to make nested classes <code>static</code>

```java
Runnable anon() { return new Runnable() { public void run() { } }; }
Supplier<Object> lambdaThis() { return () -> this; }
static Runnable nonCapturing() { return () -> { }; }
static IntSupplier capturing(int x) { return () -> x; }
// ls *.class  →  O15.class  O15$1.class   (no file for the lambdas)
```

```javascript
anonymous class: O15$1 · lambda's this is the enclosing object: true
non-capturing lambda reused: true · capturing lambda new each call: false
lambda class is hidden/synthetic: true → O15$$Lambda/0x…
```

<callout icon="🎤" color="purple_bg">
<b>Interview answer</b> → static nested classes don't need an outer instance and are just namespaced helpers (builders, nodes). Inner classes are bound to an outer instance and can access its members, but they keep it alive, which can leak memory. Local and anonymous classes live inside methods and capture effectively final variables. Lambdas replaced most anonymous classes, and unlike them, <code>this</code> in a lambda is the enclosing object.
</callout>

---

## 16 · Object Class

<callout icon="💡" color="blue_bg">
<b>TL;DR</b>

- Every class extends <code>Object</code> → <code>equals</code>, <code>hashCode</code>, <code>toString</code>, <code>getClass</code>, <code>clone</code>, <code>finalize</code> (deprecated), <code>wait/notify</code> (threads)
- Default <code>equals</code> = <code>==</code> (same object) · default <code>toString</code> = <code>ClassName@hexHash</code>
- Override <code>equals</code> → <b>must</b> override <code>hashCode</code> (HashMap / HashSet rely on both, see #25)
</callout>

### 🧠 Why it exists

- 🔑 <b>Identity vs value</b> → <code>==</code> compares references (same object?) · <code>equals</code> compares meaning (same value?) → <code>Object</code> can't know your meaning, so its default <code>equals</code> is just <code>==</code>
- 🗂️ <b>Hash collections</b> find a bucket from <code>hashCode()</code>, then confirm with <code>equals()</code> → two equal objects with different hashes land in different buckets → lookups miss
- 📏 <b>So the contract</b> → equal objects ⇒ equal hash codes; the reverse isn't required (collisions are allowed)
- 🧾 <b>toString</b> → the default <code>Class@hexHash</code> is useless in logs → override for debugging (never print secrets or PII)

<image source="notion-file-block://43435d09-e1ea-8101-a084-de19bc638e7b/be162338-1c46-4ed8-98f0-c424c6642dfc?space_id=87eebb4e-e9da-41ee-8abb-fc9e15040afc&name=d-equals-hashcode.svg">
How HashSet.contains uses hashCode then equals; equals without hashCode vs with it; the equals contract
</image>

### Verified

| Code | Result |
| --- | --- |
| class with no <code>equals</code>: <code>new P(1,2) == new P(1,2)</code>, <code>.equals(...)</code> | <code>false</code>, <code>false</code> · <code>toString()</code> → <code>PointNoEq@<hex hash></code> |
| <code>Point</code> with <code>equals</code> and <code>hashCode</code>: <code>==</code>, <code>equals</code>, same hash | <code>false</code>, <b><code>true</code></b>, <code>true</code> · <code>toString</code> → <code>Point(1, 2)</code> |
| <code>p1.equals(null)</code> | <code>false</code> (never an exception) |
| <code>new HashSet<>(List.of(p1)).contains(new Point(1, 2))</code> | <b><code>true</code></b> (it's <code>false</code> without <code>hashCode</code>) |

### The correct template

```java
@Override public boolean equals(Object o) {          // parameter MUST be Object
    if (this == o) return true;                       // same object, fast path
    if (!(o instanceof Point p)) return false;        // also handles null
    return x == p.x && y == p.y;                      // compare the significant fields
}
@Override public int hashCode() { return Objects.hash(x, y); }   // the SAME fields as equals
@Override public String toString() { return "Point(" + x + ", " + y + ")"; }
```

### The equals contract

| Property | Meaning |
| --- | --- |
| Reflexive | <code>a.equals(a)</code> is true |
| Symmetric | <code>a.equals(b)</code> ⇔ <code>b.equals(a)</code> |
| Transitive | a = b and b = c ⇒ a = c |
| Consistent | same answer every time, while nothing changes |
| Non-null | <code>a.equals(null)</code> is false |

### Subclass equals with <code>super</code> (Pair → Pair3)

<b>How it's laid out</b>: one <code>Pair3</code> object holds the <code>Pair</code> fields first, then its own · <code>super</code> = the parent's part of this <b>same</b> object (not a second object).

```java
┌─────────── Pair3 object ───────────┐
│  ┌──── Pair part ────┐              │
│  │  x, y             │  ← built by super(x, y)
│  │  Pair's equals()  │  ← reached by super.equals(o)
│  └───────────────────┘              │
│  z                     ← my part: this.z = z
└───────────────────────────────────┘
```

| You write | Means | Rule |
| --- | --- | --- |
| <code>super(x, y);</code> | "parent, build your part first" | must be the <b>first line</b> of the constructor |
| <code>super.equals(o)</code> | "parent, run <b>your</b> equals (checks x, y)" | then check only <b>your own</b> extra fields |
| <code>super.hashCode()</code> | "parent, give me your part of the hash" | combine it with your fields |

<b>The trap: symmetry breaks with </b><b><code>instanceof</code></b><b> (verified)</b>. My first attempt:

```java
class Pair3 extends Pair {
    int z;
    Pair3(int x, int y, int z) { super(x, y); this.z = z; }
    @Override public boolean equals(Object o) {
        return (o instanceof Pair3) && super.equals(o) && ((Pair3) o).z == z;
    }
}
```

It works Pair3 vs Pair3, but if <code>Pair.equals</code> uses <code>instanceof Pair</code>:

```java
Pair  a = new Pair(1, 2);
Pair3 b = new Pair3(1, 2, 99);

a.equals(b)  // true  → Pair's check: "b is a Pair? yes. x, y match? yes"
b.equals(a)  // false → Pair3's check: "a is a Pair3? no"
```

<code>a</code> equals <code>b</code> but <code>b</code> doesn't equal <code>a</code> → contract broken → HashSet / HashMap behave randomly. It also had <b>no </b><b><code>hashCode()</code></b>.

<b>The fix: </b><b><code>getClass()</code></b><b> in BOTH classes</b> (verified: <code>a.equals(b)</code> false, <code>b.equals(a)</code> false, equal Pair3s true, found in a HashSet):

```java
// Pair
@Override public boolean equals(Object o) {
    if (this == o) return true;
    if (o == null || getClass() != o.getClass()) return false;   // exact same class
    Pair p = (Pair) o;
    return x == p.x && y == p.y;
}
@Override public int hashCode() { return Objects.hash(x, y); }

// Pair3
@Override public boolean equals(Object o) {
    if (!super.equals(o)) return false;     // parent: same class + x, y
    Pair3 p = (Pair3) o;                     // safe: parent already proved it's a Pair3
    return z == p.z;                         // only MY extra field
}
@Override public int hashCode() { return Objects.hash(super.hashCode(), z); }
```

<callout icon="📌" color="gray_bg">
<b>Child-class template</b> → constructor: <code>super(parent fields)</code> then <code>this.myField = …</code> · equals: <code>if (!super.equals(o)) return false;</code> → cast → compare only my fields · hashCode: <code>Objects.hash(super.hashCode(), myFields…)</code>
</callout>

<b>Other fixes</b> → make value classes <code>final</code> (no subclasses at all), or prefer <b>composition</b> (Pair3 <i>has</i> a Pair) · records handle this for you

### hashCode contract

1. Equal objects → <b>equal</b> hash codes (required)
2. Unequal objects → may collide (allowed, but hurts performance)
3. Same object → same hash while its fields don't change

### 🧪 Practice: 11 step-throughs

<embed source="notion-file-block://43435d09-e1ea-81f2-a962-f3527b9c096c/5e0670c2-11c8-4177-8074-5670d42824be?space_id=87eebb4e-e9da-41ee-8abb-fc9e15040afc&name=oop16-object-class-practice.html">
#16 Object Class practice: 11 programs
</embed>

<callout icon="⚠️" color="yellow_bg">
<b>Gotchas</b>

- <code>equals(Point p)</code> overloads instead of overriding → collections ignore it
- <code>Objects.equals(a, b)</code> is null-safe (<code>Objects.equals(null, null)</code> → true)
- Strings: <code>"ja" + "va" == "java"</code> → <b>true</b> (compile-time constant, pooled) · <code>new String("java") == "java"</code> → <b>false</b> → always use <code>equals</code>
- <code>clone()</code> → covered in LLD (Prototype pattern); prefer copy constructors
</callout>

### 🔴 Deep dive · SDE-2

- 🔑 <b>Never mutate a field used in hashCode while the object is in a hash collection</b> → it's now in the wrong bucket → <code>contains</code> says false although iteration still finds it → use immutable keys
- 🧮 <b><code>Objects.hash(a, b)</code></b> = <code>31 × (31 × 1 + hash(a)) + hash(b)</code> → it boxes into a varargs array, so it allocates → fine normally, hand-write <code>31 * h + x</code> in hot paths
- 🪪 <b>Default hashCode</b> = identity hash (stored in the object header once computed) = <code>System.identityHashCode</code> → two equal Strings have the same <code>hashCode</code> but different identity hashes
- 🌊 <b>Floating-point fields</b> → compare with <code>Double.compare</code>, not <code>==</code> (that's what records do: 0.0 ≠ -0.0, NaN = NaN)
- ⚖️ <b>Comparable must agree with equals</b> for sorted collections → <code>TreeSet</code> uses <code>compareTo</code> only (BigDecimal 2.0/2.00 example in Basics #2.5)
- 🏛️ <b>getClass vs instanceof</b> → <code>getClass()</code> keeps symmetry with subclasses but breaks Liskov (a subclass can never equal its parent); <code>instanceof</code> + <code>final</code> class is the cleanest fix → records do this for you

```java
Set<Point> set = new HashSet<>(); Point p = new Point(1, 2); set.add(p);
p.x = 99;                                     // field used in hashCode
set.contains(p);
new Price("INR", 0.0).equals(new Price("INR", -0.0));     // record
Map<Point, String> m = new HashMap<>(); for (...) m.put(new Point(5, 5), "v" + i);
```

```javascript
mutated key: contains(p) = false · size = 1 · iterate finds it: 99
Objects.hash(1,2) = 994 = 31*(31*1 + 1) + 2
record equals uses Double.compare: false · NaN prices equal: true
default hashCode == System.identityHashCode: true
identityHashCode differs for equal strings: true · hashCode same: true
equal keys overwrite: size 1, value v2
```

<callout icon="🎤" color="purple_bg">
<b>Interview answer</b> → Object provides equals (identity by default), hashCode and toString. Override equals for value equality, following the contract (reflexive, symmetric, transitive, consistent, null → false), and always override hashCode with the same fields, because hash collections find the bucket by hashCode and then confirm with equals. Use <code>instanceof</code>/<code>getClass</code> carefully with inheritance to keep symmetry.
</callout>

---

## 17 · Immutability

<callout icon="💡" color="blue_bg">
<b>TL;DR</b>

- Immutable = its state can never change after construction (<code>String</code>, <code>Integer</code>, <code>LocalDate</code>, <code>List.of</code>)
- Recipe: <code>final</code> class · <code>private final</code> fields · no setters · <b>defensive copies</b> in and out · return new objects for "changes"
- <code>final</code> on a variable = the <b>arrow</b> can't move, but the object it points to can still change
- <b>Records</b> (Java 16+) = concise immutable data carriers, but only <b>shallowly</b> immutable
</callout>

### 🧠 Why it exists

- ❌ <b>Problem</b> → a shared mutable object can be changed by any code holding a reference → surprises, races, broken hash keys
- 🔑 <b>Insight</b> → if state can never change after the constructor, every reader always sees the same, valid state
- ✅ <b>What you get</b> → thread safety with no locks · safe hash keys (hash never changes) · free sharing and caching · easy reasoning
- 💸 <b>Cost</b> → every "change" allocates a new object (<code>s.concat("!")</code> returns a new String, <code>s</code> stays <code>"hi"</code>) → use a builder for heavy edits

<image source="notion-file-block://43435d09-e1ea-8165-a5f8-e24778cea0de/dcae2382-e082-44e9-876f-1189cc44488a?space_id=87eebb4e-e9da-41ee-8abb-fc9e15040afc&name=d-immutability.svg">
The leak (shared caller list) vs the defensive copy, plus the immutability recipe
</image>

### The leak: <code>final</code> isn't enough (verified)

```java
final class Leaky {
    private final List<Integer> hist;
    Leaky(List<Integer> h) { this.hist = h; }          // stores the caller's list
    List<Integer> history() { return hist; }           // hands out the same list
}
List<Integer> src = new ArrayList<>(List.of(1, 2));
Leaky l = new Leaky(src);
src.add(99);                  // change from outside
l.history().add(100);         // change through the getter
l.history()                   // [1, 2, 99, 100] ❌ not immutable at all
```

### The fix: defensive copies

```java
final class Money {                                  // final → no mutable subclass
    private final String cur;
    private final List<Integer> hist;
    Money(String cur, List<Integer> hist) {
        this.cur = cur;
        this.hist = List.copyOf(hist);               // copy IN (and List.copyOf is unmodifiable)
    }
    List<Integer> history() { return hist; }         // safe: unmodifiable · or return new ArrayList<>(hist)
    Money plus(int v) {                              // "change" = return a NEW object
        List<Integer> h = new ArrayList<>(hist); h.add(v);
        return new Money(cur, h);
    }
}
// caller changes src → Money unaffected · history().add(...) → UnsupportedOperationException
// m.plus(5) → new Money with [1, 2, 5], and m still has [1, 2]
```

### The recipe

1. <code>final</code> class (or a private constructor + factory)
2. All fields <code>private final</code>
3. No setters
4. <b>Copy mutable inputs</b> in the constructor
5. <b>Never hand out</b> internal mutable objects (copy them, or return unmodifiable views)
6. Methods that "change" it return a <b>new</b> object

### Records (Java 16+)

```java
record User(String name, List<String> roles) {}
// auto: private final fields, constructor, accessors name() / roles(), equals, hashCode, toString
// final class: "cannot inherit from final R" · fields: "cannot assign a value to final variable x"
```

- <code>new User("a", List.of()).equals(new User("a", List.of()))</code> → <b>true</b> (value equality for free)
- ⚠️ <b>Shallow</b> (verified): change the list you passed in, or call <code>u.roles().add("god")</code> → <code>User[name=neel, roles=[admin, root, god]]</code>
- Fix with a <b>compact constructor</b>:

```java
record SafeUser(String name, List<String> roles) {
    SafeUser {                                         // compact: no parameter list
        if (name == null || name.isBlank()) throw new IllegalArgumentException("name required");
        roles = List.copyOf(roles);                    // defensive copy
    }
}
// later changes to the source list → SafeUser[name=neel, roles=[admin]] ✅
```

### Why immutability (and why String is immutable)

| Benefit | Because |
| --- | --- |
| Thread-safe for free | nobody can change it → no locks needed |
| Safe HashMap keys | the hash never changes → never "lost" (see #25) |
| Can be cached and shared | String pool, <code>Integer</code> cache -128..127 |
| Easy to reason about | no surprise changes from other code |
| Security | a file path or URL String can't be changed after it's checked |
| Cost | a new object for every change → use <code>StringBuilder</code> for heavy edits |

### 🧪 Practice: 12 step-throughs

<embed source="notion-file-block://43435d09-e1ea-815f-8c94-e5e1c7f14311/1582bf82-ec77-4896-a125-45417fdf5226?space_id=87eebb4e-e9da-41ee-8abb-fc9e15040afc&name=oop17-immutability-practice.html">
#17 Immutability practice: 12 programs
</embed>

<callout icon="⚠️" color="yellow_bg">
<b>Gotchas</b>

- <code>final List<Integer> l = new ArrayList<>(); l.add(1);</code> works → final freezes the <b>arrow</b>, not the object
- <code>Collections.unmodifiableList(x)</code> is a <b>view</b>: changes to <code>x</code> still show through · <code>List.copyOf</code> is a real copy
- Records are only shallowly immutable → copy mutable components in a compact constructor
</callout>

### 🔴 Deep dive · SDE-2

- 🧵 <b>Immutability + the memory model</b> → <code>final</code> fields are guaranteed visible, fully set, to any thread that sees the object, even without locks (safe publication) → mutable objects need <code>volatile</code>/locks for the same guarantee (#64)
- 📋 <b>Immutable collections (</b><b><code>List.of</code></b><b>, </b><b><code>Set.of</code></b><b>, </b><b><code>Map.of</code></b><b>, </b><b><code>copyOf</code></b><b>)</b>
  - reject <code>null</code> elements <b>and</b> even <code>contains(null)</code> → NPE
  - <code>List.copyOf</code> of something already immutable returns the same object (no copy)
  - <code>Set.of</code>/<code>Map.of</code> iteration order is randomised per JVM run → never depend on it
- 🔁 <b>"Withers"</b> → <code>order.withItem(x)</code> returns a modified copy → the immutable equivalent of a setter (records + compact constructor make this cheap to write)
- 🧱 <b>Deep immutability</b> → <code>final int[]</code> or a <code>final</code> list field is still mutable inside → copy in, copy (or wrap) out, or store immutable types only
- 🏗️ <b>Many fields?</b> → Builder pattern to construct, immutable object as the result (LLD track)

```java
List.of("a", null);                     // NPE
List.of("a").contains(null);            // NPE
List<String> view = Collections.unmodifiableList(src), copy = List.copyOf(src); src.add("b");
record Order(String id, List<String> items) { Order { items = List.copyOf(items); }
    Order withItem(String i) { List<String> n = new ArrayList<>(items); n.add(i); return new Order(id, n); } }
```

```javascript
List.of with null → NPE
List.of(...).contains(null) → NPE (immutable collections reject null queries)
after source changes: unmodifiableList view = [a, b] · List.copyOf = [a]
List.copyOf of an already-immutable list returns the same object: true
wither returns a new record: [pen] → [pen, ink]
final array field still mutable: [99, 2]
```

<callout icon="🎤" color="purple_bg">
<b>Interview answer</b> → an immutable class is final, with private final fields and no setters, makes defensive copies of mutable inputs and outputs, and returns new instances for changes. That gives thread safety, safe hash keys and caching (that's why String is immutable). Records generate the boilerplate but are only shallowly immutable, so copy mutable components in a compact constructor.
</callout>

---

## 🎯 Traps

<callout icon="🎯" color="red_bg">
<b>Read this before an interview</b> → the questions that catch people (and me) in this section, all verified
</callout>

| Code / question | Answer | Rule |
| --- | --- | --- |
| field with no keyword, used from another package | ❌ compile error | no keyword = package-private, not public |
| other-package subclass: <code>new Parent().x</code> (protected) | ❌ compile error | only through its own type (<code>this.x</code> ✅) |
| two interfaces with the same <code>default</code> method | ❌ compile error until you override | pick one with <code>X.super.m()</code> |
| class method vs interface default | class wins | rule 1 of the diamond |
| <code>Animal x = new Dog(); x.sound()</code> | Dog's | overridden → the object decides at runtime |
| <code>x.name</code> / <code>x.staticMethod()</code> | Animal's | fields and statics are hidden → the reference type decides |
| <code>x.feed("hi")</code>, <code>feed(String)</code> only in Dog | <code>feed(Object)</code> | overloads are picked at compile time from the reference type |
| override narrows access / throws a wider checked exception | ❌ compile error | access same or wider · checked same, narrower or none |
| <code>new Outer.Inner()</code> | ❌ compile error | inner needs <code>outer.new Inner()</code> |
| <code>this</code> in an anonymous class vs a lambda | the anonymous object vs the enclosing object | a lambda is not a new class instance |
| <code>equals(Point p)</code> | overload, not override | HashSet ignores it → use <code>Object o</code>  • <code>@Override</code> |
| <code>equals</code> without <code>hashCode</code> | <code>contains</code> → false | equal objects must have equal hashes |
| <code>Pair</code> with <code>instanceof</code>, <code>Pair3</code> adds <code>z</code> | <code>a.equals(b)</code> true, <code>b.equals(a)</code> false | use <code>getClass()</code> in both + <code>super.equals(o)</code> |
| <code>final List l = new ArrayList&lt;&gt;(); l.add(1);</code> | ✅ works | <code>final</code> locks the arrow, not the object |
| record with a <code>List</code> field, caller changes the list | the record changes too | shallow → <code>List.copyOf</code> in a compact constructor |
| <code>setAccessible(true)</code> on a private field | works on your classes | access modifiers are compile-time; JPMS blocks JDK internals |
| add an abstract method to a published interface | old implementors → <code>AbstractMethodError</code> | add a <code>default</code> instead |
| overridable method called from a constructor | sees <code>null</code>/0 subclass fields | never call overridables in constructors |
| <code>Square extends Rect</code> with linked setters | breaks callers | Liskov: keep the parent's contract |
| mutate a key field after <code>set.add(p)</code> | <code>contains(p)</code> false | keys must be immutable |
| <code>List.of("a").contains(null)</code> | NPE | immutable collections reject null |
| non-capturing lambda evaluated twice | same object | capturing ones allocate each time |
