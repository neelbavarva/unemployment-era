<content>
<callout icon="🔨" color="gray_bg">
<b>Creational Patterns</b> · LLD Roadmap #17–#21 · every code block and step-through was compiled and run · last-minute revision → <b>🎯 Traps</b> at the bottom
</callout>

<callout icon="🪜" color="gray_bg">
<b>How every topic is ordered: easy → deep</b>

- 🟢 <b>TL;DR + 🧠 Why it exists</b> → the core idea and the problem it solves
- 🟡 <b>Diagram, verified example, tables</b> → working level
- 🔴 <b>Deep dive · SDE-2</b> → the follow-ups FAANG / top-startup interviewers push on
- 🎤 <b>Interview answer</b> → say it out loud
</callout>

<table-of-contents color="gray" />

---

## 🧭 What creational patterns are about

- ❌ <code>new ConcreteClass()</code> = strongest coupling in Java → caller tied to one class, its constructor, its arguments
- ✅ Creational patterns control <b>who</b> creates, <b>how many</b>, <b>which</b> class → the rest of the code depends on interfaces and doesn't change when those decisions do

<image source="notion-file-block://43835d09-e1ea-81c5-bc1e-fe9199c4abf5/3f1b6fae-f075-446e-97db-b4e465b09951?space_id=87eebb4e-e9da-41ee-8abb-fc9e15040afc&name=cre-07-pick-creational.svg">
Decision flow: one instance → Singleton, many optional fields → Builder, copy an existing object → Prototype, matching family → Abstract Factory, otherwise Factory / Factory Method
</image>

---

## 17 · Singleton

<callout icon="💡" color="blue_bg">
<b>TL;DR</b>

- Exactly <b>one instance</b> of a class, with one global access point
- Recipe: <code>private</code> constructor + <code>private static</code> instance + <code>static get()</code>
- Lazy creation must be thread-safe: holder idiom, enum, or double-checked locking with <code>volatile</code>
- Use sparingly: it's global state, which hurts testing
</callout>

### 🧠 Why it exists

- ❌ <b>Problem</b> → some things <b>are</b> unique (config, connection pool, registry) · two instances = two sources of truth (2 pools × 50 connections, caches disagreeing)
- ✅ <b>Singleton</b> → the class enforces "only one" instead of trusting callers
  - <code>private</code> constructor = enforcement (no outside <code>new</code>)
  - <code>static</code> field = the single slot · <code>get()</code> = the only door
- ⚠️ <b>Thread safety is the hard part</b> → lazy init = check-then-act → two threads both see <code>null</code> → two instances
- <b>Holder idiom works because</b> → nested class loads on first use + JVM initialises a class <b>once, under a lock</b> → lazy + safe, no locking code
- 👎 <b>Why called an anti-pattern</b> → global state via static call = hidden dependency, can't swap in tests → prefer one instance managed + injected (Spring beans)

<image source="notion-file-block://43835d09-e1ea-81c3-89b5-e8c7b8f17139/2d74510d-73e4-4b96-bbe4-d1368486c735?space_id=87eebb4e-e9da-41ee-8abb-fc9e15040afc&name=cre-01-singleton.svg">
Three services all calling getInstance() and receiving the same single ConfigManager object; direct new is blocked by the private constructor
</image>

<image source="notion-file-block://43835d09-e1ea-81a4-8c33-f37fb84b0b40/055c67ad-dade-42fd-a076-280ab4caf94d?space_id=87eebb4e-e9da-41ee-8abb-fc9e15040afc&name=cre-02-singleton-race.svg">
Timeline of two threads both seeing instance == null and each creating an object, so the first instance is lost
</image>

### Verified example: holder idiom

```java
class Config {
    private Config() { System.out.println("Config created"); }
    private static class Holder { static final Config INSTANCE = new Config(); }   // loaded on first use
    static Config get() { return Holder.INSTANCE; }
}
System.out.println("app started");   // app started   (nothing created yet)
Config a = Config.get();             // Config created
Config b = Config.get();
System.out.println(a == b);          // true
new Config();                        // ❌ compile error: Config() has private access in Config
```

