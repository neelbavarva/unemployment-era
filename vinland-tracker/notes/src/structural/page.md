<content>
<callout icon="🧩" color="gray_bg">
<b>Structural Patterns</b> · LLD Roadmap #22–#28 · every code block and step-through was compiled and run · last-minute revision → <b>🎯 Traps</b> at the bottom
</callout>

<callout icon="🪜" color="gray_bg">
<b>How every topic is ordered: easy → deep</b>

- 🟢 <b>TL;DR + 🧠 Why it exists</b> → the core idea and the problem it solves
- 🟡 <b>Diagram, verified example</b> → working level
- 🔴 <b>Deep dive · SDE-2</b> → the follow-ups FAANG / top-startup interviewers push on
- 🎤 <b>Interview answer</b> → say it out loud
</callout>

<table-of-contents color="gray" />

---

## 🧭 What structural patterns are about

- 🎯 <b>Question</b> → once objects exist, how do they fit together?
- 🔑 <b>Same move every time</b> → an object that holds another and sits in front of it
- <b>Different problems</b> → doesn't fit (Adapter) · add behaviour (Decorator) · too complex (Facade) · control access (Proxy) · trees (Composite) · two independent axes (Bridge) · memory (Flyweight)
- → tell them apart by <b>intent</b>, not shape

| Pattern | Same interface as the wrapped object? | Purpose |
| --- | --- | --- |
| Adapter | ❌ converts to a different one | make it fit |
| Decorator | ✅ | add behaviour |
| Proxy | ✅ | control access |
| Facade | ❌ new, simpler one | hide complexity |

---

## 22 · Adapter

<callout icon="💡" color="blue_bg">
<b>TL;DR</b>

- Makes an existing class fit the interface your code expects
- Implements <b>your</b> interface, holds the foreign object, translates each call
- Use for third-party SDKs and legacy code you can't edit
- Object adapter (composition) is preferred over class adapter (inheritance)
</callout>

### 🧠 Why it exists

- ❌ <b>Problem</b> → your code speaks your interface (<code>pay(rupees)</code>) · the SDK speaks its own (<code>makePayment(paise, currency)</code>) and you can't edit it
- 💥 <b>Call the SDK directly</b> → vendor details spread everywhere → switch vendor = edit every caller
- ✅ <b>Adapter</b> → translation in one class
  - <b>implements your interface</b> → nobody else knows a vendor exists
  - <b>holds the vendor object</b> → converts each call (rupees → paise, rename, add currency)
- 🔑 <b>Switching vendors</b> = one new adapter · DIP in practice: the outside world is adapted to your interface

<image source="notion-file-block://43835d09-e1ea-816d-b961-dc21c6888a7b/76e8c0b6-ec1e-4b11-b214-afc71cc2ef0c?space_id=87eebb4e-e9da-41ee-8abb-fc9e15040afc&name=str-01-adapter.svg">
CheckoutService depends on our PaymentGateway interface; LegacyBankAdapter implements it and converts rupees to paise for the third-party LegacyBankApi
</image>

### Verified example

```java
interface PaymentGateway { String pay(int rupees); }          // ours
class StripeSdk {                                               // theirs, can't edit
    String makePayment(long paise, String currency) { return "stripe charged " + paise + " " + currency; }
}
class StripeAdapter implements PaymentGateway {
    private final StripeSdk sdk;
    StripeAdapter(StripeSdk sdk) { this.sdk = sdk; }
    public String pay(int rupees) { return sdk.makePayment(rupees * 100L, "INR"); }   // translate
}
new Checkout(new StripeAdapter(new StripeSdk())).complete(499);   // stripe charged 49900 INR
```

### 🔴 Deep dive · SDE-2

