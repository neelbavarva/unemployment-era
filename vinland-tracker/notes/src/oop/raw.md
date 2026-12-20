<callout icon="✅" color="green_bg">
<b>OOP: the 7 roadmap topics</b> · Classes & Objects → Encapsulation → Abstraction → Inheritance → Polymorphism → Relationships → Composition over Inheritance · one running example (a bank account) · every code block and step-through was compiled and run · last-minute revision → <b>🎯 Traps</b> at the bottom
</callout>

<callout icon="🪜" color="gray_bg">
<b>How every topic is ordered: easy → deep</b>

- 🟢 <b>TL;DR + 🧠 Why it exists</b> → the core idea and the problem it solves
- 🟡 <b>Example, tables, 🧪 practice, ⚠️ gotchas</b> → working level
- 🔴 <b>Deep dive · SDE-2</b> → the follow-ups FAANG / top-startup interviewers push on
- 🎤 <b>Interview answer</b> → say it out loud
</callout>

<table-of-contents color="gray" />

---

## 1 · Classes & Objects

<callout icon="💡" color="blue_bg">
<b>TL;DR</b>

- <b>Class</b> = the blueprint (written once) · <b>object</b> = a real thing built from it with <code>new</code> (as many as you want)
- A variable like <code>a</code> doesn't hold the object, it holds an <b>arrow</b> (reference) to it on the heap
- <b>Constructor</b> = the code that makes a new object valid from birth
- Write <b>any</b> constructor → Java stops giving you the free no-arg one
- <code>static</code> = one copy for the whole class · instance field = one copy per object
</callout>

### 🧠 Why it exists

- ❌ <b>Problem</b> → data (a balance) and the code that changes it live apart → any function can change any number, nothing ties it to <i>which</i> account
- ✅ <b>Class</b> → bundles state + the only operations valid on it, so they always travel together
- <b>Fields per object, methods per class</b> → each account has its own balance (per object) · behaviour is identical (stored once) · <code>this</code> = which object the shared code runs on
- <b>Variables hold references</b> → objects are big and shared, passing an address is cheap and everyone sees the <i>same</i> object · cost: <code>b = a</code> = two names, one object
- <b>Constructor</b> → the single gate at birth → valid from moment one, not "after someone calls init()"
- <b>Free no-arg constructor disappears</b> → you declared requirements · a silent <code>BankAccount()</code> would let anyone skip them
- <b>static</b> → data of the <i>concept</i> (account count, one rate for all) → one copy on the class, no <code>this</code>

<image source="notion-file-block://43735d09-e1ea-8123-babc-f6ff00d8a91c/ad6e004c-61b6-4c42-b29f-90665da0f28d?space_id=87eebb4e-e9da-41ee-8abb-fc9e15040afc&name=oop-01-memory.svg">
Stack holds the references a and b, the heap holds two BankAccount objects, the class itself is loaded once
</image>

### Verified example

```java
class BankAccount {
    int number;
    int balance;
    BankAccount(int number, int balance) {
        this.number = number;      // this.number = the field, number = the parameter
        this.balance = balance;
    }
    void deposit(int amount) { balance += amount; }
}

BankAccount a = new BankAccount(1001, 0);
BankAccount b = new BankAccount(1002, 500);
a.deposit(100);
System.out.println(a.balance + " " + b.balance);   // 100 500 → separate objects

BankAccount c = a;            // copies the ARROW, not the object
c.deposit(500);
System.out.println(a.balance);   // 600 → a and c point at the same object
System.out.println(a == c);      // true → == on objects means "same object?"
```

### 🔍 What <code>new BankAccount(1001, 0)</code> does, step by step

1. Loads the class the first time it's used (only once)
2. Makes memory for the object on the <b>heap</b>, every field set to its default (0, false, null)
3. Runs the constructor → the fields get real values
4. Hands back an arrow, stored in <code>a</code>

### Building blocks

| Thing | What it is | Example |
| --- | --- | --- |
| Field | data each object carries | <code>int balance</code> |
| Method | behaviour, works on THIS object's fields | <code>deposit(int)</code> |
| Constructor | same name as the class, no return type, runs once per <code>new</code> | <code>BankAccount(int, int)</code> |
| <code>this</code> | the current object | <code>this.balance = balance</code> |
| <code>this(...)</code> | call another constructor of the same class (must be the first line) | <code>this(number, 0)</code> |
| <code>static</code> field / method | belongs to the class, shared, no object needed | <code>BankAccount.created</code> |

### Default values

| Field type | Default |
| --- | --- |
| <code>int</code>, <code>long</code>, <code>short</code>, <code>byte</code> | <code>0</code> |
| <code>double</code>, <code>float</code> | <code>0.0</code> |
| <code>boolean</code> | <code>false</code> |
| <code>char</code> | the null character (code 0) |
| any object (<code>String</code>, <code>List</code>…) | <code>null</code> |
| <b>local variable</b> inside a method | <b>no default</b> → using it unassigned is a compile error |

### 🧪 Practice: 8 step-throughs

Variables, heap objects, output and compile errors, step by step. ✕ = compile-error case · ← → keys work.

<embed source="notion-file-block://43735d09-e1ea-8117-9126-fbaf60f1690d/52ecc0ec-5150-458a-bc01-0eb2195df01b?space_id=87eebb4e-e9da-41ee-8abb-fc9e15040afc&name=oop01-classes-objects-practice.html">
#1 Classes & Objects practice: 8 programs
</embed>

<callout icon="⚠️" color="yellow_bg">
<b>Gotchas</b>

- <code>balance = balance;</code> in a constructor assigns the parameter to itself → the field stays 0 (use <code>this.balance</code>)
- Writing <code>BankAccount(int number)</code> removes the free <code>BankAccount()</code> → <code>new BankAccount()</code> no longer compiles
- A <code>static</code> method has no <code>this</code>, so it can't read instance fields directly
- <code>b = a</code> never copies an object
</callout>

### 🔴 Deep dive · SDE-2

- <b>Java is always pass-by-value</b> → for objects, the value copied is the <i>reference</i>
  - reassigning the parameter → caller unaffected
  - mutating through it → caller sees it

```java
static void reassign(Account a) { a = new Account(999); }
static void mutate(Account a)   { a.balance = 999; }
reassign(acc);  acc.balance   // 100 → only the local copy of the arrow changed
mutate(acc);    acc.balance   // 999 → same object
bump(n);        n             // 5   → primitives copied
```

- <b>Initialization order</b> (very common question)
  - static blocks → <b>once</b>, when the class is first used, parent before child
  - per object → parent instance blocks + constructor, then child's

```java
new Child();   // verified output:
// 1 Parent static block · 2 Child static block
// 3 Parent instance block · 4 Parent constructor · 5 Child instance block · 6 Child constructor
new Child();   // second object: only 3 → 6 again (statics never re-run)
```

- <b>equals / hashCode contract</b> → equal objects <b>must</b> have equal hash codes
  - why: <code>HashMap</code> / <code>HashSet</code> find the bucket by <code>hashCode()</code> first, then compare with <code>equals()</code>
  - override only <code>equals</code> → the lookup checks the wrong bucket