| Variant | Lazy? | Thread-safe? | Note |
| --- | --- | --- | --- |
| Eager <code>static final</code> field | ❌ | ✅ | simplest; fine if creation is cheap |
| <code>synchronized get()</code> | ✅ | ✅ | locks on every call |
| Double-checked locking | ✅ | ✅ only with <code>volatile</code> | without it, another thread can see a half-built object |
| Holder idiom | ✅ | ✅ | the JVM's class-init lock does the work |
| <code>enum</code> | ❌ | ✅ | also safe against reflection and serialization |

<callout icon="⚠️" color="yellow_bg">
<b>Gotchas</b>

- Double-checked locking without <code>volatile</code> is broken
- Reflection and deserialization can create a second instance (except with <code>enum</code>)
- Static access hides dependencies: inject the single instance instead where you can
</callout>

### 🔴 Deep dive · SDE-2

- <b>Double-checked locking, written correctly</b>

```java
class Dcl {
    private static volatile Dcl instance;            // volatile: no half-built object visible
    private Dcl() { }
    static Dcl get() {
        Dcl local = instance;                        // 1 volatile read on the fast path
        if (local == null) {
            synchronized (Dcl.class) {
                local = instance;                    // re-check inside the lock
                if (local == null) instance = local = new Dcl();
            }
        }
        return local;
    }
}
```

- <b>Why </b><b><code>volatile</code></b> → <code>new</code> = allocate → construct → publish, and the CPU / JIT may publish <b>before</b> constructing → another thread sees a non-null, half-built object → <code>volatile</code> forbids that reordering (happens-before)
- <b>Breaking a singleton</b> (classic follow-up)

```java
Constructor<Dcl> c = Dcl.class.getDeclaredConstructor();
c.setAccessible(true);
c.newInstance() != Dcl.get()        // true → reflection made a 2nd instance ❌
// same trick on an enum → IllegalArgumentException: enum blocked ✅
```

- <b>Defences</b>
  - reflection → throw from the constructor if an instance exists, or use <code>enum</code>
  - serialization → deserializing creates a new object → add <code>readResolve() { return INSTANCE; }</code>, or use <code>enum</code>
  - class loaders → one instance <b>per class loader</b>, not per JVM
- <b>Spring singleton ≠ GoF singleton</b> → Spring = one bean per container, constructor still public, injected → testable · GoF = one per class loader, enforced statically
- <b>The instance's own state</b> → one shared object used by all threads → its mutable fields need thread safety too (<code>ConcurrentHashMap</code>, atomics)

<callout icon="🎤" color="purple_bg">
<b>Interview answer</b> → Singleton guarantees one instance with a global access point, using a private constructor and a static accessor. The hard part is lazy creation under concurrency: I'd use the holder idiom or an enum, or double-checked locking with volatile. I use it sparingly because static global state hides dependencies; in Spring I'd rely on singleton-scoped beans that are injected.
</callout>

---

## 18 · Factory Method

<callout icon="💡" color="blue_bg">
<b>TL;DR</b>

- Callers ask for a product through an interface; they never <code>new</code> the concrete class
- <b>Simple factory</b>: one method maps a type to a class
- <b>Factory Method</b> (GoF): an abstract creator defines the workflow, subclasses override one creation method
- The creation decision lives in one place
</callout>

### 🧠 Why it exists

- ❌ <b>Problem</b> → every scattered <code>new EmailNotifier()</code> knows the concrete class
- 💥 <b>Add WhatsApp / rename / change constructor</b> → every one of those places changes
- ✅ <b>Factory</b> → that knowledge in <b>one place</b> → callers know only <code>Notifier</code> (DIP) · products grow without touching callers (OCP)
- <b>GoF Factory Method</b> → parent owns the workflow (validate → create → send), leaves one step to subclasses: <i>which object to create</i>
- <b>Why it's a method, not a class</b> → it's the creation hook inside a template = Template Method applied to creation

<image source="notion-file-block://43835d09-e1ea-8175-833d-ccdc996bc90a/9aa59bb7-ef33-4cb6-82dd-c80676bc0d05?space_id=87eebb4e-e9da-41ee-8abb-fc9e15040afc&name=cre-03-factory-method.svg">
Abstract NotificationService with an abstract createNotifier(); Email and SMS subclasses override it to create the matching Notifier
</image>