- <b>Object vs class adapter</b> → object adapter holds the adaptee (works with any subclass, can adapt several) · class adapter extends it (only one, exposes the adaptee's methods) → prefer object
- <b>Translate everything at the boundary</b> → names, units (₹ → paise), errors (<code>StripeException</code> → your <code>PaymentFailedException</code>), status codes → nothing vendor-specific leaks in
- <b>Anti-corruption layer</b> (DDD) → an adapter layer in front of a legacy system or vendor so their model doesn't corrupt yours
- <b>JDK examples</b> → <code>Arrays.asList</code> (array → <code>List</code>) · <code>InputStreamReader</code> (bytes → characters)
- <b>Keep it dumb</b> → adapters translate, they don't hold business rules · test each with contract tests against the vendor sandbox

<callout icon="🎤" color="purple_bg">
<b>Interview answer</b> → Adapter converts the interface of an existing class into the one clients expect. I implement our interface, hold the third-party object and translate each call, so vendor details stay in one class and switching vendors means writing a new adapter. I prefer the object adapter (composition) over subclassing.
</callout>

---

## 23 · Decorator

<callout icon="💡" color="blue_bg">
<b>TL;DR</b>

- Adds behaviour by <b>wrapping</b> an object that has the same interface
- Each decorator IS-A component and HAS-A component; it does its bit and delegates
- Stack them at runtime in any order and combination
- N features = N classes instead of 2ⁿ subclasses
</callout>

### 🧠 Why it exists

- ❌ <b>Problem</b> → optional features (logging, encryption, retries) combine freely
- 💥 <b>Inheritance</b> → subclass per combination (<code>LoggedEncryptedNotifier</code>…) → 2ⁿ classes, fixed at compile time
- ✅ <b>Decorator</b> is both:
  - IS-A <code>Notifier</code> → stands anywhere a notifier is expected
  - HAS-A <code>Notifier</code> → passes the call on
- 🔑 <b>Same interface → wrappers wrap wrappers</b> → one feature per class, combination chosen at runtime by nesting
- = composition over inheritance as a pattern · Java I/O: <code>new BufferedReader(new InputStreamReader(...))</code>

<image source="notion-file-block://43835d09-e1ea-8191-a9e5-f71d76d01f6a/42dabaf5-6775-4e1c-aac4-42ee00552022?space_id=87eebb4e-e9da-41ee-8abb-fc9e15040afc&name=str-02-decorator-onion.svg">
Nested layers: Sugar wraps Milk wraps PlainCoffee; cost() asks inward and each layer adds its amount on the way out
</image>

### Verified example

```java
abstract class NotifierDecorator implements Notifier {      // IS-A Notifier
    protected final Notifier inner;                          // HAS-A Notifier
    NotifierDecorator(Notifier inner) { this.inner = inner; }
}
class Encrypted extends NotifierDecorator {
    Encrypted(Notifier n) { super(n); }
    public String send(String msg) { return inner.send("enc(" + msg + ")"); }
}
class Logged extends NotifierDecorator {
    Logged(Notifier n) { super(n); }
    public String send(String msg) { System.out.println("log: sending"); return inner.send(msg); }
}
Notifier n = new Logged(new Encrypted(new BasicNotifier()));
n.send("OTP 4821");    // prints "log: sending", returns enc(OTP 4821)
```

<callout icon="⚠️" color="yellow_bg">
<b>Gotchas</b>

- Order matters: <code>Logged(Encrypted(x))</code> logs before encrypting; reversing changes behaviour
- Decorator vs Proxy: same shape, different intent (add behaviour vs control access)
</callout>

### 🔴 Deep dive · SDE-2

- <b>Decorators you already use</b> → <code>Collections.unmodifiableList</code>, <code>synchronizedList</code>, <code>BufferedInputStream</code>
- <b>Functional decorators</b> → with one-method interfaces, composition is a one-liner

```java
Function<String, String> pipeline = trim.andThen(String::toUpperCase).andThen(s -> "[" + s + "]");
pipeline.apply("  otp 4821 ");      // [OTP 4821]
List<String> ro = Collections.unmodifiableList(base);   // a decorator over base
base.add("b");  ro                    // [a, b] → a view, not a copy: changes to base show through
ro.add("c");                          // UnsupportedOperationException → decorator blocked add
```

- <b>View vs copy</b> → <code>unmodifiableList</code> wraps (still sees base changes) · <code>List.copyOf</code> copies (frozen)
- <b>Identity is lost</b> → the wrapper isn't the original: <code>instanceof ConcreteClass</code>, <code>==</code>, and concrete-only methods stop working
- <b>Decorator vs Proxy vs Chain</b> → decorator adds behaviour and always delegates · proxy controls access and may not delegate · chain may stop and has many handlers in a list

<callout icon="🎤" color="purple_bg">
<b>Interview answer</b> → Decorator attaches responsibilities dynamically by wrapping an object in another that implements the same interface and delegates to it. Each decorator adds one feature, and they can be stacked at runtime, which avoids a subclass for every combination. Java I/O streams are the standard example.
</callout>

---

## 24 · Facade

<callout icon="💡" color="blue_bg">
<b>TL;DR</b>

- One simple entry point in front of a complex subsystem
- Knows which services to call and in what order
- Simplifies, doesn't hide: the subsystem stays usable directly
- Facade simplifies, Adapter converts
</callout>

### 🧠 Why it exists

- ❌ <b>Problem</b> → placing an order = inventory → payment → shipping → notify, in order, with error handling
- 💥 <b>Every client orchestrates it</b> (web, mobile, admin) → workflow duplicated, order drifts between copies, each client coupled to 4 services
- ✅ <b>Facade</b> → workflow in one place, one method for clients
  - clients depend on 1 interface, not the subsystem
  - step order defined once
  - subsystem can be reorganised behind it
- In Spring: a service method coordinating several repositories / clients is a facade

<image source="notion-file-block://43835d09-e1ea-81d3-a6d3-c903429b989a/a70e82e8-918e-4741-aa87-a212089b3348?space_id=87eebb4e-e9da-41ee-8abb-fc9e15040afc&name=str-04-facade.svg">
Client calls OrderFacade.placeOrder, which calls inventory, payment, shipping and notification services in order
</image>

### Verified example

```java
class OrderFacade {
    private final Inventory inv = new Inventory();
    private final Payments pay = new Payments();
    private final Shipping ship = new Shipping();
    String placeOrder(String sku, int amount) {
        if (!inv.reserve(sku)) throw new IllegalStateException("out of stock");
        pay.charge(amount);
        return ship.ship(sku);
    }
}
new OrderFacade().placeOrder("KB-1", 2499);
// reserved KB-1 · charged 2499 · shipped KB-1 → TRK-9
```

### 🔴 Deep dive · SDE-2

- <b>Facade vs Mediator</b> → facade is one-way (subsystems don't know it exists) · mediator is two-way (colleagues talk through it)
- <b>Facade at system level</b> → an API gateway / BFF is a facade over many services
- <b>Transaction boundary</b> → the facade method is a natural place for <code>@Transactional</code>: the whole workflow commits or rolls back together
- <b>Failure handling</b> → charge succeeded but shipping failed? the facade owns compensation (refund, release stock) → the seed of the Saga pattern in HLD
- <b>Keep it thin</b> → orchestration only · business rules that creep in turn it into a god class

<callout icon="🎤" color="purple_bg">
<b>Interview answer</b> → Facade provides a simple, unified interface to a complex subsystem. It encapsulates the workflow, like reserve, charge and ship, so clients make one call and aren't coupled to every service. Unlike Adapter it doesn't convert an existing interface, it defines a simpler one, and the subsystem remains accessible.
</callout>

---

## 25 · Proxy

<callout icon="💡" color="blue_bg">
<b>TL;DR</b>

- Stands in for the real object with the <b>same interface</b> and controls access to it
- Kinds: virtual (lazy creation), caching, protection (auth), remote, logging
- The client can't tell it's talking to a proxy
- Spring's <code>@Transactional</code> and <code>@Cacheable</code> work through proxies
</callout>

### 🧠 Why it exists

- ❌ <b>Problem</b> → calling the real object directly every time is wrong when it's expensive to create, slow, remote, or needs a permission check
- 🎯 <b>Need</b> → a decision <b>before</b> the real call, without changing the real class or its clients
- ✅ <b>Proxy</b> → same interface → clients think it's the real thing → inside it decides: lazy create · cache · reject · forward over network
- 🔑 <b>Identical interface</b> → add/remove the proxy, zero client changes
- 🌱 <b>Spring</b> → <code>@Transactional</code> = proxy opens tx → calls you → commits · <code>this.otherMethod()</code> skips it because the call never passes the proxy

<image source="notion-file-block://43835d09-e1ea-8136-a255-fb7fa9ac7322/b870947d-6884-4d58-a9ce-3ce0d8cddbfc?space_id=87eebb4e-e9da-41ee-8abb-fc9e15040afc&name=str-05-proxy.svg">
Client asks CachingRateProxy for a rate; on a miss it calls LiveRateService and caches the result, on a hit it returns the cached value without calling the real service
</image>

### Verified example

```java
class CachingProxy implements PriceService {
    private PriceService real;                                  // not created yet
    private final Map<String, Integer> cache = new HashMap<>();
    public int price(String sku) {
        if (real == null) real = new RemotePriceService();      // virtual: lazy creation
        return cache.computeIfAbsent(sku, real::price);         // caching
    }
}
PriceService p = new CachingProxy();
p.price("KB-1");    // remote call KB-1 → 400
p.price("KB-1");    // 400 (no remote call)
```

### 🔴 Deep dive · SDE-2

- <b>Dynamic proxy</b> → create a proxy at runtime for <b>any</b> interface: how Spring adds transactions without you writing a proxy class

```java
PaymentService proxy = (PaymentService) Proxy.newProxyInstance(
    PaymentService.class.getClassLoader(),
    new Class<?>[] { PaymentService.class },
    (p, method, a) -> {
        System.out.println("BEGIN tx before " + method.getName());
        Object result = method.invoke(real, a);
        System.out.println("COMMIT tx");
        return result;
    });
proxy.pay("neel", 500);   // BEGIN tx before pay · COMMIT tx · neel paid 500
// proxy class name starts with $Proxy → generated at runtime
```

- <b>JDK proxy vs CGLIB</b> → JDK needs an interface · CGLIB generates a <b>subclass</b> → can't proxy <code>final</code> classes or <code>final</code> / <code>private</code> methods
- <b>Spring traps that come from this</b>
  - <code>this.save()</code> inside the bean skips <code>@Transactional</code> / <code>@Cacheable</code> → the call never goes through the proxy
  - <code>@Transactional</code> on a <code>private</code> method → silently ignored
- <b>Hibernate lazy loading</b> = virtual proxy → touching it after the session closes → <code>LazyInitializationException</code>
- <b>Remote proxy</b> → a gRPC / Feign client stub looks like a local interface but every call is a network call → needs timeouts and retries

<callout icon="🎤" color="purple_bg">
<b>Interview answer</b> → Proxy provides a surrogate with the same interface as the real object to control access to it: lazy creation, caching, access checks, remote calls or logging. Clients are unchanged. Spring uses proxies for @Transactional and @Cacheable, which is why self-invocation inside a bean bypasses them.
</callout>

---

## 26 · Composite

<callout icon="💡" color="blue_bg">
<b>TL;DR</b>

- Treat a single object and a group of objects the same way
- Leaf and composite implement one interface; the composite holds children of that interface
- Operations recurse naturally through the tree
- Used for file systems, menus, org charts, UI trees
</callout>

### 🧠 Why it exists

- ❌ <b>Problem</b> → trees have leaves (file) and containers (folder of files + folders)
- 💥 <b>Client checks "file or folder?" every step</b> → every operation (size, search, print) has its own branching recursion → new node type edits all of them
- ✅ <b>Composite</b> → both kinds share <b>one interface</b> → folder's <code>size()</code> asks its children, doesn't care what they are
- 🔑 <b>Recursion lives in the structure</b> → client just calls <code>root.size()</code> = polymorphism applied to a tree

<image source="notion-file-block://43835d09-e1ea-8107-840d-f97ada9169e7/ff3e1eee-28bb-45d8-a72b-761ecd32ba0c?space_id=87eebb4e-e9da-41ee-8abb-fc9e15040afc&name=str-06-composite-tree.svg">
A project folder tree where each folder's getSize() is the sum of its children's getSize()
</image>

### Verified example

```java
interface Node { int size(); }
class FileNode implements Node { private final int bytes; FileNode(int b) { bytes = b; } public int size() { return bytes; } }
class Folder implements Node {
    private final List<Node> children = new ArrayList<>();
    Folder add(Node n) { children.add(n); return this; }
    public int size() { return children.stream().mapToInt(Node::size).sum(); }   // file or folder: same call
}
Folder docs = new Folder().add(new FileNode(100)).add(new FileNode(50));
new Folder().add(docs).add(new FileNode(25)).size();   // 175
```

### 🔴 Deep dive · SDE-2

- <b>Transparent vs safe composite</b>
  - transparent → <code>add()</code> declared on <code>Node</code> → uniform, but a file must throw on <code>add</code> (LSP smell)
  - safe → <code>add()</code> only on <code>Folder</code> → type-safe, but clients sometimes need to check the type → usually preferred in Java
- <b>Cycles</b> → adding a folder into its own child loops forever → check ancestry on <code>add</code>
- <b>Expensive recursion</b> → cache <code>size()</code> per folder and invalidate up the parent chain on change · very deep trees → iterative traversal to avoid <code>StackOverflowError</code>
- <b>Pairs well with</b> → Iterator (walk the tree) and Visitor (new operations over it)
- <b>Where it shows up</b> → file systems, menus, org charts, UI trees, expression trees, permission groups containing groups

<callout icon="🎤" color="purple_bg">
<b>Interview answer</b> → Composite lets clients treat individual objects and compositions uniformly. Leaves and containers share an interface, and containers delegate to their children, so operations recurse through the tree without type checks. File systems and UI component trees are typical uses.
</callout>

---

## 27 · Bridge

<callout icon="💡" color="blue_bg">
<b>TL;DR</b>

- Separates two dimensions that vary independently into two hierarchies
- The abstraction <b>holds</b> an implementation (the bridge) instead of subclassing per pair
- M + N classes instead of M × N
- Designed up front, unlike Adapter which fixes a mismatch after the fact
</callout>

### 🧠 Why it exists

- ❌ <b>Problem</b> → a concept varies on two independent axes (message type × channel)
- 💥 <b>Inheritance</b> → class per pair (<code>SmsOtp</code>, <code>EmailOtp</code>, <code>SmsAlert</code>…) → +1 channel = +1 class per message type → axes welded though they change for different reasons
- ✅ <b>Bridge</b> → two hierarchies joined by composition: <code>Message</code> holds a <code>Channel</code>
  - each side grows alone (new channel works with every message)
  - any pair picked at runtime → M + N classes, not M × N
- 🔑 = the class-explosion fix (01 · OOP #7) when you see both axes up front

<image source="notion-file-block://43835d09-e1ea-819b-812a-ec9cfe9f9d26/03a46843-1878-466c-8146-f1791a7e6dbc?space_id=87eebb4e-e9da-41ee-8abb-fc9e15040afc&name=str-08-bridge-explosion.svg">
Shape subclassed for every renderer combination produces VectorCircle, RasterCircle, VectorSquare, RasterSquare
</image>

<image source="notion-file-block://43835d09-e1ea-8145-8183-ece4f90b32f0/95e5a84b-f58f-4804-bab7-cc749501adea?space_id=87eebb4e-e9da-41ee-8abb-fc9e15040afc&name=str-09-bridge-class.svg">
Bridge: the Shape hierarchy holds a Renderer; Circle and Square on one side, Vector and Raster renderers on the other
</image>

### Verified example

```java
interface Channel { String deliver(String text); }
abstract class Message {
    protected final Channel channel;                   // the bridge
    Message(Channel c) { channel = c; }
    abstract String send();
}
class Otp extends Message {
    Otp(Channel c) { super(c); }
    String send() { return channel.deliver("your OTP is 4821"); }
}
new Otp(new Sms()).send();       // SMS: your OTP is 4821
new Alert(new Email()).send();   // EMAIL: ALERT: login from new device
```

### 🔴 Deep dive · SDE-2

- <b>Real bridges</b> → JDBC (your code ↔ <code>Connection</code> API ↔ vendor drivers) · SLF4J (logging API ↔ Logback / Log4j)
- <b>Bridge vs Strategy</b> → same has-a shape · Strategy swaps one algorithm · Bridge separates a whole <b>abstraction hierarchy</b> from a whole <b>implementation hierarchy</b>, both of which grow
- <b>Bridge vs Adapter</b> → bridge is designed up front · adapter is retrofitted to fix a mismatch
- <b>Spotting it in an interview</b> → any "X × Y" combination prompt (notification type × channel, report × export format, shape × renderer)

<callout icon="🎤" color="purple_bg">
<b>Interview answer</b> → Bridge decouples an abstraction from its implementation so both can vary independently. Instead of a subclass for every combination, the abstraction holds a reference to an implementation interface, giving M + N classes instead of M × N and letting any pair be chosen at runtime.
</callout>

---

## 28 · Flyweight

<callout icon="💡" color="blue_bg">
<b>TL;DR</b>

- Share the heavy, unchanging part of many similar objects
- <b>Intrinsic</b> state (shared, immutable) vs <b>extrinsic</b> state (per object)
- A factory returns the existing shared instance
- Java uses it: <code>Integer</code> cache (−128..127), the String pool
</callout>

### 🧠 Why it exists

- ❌ <b>Problem</b> → a million objects each carrying the same big data (2 MB texture per tree) → memory blow-up, though they only differ in a few small fields (x, y)
- ✅ <b>Flyweight</b> → split state in two
  - <b>intrinsic</b> (same for many: species, texture) → one shared object
  - <b>extrinsic</b> (differs: x, y) → stays in each small object
  - factory hands out the existing shared instance
- 🔑 <b>Why it must be immutable</b> → shared → one tree changing it would change every tree

<image source="notion-file-block://43835d09-e1ea-816a-8495-f91a350e6097/099c1f7c-75f5-42af-a0da-9ebc117ebf03?space_id=87eebb4e-e9da-41ee-8abb-fc9e15040afc&name=str-10-flyweight.svg">
Many Tree objects with their own x, y all pointing to two shared TreeType objects created once by a factory
</image>

### Verified example

```java
record Species(String name, String texture) { }               // intrinsic, shared, immutable
class SpeciesFactory {
    private static final Map<String, Species> cache = new HashMap<>();
    static Species of(String name) { return cache.computeIfAbsent(name, n -> new Species(n, n + ".png")); }
}
record Tree(int x, int y, Species species) { }                // extrinsic: x, y
// 10,000 trees alternating oak / pine:
// 10000 trees, 2 species objects
forest.get(0).species() == forest.get(2).species();           // true: the same object
```

### 🔴 Deep dive · SDE-2

- <b>The JDK's flyweights, and their trap</b>

```java
Integer a = 127, b = 127, c = 128, d = 128;
(a == b) + " " + (c == d) + " " + c.equals(d)     // true false true
String s1 = "pay", s2 = "pay", s3 = new String("pay");
(s1 == s2) + " " + (s1 == s3) + " " + (s1 == s3.intern())   // true false true
```

- <b>What it shows</b>
  - <code>Integer</code> caches −128..127 → <code>==</code> "works" until 128 → <b>always</b> compare wrappers with <code>equals</code>
  - string literals are pooled · <code>new String</code> isn't · <code>intern()</code> returns the pooled one
- <b>Thread-safe factory</b> → <code>ConcurrentHashMap.computeIfAbsent</code> so two threads don't create two "shared" objects
- <b>Measure first</b> → only worth it with very many objects sharing large state (map tiles, game sprites, text glyphs)
- <b>Flyweight vs Singleton vs cache</b> → singleton = one object · flyweight = one object <b>per distinct intrinsic value</b> · a cache may evict, a flyweight pool usually doesn't

<callout icon="🎤" color="purple_bg">
<b>Interview answer</b> → Flyweight reduces memory by sharing the common, immutable intrinsic state among many objects and keeping only the varying extrinsic state per object, with a factory returning shared instances. Java's Integer cache and String pool are examples.
</callout>

---

## 🧪 Practice: 7 step-throughs

One program per pattern: variables, heap objects and output, step by step. ← → keys work.

<embed source="notion-file-block://43835d09-e1ea-8177-8630-cc24658cf9fd/8f7006be-29a6-43ef-82d9-b36698bf5117?space_id=87eebb4e-e9da-41ee-8abb-fc9e15040afc&name=lld05-structural-practice.html">
Structural Patterns practice: 7 programs
</embed>

---

## 🎯 Traps

<callout icon="🎯" color="red_bg">
<b>Read this before an interview</b> → the questions that catch people on structural patterns
</callout>

| Question | Answer |
| --- | --- |
| Adapter vs Facade | Adapter converts an existing interface · Facade defines a new, simpler one |
| Decorator vs Proxy (same shape) | add behaviour vs control access |
| Decorator vs inheritance | combine features at runtime, N classes instead of 2ⁿ |
| Does decorator order matter? | yes: <code>Logged(Encrypted(x))</code> ≠ <code>Encrypted(Logged(x))</code> |
| Why does <code>this.method()</code> skip <code>@Transactional</code>? | the call doesn't go through Spring's proxy |
| Composite: how does a folder compute its size? | asks each child through the same interface (recursion) |
| Bridge vs Adapter | designed up front for two axes vs a fix for a mismatch |
| 5 shapes × 4 renderers with inheritance vs Bridge | 20 classes vs 9 |
| Why must flyweights be immutable? | they're shared: a change would affect every user |
| Flyweight examples in the JDK | <code>Integer.valueOf</code> cache, the String pool |
| <code>Integer c = 128, d = 128; c == d</code> | <code>false</code> (cache is −128..127) → use <code>equals</code> |
| <code>@Transactional</code> on a <code>private</code> method | ignored: the proxy can't intercept it |
| CGLIB proxy on a <code>final</code> class | impossible: it works by subclassing |
| <code>unmodifiableList(base)</code>, then <code>base.add(x)</code> | the view shows <code>x</code>: it's a decorator, not a copy |
| Facade vs Mediator | one-way simplification vs two-way coordination |
| <code>add()</code> on the Composite's <code>Node</code> interface | transparent but files must throw → safe composite is usually preferred |
</content>