```java
Set<OnlyEquals> a = new HashSet<>(); a.add(new OnlyEquals("A1"));
a.contains(new OnlyEquals("A1"));   // false ❌ (no hashCode override)
Set<Both> b = ...;  b.contains(new Both("A1"));   // true ✅
new Point(1, 2).equals(new Point(1, 2))          // true: record generates equals/hashCode/toString
```

- <b>equals rules</b> → reflexive, symmetric, transitive, consistent, <code>x.equals(null) == false</code>
- <b>Mutable fields in hashCode</b> → mutate a key after putting it in a map → it's in the wrong bucket, effectively lost
- <b>Object lifecycle / GC</b> → eligible for GC when unreachable from GC roots (stack variables, static fields, live threads) · cycles are still collected · <code>finalize()</code> is deprecated → use try-with-resources
- <b>Cost of an object</b> → header (\~12–16 bytes) + fields, padded to 8 bytes → millions of tiny objects add up (Flyweight, 05)

<callout icon="🎤" color="purple_bg">
<b>Interview answer</b> → a class is a blueprint that defines state (fields) and behaviour (methods); an object is an instance of it created on the heap with <code>new</code>, and variables hold references to it. Constructors initialise the object into a valid state; Java only adds a no-arg constructor if you write none. Static members belong to the class and are shared by all instances.
</callout>

---

## 2 · Encapsulation

<callout icon="💡" color="blue_bg">
<b>TL;DR</b>

- Keep fields <code>private</code> and let outsiders change state <b>only through methods that check the rules</b>
- Getters to read, behaviour methods (<code>deposit</code>, <code>withdraw</code>) to change, and no blind setters
- Never hand out your internal mutable objects (lists, arrays): return a copy or an unmodifiable view
- Payoff: the rules (invariants like "balance ≥ 0") live in <b>one</b> class, so a bad balance can only come from one place
</callout>

### 🧠 Why it exists

- ❌ <b>Problem</b> → every class has invariants (balance ≥ 0) · if anyone can write the state, the rule is only as strong as the most careless caller
- 💥 <b>When it breaks</b> → you search the whole codebase to find who did it
- ✅ <b>Encapsulation</b> → only the class can change its state → every rule checked in one place → a bad balance has one possible source
- <b>Freedom to change</b> → callers depend on <code>deposit()</code>, not storage → switch <code>int</code> → <code>long</code> paise → <code>BigDecimal</code>, zero callers touched
- <b>Returning the internal list leaks</b> → <code>private</code> guards the <i>variable</i>, not the object · the caller gets a reference to your real state → return a copy / unmodifiable view
- <b>Getters + setters ≠ encapsulation</b> → a setter that takes any value reopens the door · expose <i>behaviour with rules</i> (<code>withdraw</code>), not fields

<image source="notion-file-block://43735d09-e1ea-81b3-92b8-f7224305d2b0/797ce74a-37da-41b4-842e-24bc00512cee?space_id=87eebb4e-e9da-41ee-8abb-fc9e15040afc&name=oop-02-encapsulation.svg">
Caller goes through public methods that validate first; direct access to the private balance is a compile error
</image>

### Verified example

```java
class BankAccount {
    private int balance;
    private final List<String> transactions = new ArrayList<>();

    public void deposit(int amount) {
        if (amount <= 0) throw new IllegalArgumentException("amount must be > 0");
        balance += amount;
        transactions.add("+" + amount);
    }
    public void withdraw(int amount) {
        if (amount <= 0) throw new IllegalArgumentException("amount must be > 0");
        if (amount > balance) throw new IllegalStateException("insufficient funds");
        balance -= amount;
        transactions.add("-" + amount);
    }
    public int getBalance() { return balance; }
    public List<String> getTransactions() { return List.copyOf(transactions); }  // a copy, not the real list
}

acc.deposit(500); acc.withdraw(200);
acc.getBalance() + " " + acc.getTransactions()   // 300 [+500, -200]
acc.withdraw(1000);                               // IllegalStateException: insufficient funds
acc.getTransactions().add("+1000000");           // UnsupportedOperationException → history is safe
acc.balance = -500;                               // ❌ compile error: balance has private access
```

### 🔍 The 3 leaks that break encapsulation

| Leak | Why it's bad | Fix |
| --- | --- | --- |
| <code>public int balance</code> | anyone can write <code>-500</code> | <code>private</code> field and checked methods |
| <code>setBalance(int b)</code> with no check | same as public, just longer | behaviour methods that validate (<code>deposit</code>, <code>withdraw</code>) |
| <code>return transactions;</code> (the real list) | caller adds fake entries, bypassing every check | <code>List.copyOf(...)</code> or <code>Collections.unmodifiableList(...)</code> |

### Encapsulation vs abstraction (people mix these up)

|  | Encapsulation | Abstraction |
| --- | --- | --- |
| Question | "Who may touch my data?" | "What does the caller need to know?" |
| Tool | <code>private</code> fields + checked methods | interfaces / abstract classes |
| Hides | the <b>data</b> | the <b>implementation</b> |

### 🧪 Practice: 8 step-throughs

Variables, heap objects, output and compile errors, step by step. ✕ = compile-error case · ← → keys work.

<embed source="notion-file-block://43735d09-e1ea-8145-93d8-fe608d7933fd/1ca51f30-48b4-4f97-a313-da4e2f74f37e?space_id=87eebb4e-e9da-41ee-8abb-fc9e15040afc&name=oop02-encapsulation-practice.html">
#2 Encapsulation practice: 8 programs
</embed>

<callout icon="⚠️" color="yellow_bg">
<b>Gotchas</b>

- Getters + setters for every field is NOT encapsulation, it's a public field with extra steps
- <code>private</code> is per <b>class</b>, not per object: an <code>equals</code> or <code>richerThan(other)</code> method may read <code>other.balance</code> directly
- <code>final List</code> only stops the field being re-pointed: the list itself can still change
</callout>

### 🔴 Deep dive · SDE-2

- <b>Access modifiers</b>

| Modifier | Same class | Same package | Subclass (other package) | Everyone |
| --- | --- | --- | --- | --- |
| <code>private</code> | ✅ | ❌ | ❌ | ❌ |
| (none) package-private | ✅ | ✅ | ❌ | ❌ |
| <code>protected</code> | ✅ | ✅ | ✅ through inheritance | ❌ |
| <code>public</code> | ✅ | ✅ | ✅ | ✅ |

- <b>Immutability = strongest encapsulation</b> → state can't change at all after construction
  - <code>final</code> class (no subclass can add mutation)
  - <code>private final</code> fields, no setters
  - <b>defensive copy in</b> (constructor) <b>and out</b> (getters)
  - "changes" return a new object (<code>withX</code>)

```java
static final class Statement {
    private final List<Integer> txns;
    Statement(String owner, List<Integer> txns) { this.txns = List.copyOf(txns); }   // copy IN
    List<Integer> txns() { return txns; }                                           // already unmodifiable
    Statement withTxn(int amount) { var next = new ArrayList<>(txns); next.add(amount); return new Statement(owner, next); }
}
input.add(1_000_000);   s.txns()           // [100, -40] → caller's list can't reach inside
s.txns() + " " + s.withTxn(50).txns()     // [100, -40] [100, -40, 50]
s.txns().add(5);                           // UnsupportedOperationException
```