### Verified examples

```java
// Simple factory: one place maps a channel to a class
static Notifier create(String channel) {
    return switch (channel) {
        case "EMAIL" -> new EmailNotifier();
        case "SMS" -> new SmsNotifier();
        default -> throw new IllegalArgumentException("unknown channel " + channel);
    };
}

// Factory Method: subclasses decide what to create, the parent owns the flow
abstract class NotificationService {
    protected abstract Notifier createNotifier();                 // the factory method
    public final void notifyUser(String to, String msg) {
        if (to.isBlank()) throw new IllegalArgumentException("no recipient");
        createNotifier().send(to, msg);
    }
}
class SmsNotificationService extends NotificationService {
    protected Notifier createNotifier() { return new SmsNotifier(); }
}
new EmailNotificationService().notifyUser("neel", "invoice ready");   // EMAIL to neel: invoice ready
new SmsNotificationService().notifyUser("neel", "OTP 4821");          // SMS to neel: OTP 4821
```

### 🔴 Deep dive · SDE-2

- <b>Registry factory</b> → replaces the <code>switch</code>: new products register themselves, the factory never changes (OCP)

```java
class NotifierFactory {
    private final Map<String, Supplier<Notifier>> registry = new HashMap<>();
    void register(String channel, Supplier<Notifier> creator) { registry.put(channel, creator); }
    Notifier create(String channel) {
        Supplier<Notifier> s = registry.get(channel);
        if (s == null) throw new IllegalArgumentException("unknown channel " + channel);
        return s.get();
    }
}
f.register("WHATSAPP", () -> to -> "whatsapp to " + to);   // new channel, no switch edited
f.create("WHATSAPP").send("neel");                          // whatsapp to neel
```

- <b>Static factory methods</b> (Effective Java item 1) → <code>Integer.valueOf</code>, <code>List.of</code>, <code>Optional.empty()</code>
  - have names (<code>Money.ofRupees(5)</code> vs <code>new Money(500)</code>)
  - can return a cached instance → <code>Integer.valueOf(100) == Integer.valueOf(100)</code> is <code>true</code> (verified)
  - can return any subtype, even a hidden one (<code>List.of</code> returns internal immutable classes)
- <b>Factory vs constructor</b> → use a factory when creation needs a decision, caching, or a subtype · a plain constructor otherwise (KISS)
- <b>In Spring</b> → the container is the factory: <code>@Bean</code> methods are factory methods · <code>ServiceLoader</code> is the JDK's plugin factory

<callout icon="🎤" color="purple_bg">
<b>Interview answer</b> → a factory centralises the decision of which concrete class to instantiate, so callers depend only on the product interface. A simple factory maps a key to a class; the GoF Factory Method lets the parent class own the workflow and subclasses override one creation method. Either way, adding a product doesn't change the callers.
</callout>

---

## 19 · Abstract Factory

<callout icon="💡" color="blue_bg">
<b>TL;DR</b>

- A factory that creates a <b>family</b> of related products that must match
- One factory per family (Razorpay, Stripe), one method per product (payment, refund)
- Pick the family once; mixing families becomes impossible
- Easy to add a family, hard to add a product
</callout>

### 🧠 Why it exists

- ❌ <b>Problem</b> → some objects only work in matching sets (Razorpay payment → Razorpay refund, dark button + dark checkbox)
- 💥 <b>Separate factories per product</b> → nothing stops Razorpay payment + Stripe refund → runtime bug
- ✅ <b>Abstract Factory</b> → the <b>family</b> is the unit of choice → client gets one factory, every product from it → "remember to match" becomes "impossible to mismatch"
- ⚖️ <b>Built-in cost</b> → every factory implements every product → new family = 1 class (easy) · new product = edit every factory (hard)

<image source="notion-file-block://43835d09-e1ea-81b6-ab5d-efebfa76888e/84b36340-1b49-4e35-bfd2-65036a140ff4?space_id=87eebb4e-e9da-41ee-8abb-fc9e15040afc&name=cre-04-abstract-factory.svg">
RazorpayFactory and StripeFactory each produce a matching payment and refund; a mixed Razorpay payment with Stripe refund never happens
</image>

