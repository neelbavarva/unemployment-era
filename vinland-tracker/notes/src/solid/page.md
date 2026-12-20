<content>
<callout icon="🪨" color="gray_bg">
<b>SOLID & Principles</b> · LLD Roadmap #8–#13 · every code block and step-through was compiled and run · last-minute revision → <b>🎯 Traps</b> at the bottom
</callout>

<callout icon="🪜" color="gray_bg">
<b>How every topic is ordered: easy → deep</b>

- 🟢 <b>TL;DR + 🧠 Why it exists</b> → the core idea and the problem it solves
- 🟡 <b>Example, tables, gotchas</b> → working level
- 🔴 <b>Deep dive · SDE-2</b> → the follow-ups FAANG / top-startup interviewers push on
- 🎤 <b>Interview answer</b> → say it out loud
</callout>

<table-of-contents color="gray" />

---

## 🧭 What SOLID is really about

- 🎯 <b>One question</b> → when something changes, how much existing code do I touch, and how much can break?
- Requirements change constantly → good code = each change lands in <b>one small place</b> and can't ripple
- SOLID = 5 specific ways that ripple happens, and how to stop each

| Letter | Principle | The ripple it stops |
| --- | --- | --- |
| <b>S</b> | Single Responsibility | A change for one team breaks code another team owns |
| <b>O</b> | Open / Closed | Every new feature edits old, tested code |
| <b>L</b> | Liskov Substitution | A subclass breaks code written for its parent |
| <b>I</b> | Interface Segregation | Classes forced to depend on, or fake, things they don't use |
| <b>D</b> | Dependency Inversion | Business logic welded to a database, vendor or channel |

---

## 8 · Single Responsibility (SRP)

<callout icon="💡" color="blue_bg">
<b>TL;DR</b>

- A class should have <b>one reason to change</b>
- "Reason to change" = <b>who</b> asks for the edit (an actor: a person or team)
- <code>Invoice</code> with <code>calculateTotal</code> + <code>saveToDatabase</code> + <code>printReceipt</code> → Finance + DB team + Product = <b>3 reasons → split into 3 classes</b>
- SRP ≠ one method per class · many methods for one team is fine
</callout>

### 🧠 Why it exists

- ❌ <b>Problem</b> → one class serving several actors (Finance, DBA, UI) → their changes collide
- 💥 <b>Example</b> → a DB schema change makes you edit <code>Invoice</code> → the tax calculation lives in the same file → retest, redeploy, and a slip breaks totals that Finance never asked to change
- 🔑 <b>Root cause</b> → parts coupled by <b>location</b> (same file), not by logic
- ✅ <b>Fix</b> → group code by <b>who causes it to change</b> → one actor's change lands in one class

<image source="notion-file-block://43935d09-e1ea-812b-b1ca-decb0d96732a/59faf669-d071-483c-8252-5c9cdda1eab7?space_id=87eebb4e-e9da-41ee-8abb-fc9e15040afc&name=solid-01-srp-v2.svg">
Before: one Invoice class with calculateTotal, saveToDatabase and printReceipt pulled by Finance, the DB team and Product. After: Invoice, InvoiceRepository and ReceiptPrinter, one team each
</image>

### The example

```java
// ❌ Violates SRP: business logic + persistence + formatting all mixed
class Invoice {
    void calculateTotal() { ... }     // Finance decides this (GST, discounts)
    void saveToDatabase() { ... }     // the DB / platform team decides this (schema, tables)
    void printReceipt() { ... }       // Product / UI decides this (receipt layout)
}
// A change to the DB schema now risks breaking the calculation logic.

// ✅ Fixed: separated by reason to change
class Invoice { void calculateTotal() { ... } }               // changes only for money rules
class InvoiceRepository { void save(Invoice i) { ... } }     // changes only for storage
class ReceiptPrinter { void print(Invoice i) { ... } }       // changes only for formatting
```

### 🤔 "Reason to change", not "does one thing"

- ❌ <b>"Does one thing" can't settle an argument</b>
  - the mixed <code>Invoice</code> "does invoicing" → one thing?
  - <code>calculateTotal</code> adds lines, applies GST, rounds → three things?
  - at some zoom level <b>every</b> class does one thing → the rule decides nothing
- ✅ <b>"Reason to change" has a concrete answer</b> → for each method ask: <b>"which person or team would ask me to edit this?"</b>

| Method | Who asks for changes | Example request |
| --- | --- | --- |
| <code>calculateTotal()</code> | Finance | "GST goes from 18% to 12%" |
| <code>saveToDatabase()</code> | DB / platform team | "rename column, move to Postgres" |
| <code>printReceipt()</code> | Product / UI | "add the logo, show a QR code" |