- <b>Why interviewers love immutability</b> → thread-safe with no locks · safe <code>HashMap</code> keys · safe to cache and share (<code>String</code>, <code>Integer</code>, <code>LocalDate</code>, <code>BigDecimal</code>)
- <b><code>final</code></b><b> ≠ immutable</b> → <code>final</code> fixes the reference, not the object it points to
- <b>Records</b> → fields are final but only <b>shallowly</b> immutable: copy collections in the compact constructor (verified in 04 · Builder)
- <b>Encapsulation above classes</b> → package-private implementation classes · Java modules (<code>exports</code> only the API package) · in microservices, a service owns its DB and nobody else touches it

<callout icon="🎤" color="purple_bg">
<b>Interview answer</b> → encapsulation means bundling data with the methods that operate on it and hiding the data behind them: private fields, public behaviour that enforces the class's invariants, and no leaking of internal mutable objects (return copies or unmodifiable views). It keeps all the rules for a piece of state in one place and lets the internals change without breaking callers.
</callout>

---

## 3 · Abstraction

<callout icon="💡" color="blue_bg">
<b>TL;DR</b>

- Show <b>what</b> something does, hide <b>how</b> it does it
- Callers depend on an <b>interface</b> (<code>Notifier</code>), never on the concrete class (<code>EmailNotifier</code>)
- New channel = <b>one new class</b>, zero changes to callers
- <b>Interface</b> = pure contract, a class can implement many · <b>abstract class</b> = partial code + state, a class extends one
- Abstract class with a <code>final</code> method that calls abstract steps = the <b>Template Method</b> pattern
</callout>

### 🧠 Why it exists

- ❌ <b>Problem</b> → code changes at different speeds · "notify on payment" is stable, <i>how</i> (email, SMS, vendor) changes often
- 💥 <b>Without it</b> → <code>NotificationService</code> calls <code>EmailNotifier</code> directly → stable code depends on a volatile detail → every channel change edits and retests it
- ✅ <b>Abstraction</b> → a contract in between · caller depends only on the promise (<code>send(to, msg)</code>) · anything that keeps it can sit behind
- <b>Why interfaces</b> → a pure promise · many unrelated classes can make it, one class can make many
- <b>Why abstract classes too</b> → when implementations share real code + state and the step order must be enforced (<code>final</code> flow + <code>abstract</code> gaps = Template Method)
- <b>Why you can't </b><b><code>new</code></b><b> either</b> → neither is a complete object: interface = no code, abstract class = holes

<image source="notion-file-block://43735d09-e1ea-81ee-96ce-d4632f45547f/59091ce7-8f87-4cc8-8ec9-e863b31fa232?space_id=87eebb4e-e9da-41ee-8abb-fc9e15040afc&name=oop-03-abstraction.svg">
NotificationService knows only the Notifier interface; BaseNotifier implements it with a final send() and abstract steps; Email, SMS and WhatsApp notifiers fill in the steps
</image>

### Verified example

```java
interface Notifier { void send(String to, String msg); }          // WHAT

abstract class BaseNotifier implements Notifier {
    public final void send(String to, String msg) {                 // fixed flow, can't be overridden
        validate(to);
        deliver(to, loadTemplate(msg));
    }
    private void validate(String to) {
        if (to == null || to.isBlank()) throw new IllegalArgumentException("no recipient");
    }
    protected abstract String loadTemplate(String msg);             // children fill these in (HOW)
    protected abstract void deliver(String to, String text);
}
class EmailNotifier extends BaseNotifier {
    protected String loadTemplate(String msg) { return "Hi! " + msg; }
    protected void deliver(String to, String text) { System.out.println("[EMAIL to " + to + "] " + text); }
}
class SmsNotifier extends BaseNotifier {
    protected String loadTemplate(String msg) { return msg.toUpperCase(); }
    protected void deliver(String to, String text) { System.out.println("[SMS] " + text); }
}

class NotificationService {
    private final Notifier notifier;                                 // depends on the interface only
    NotificationService(Notifier notifier) { this.notifier = notifier; }
    void notifyUser(String to, String msg) { notifier.send(to, msg); }
}

new NotificationService(new EmailNotifier()).notifyUser("neel", "paid 500");  // [EMAIL to neel] Hi! paid 500
new NotificationService(new SmsNotifier()).notifyUser("neel", "paid 500");    // [SMS] PAID 500
```

### Interface vs abstract class

|  | Interface | Abstract class |
| --- | --- | --- |
| Instance fields (state) | ❌ only constants | ✅ |
| Constructor | ❌ | ✅ (runs via <code>super(...)</code>) |
| How many per class | implement <b>many</b> | extend <b>one</b> |
| Methods | abstract, <code>default</code>, <code>static</code>, <code>private</code> | anything |
| Method access | <code>public</code> | any |
| Use it for | a <b>capability</b> / contract ("can send") | a <b>shared base</b> with common code + state |
| <code>new</code> it directly? | ❌ | ❌ |

<b>Rule of thumb</b> → start with an interface; add an abstract class underneath only when implementations share real code (like <code>validate</code> + the fixed <code>send</code> flow above).

### 🧪 Practice: 8 step-throughs

<embed source="notion-file-block://43735d09-e1ea-8162-99cc-c1cf0175784c/8ccabb9f-e2b5-497c-94d7-84b4a52dbc38?space_id=87eebb4e-e9da-41ee-8abb-fc9e15040afc&name=oop03-abstraction-practice.html">
#3 Abstraction practice: 8 programs
</embed>

<callout icon="⚠️" color="yellow_bg">
<b>Gotchas</b>

- Implementing an interface method with no <code>public</code> → compile error ("attempting to assign weaker access privileges")
- A concrete class that forgets one abstract method → compile error ("is not abstract and does not override abstract method")
- An abstract class CAN have a constructor; it runs when a child is created
- <code>new Notifier()</code> is illegal, but <code>Notifier n = new SmsNotifier()</code> is the whole point
</callout>

### 🔴 Deep dive · SDE-2

- <b>Why default methods exist (Java 8)</b> → adding <code>stream()</code> / <code>forEach()</code> to <code>Collection</code> would break every implementation → defaults let interfaces <b>evolve</b> without breaking implementers · Java 9 adds <code>private</code> interface methods for shared helper code
- <b>Default-method diamond</b> → two interfaces with the same default → ❌ compile error <i>"types Email and Sms are incompatible"</i> until the class overrides and picks

```java
interface Email { default String channel() { return "email"; } }
interface Sms   { default String channel() { return "sms"; } }
class Both implements Email, Sms {
    public String channel() { return Email.super.channel() + "+" + Sms.super.channel(); }
}
new Both().channel();   // email+sms
```

- <b>Resolution rules</b> → (1) a class method always beats an interface default · (2) a more specific interface beats its parent · (3) otherwise you must override
- <b>Functional interface</b> → exactly one abstract method → can be a lambda (<code>Comparator</code>, <code>Runnable</code>) · <code>@FunctionalInterface</code> makes the compiler enforce it
- <b>Sealed types (Java 17)</b> → <code>sealed interface Shape permits Circle, Square</code> → a closed set of implementations → the compiler can check a <code>switch</code> covers all (06 · Visitor)
- <b>JDK's real pattern</b> → interface for the type + abstract <b>skeletal</b> class for shared code (<code>List</code> + <code>AbstractList</code>) → you get both multiple-type flexibility and code reuse
- <b>Leaky abstraction</b> → an interface that exposes implementation details, e.g. <code>OrderRepository.save() throws SQLException</code> → callers now depend on JDBC anyway · translate exceptions at the boundary