### Verified example

```java
interface UiFactory { Button button(); Checkbox checkbox(); }
class DarkFactory implements UiFactory {
    public Button button() { return () -> "dark button"; }
    public Checkbox checkbox() { return () -> "dark checkbox"; }
}
class Screen {
    private final Button b; private final Checkbox c;
    Screen(UiFactory f) { b = f.button(); c = f.checkbox(); }    // both parts from ONE family
    String render() { return b.draw() + " + " + c.draw(); }
}
new Screen(new DarkFactory()).render();    // dark button + dark checkbox
new Screen(new LightFactory()).render();   // light button + light checkbox
```

|  | Factory Method | Abstract Factory |
| --- | --- | --- |
| Creates | one product | a family of related products |
| Varies by | subclass overriding one method | passing a different factory object |
| Mechanism | inheritance | composition |

### 🔴 Deep dive · SDE-2

- <b>Who picks the factory?</b> → once, at the edge: config, a Spring profile (<code>@Profile("stripe")</code>), or a tenant setting → the rest of the code only sees <code>PaymentFactory</code>
- <b>Each concrete factory is usually stateless</b> → one instance (a singleton bean) is enough
- <b>JDK examples</b> → <code>DocumentBuilderFactory</code>, JDBC's <code>Connection</code> creating matching <code>Statement</code>s
- <b>Multi-tenant / multi-region systems</b> → a factory per provider keeps a tenant's payment, refund and payout clients consistent
- <b>When not to</b> → if products don't need to match, independent factories (or DI) are simpler

<callout icon="🎤" color="purple_bg">
<b>Interview answer</b> → Abstract Factory provides an interface for creating families of related objects without naming concrete classes. The client is given one factory, so all its products are guaranteed to match, like a payment and refund from the same gateway. Adding a family is easy, adding a product type requires changing every factory.
</callout>

---

## 20 · Builder

<callout icon="💡" color="blue_bg">
<b>TL;DR</b>

- Construct an object step by step, then <code>build()</code> once
- Required values in the builder's constructor, optional ones as named, chainable methods
- <code>build()</code> validates; the product is immutable (all fields <code>final</code>, no setters)
- Replaces telescoping constructors and half-built objects
</callout>

### 🧠 Why it exists

- ❌ <b>Many fields, mostly optional → two bad options</b>
  - telescoping constructor <code>new Request(url, "POST", 500, null, true, false, 3)</code> → unreadable, swapped ints still compile
  - setters → readable, but object exists half-built / invalid and stays mutable
- ✅ <b>Builder</b> → separates <b>collecting</b> values from <b>creating</b> the object
  - named, chainable methods → readable call site
  - object created only in <code>build()</code> after validation, private constructor, <code>final</code> fields
- 🔑 <b>Result</b> → invalid / half-built instance never exists · immutable → thread-safe to share

<image source="notion-file-block://43835d09-e1ea-81f1-8d51-c46e17506577/8fc98690-d5ea-4823-820e-2f362dc3ec90?space_id=87eebb4e-e9da-41ee-8abb-fc9e15040afc&name=cre-05-builder.svg">
Builder chain: required fields, optional method and retries calls, then build() validates and returns an immutable PaymentRequest
</image>

### Verified example

```java
class HttpRequest {
    private final String url; private final String method; private final int timeoutMs;
    private HttpRequest(Builder b) { url = b.url; method = b.method; timeoutMs = b.timeoutMs; }
    static Builder to(String url) { return new Builder(url); }
    static class Builder {
        private final String url; private String method = "GET"; private int timeoutMs = 3000;
        private Builder(String url) { this.url = url; }
        Builder method(String m) { this.method = m; return this; }
        Builder timeout(int ms) { this.timeoutMs = ms; return this; }
        HttpRequest build() {
            if (timeoutMs <= 0) throw new IllegalStateException("timeout must be > 0");
            return new HttpRequest(this);
        }
    }
}
HttpRequest.to("/pay").method("POST").timeout(500).build();   // POST /pay (500ms)
HttpRequest.to("/health").build();                            // GET /health (3000ms)
HttpRequest.to("/x").timeout(0).build();                      // IllegalStateException: timeout must be > 0
```