- 3 different people → 3 reasons to change → <b>3 classes</b>
- 🔑 <b>Why the "who" matters</b> → change requests come from people · two people's requests landing in one file = their edits collide
  - merge conflicts between unrelated work
  - every change forces retesting the parts nobody touched
  - a bug in one concern breaks another (schema fix breaks totals)

### Walk one change through both versions

- Request: DB team renames column <code>amt</code> → <code>total_paise</code>
- ❌ <b>Mixed</b> → edit <code>Invoice</code> → the file holding the GST logic changed → retest calculation + printing → risk to all three
- ✅ <b>Split</b> → edit only <code>InvoiceRepository</code> → <code>Invoice</code> and <code>ReceiptPrinter</code> untouched → nothing else to retest

<image source="notion-file-block://43935d09-e1ea-81f2-9852-eb718d713c05/c5684b3c-2377-4202-8f17-9b5b1f893f27?space_id=87eebb4e-e9da-41ee-8abb-fc9e15040afc&name=solid-01b-srp-change.svg">
The same DB change edits the whole mixed Invoice, but only InvoiceRepository in the split design
</image>

### It's not about size

- ✅ <b>Many methods, one actor = fine</b> → <code>Invoice</code> with <code>add</code>, <code>subtotal</code>, <code>tax</code>, <code>discount</code>, <code>total</code> → all Finance rules → one reason → SRP holds, even with 10 methods
- ❌ <b>One method, two actors = violation</b> → <code>calculateAndSave()</code> mixes Finance and DB in a single method
- 📏 <b>How to apply</b> → list each method → write who would ask to change it → group methods with the same answer into one class

### Verified example (runnable version of the split)

```java
class Invoice {                                 // Finance: changes only when money rules change
    private final List<Integer> lines = new ArrayList<>();
    void add(int amount) { lines.add(amount); }
    int subtotal() { return lines.stream().mapToInt(Integer::intValue).sum(); }
    int calculateTotal() { return subtotal() * 118 / 100; }     // the GST rule lives ONLY here
}
class InvoiceRepository {                       // DB team: changes only when storage changes
    private final Map<Integer, Invoice> db = new HashMap<>();
    void save(int id, Invoice i) { db.put(id, i); }
    Invoice find(int id) { return db.get(id); }
}
class ReceiptPrinter {                          // Product / UI: changes only when the layout changes
    String print(Invoice i) { return "Subtotal " + i.subtotal() + " | Total " + i.calculateTotal(); }
}

Invoice inv = new Invoice(); inv.add(500); inv.add(500);
repo.save(1, inv);
new ReceiptPrinter().print(repo.find(1));      // Subtotal 1000 | Total 1180
```

### How to spot a violation

| Smell | Why it points to SRP |
| --- | --- |
| Name ends in <code>Manager</code> / <code>Util</code> / <code>Helper</code> and does everything | no single actor owns it |
| You describe it as "it does X <b>and</b> Y <b>and</b> Z" | each "and" is often a different actor |
| Imports from unrelated worlds (JDBC + PDF + email) | each library is a different reason to change |
| Two teams keep editing the same file | literally two actors |
| One method does two teams' work (<code>calculateAndSave()</code>) | split the method first, then the class |

<callout icon="⚠️" color="yellow_bg">
<b>Gotchas</b>

- Don't count methods → count the <b>teams who'd ask for changes</b>
- "It does X <b>and</b> Y" is a hint, not proof → if X and Y always change together for the same team, they belong together
- Over-splitting is also a cost: 40 tiny classes nobody can navigate
- SRP is about classes from the <b>change</b> point of view · ISP is about interfaces from the <b>client</b> point of view
</callout>

### 🔴 Deep dive · SDE-2

- <b>SRP works at every level</b>
  - method → does one thing at one level of abstraction
  - class → one actor
  - service → one business capability (a bounded context in DDD)
- <b>Cohesion is the measurable side</b> → if every method uses the same few fields, the class is cohesive · if methods split into groups that use different fields, those groups are separate classes waiting to happen
- <b>Spring layering is SRP by actor</b> → Controller (HTTP contract) · Service (business rules) · Repository (storage) → the Invoice split above is exactly <code>InvoiceService</code> + <code>InvoiceRepository</code> + a receipt template / controller
- <b>In an LLD interview</b> → for each class you draw, say who would ask to change it → if you name two teams, split it out loud
- <b>Refactoring move</b> → God class → <i>Extract Class</i> along the field groups
- <b>Too far</b> → logic smeared over many tiny classes, data classes with no behaviour (anemic model) → aim for cohesion, not small size