<callout icon="🎤" color="purple_bg">
<b>Interview answer</b> → abstraction exposes only the essential behaviour through a contract and hides the implementation. In Java that's interfaces (pure contracts, multiple per class) and abstract classes (partial implementation with state, single inheritance). Callers code against the abstraction, so implementations can be added or swapped without changing them.
</callout>

---

## 4 · Inheritance

<callout icon="💡" color="blue_bg">
<b>TL;DR</b>

- <code>class SavingsAccount extends Account</code> → the child <b>is-a</b> parent: it gets the parent's methods and adds or changes some
- The constructor chain runs <b>parent first</b>: <code>super(...)</code> must be the first line (Java inserts <code>super()</code> if you don't)
- <code>private</code> fields are inside the child object but the child can't touch them → go through the parent's methods
- Reuse parent logic with <code>super.method()</code>
- Java: one <code>extends</code> only (no diamond for classes) · <code>final</code> class = can't be extended
</callout>

### 🧠 Why it exists

- ❌ <b>Problem</b> → many types are specialisations of a general one (savings = account + min balance + interest)
- ✅ <b>Inheritance gives 2 things</b> → (1) reuse parent code · (2) child usable <b>anywhere the parent is expected</b> → that substitutability is what makes it more than copy-paste
- <b>Parent constructor first</b> → child object contains the parent's fields and may use them immediately → parent part must be valid first → <code>super(...)</code> on line 1
- <b>Child can't touch private fields</b> → parent's methods guard its invariants · direct access = every subclass becomes a place that can break <code>Account</code>
- <b>Only one superclass</b> → two parents with the same method/field = two conflicting versions, no rule who wins (diamond) → state stays in one chain, many interfaces allowed
- ⚠️ <b>Risk</b> → child depends on the parent's <i>implementation</i> → a change inside the parent breaks unedited children (fragile base class, #7)

<image source="notion-file-block://43735d09-e1ea-8158-8ffe-c917208d7762/a0e7e1cc-c46f-4a19-8f6a-1c2230349dcb?space_id=87eebb4e-e9da-41ee-8abb-fc9e15040afc&name=oop-04-constructor-chain.svg">
new SavingsAccount calls super(1000), which calls Object's constructor; Account constructor prints first, then SavingsAccount's
</image>

### Verified example

```java
class Account {
    private int balance;
    Account(int openingBalance) {
        balance = openingBalance;
        System.out.println("Account constructor");
    }
    void deposit(int amount) {
        if (amount <= 0) throw new IllegalArgumentException("invalid amount");
        balance += amount;
    }
    void withdraw(int amount) {
        if (amount <= 0) throw new IllegalArgumentException("invalid amount");
        if (amount > balance) throw new IllegalStateException("insufficient funds");
        balance -= amount;
    }
    int getBalance() { return balance; }
}

class SavingsAccount extends Account {
    private static final int MIN_BALANCE = 1000;
    private final double rate;
    SavingsAccount(int opening, double rate) {
        super(opening);                              // parent part first
        this.rate = rate;
        System.out.println("SavingsAccount constructor");
    }
    @Override void withdraw(int amount) {
        if (getBalance() - amount < MIN_BALANCE) throw new IllegalStateException("must keep 1000");
        super.withdraw(amount);                      // reuse the parent's checks
    }
    void addInterest() { deposit((int) (getBalance() * rate)); }
}

SavingsAccount s = new SavingsAccount(2000, 0.05);   // Account constructor, SavingsAccount constructor
s.deposit(500);                                      // inherited for free
s.addInterest();
s.getBalance();                                      // 2625
Account acc = s;
acc.withdraw(2000);                                  // IllegalStateException: must keep 1000 (child's rule runs)
```

### Types of inheritance

<image source="notion-file-block://43735d09-e1ea-81bc-933c-f2d750469512/67836cf7-f59f-41e5-b20d-5f67673f66c6?space_id=87eebb4e-e9da-41ee-8abb-fc9e15040afc&name=oop-05-inheritance-types.svg">
Single, multilevel and hierarchical inheritance are allowed; multiple inheritance of classes is not, because of the diamond problem
</image>

### What the child gets

| Parent member | Inherited? | Child can use it directly? |
| --- | --- | --- |
| <code>public</code> / <code>protected</code> methods & fields | ✅ | ✅ |
| package-private | ✅ | only in the same package |
| <code>private</code> fields | ✅ (they're in the object) | ❌ → use getters / methods |
| constructors | ❌ never | call with <code>super(...)</code> |
| <code>static</code> members | accessible, but hidden not overridden | ✅ |

### When inheritance is right

- Real <b>is-a</b>, and it stays true everywhere: a child can be used anywhere a parent is expected (Liskov, see SOLID)
- You control both classes (same team / module)
- The parent was designed to be extended (documented hooks, <code>protected</code> methods)
- Otherwise → <b>composition</b> (#7)

### 🧪 Practice: 8 step-throughs

<embed source="notion-file-block://43735d09-e1ea-818b-9223-df15902bbfcd/02bde5f3-cf8d-4e53-b3e1-7fcde1f2c17b?space_id=87eebb4e-e9da-41ee-8abb-fc9e15040afc&name=oop04-inheritance-practice.html">
#4 Inheritance practice: 8 programs
</embed>

<callout icon="⚠️" color="yellow_bg">
<b>Gotchas</b>

- Parent has only <code>Account(int)</code> and the child forgets <code>super(...)</code> → compile error (Java's automatic <code>super()</code> doesn't exist)
- <code>class C extends A, B</code> → compile error, one parent only
- <code>final class Account</code> → "cannot inherit from final Account"
- Fragile base class: a change inside the parent can silently break children that relied on its internals (#7 shows a real one)
</callout>

### 🔴 Deep dive · SDE-2

- <b>Never call an overridable method from a constructor</b> → the parent constructor runs <b>before</b> the child's fields are initialised, but dispatch already goes to the child's override

```java
class Account { Account() { System.out.println("from parent ctor: " + describe()); } String describe() { return "account"; } }
class Savings extends Account {
    private String tier = "GOLD"; private int rate = 7;
    @Override String describe() { return "tier=" + tier + " rate=" + rate; }
}
new Savings();   // from parent ctor: tier=null rate=0 ❌
s.describe();    // after construction: tier=GOLD rate=7
```

- fix → make such methods <code>private</code> / <code>final</code>, or move the work out of the constructor
- <b>What every class inherits from </b><b><code>Object</code></b> → <code>equals</code>, <code>hashCode</code>, <code>toString</code>, <code>getClass</code>, <code>clone</code>, <code>wait</code> / <code>notify</code> / <code>notifyAll</code>
- <b>Covariant return</b> → an override may return a <b>subtype</b> (<code>Savings copy()</code> overriding <code>Account copy()</code>)
- <b>Design for inheritance or forbid it</b> (Effective Java) → document which methods call which (self-use), expose <code>protected</code> hooks on purpose · otherwise mark the class <code>final</code>
- <b>Controlling who extends</b> → <code>final</code> (nobody) · <code>sealed … permits A, B</code> (only listed classes) · package-private constructor (only same package)
- <b><code>protected</code></b><b> trap</b> → in another package, a subclass can use it only through <code>this</code> / its own type, not through any parent reference

<callout icon="🎤" color="purple_bg">
<b>Interview answer</b> → inheritance lets a subclass reuse and specialise a superclass through an is-a relationship. Constructors chain parent-first via <code>super</code>, private members are present but not accessible, and Java allows single class inheritance (multiple only via interfaces) to avoid the diamond problem. Use it for genuine, stable is-a hierarchies; otherwise prefer composition because inheritance tightly couples the child to the parent's implementation.
</callout>

---

## 5 · Polymorphism

<callout icon="💡" color="blue_bg">
<b>TL;DR</b>

- "One name, many forms"
- <b>Compile-time</b> (overloading): same method name, different parameters → the compiler picks by the argument types
- <b>Runtime</b> (overriding): same signature in a child → the JVM picks by the <b>real object</b> (dynamic dispatch)
- <b>Reference type</b> decides what you're allowed to call · <b>object type</b> decides which version runs
- Payoff: one loop over <code>List&lt;Shape&gt;</code> replaces a long <code>if/else</code> on type
</callout>

### 🧠 Why it exists

- 🎯 <b>Goal</b> → write code once against a general type, works for every subtype, even ones not written yet
- 💥 <b>Without it</b> → <code>if circle … else if square …</code> everywhere → every new type edits every branch
- <b>Two separate decisions</b>
  - compile time: compiler knows only the <i>declared</i> type → checks "is this call legal for <code>Shape</code>?" → safety before running
  - runtime: JVM knows the real object → its class's method table points <code>area()</code> at its own version
  - → <b>reference decides what you may call, object decides what runs</b>
- <b>Overloading = compile time</b> → overloads are different methods sharing a name · compiler picks by visible argument types, baked into bytecode
- <b>Fields & static aren't polymorphic</b> → not reached through the method table · resolved from the declared type

<image source="notion-file-block://43735d09-e1ea-814c-9b26-e876276ff697/cab369ae-6f5d-4eaf-8026-36c0c2f54a37?space_id=87eebb4e-e9da-41ee-8abb-fc9e15040afc&name=oop-06-dynamic-dispatch.svg">
Notifier n = new EmailNotifier(): javac checks the call against Notifier, the JVM runs EmailNotifier.send; calling a method Notifier doesn't have is a compile error
</image>

### Verified example

```java
// 1) Overloading: picked at compile time
class Printer {
    void print(int x)    { System.out.println("int " + x); }
    void print(double x) { System.out.println("double " + x); }
    void print(String x) { System.out.println("String " + x); }
}
p.print(5);  p.print(5.0);  p.print("5");     // int 5 · double 5.0 · String 5

// 2) Overriding: picked at runtime
interface Shape { double area(); }
record Circle(double r) implements Shape { public double area() { return Math.PI * r * r; } }
record Rect(double w, double h) implements Shape { public double area() { return w * h; } }

double total = 0;
for (Shape s : List.of(new Circle(1), new Rect(2, 3)))
    total += s.area();                         // each object runs ITS area()
System.out.printf("%.2f%n", total);           // 9.14 → no if/else on the type anywhere

// 3) Getting the child back safely
Shape s = shapes.get(0);
if (s instanceof Circle c) System.out.println("radius " + c.r());   // radius 1.0
Object o = "hello";
Integer n = (Integer) o;                       // ClassCastException at runtime
```

### Overloading vs overriding

|  | Overloading | Overriding |
| --- | --- | --- |
| Where | same class (or inherited) | child class |
| Signature | same name, <b>different parameters</b> | <b>same</b> name + parameters |
| Return type | can be anything (alone it doesn't count) | same or a subtype |
| Decided | <b>compile time</b>, by declared argument types | <b>runtime</b>, by the actual object |
| Also called | static polymorphism | dynamic polymorphism / dynamic dispatch |

### 🔍 How Java picks an overload

1. <b>Exact</b> match (<code>int</code> → <code>f(int)</code>)
2. <b>Widening</b> (<code>int</code> → <code>f(long)</code> / <code>f(double)</code>)
3. <b>Boxing</b> (<code>int</code> → <code>f(Integer)</code> / <code>f(Object)</code>)
4. <b>Varargs</b> (<code>f(int...)</code>) last

### 🧪 Practice: 8 step-throughs

<embed source="notion-file-block://43735d09-e1ea-8125-9f83-c4e5ede4549b/894d9987-8281-4c7f-8e3c-46cf7895a372?space_id=87eebb4e-e9da-41ee-8abb-fc9e15040afc&name=oop05-polymorphism-practice.html">
#5 Polymorphism practice: 8 programs
</embed>

<callout icon="⚠️" color="yellow_bg">
<b>Gotchas</b>

- Two methods that differ only by return type → compile error "is already defined"
- <code>Shape s = new Circle(1); s.r()</code> → compile error: <code>Shape</code> has no <code>r()</code>, even though the object does
- A bad downcast compiles but throws <code>ClassCastException</code> → check with <code>instanceof</code> first
- Fields, <code>static</code>, <code>private</code> and <code>final</code> methods are NOT polymorphic
</callout>

### 🔴 Deep dive · SDE-2

- <b>Override rules</b> (the compiler's half of LSP)

| Part of the method | Override must be |
| --- | --- |
| Name + parameter types | identical |
| Return type | same or a subtype (covariant) |
| Access | same or <b>wider</b> |
| Checked exceptions | same, narrower or none |
| <code>static</code> / <code>private</code> / <code>final</code> | can't be overridden |

- <b>Hiding ≠ overriding</b> → fields and static methods are picked by the <b>reference</b> type

```java
Animal a = new Dog();
a.name + " " + a.sound() + " " + a.kind()   // animal woof Animal.kind
```

- <b>Overload resolution traps</b>

```java
print(null);          // String   → the most specific overload wins (String over Object)
Object o = "hi";
print(o);             // Object   → chosen by the STATIC type, not the object
box(5);               // long     → widening beats boxing (long over Integer)
// print(String) + print(Integer), then print(null) → ❌ "reference to print is ambiguous"
```

- <b>How dispatch really works</b>
  - bytecode <code>invokevirtual</code> / <code>invokeinterface</code> → runtime lookup in the class's method table
  - <code>invokestatic</code> / <code>invokespecial</code> (private, constructors, <code>super.x()</code>) → fixed at compile time
  - the JIT inlines call sites that only ever see one type → polymorphism is almost free in hot code
- <b>Generics = compile-time polymorphism</b> → erased at runtime: <code>List&lt;String&gt;</code> and <code>List&lt;Integer&gt;</code> are the same class, so you can't overload on the type argument

<callout icon="🎤" color="purple_bg">
<b>Interview answer</b> → polymorphism lets one interface represent many forms. Compile-time polymorphism is method overloading, resolved by the compiler from argument types. Runtime polymorphism is method overriding, where the JVM dispatches on the actual object type, so code written against a supertype like <code>Shape</code> works with any subtype and new types don't require changing that code.
</callout>

---

## 6 · Relationships (Association, Aggregation, Composition, Dependency)

<callout icon="💡" color="blue_bg">
<b>TL;DR</b>

- One question: <b>when class A uses class B, how tightly are they tied?</b>
- Two checks decide it → (1) does A <b>store</b> B in a field? (2) does A <b>own</b> B (creates it, nobody else holds it, B dies with A)?
- Loosest → tightest: <b>Dependency → Association → Aggregation → Composition</b>
- Java has no keyword for any of them → you see it in <b>who calls </b><b><code>new</code></b> and <b>who else holds a reference</b>
</callout>

### 🧠 Why it exists

- 🎯 A design is mostly links between objects · each link decides <b>what breaks when something changes or is deleted</b>
- 🔑 Two things decide a link → <b>lifetime</b> (who controls when B dies) and <b>access</b> (who else can touch B)
- 🎤 That's exactly what interviewers probe → "Order is deleted: what happens to its items? To the customer?"

<image source="notion-file-block://43735d09-e1ea-81f7-946b-ce854939a7cb/1cfc58cc-583b-4464-871d-f4edf652a099?space_id=87eebb4e-e9da-41ee-8abb-fc9e15040afc&name=oop-07-relationships.svg">
Six UML arrows from weakest to strongest: dependency, association, aggregation, composition, plus inheritance and realization
</image>

### 1️⃣ Dependency → "I use you for a moment"

- B comes in as a <b>method parameter</b> (or local variable), gets used, then forgotten
- A has <b>no field</b> of type B → the link lasts <b>one method call</b>
- Only coupling: if B's method changes, A's code breaks
- UML: dashed arrow <code>- - -&gt;</code>

```java
class OrderService {
    void checkout(Order o, PaymentGateway gateway) {   // B arrives as a parameter
        gateway.charge(o.total());                     // used once
    }                                                  // link gone
}
```

### 2️⃣ Association → "I know you"

- A <b>stores B in a field</b> → the link lasts as long as A does
- Both were created separately and live <b>independently</b> · neither is a <i>part</i> of the other
- Delete A → B still exists
- UML: plain arrow <code>──&gt;</code>

```java
class Doctor {
    private final List<Patient> patients = new ArrayList<>();
    void addPatient(Patient p) { patients.add(p); }    // Patient created somewhere else
}
```

### 3️⃣ Aggregation → "you're part of my group, but you're not mine"

- Association <b>plus whole/part meaning</b>: A is a whole, B is a part
- But B is <b>created outside</b> and <b>passed in</b> → it can be <b>shared</b>
- Delete A → B <b>survives</b>
- Tell-tale in code: <b>the part comes in through a parameter</b>
- UML: hollow diamond on the whole <code>Team ◇── Player</code>

```java
class Team {
    private final List<Player> players = new ArrayList<>();
    void add(Player p) { players.add(p); }             // Player came from outside
}
Player virat = new Player("Virat");   // created OUTSIDE any team
india.add(virat);
rcb.add(virat);                       // same object in 2 teams → shared
india = null;                         // India gone → virat still in RCB → RCB [Virat] (verified)
```

### 4️⃣ Composition → "you're mine, you live and die with me"

- A <b>creates B itself</b> (the <code>new</code> is inside A)
- B is <b>never shared</b> and <b>never handed out</b>
- Delete A → nothing else points at B → it's garbage-collected with A
- Tell-tale in code: <b><code>new Part()</code></b><b> inside the whole, and the part never leaks out</b>
- Quick test: does B make sense without A? An <code>OrderItem</code> with no <code>Order</code> → no → composition
- UML: filled diamond on the whole <code>Order ◆── OrderItem</code>

```java
class Order {
    private final List<OrderItem> items = new ArrayList<>();
    void addItem(String product, int qty) { items.add(new OrderItem(product, qty)); }   // the WHOLE does the new
    int totalQty() { return items.stream().mapToInt(i -> i.qty).sum(); }
}
order.addItem("keyboard", 1);
order.addItem("mouse", 2);
order.totalQty();   // 3 (verified)
order = null;       // nobody else points at the items → they go with it
```

- ⚠️ <b>Leaking the part kills composition</b>

```java
List<OrderItem> getItems() { return items; }                 // ❌ anyone can now hold / change the items
List<OrderItem> getItems() { return List.copyOf(items); }    // ✅ ownership stays with Order
```

### 🤔 Association vs aggregation (the confusing pair)

- In Java code they look <b>identical</b> → a field pointing to an object created elsewhere
- The difference is only <b>meaning</b> → ask: <b>"Is A </b><i><b>made of</b></i><b> B's?"</b>

| Pair | Is A made of B's? | So it's |
| --- | --- | --- |
| Team → Player | ✅ a team is made of players | Aggregation |
| Playlist → Song | ✅ a playlist is made of songs | Aggregation |
| Department → Employee | ✅ a department is made of employees | Aggregation |
| Doctor → Patient | ❌ a doctor isn't made of patients | Association |
| Student → Course | ❌ a student isn't made of courses | Association |

- 🪜 <b>The ladder</b>
  - Association → A knows B (no whole/part)
  - Aggregation → whole/part, B can exist alone
  - Composition → whole/part, B can't exist without A
- 🎤 Even UML leaves aggregation vague → interviewers mostly test <b>aggregation vs composition</b>: <i>does the part die with the whole?</i>

### 🔍 Which one is it?

<image source="notion-file-block://43735d09-e1ea-81ca-b0b0-da6587d8104a/a781834a-9644-4fbc-96ce-0dc2dcbbecf0?space_id=87eebb4e-e9da-41ee-8abb-fc9e15040afc&name=oop-08-pick-relationship.svg">
Decision flow: is X a kind of Y → inheritance; no stored reference → dependency; not a part → association; part that can exist alone → aggregation; otherwise composition
</image>

|  | Stores a reference? | Who creates the part? | Shared? | Part survives the whole? | Example |
| --- | --- | --- | --- | --- | --- |
| Dependency | ❌ | caller | — | — | <code>OrderService</code> → <code>PaymentGateway</code> param |
| Association | ✅ | outside | ✅ | ✅ | <code>Doctor</code> ↔ <code>Patient</code> |
| Aggregation | ✅ | outside | ✅ | ✅ | <code>Team</code> ◇— <code>Player</code> |
| Composition | ✅ | <b>the whole</b> | ❌ | ❌ | <code>Order</code> ◆— <code>OrderItem</code> |

### 🧪 Practice: 5 step-throughs

<embed source="notion-file-block://43735d09-e1ea-8100-b1c8-fb6e6d024035/52773dfc-3f32-4c14-a76c-74a3027e4a89?space_id=87eebb4e-e9da-41ee-8abb-fc9e15040afc&name=oop06-relationships-practice.html">
#6 Relationships practice: 5 programs
</embed>

<callout icon="⚠️" color="yellow_bg">
<b>Gotchas</b>

- Java has no keyword for these: it's all just fields. The difference is <b>lifecycle and ownership</b>, which you show in the design
- <code>getItems()</code> returning the real list turns composition into "anyone can add parts" → an <code>OrderItem</code> with qty -5 got in without validation (practice #5)
- The diamond always sits on the <b>whole</b> (Order ◆— OrderItem), not on the part
- Don't mix up the two "compositions": #6 composition = strict ownership (◆) · #7 "composition over inheritance" = any has-a link instead of <code>extends</code>
</callout>

### 🔴 Deep dive · SDE-2

- <b>Multiplicity → code</b> → <code>1</code> = required field · <code>0..1</code> = nullable / <code>Optional</code> return · <code>*</code> = collection exposed read-only
- <b>Bidirectional links</b> → both sides must stay consistent → one method updates both (<code>doctor.addPatient(p)</code> also sets <code>p.doctor</code>) · prefer one direction unless both are really navigated
- <b>Cyclic dependencies</b> (A uses B, B uses A) → can't test or change one without the other · break with an interface (DIP) or an event (Observer)
- <b>Ownership in a database</b> → composition ≈ cascade delete + orphan removal (JPA <code>cascade = ALL, orphanRemoval = true</code>) · aggregation ≈ a join table, no cascade delete
- <b>Java detail</b> → a non-static inner class silently holds a reference to its outer object → can keep the outer alive (leak) → prefer <code>static</code> nested classes
- <b>What interviewers probe</b> → "Order is deleted: what happens to its items? to the customer?" → answer with the relationship type and lifecycle

<callout icon="🎤" color="purple_bg">
<b>Interview answer</b> → dependency is a temporary use inside a method; association is a stored, independent link; aggregation is a has-a where parts are shared and outlive the whole; composition is exclusive ownership where the whole creates and controls its parts and they share its lifecycle. In code, composition means the whole instantiates the parts and never exposes them for outside modification.
</callout>

---

## 7 · Composition over Inheritance

<callout icon="💡" color="blue_bg">
<b>TL;DR</b>

- Two ways to reuse behaviour → <b>inheritance</b> (is-a: <code>Savings extends Account</code>) vs <b>composition</b> (has-a: <code>Account</code> holds a <code>WithdrawalPolicy</code> and asks it)
- Rule → <b>default to composition</b>, use inheritance only for a real, stable is-a
- Inheritance breaks in 4 ways → class explosion · broken promises · fragile base class · frozen at compile time
- Composition fixes all 4 → and becomes Strategy, Decorator, State, Bridge later
- "Composition" here = any has-a link (any of #6's kinds), not only strict ◆ ownership
</callout>

### 🧠 Why it exists

- 🎯 <b>Setup</b> → accounts with different withdrawal rules: savings keeps ₹1000 minimum, current allows ₹5000 overdraft
- ❌ <b>Instinct</b> → <code>SavingsAccount extends Account</code>, <code>CurrentAccount extends Account</code> → looks clean until requirements grow
- 🔑 <b>Root cause</b> → inheritance answers "what is it?" <b>once</b>, at compile time, along <b>one</b> parent chain · real behaviour varies on <b>many independent axes</b> and can change at runtime

### Problem 1: class explosion

- New requirement: some accounts earn interest, some don't
- With inheritance → one class per <b>combination</b>: <code>SavingsWithInterest</code>, <code>SavingsNoInterest</code>, <code>CurrentWithInterest</code>, <code>CurrentNoInterest</code>
- 2 rules × 2 interest options = 4 classes → add fees yes/no = <b>8</b> → every feature <b>multiplies</b> the count
- Why → a class has one parent chain, so it can only vary along one axis

<image source="notion-file-block://43735d09-e1ea-814a-a7bf-c70e1ad9fb41/8fd96c2d-4a2e-40fa-9f25-807a871cd4c7?space_id=87eebb4e-e9da-41ee-8abb-fc9e15040afc&name=oop-09-class-explosion.svg">
Using subclasses for each withdrawal rule and interest option multiplies into four classes, and OverdraftAccount breaks the balance ≥ 0 promise
</image>

### Problem 2: the child breaks the parent's promise (verified)

- Parent code was written trusting "balance ≥ 0"
- The child overrides <code>withdraw</code> and breaks that trust → every caller expecting an <code>Account</code> gets surprised (an LSP violation, see 02 · SOLID)

```java
class Account {
    protected int balance;
    boolean withdraw(int amount) { if (amount > balance) return false; balance -= amount; return true; }
    boolean isSafeForLoan() { return balance >= 0; }     // parent code trusts "balance ≥ 0"
}
class CurrentAccount extends Account {
    @Override boolean withdraw(int amount) {
        if (balance - amount < -5000) return false;       // overdraft allowed
        balance -= amount; return true;
    }
}
Account a = new CurrentAccount(1000);
a.withdraw(4000);
a.balance + " safe=" + a.isSafeForLoan()               // -3000 safe=false ❌ the parent's promise is broken
```

### Problem 3: fragile base class (verified, the classic one)

- Goal: a <code>HashSet</code> that counts how many items were ever added

```java
class CountingSet<E> extends HashSet<E> {
    int addCount = 0;
    @Override public boolean add(E e) { addCount++; return super.add(e); }
    @Override public boolean addAll(Collection<? extends E> c) { addCount += c.size(); return super.addAll(c); }
}
s.addAll(List.of("a", "b", "c"));
s.addCount;      // 6, not 3 ❌
```

- <b>Why 6?</b>
  - your <code>addAll</code> adds 3
  - then <code>super.addAll</code> → HashSet's <code>addAll</code> internally calls <code>add()</code> for each item
  - that <code>add()</code> is <b>your override</b> → +1 each → +3 → total 6
- 🔑 <b>Lesson</b> → the child depends on the parent's <b>hidden internals</b> ("does addAll call add?") · the parent never promised either way → a future JDK can silently break or fix you

### Problem 4: frozen at compile time

- An object created as <code>SavingsAccount</code> is Savings <b>forever</b>
- Customer upgrades to overdraft → you can't change an object's class → create a new object and copy all the data

### ✅ The fix: has-a a policy

- Pull the part that <b>varies</b> into its own interface → the account <b>holds</b> one and asks it

<image source="notion-file-block://43735d09-e1ea-81ab-9b2a-c9991fbbda95/1740d5d8-3dbf-4622-b029-8e1c12171092?space_id=87eebb4e-e9da-41ee-8abb-fc9e15040afc&name=oop-10-composition-fix.svg">
A final Account has a WithdrawalPolicy interface; MinBalancePolicy and OverdraftPolicy implement it and are passed in
</image>

```java
interface WithdrawalPolicy { boolean canWithdraw(int balance, int amount); }

class MinBalancePolicy implements WithdrawalPolicy {
    private final int min;
    MinBalancePolicy(int min) { this.min = min; }
    public boolean canWithdraw(int balance, int amount) { return balance - amount >= min; }
}
class OverdraftPolicy implements WithdrawalPolicy {
    private final int limit;
    OverdraftPolicy(int limit) { this.limit = limit; }
    public boolean canWithdraw(int balance, int amount) { return balance - amount >= -limit; }
}

final class Account {                                        // final → nobody subclasses it to skip the check
    private int balance;
    private WithdrawalPolicy policy;
    Account(int balance, WithdrawalPolicy policy) { this.balance = balance; this.policy = policy; }
    void changePolicy(WithdrawalPolicy p) { this.policy = p; }
    boolean withdraw(int amount) {
        if (amount <= 0 || !policy.canWithdraw(balance, amount)) return false;
        balance -= amount;
        return true;
    }
}

Account savings = new Account(5000, new MinBalancePolicy(1000));
savings.withdraw(4500);                                    // false → would leave 500 < 1000
Account acc = new Account(2000, new MinBalancePolicy(1000));
acc.changePolicy(new OverdraftPolicy(3000));               // upgrade at RUNTIME, same object
acc.withdraw(1500);                                        // true → balance 500
new Account(10000, (bal, amt) -> amt <= 2000 && amt <= bal);   // a new rule as a lambda, no new class
```

| Problem | How composition fixes it |
| --- | --- |
| Class explosion | each axis gets its own interface → 2 + 2 + 2 small classes, combined by plugging |
| Broken promise | <code>Account</code> is <code>final</code> and runs its own checks before asking the policy → it keeps control of its rules |
| Fragile base class | you only call the part's <b>public</b> methods → its internals can't call back into you |
| Frozen behaviour | <code>changePolicy()</code> swaps behaviour at runtime, same object |
| Bonus: testing | test each policy alone, or pass a fake policy into <code>Account</code> |

<b>CountingSet fixed the same way</b> → <b>hold</b> a <code>Set</code> instead of <b>being</b> one (verified)

```java
class CountingSet<E> {
    private final Set<E> inner;                 // HAS-A Set
    int addCount = 0;
    CountingSet(Set<E> inner) { this.inner = inner; }
    boolean add(E e) { addCount++; return inner.add(e); }
    boolean addAll(Collection<? extends E> c) { addCount += c.size(); return inner.addAll(c); }
}
new CountingSet<>(new HashSet<>()).addAll(List.of("a", "b", "c"));   // addCount 3 ✅
// inner.addAll calls HashSet's own add(), not yours
new CountingSet<>(new TreeSet<>())   // works with ANY Set → inheritance could only ever wrap HashSet
```

- That wrapper idea is the <b>Decorator</b> pattern (05)

### Inheritance vs composition

|  | Inheritance (is-a) | Composition (has-a) |
| --- | --- | --- |
| Behaviour chosen | compile time, fixed | runtime, swappable |
| Coupling | child depends on parent internals | depends only on an interface |
| New variation | new subclass (combinations multiply) | new small class, plug it in |
| Breaks encapsulation? | often (fragile base class) | no |
| Testing | must test through the hierarchy | test each part alone, mock the interface |
| Good for | genuine, stable is-a you control | everything else (most of the time) |

### 🧪 Practice: 6 step-throughs

<embed source="notion-file-block://43735d09-e1ea-8103-9adc-e2a6bdc53041/fd9ea015-24e9-47cb-9a4e-a8ae18ca9f3a?space_id=87eebb4e-e9da-41ee-8abb-fc9e15040afc&name=oop07-composition-practice.html">
#7 Composition over Inheritance practice: 6 programs
</embed>

<callout icon="⚠️" color="yellow_bg">
<b>Gotchas</b>

- "Reuse code" alone is not a reason to extend: ask "is it <b>always</b> usable as the parent?"
- Extending a class you don't own (<code>HashSet</code>, <code>ArrayList</code>) ties you to its hidden implementation
- Composition isn't free: more small classes and wiring. Still the default for behaviour that varies
</callout>

### 🔴 Deep dive · SDE-2

- <b>Quick test before writing </b><b><code>extends</code></b> → "can the child be used <b>everywhere</b> the parent is, with <b>no surprises</b>, forever?" → if you hesitate, compose
- <b>This idea becomes patterns</b> → Strategy (swap an algorithm = the policy above) · Decorator (wrap to add behaviour = CountingSet) · State, Bridge (same has-a trick)
- <b>Delegation cost</b> → you write forwarding methods by hand (Lombok <code>@Delegate</code> generates them) · one extra hop per call
- <b>Mixins</b> → interfaces with <code>default</code> methods add reusable behaviour from several sources without single inheritance
- <b>When inheritance is still the right call</b> → framework base classes meant to be extended (Template Method), <code>sealed</code> hierarchies of value types, exception hierarchies
- <b>In real code</b> → composition + dependency injection = how Spring apps are built: behaviour is a bean you inject, not a parent you extend

<callout icon="🎤" color="purple_bg">
<b>Interview answer</b> → prefer composition because inheritance couples the subclass to the parent's implementation (fragile base class), fixes behaviour at compile time, and multiplies subclasses for every combination. With composition, a class holds its varying behaviour behind an interface, so it can be swapped at runtime, tested in isolation and extended by adding classes. Use inheritance only for true, stable is-a relationships, typically within code you control.
</callout>

---

## 🎯 Traps

<callout icon="🎯" color="red_bg">
<b>Read this before an interview</b> → the questions that catch people in OOP, all verified
</callout>

| Code / question | Answer | Rule |
| --- | --- | --- |
| <code>BankAccount b = a; b.deposit(500);</code> → <code>a.balance</code>? | changed too | copying a variable copies the arrow, not the object |
| <code>balance = balance;</code> in the constructor | field stays 0 | the parameter hides the field → <code>this.balance</code> |
| wrote <code>BankAccount(int)</code>, then <code>new BankAccount()</code> | ❌ compile error | the free no-arg constructor is gone |
| static method reads an instance field | ❌ compile error | no object → no <code>this</code> |
| getter returns the internal <code>List</code> | callers can change your state | return <code>List.copyOf</code> / unmodifiable |
| <code>new Notifier()</code> on an interface / abstract class | ❌ compile error | can't instantiate; use a concrete class |
| interface method implemented without <code>public</code> | ❌ compile error | interface methods are public |
| child constructor with no <code>super(...)</code>, parent has only <code>Account(int)</code> | ❌ compile error | Java inserts <code>super()</code>, which doesn't exist |
| <code>class C extends A, B</code> | ❌ compile error | one class parent only (many interfaces OK) |
| two methods differing only in return type | ❌ compile error | return type isn't part of the overload signature |
| <code>Shape s = new Circle(1); s.r()</code> | ❌ compile error | the reference type decides what you can call |
| <code>(Integer) (Object) "hello"</code> | <code>ClassCastException</code> at runtime | check with <code>instanceof</code> first |
| <code>CountingSet extends HashSet</code>, <code>addAll</code> of 3 | <code>addCount = 6</code> | fragile base class → wrap instead of extend |
| overdraft subclass of an account promising balance ≥ 0 | breaks parent code | LSP violation → compose a policy |
| Team ◇ Player vs Order ◆ OrderItem | shared & survives vs owned & dies with it | aggregation vs composition |
| method does <code>a = new Account(999)</code> → caller's <code>acc</code>? | unchanged | Java passes the reference by value |
| <code>equals</code> overridden, <code>hashCode</code> not → <code>HashSet.contains</code> | <code>false</code> | override both, always |
| order of static blocks, instance blocks, constructors (parent + child) | P-static, C-static, P-block, P-ctor, C-block, C-ctor | statics once per class |
| overridable method called from the parent constructor | sees child fields as <code>null</code> / <code>0</code> | don't call overridable methods in constructors |
| two interfaces with the same default method | ❌ compile error until you override | pick with <code>X.super.m()</code> |
| <code>print(null)</code> with <code>print(Object)</code>  • <code>print(String)</code> | <code>String</code> | most specific overload |
| <code>box(5)</code> with <code>box(long)</code>  • <code>box(Integer)</code> | <code>long</code> | widening beats boxing |
| <code>Animal a = new Dog(); a.name</code> | Animal's field | fields and statics aren't polymorphic |
| <code>final List</code> field → immutable? | no | <code>final</code> fixes the reference only |