<callout icon="⚠️" color="yellow_bg">
<b>Gotchas</b>

- Validate in <code>build()</code>, not in each setter: some rules involve several fields
- Lombok <code>@Builder</code> and records generate much of this, but you should be able to write it by hand
</callout>

### 🔴 Deep dive · SDE-2

- <b>Few fields? use a record</b> → validation in the compact constructor, immutability built in

```java
record Money(long paise, String currency) {
    Money {                                            // compact constructor: validate once
        if (paise < 0) throw new IllegalArgumentException("negative amount");
        Objects.requireNonNull(currency);
    }
    Money plus(Money o) { return new Money(paise + o.paise, currency); }
}
record Order(String id, List<String> items) {
    Order { items = List.copyOf(items); }              // records are only shallowly immutable
}
new Money(500, "INR").plus(new Money(250, "INR"))   // Money[paise=750, currency=INR]
items.add("hack");  o.items()                       // [kb] → the copy protected it
new Money(-1, "INR")                                // negative amount
```

- <b>Record vs Builder</b> → record for ≤ \~5 mostly-required fields · Builder for many optional fields or step-by-step assembly
- <b>Thread safety</b> → the builder is mutable and single-thread · the built object is immutable and shareable
- <b>"Modify" an immutable object</b> → <code>toBuilder()</code> (Lombok) or <code>withX()</code> methods return a changed copy
- <b>Builders in subclasses</b> → need a generic self-type (<code>Builder&lt;T extends Builder&lt;T&gt;&gt;</code>) so chained calls keep the subclass type — know it exists, rarely coded in interviews

<callout icon="🎤" color="purple_bg">
<b>Interview answer</b> → Builder separates collecting construction parameters from creating the object. It gives a readable, named call site instead of telescoping constructors, validates everything once in build(), and produces an immutable object, so no half-built or invalid instance ever exists.
</callout>

---

## 21 · Prototype

<callout icon="💡" color="blue_bg">
<b>TL;DR</b>

- Create a new object by <b>copying</b> an existing, ready one instead of building it from scratch with <code>new</code>
- Each class implements <code>copy()</code> → callers can duplicate any object <b>without knowing its concrete class</b>
- <b>Shallow copy</b> → new outer object, but inner mutable objects are <b>shared</b> · <b>deep copy</b> → inner mutable objects copied too
- Often paired with a <b>registry</b> of ready-made templates that hands out copies
- Write <code>copy()</code> with a copy constructor, not <code>clone()</code>
</callout>

### 🧠 Why it exists

- ❌ <b>Problem 1: expensive setup</b> → some objects take many steps to configure (an invoice template with sections, fonts and tax rules, a game unit with stats, an object loaded from the DB) → rebuilding each one from scratch is slow and repetitive
- ❌ <b>Problem 2: you don't know the class</b> → you hold a <code>Shape</code> (could be a Circle, Rect…) and need a duplicate → <code>new ???()</code> is impossible without <code>instanceof</code> checks for every type
- ✅ <b>Prototype</b> → the object copies <b>itself</b>: <code>shape.copy()</code>
  - the object knows its own class and fields, so it's the only one that can copy itself correctly (Information Expert)
  - polymorphism picks the right <code>copy()</code> → Circle copies as a Circle, Rect as a Rect
  - start from a ready object, tweak only what differs