<callout icon="🎤" color="purple_bg">
<b>Interview answer</b> → SRP says a class should have one reason to change, and a reason to change is an actor: the person or team who asks for edits. An Invoice that calculates totals, saves itself to the database and prints receipts answers to Finance, the DB team and Product, so a schema change edits the same file as the tax logic and can break it. I split it into Invoice, InvoiceRepository and ReceiptPrinter so each change lands in one class. It isn't about size: many methods serving one actor is fine.
</callout>

---

## 9 · Open / Closed (OCP)

<callout icon="💡" color="blue_bg">
<b>TL;DR</b>

- <b>Open for extension, closed for modification</b>
- New behaviour = a new class behind an existing interface; old classes stay untouched
- The mechanism is <i><b>polymorphism</b></i>
- Apply it where change is likely, not everywhere
</callout>

### 🧠 Why it exists

- 🔑 <b>Tested code is valuable because it's tested</b> → every edit resets that → can break what worked → retest
- ❌ <b>Problem</b> → a <code>switch</code> on payment type = edit magnet · every new type reopens it · forget one place → runtime "unknown type"
- ✅ <b>Fix</b> → move the <b>variation</b> out: method calls an interface, each variant is its own class → NetBanking = <b>add</b> a class, processor untouched
- <b>Why polymorphism is the mechanism</b> → call site stays fixed, behaviour behind it grows
- ⚠️ <b>One place still changes</b> → whoever picks the class (factory / Spring config), not the business logic

<image source="notion-file-block://43835d09-e1ea-81ce-9153-ecb44292f6c8/89476d3b-b9e1-4cd0-93e2-d1d20aa79191?space_id=87eebb4e-e9da-41ee-8abb-fc9e15040afc&name=solid-02-ocp.svg">
PaymentProcessor depends on the PaymentMethod interface; UPI, Card and a new NetBanking class implement it with no edits elsewhere
</image>

### Verified example

```java
// ❌ before: every new type edits this method
String pay(String type, int amount) {
    if (type.equals("UPI")) return "UPI paid " + amount;
    else if (type.equals("CARD")) return "Card paid " + amount;
    throw new IllegalArgumentException("unknown type " + type);   // pay("NETBANKING", 500) → crash
}

// ✅ after: extend by adding a class
interface PaymentMethod { String pay(int amount); }
class UpiPayment implements PaymentMethod { public String pay(int a) { return "UPI paid " + a; } }
class CardPayment implements PaymentMethod { public String pay(int a) { return "Card paid " + a; } }
class NetBankingPayment implements PaymentMethod { public String pay(int a) { return "NetBanking paid " + a; } }  // NEW

class PaymentProcessor {
    String pay(PaymentMethod method, int amount) { return method.pay(amount); }   // never edited again
}
// → UPI paid 500 · Card paid 500 · NetBanking paid 500
```

<b>Patterns that are OCP applied:</b> Strategy, Decorator, Observer, Factory, Template Method.

<callout icon="⚠️" color="yellow_bg">
<b>Gotchas</b>

- Don't add interfaces "just in case": a <code>switch</code> over two values that never change is fine
- OCP doesn't mean nothing is ever edited: the factory / wiring code still changes
</callout>

### 🔴 Deep dive · SDE-2

- <b>Registry instead of a switch</b> → the "which class?" choice becomes data, filled once at startup

```java
class PaymentProcessor {
    private final Map<String, PaymentMethod> byCode = new HashMap<>();
    PaymentProcessor(List<PaymentMethod> methods) {        // Spring injects every PaymentMethod bean
        for (PaymentMethod m : methods) byCode.put(m.code(), m);
    }
    String pay(String code, int amount) {
        PaymentMethod m = byCode.get(code);
        if (m == null) throw new IllegalArgumentException("unsupported " + code);
        return m.pay(amount);
    }
}
// UPI paid 500 | Card paid 200 → a new @Component PaymentMethod needs zero edits here
```

- <b>Protected variations</b> → find the hinge points where change is likely (payment types, pricing, channels) and put an interface <b>there</b>, not everywhere
- <b>The expression problem</b> (great SDE-2 insight)
  - polymorphism → adding a <b>type</b> is easy, adding an <b>operation</b> edits every class
  - sealed types + <code>switch</code> / Visitor → adding an operation is easy, adding a type edits every switch
  - → choose based on which side will grow
- <b>OCP at system level</b> → plugins (<code>ServiceLoader</code>), config-driven behaviour, feature flags

<callout icon="🎤" color="purple_bg">
<b>Interview answer</b> → modules should be open for extension but closed for modification: new behaviour is added as new code instead of editing tested code. In practice I put the varying behaviour behind an interface and let polymorphism dispatch, so a new payment method is a new class and the processor stays untouched. I apply it where change is actually likely.
</callout>

---

## 10 · Liskov Substitution (LSP)

<callout icon="💡" color="blue_bg">
<b>TL;DR</b>

- Any code that works with a parent must keep working when handed a child
- Compiling isn't enough: the child must keep the parent's <b>behavioural promises</b>
- Breaks: stronger input checks, weaker results, broken invariants, surprise exceptions
- LSP is about behaviour, not real-world categories
</callout>

### 🧠 Why it exists

- 🔑 <b>Polymorphism only works if callers can trust the parent's promises</b> without knowing which child they got
- 💥 <b>One unpredictable child</b> → every caller adds <code>instanceof</code> checks → abstraction is worthless
- 🎯 <b>The real test</b> → not "is it a kind of X in real life?" but "<b>does it keep every promise X makes?</b>"
- <b>Square vs Rectangle</b> → <code>Rectangle</code> promises setting height leaves width alone → <code>Square</code> can't → not a valid <code>Rectangle</code> in code
- ✅ <b>Fix the abstraction, not the child</b> → Penguin can't fly → the parent shouldn't promise flying → <code>Flyable</code> interface → runtime crash becomes compile error

<image source="notion-file-block://43835d09-e1ea-816f-89f1-d09162af5303/f2587d21-13da-45ac-828b-00f7f5baf4f1?space_id=87eebb4e-e9da-41ee-8abb-fc9e15040afc&name=solid-03-lsp.svg">
Bird promising fly() breaks on Penguin; moving fly() to a Flyable interface means only real flyers are accepted
</image>

### Verified examples

```java
// Square breaks Rectangle's promise
static void resize(Rectangle r) {
    r.setWidth(5);
    r.setHeight(4);
    System.out.println("expected 20, got " + r.area());
}
resize(new Rectangle());   // expected 20, got 20
resize(new Square());      // expected 20, got 16  ← setHeight also changed the width

// Penguin breaks Bird's promise
for (Bird b : List.of(new Sparrow(), new Penguin())) b.fly();
// Sparrow flying · then UnsupportedOperationException: penguins can't fly

// Fix: only promise what's true
interface Flyable { void fly(); }
class Penguin extends Bird { }            // never promised to fly
Flyable f = new Penguin();                // ❌ compile error: Penguin cannot be converted to Flyable
```

### The rules a subclass must follow

| Rule | Meaning | Breaking it |
| --- | --- | --- |
| Preconditions can't be stronger | accept at least what the parent accepts | parent takes any amount > 0, child demands > 1000 |
| Postconditions can't be weaker | deliver at least what the parent promised | parent returns sorted, child returns unsorted |
| Invariants must hold | the parent's always-true facts stay true | <code>CurrentAccount</code> letting balance go below 0 |
| No new exceptions | don't throw what callers can't expect | <code>UnsupportedOperationException</code> in an override |

These mirror Java's own override rules (access can't narrow, checked exceptions can't widen): the compiler enforces the signature part of LSP, you enforce the behaviour part.

<callout icon="⚠️" color="yellow_bg">
<b>Gotchas</b>