- ⚠️ <b>The real difficulty: shallow vs deep</b> → fields that hold objects hold <i>references</i> → copying the field copies the arrow, not the object (01 · OOP #1)
  - immutable parts (<code>String</code>, records) → safe to share
  - mutable parts (<code>List</code>, a <code>Style</code> object) → must be copied, or the copy and the original stay linked
- 👎 <b>Why not </b><b><code>clone()</code></b> → <code>Cloneable</code> has no <code>clone()</code> method of its own · <code>Object.clone()</code> is shallow by default · skips constructors (no validation) · throws a checked exception → a copy constructor says exactly what gets copied

### How it works: 3 parts

| Part | What it is | In the example below |
| --- | --- | --- |
| Prototype interface | declares <code>copy()</code> | <code>Shape</code> |
| Concrete prototypes | implement <code>copy()</code>, usually via a copy constructor | <code>Circle</code>, <code>Rect</code> |
| Registry (optional) | stores ready-made originals, hands out copies by key | <code>TemplateRegistry</code> |

<image source="notion-file-block://43835d09-e1ea-816a-a6d4-eb3962badd26/b4e9fe5f-3a80-410f-a441-d797bce6673b?space_id=87eebb4e-e9da-41ee-8abb-fc9e15040afc&name=cre-06-shallow-deep.svg">
Shallow copy: original and copy point at one shared sections list. Deep copy: each has its own list
</image>

### Verified example 1: copy without knowing the class

```java
interface Shape { Shape copy(); String describe(); }

class Circle implements Shape {
    final int radius; final String color;
    Circle(int r, String c) { radius = r; color = c; }
    Circle(Circle other) { this(other.radius, other.color); }   // copy constructor
    public Shape copy() { return new Circle(this); }
    public String describe() { return color + " circle r=" + radius; }
}
class Rect implements Shape {
    final int w, h;
    Rect(int w, int h) { this.w = w; this.h = h; }
    public Shape copy() { return new Rect(w, h); }
    public String describe() { return "rect " + w + "x" + h; }
}

List<Shape> canvas = List.of(new Circle(5, "red"), new Rect(2, 3));
List<Shape> duplicated = new ArrayList<>();
for (Shape s : canvas) duplicated.add(s.copy());     // no instanceof, no new Circle(...) here
// red circle r=5 · rect 2x3
canvas.get(0) != duplicated.get(0)                   // true → real new objects
```

- 🔑 The loop never names <code>Circle</code> or <code>Rect</code> → add a <code>Triangle</code> with its own <code>copy()</code> and the loop still works (OCP)

### Verified example 2: shallow vs deep copy

```java
class Style { String font; Style(String f) { font = f; } Style(Style o) { font = o.font; } }
class Document {
    String title; final List<String> sections; final Style style;
    Document shallowCopy() { return new Document(title, sections, style); }        // shares list + style
    Document deepCopy() {
        return new Document(title, new ArrayList<>(sections), new Style(style));    // own copies
    }
}

// shallow
Document s = base.shallowCopy();
s.title = "Invoice #2"; s.sections.add("footer"); s.style.font = "Comic Sans";
base.title + " | " + base.sections + " | " + base.style.font
// Invoice | [header, items, footer] | Comic Sans
//   ↑ title safe   ↑ list leaked          ↑ style leaked

// deep
Document d = base2.deepCopy();
d.sections.add("footer"); d.style.font = "Comic Sans";
// base2: [header, items] Arial | copy: [header, items, footer] Comic Sans ✅ independent
```

- <b>Why the title was safe even in the shallow copy</b> → <code>s.title = "Invoice #2"</code> points the <b>copy's own field</b> at a new String · <code>s.sections.add(...)</code> changes the <b>shared object</b> both fields point to
- 📏 <b>Rule</b> → reassigning a field is always safe · mutating a shared mutable object leaks into the original

### Verified example 3: prototype registry

```java
class TemplateRegistry {
    private final Map<String, Document> templates = new HashMap<>();
    void register(String key, Document d) { templates.put(key, d); }
    Document create(String key) { return templates.get(key).deepCopy(); }   // never hand out the original
}
reg.register("invoice", base2);
Document a = reg.create("invoice"), b = reg.create("invoice");
a.sections.add("GST note");
// a: [header, items, GST note] | b: [header, items] | original: [header, items]
```

- Configure the expensive original <b>once</b> → every caller gets a cheap, independent copy
- Handing out the original instead of a copy would let one caller corrupt everyone's template

### When to use it

| Use Prototype when | Use something else when |
| --- | --- |
| setup is expensive or has many steps | construction is cheap → just <code>new</code> |
| you must duplicate objects known only by an interface | you know the class → a constructor is clearer |
| many objects start from a few presets (templates, game units, configs) | you assemble from many optional parts → Builder |

### 🔴 Deep dive · SDE-2

- <b>Deep copy of a graph</b> → objects that reference each other (or cycles) → keep an identity map (original → copy) so shared nodes are copied once and cycles don't loop forever
- <b>Prototype registry</b> → <code>Map&lt;String, Template&gt;</code> of preconfigured objects → <code>registry.get("invoice").deepCopy()</code>
- <b>Immutable parts never need copying</b> → another reason to make value objects immutable
- <b>Spring "prototype" scope ≠ this pattern</b> → it just means a new bean per injection, no copying
- <b>Serialization-based deep copy</b> → works for any graph but is slow and needs <code>Serializable</code> → avoid in hot paths

<callout icon="🎤" color="purple_bg">
<b>Interview answer</b> → Prototype creates new objects by copying an existing, configured one. Each class implements copy(), so callers can duplicate objects through an interface without knowing the concrete class, and a registry can hand out copies of preset templates. The key decision is shallow versus deep copy: a shallow copy shares inner mutable objects with the original, so I deep-copy mutable fields, using a copy constructor rather than clone().
</callout>

---

## 21.5 · Also asked: Object Pool & DI

- <b>Object Pool</b> → reuse expensive objects instead of creating them per request
  - examples: DB connection pools (HikariCP), thread pools (<code>ExecutorService</code>)
  - why → creating a DB connection costs a network handshake + auth → too slow per request
  - must-handle → max size, timeout when empty, validating/resetting objects on return, leaks when callers forget to return
- <b>Dependency Injection as the modern creational layer</b> → the container decides which class, how many (scope) and when → most hand-written Singletons and Factories disappear in Spring apps · patterns still matter for <b>domain</b> objects created at runtime (orders, notifications)

---

## 🧪 Practice: 7 step-throughs

Singleton, factory, abstract factory, builder and prototype, step by step: variables, heap objects, output and compile errors. ✕ = compile-error case · ← → keys work.

<embed source="notion-file-block://43835d09-e1ea-810e-8aa8-f5fcfc8263ed/e3dff8ab-ed6f-487a-bf50-fab69f1f3600?space_id=87eebb4e-e9da-41ee-8abb-fc9e15040afc&name=lld04-creational-practice.html">
Creational Patterns practice: 7 programs
</embed>

---

## 🎯 Traps

<callout icon="🎯" color="red_bg">
<b>Read this before an interview</b> → the questions that catch people on creational patterns, all verified
</callout>

| Code / question | Answer | Rule |
| --- | --- | --- |
| <code>new Config()</code> with a private constructor | ❌ compile error | that's what enforces one instance |
| Lazy <code>if (instance == null)</code> with 2 threads | can create two instances | check-then-act race |
| Double-checked locking without <code>volatile</code> | broken | another thread can see a half-built object |
| Holder idiom: when is the instance created? | on the first <code>get()</code> | the JVM initialises the nested class once, under a lock |
| Safest Singleton vs reflection / serialization | <code>enum</code> |  |
| Factory Method vs Abstract Factory | one product via subclass · a family via a factory object |  |
| Adding a new product to an Abstract Factory | every factory changes | adding a family is easy |
| Builder: where does validation go? | <code>build()</code> | cross-field rules, no invalid instance |
| Shallow copy, then add to <code>copy.sections</code> | the original changes too | references are copied |
| <code>clone()</code> | shallow by default, skips constructors | prefer a copy constructor |
| Reflection + <code>setAccessible(true)</code> on a private constructor | a second instance | guard in the constructor or use <code>enum</code> |
| Deserializing a singleton | a new instance | <code>readResolve()</code> or <code>enum</code> |
| Spring singleton vs GoF singleton | per container vs per class loader | Spring's is injected and testable |
| <code>Integer.valueOf(100) == Integer.valueOf(100)</code> | <code>true</code> | static factory returning a cached instance |
| Record with a <code>List</code> field → immutable? | shallowly only | copy in the compact constructor |
| Spring prototype scope = Prototype pattern? | no | it's "new bean per injection", not copying |
</content>