- Smells: <code>UnsupportedOperationException</code> in an override, empty overrides, callers checking <code>instanceof</code>
- "Is-a in real life" is not the test. "Keeps every promise" is
- Your own overdraft example in 01 · OOP (#7) is an LSP violation
</callout>

### 🔴 Deep dive · SDE-2

- <b>History constraint</b> (the 5th rule) → a subtype can't allow state changes the parent forbids → an immutable parent with a mutable child breaks every caller that cached it
- <b>Java arrays break LSP, generics don't</b>

```java
Object[] arr = new String[2];   // compiles: arrays are covariant
arr[1] = 42;                    // ArrayStoreException: java.lang.Integer (caught only at runtime)
List<Object> o = new ArrayList<String>();   // ❌ compile error: generics are invariant
```

- <b>PECS</b> (Producer Extends, Consumer Super) → how generics get flexibility back safely

```java
List<? extends Number> producer = List.of(1, 2.5);   // read Numbers out → sum 3.5
List<? super Integer> consumer = new ArrayList<Number>();
consumer.add(7);                                      // write Integers in → [7]
```

- <b>The JDK's own trade-off</b> → <code>List.of(...)</code> and <code>Collections.unmodifiableList</code> throw <code>UnsupportedOperationException</code> on <code>add</code> → the <code>List</code> contract calls these "optional operations" to stay legal (a deliberate ISP/LSP compromise)
- <b>How to enforce it</b> → contract tests: one test suite for the parent type, run against every implementation

<callout icon="🎤" color="purple_bg">
<b>Interview answer</b> → subtypes must be substitutable for their base type without breaking the caller's expectations: no stronger preconditions, no weaker postconditions, invariants preserved, no new exceptions. Square extending Rectangle breaks it because Rectangle promises independent width and height. The fix is usually a better abstraction, like a separate Flyable interface, so the wrong promise is never made.
</callout>

---

## 11 · Interface Segregation (ISP)

<callout icon="💡" color="blue_bg">
<b>TL;DR</b>

- No client should depend on methods it doesn't use
- Prefer several small, role-based interfaces to one fat one
- Fat interfaces force fake implementations, which become LSP violations
</callout>

### 🧠 Why it exists

- 🔑 <b>An interface is a promise</b>
- ❌ <b>Fat interface</b> (<code>print</code>, <code>scan</code>, <code>fax</code>) → a basic printer must promise scanning → "implements" it by throwing
- 💥 <b>Damage 1</b> → the type system lies: compiler lets it into scanning code, crash waits for runtime
- 💥 <b>Damage 2</b> → a print-only client depends on an interface that changes with scan/fax → recompiled + retested for nothing
- ✅ <b>Role interfaces</b> (<code>Printer</code>, <code>Scanner</code>) → each class promises only what it can do, each client asks only for the role it needs → mismatch = compile error

<image source="notion-file-block://43835d09-e1ea-81c0-b419-f4857da56484/c6446831-6833-48de-aaeb-40dff836e38a?space_id=87eebb4e-e9da-41ee-8abb-fc9e15040afc&name=solid-04-isp.svg">
One fat Machine interface forcing a basic printer to throw, versus separate Printer, Scanner and Fax interfaces
</image>

### Verified example

```java
// ❌ fat interface
interface Machine { void print(String doc); void scan(String doc); }
class BasicPrinter implements Machine {
    public void print(String doc) { System.out.println("printed " + doc); }
    public void scan(String doc) { throw new UnsupportedOperationException("can't scan"); }  // forced
}
new ScanService().digitise(new BasicPrinter());   // compiles · crashes at runtime

// ✅ role interfaces
interface Printer { void print(String doc); }
interface Scanner { void scan(String doc); }
class BasicPrinter implements Printer { ... }
class ScanService { void digitise(Scanner s) { s.scan("contract.pdf"); } }
new ScanService().digitise(new BasicPrinter());   // ❌ compile error: BasicPrinter cannot be converted to Scanner
```

<callout icon="⚠️" color="yellow_bg">
<b>Gotchas</b>

- ISP violations usually show up as LSP violations (the forced <code>throw</code>)
- Don't go to one-method interfaces for everything: group methods that are always used together
- In LLD: a regular <code>ParkingSpot</code> shouldn't carry EV-charging methods
</callout>

### 🔴 Deep dive · SDE-2

- <b>Read / write split</b> → <code>OrderReader</code> + <code>OrderWriter</code> instead of one <code>OrderRepository</code> → a reporting service gets read-only access by type · the seed of CQRS
- <b>Tests get easier</b> → small interfaces = tiny fakes / lambdas instead of mocking 15 methods
- <b>ISP for APIs</b> → don't force a mobile client to download a 60-field DTO to show 3 fields → purpose-built endpoints / BFF (backend-for-frontend)
- <b>Trade-off in the JDK</b> → one <code>List</code> with optional operations (fewer types) vs separate read-only / mutable interfaces (Kotlin's <code>List</code> / <code>MutableList</code>)
- <b>Rule</b> → split by <b>client need</b> (who calls what together), not by counting methods

<callout icon="🎤" color="purple_bg">
<b>Interview answer</b> → clients shouldn't be forced to depend on methods they don't use. Fat interfaces force fake implementations and couple clients to unrelated changes, so I split them into role interfaces like Printer and Scanner. Each class implements only what it can do, and mismatches are caught at compile time.
</callout>

---

## 12 · Dependency Inversion (DIP)

<callout icon="💡" color="blue_bg">
<b>TL;DR</b>

- High-level policy shouldn't depend on low-level details. <b>Both depend on an abstraction</b>
- The abstraction is <b>owned by the high-level side</b>
- Implementations are passed in from outside (dependency injection), preferably via the constructor
- Payoff: swap channels without editing business logic, and test with fakes
</callout>

### 🧠 Why it exists

- ❌ <b>Natural top-down code</b> → <code>OrderService</code> needs to notify → does <code>new EmailSender()</code>
- 💥 <b>Arrow points the wrong way</b> → stable business code depends on a volatile detail (vendor, channel) → detail changes reach the business logic · can't unit-test without a real email
- ✅ <b>Inversion</b> → <code>OrderService</code> declares the interface it needs (<code>NotificationSender</code>) → details implement it → detail now depends on the business layer
- <b>DI</b> → who gets plugged in is decided outside (<code>main</code>, factory, Spring)
- <b>Why the high-level side owns the interface</b> → it describes what the business <b>needs</b>, not what one vendor offers → any vendor can be adapted to it

<image source="notion-file-block://43835d09-e1ea-81e4-9f3f-d5b0677bfed3/6a5e7a84-3aac-46a3-bef9-a953546c1f87?space_id=87eebb4e-e9da-41ee-8abb-fc9e15040afc&name=solid-05-dip.svg">
OrderService creating EmailSender directly, versus OrderService and the senders both depending on a NotificationSender interface
</image>

### Verified example

```java
// ❌ hard-wired
class OrderService {
    private final EmailSender sender = new EmailSender();     // can't swap, can't fake
}

// ✅ inverted + injected
interface NotificationSender { void send(String msg); }       // owned by the business layer
class SmsSender implements NotificationSender {
    public void send(String msg) { System.out.println("SMS: " + msg); }
}
class OrderService {
    private final NotificationSender sender;
    OrderService(NotificationSender sender) { this.sender = sender; }
    void placeOrder(String id) { sender.send("order " + id + " placed"); }
}

new OrderService(new SmsSender()).placeOrder("A1");          // SMS: order A1 placed
List<String> sent = new ArrayList<>();
new OrderService(sent::add).placeOrder("T9");                 // test fake: nothing sent for real
System.out.println("test captured " + sent);                 // test captured [order T9 placed]
```

### DIP vs DI vs IoC

| Term | What it is | Example |
| --- | --- | --- |
| <b>DIP</b> (principle) | depend on abstractions you own | <code>OrderService</code> only knows <code>NotificationSender</code> |
| <b>DI</b> (technique) | pass dependencies in from outside | constructor parameter |
| <b>IoC</b> (container) | a framework creates and wires objects | Spring <code>ApplicationContext</code>, <code>@Autowired</code> |

Constructor injection is preferred: dependencies are <code>final</code>, mandatory and visible in one place.

<callout icon="⚠️" color="yellow_bg">
<b>Gotchas</b>

- Injecting a concrete class (<code>OrderService(EmailSender s)</code>) is DI without DIP
- An interface copied 1:1 from a vendor SDK isn't really owned by your business layer
- Don't invert dependencies on stable things (<code>String</code>, <code>List</code>): only on volatile details
</callout>

### 🔴 Deep dive · SDE-2

- <b>Hexagonal / ports & adapters</b> = DIP for a whole service
  - domain core defines <b>ports</b> (interfaces): <code>PaymentGateway</code>, <code>OrderRepository</code>, <code>EventPublisher</code>
  - <b>adapters</b> implement them: JPA, Kafka, Stripe HTTP client
  - all dependencies point <b>inward</b> → the domain package imports nothing from infrastructure
- <b>Constructor injection over field injection</b> → fields can be <code>final</code> · the object is never half-wired · testable with plain <code>new</code> · a circular dependency fails fast at startup (and is itself a design smell)
- <b>Choosing an implementation in Spring</b> → <code>@Primary</code>, <code>@Qualifier</code>, profiles, or inject <code>List</code> / <code>Map</code> of all beans (registry, see OCP)
- <b>Service Locator</b> (<code>Registry.get(Sender.class)</code> inside the class) → DIP-looking but hides dependencies again → prefer injection

<callout icon="🎤" color="purple_bg">
<b>Interview answer</b> → high-level modules shouldn't depend on low-level ones; both should depend on abstractions, and the abstraction belongs to the high-level policy. OrderService defines a NotificationSender interface and receives an implementation through its constructor, so I can switch email to SMS without touching it and unit-test it with a fake. DI is the technique, Spring's IoC container automates the wiring.
</callout>

---

## 13 · DRY, KISS, YAGNI

<callout icon="💡" color="blue_bg">
<b>TL;DR</b>

- <b>DRY</b>: every piece of <b>knowledge</b> has one source of truth
- <b>KISS</b>: the simplest design that solves today's problem
- <b>YAGNI</b>: don't build for imagined future needs
- They pull against SOLID's abstractions: good design balances them
</callout>

### 🧠 Why they exist

- <b>DRY</b> → about <b>knowledge</b>, not text
  - GST rate in 12 places → change day: miss one → silent wrong numbers → one source of truth = one edit
  - code that only <i>looks</i> alike but changes for different reasons ≠ duplication → merging couples it
  - → abstract on the 3rd repetition, once you know it's the same knowledge
- <b>KISS</b> → code is read far more than written → every extra layer is a cost on every reader
- <b>YAGNI</b> → future predictions are usually wrong → speculative abstractions still cost today, and often point the wrong way

### The balance

| Principle | Pushes toward | Overdone becomes |
| --- | --- | --- |
| SOLID / OCP | more abstractions | an interface for everything |
| KISS / YAGNI | fewer abstractions | giant <code>if/else</code> blobs |
| DRY | shared code | wrong abstractions coupling unrelated things |

Good design = abstractions <b>where change is likely</b>, simplicity everywhere else. In an LLD round: build what was asked, then say where you'd extend ("EV spots would be a new <code>SpotType</code> + pricing strategy").

### 🔴 Deep dive · SDE-2

- <b>DRY across microservices</b> → a shared "common" library couples every service's release cycle → duplicating a small DTO is often the better trade · share <b>contracts</b> (OpenAPI, Avro schemas), not domain code
- <b>Wrong abstraction is worse than duplication</b> → merged code grows flags (<code>if (isAdmin && !isLegacy)</code>) to serve diverging callers → fix: inline it back, then re-extract
- <b>KISS in an interview</b> → start concrete, introduce a pattern when the second variant appears, and <b>say why</b> ("pricing will vary, so Strategy here")

<callout icon="🎤" color="purple_bg">
<b>Interview answer</b> → DRY means one source of truth per piece of knowledge, not merging code that only looks similar. KISS means choosing the simplest design that works, and YAGNI means not building for speculative needs. They balance SOLID: I add abstractions where change is likely and keep everything else simple.
</callout>

---

## 13.5 · Beyond SOLID: what SDE-2 rounds also check

<callout icon="💡" color="blue_bg">
<b>TL;DR</b>

- <b>Low coupling, high cohesion</b> is the goal every principle serves
- <b>Law of Demeter / Tell-don't-ask</b> → ask an object to do the work, don't reach through it
- <b>GRASP</b> → rules for "which class gets this responsibility?"
- <b>Code smells</b> → the names for what's wrong, and the refactoring that fixes each
</callout>

### 🧠 Why it exists

- 🎯 SOLID says what good code looks like · interviewers also test whether you can <b>assign responsibilities</b> and <b>spot bad code</b> in their sample
- 🔑 <b>Coupling</b> = how much one class must know about another · <b>cohesion</b> = how related one class's contents are → change is cheap when coupling is low and cohesion is high

### Coupling, weakest is best

| Kind | Looks like | Why it hurts |
| --- | --- | --- |
| Content | reaching into another class's internals | any internal change breaks you |
| Common | shared global / static mutable state | anyone can break everyone |
| Control | flag argument: <code>process(order, true)</code> | caller decides callee's logic |
| Stamp | passing a whole object to use one field | depends on more than needed |
| Data ✅ | passing just the values needed | minimal knowledge |

### Law of Demeter + Tell, don't ask (verified)

- <b>LoD</b> → talk only to your direct collaborators: no <code>a.getB().getC().doX()</code> chains
- <b>Tell-don't-ask</b> → the object that has the data makes the decision

```java
// ❌ ask: the caller reaches into the wallet and makes the decision
if (c.wallet().balance() >= 200) c.wallet().debit(200);
// ✅ tell: the customer owns the rule
boolean pay(int a) { return wallet.debit(a); }
c.pay(200) + " " + c.pay(200)   // true false → balance 100, the rule lives in one place
```

### GRASP: who should own this responsibility?

| Principle | Rule | Parking-lot example |
| --- | --- | --- |
| Information Expert | the class with the data does the work | <code>Ticket</code> computes its own duration |
| Creator | whoever contains / aggregates B creates B | <code>Floor</code> creates its <code>ParkingSpot</code>s |
| Controller | one class receives system events and delegates | <code>ParkingLotService.park()</code> |
| Low Coupling / High Cohesion | pick the option that keeps both | pricing in a strategy, not in <code>Ticket</code> |
| Polymorphism | vary behaviour by type with overriding, not <code>if</code> | <code>PricingStrategy</code> |
| Pure Fabrication | invent a class with no real-world twin to keep cohesion | <code>TicketRepository</code> |
| Indirection / Protected Variations | put an interface between you and what will change | <code>PaymentGateway</code> |

### Code smells → refactoring

| Smell | Refactoring |
| --- | --- |
| Long method | Extract Method |
| God class | Extract Class (SRP) |
| <code>switch</code> on type, repeated | Replace Conditional with Polymorphism (OCP) |
| Feature envy (method uses another class's data more than its own) | Move Method (Information Expert) |
| Primitive obsession (<code>long amount, String currency</code> everywhere) | Value Object (<code>Money</code> record) |
| Long parameter list | Parameter Object / Builder |
| Shotgun surgery (one change edits 10 classes) | Move the knowledge into one class |
| Flag argument | split into two methods |
| Message chains <code>a.b().c().d()</code> | Hide Delegate (LoD) |

<callout icon="🎤" color="purple_bg">
<b>Interview answer</b> → underneath SOLID the goal is low coupling and high cohesion. I assign responsibilities with GRASP: the information expert owns the logic, a controller receives the use case, and I introduce indirection only at points likely to change. When reviewing code I name the smell, like feature envy or a repeated type switch, and apply the matching refactoring.
</callout>

---

## SOLID → Patterns

| Principle | Patterns that apply it |
| --- | --- |
| SRP | Facade, Command, Repository |
| OCP | Strategy, Decorator, Observer, Template Method, Factory |
| LSP | every pattern built on inheritance or interfaces relies on it |
| ISP | Adapter, role interfaces |
| DIP | Factory, Abstract Factory, Dependency Injection, Bridge |

---

## 🧪 Practice: 11 step-throughs

One violation and one fix for each principle (SRP starts with the 3-team Invoice): variables, heap objects, output and compile errors, step by step. ✕ = compile-error case · ← → keys work.

<embed source="notion-file-block://43935d09-e1ea-811f-b8bc-e123a7b4044b/8e05a520-8bb1-4383-859f-77313d851f32?space_id=87eebb4e-e9da-41ee-8abb-fc9e15040afc&name=lld02-solid-practice.html">
SOLID practice: 11 programs
</embed>

---

## 🎯 Traps

<callout icon="🎯" color="red_bg">
<b>Read this before an interview</b> → the questions that catch people on SOLID, all verified
</callout>

| Code / question | Answer | Rule |
| --- | --- | --- |
| "SRP = one method per class?" | no | one <b>reason to change</b> (one actor) |
| Invoice with <code>calculateTotal</code>, <code>saveToDatabase</code>, <code>printReceipt</code> | 3 reasons → 3 classes | Finance, DB team, Product |
| Invoice with <code>add</code>, <code>tax</code>, <code>discount</code>, <code>total</code> (10 methods) | fine | one actor: Finance |
| <code>pay("NETBANKING")</code> on a type <code>switch</code> | runtime <code>IllegalArgumentException</code> | OCP: put variation behind an interface |
| <code>Square extends Rectangle</code>, set 5 then 4 | area 16, not 20 | LSP is about behaviour, not real-world categories |
| <code>Penguin.fly()</code> throws | caller loop crashes | don't promise what a subtype can't do |
| <code>Flyable f = new Penguin();</code> after the fix | ❌ compile error | the bug moved to compile time |
| Fat <code>Machine</code>, basic printer passed to <code>ScanService</code> | compiles, crashes at runtime | ISP violation causing an LSP violation |
| <code>digitise(Scanner)</code> given a <code>Printer</code>-only class | ❌ compile error | role interfaces catch it early |
| <code>OrderService(EmailSender s)</code> | DI but not DIP | depend on an interface the business layer owns |
| DIP vs DI vs IoC | principle · technique · container |  |
| Two similar-looking blocks that change for different reasons | keep them separate | DRY is about knowledge |
| <code>Object[] a = new String[2]; a[1] = 42;</code> | <code>ArrayStoreException</code> | arrays are covariant (LSP hole), generics are invariant |
| <code>List&lt;Object&gt; o = new ArrayList&lt;String&gt;()</code> | ❌ compile error | use <code>? extends</code> / <code>? super</code> (PECS) |
| <code>List.of(1).add(2)</code> | <code>UnsupportedOperationException</code> | "optional operation" in the List contract |
| Field vs constructor injection | constructor | final, testable, fails fast on cycles |
| <code>a.getB().getC().doX()</code> | Law of Demeter violation | tell, don't ask |
| Who should compute a ticket's fee duration? | <code>Ticket</code> (has the times) | Information Expert |
| Polymorphism vs sealed switch | easy new types vs easy new operations | the expression problem |
</content>
