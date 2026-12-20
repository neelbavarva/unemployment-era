<content>
<callout icon="🧭" color="gray_bg">
<b>06 · Behavioral Patterns</b> · Roadmap topics #29–#38 · Format: TL;DR → 🧠 Why it exists → diagram → code → ⚠️ Gotchas → 🎤 Interview answer · Practice widget + 🎯 Traps at the end
</callout>

<callout icon="🪜" color="gray_bg">
<b>How every topic is ordered: easy → deep</b>

- 🟢 <b>TL;DR + 🧠 Why it exists</b> → the core idea and the problem it solves
- 🟡 <b>Diagram, verified code, gotchas</b> → working level
- 🔴 <b>Deep dive · SDE-2</b> → the follow-ups FAANG / top-startup interviewers push on
- 🎤 <b>Interview answer</b> → say it out loud
</callout>

<table-of-contents color="gray" />

## What behavioral patterns are really about

- Creational → <i>who creates</i> · Structural → <i>how objects are wired</i> · Behavioral → <b>who decides what happens, and who knows about whom</b>
- ❌ <b>Common enemy</b> → varying behaviour (pricing, states, handlers, listeners) written as <code>if/else</code> / <code>switch</code> inside a class that shouldn't change
- ✅ <b>Common move</b> → pull the varying part into its own object, stable class talks to it through an interface
- = OCP + DIP applied to <i>behaviour</i>

| Pattern | What varies | Moved into |
| --- | --- | --- |
| Strategy | the algorithm | a strategy object the client picks |
| Observer | who reacts to an event | a list of listeners |
| Command | which action, and when | an action object (execute / undo) |
| State | behaviour per state | one object per state |
| Template Method | some steps of a fixed flow | subclass overrides |
| Chain of Responsibility | who handles a request | a linked list of handlers |
| Iterator | how to walk a collection | an iterator object |
| Mediator | how many objects coordinate | one hub |
| Memento | a past state | an opaque snapshot |
| Visitor | operations over a fixed type family | a visitor class per operation |

---

## 29 · Strategy

<callout icon="💡" color="blue_bg">
<b>TL;DR</b>

- Each version of an algorithm = its own class behind one interface
- The context holds one and delegates
- Swap at runtime, context untouched
</callout>

### 🧠 Why it exists

- ❌ <b>Problem</b> → fare rules keep growing (normal → surge → night → corporate) inside <code>Ride.price()</code> as <code>if/else</code>
- 💥 <b>Every new rule</b> → edits + retests <code>Ride</code>, risks breaking working rules → the user of the rule changes because of the rule (SRP/OCP)
- 🔑 <b>Insight</b> → "how to compute the fare" is a <b>separate decision</b> from "a ride happens"
- ✅ <b>Fix</b> → give that decision an interface (<code>FareStrategy</code>) → each rule is a class you add/test/delete alone
- <b>Why has-a, not is-a</b> → a field can be <b>replaced while running</b>; a parent class can't

<image source="notion-file-block://43835d09-e1ea-8170-8127-febb1c8fe5d7/c469ddfe-ed8d-4107-a2e7-3448a3ca0b21?space_id=87eebb4e-e9da-41ee-8abb-fc9e15040afc&name=beh-01-strategy.svg">
Strategy: the context holds an interface, concrete algorithms plug in
</image>

```java
interface FareStrategy { int fare(int km); }
class Normal implements FareStrategy { public int fare(int km) { return km * 10; } }
class Surge  implements FareStrategy { public int fare(int km) { return km * 15; } }

class Ride {
    private FareStrategy strategy;
    Ride(FareStrategy s) { strategy = s; }
    void setStrategy(FareStrategy s) { strategy = s; }
    int price(int km) { return strategy.fare(km); }   // no if/else
}

Ride r = new Ride(new Normal());
System.out.println(r.price(10));   // 100
r.setStrategy(new Surge());
System.out.println(r.price(10));   // 150
```

<callout icon="⚠️" color="yellow_bg">
<b>Gotchas</b>

- The <code>if/else</code> doesn't vanish, it moves to <i>where the strategy is chosen</i> → keep it in one place (<code>Map&lt;Type, FareStrategy&gt;</code>; Spring can inject <code>Map&lt;String, FareStrategy&gt;</code>)
- One-method strategy = lambda · <code>Comparator</code> is a strategy
- No strategy for behaviour that never varies (YAGNI)
</callout>

### 🔴 Deep dive · SDE-2

- <b>Selecting the strategy</b> → a registry <code>Map&lt;Key, Strategy&gt;</code> (Spring can inject <code>Map&lt;String, FareStrategy&gt;</code> keyed by bean name) · unknown key → a default / Null Object, not <code>null</code>
- <b>Lambda or class?</b> → lambda for tiny stateless rules · class when the strategy needs dependencies (a rate service), config, or its own tests
- <b>Enum strategies</b> → a fixed set with constant-specific methods (<code>enum Fare { NORMAL { int fare(int km) {…} }, SURGE {…} }</code>) → compact, but adding one edits the enum
- <b>Stateless = shareable</b> → one instance can serve all threads · a strategy holding per-request state must not be shared
- <b>Combining</b> → Strategy picked by a Factory, wrapped by Decorators (surge on top of night rate) → a typical SDE-2 pricing design

<callout icon="🎤" color="purple_bg">
<b>Interview answer</b> · "Strategy encapsulates interchangeable algorithms behind one interface. The context holds a reference and delegates, so new algorithms are new classes and the context stays closed for modification. It uses composition, so the algorithm can change at runtime. Example: <code>Comparator</code>, payment methods, pricing rules in a parking lot."
</callout>

---

## 30 · Observer

<callout icon="💡" color="blue_bg">
<b>TL;DR</b>

- Subject keeps a list of listeners behind an interface
- Calls each one when something happens
- Never knows who is listening
</callout>

### 🧠 Why it exists

- ❌ <b>Problem</b> → order placed → email, inventory, analytics · naive <code>place()</code> calls each directly
- 💥 <b>Result</b> → <code>OrderService</code> depends on every team that cares
  - adding SMS edits it
  - analytics outage can break ordering
  - can't test it alone
- 🔑 <b>Insight</b> → the relationship is one-way: the order happened, others <b>react</b>
- ✅ <b>Fix</b> → reverse the dependency: subject knows only <code>OrderListener</code> + a list, interested parties register themselves
- <b>Result</b> → subject just announces · reactions become <b>data</b> (a list, changes at runtime), not code

<image source="notion-file-block://43835d09-e1ea-818c-9a16-f316691a6406/d55e7102-27b1-4787-aba2-9ed0c8d786f5?space_id=87eebb4e-e9da-41ee-8abb-fc9e15040afc&name=beh-03-observer-class.svg">
Observer: subject keeps a list of Subscriber, calls each
</image>

```java
interface OrderListener { void onPlaced(String id); }

class OrderService {
    private final List<OrderListener> listeners = new ArrayList<>();
    void subscribe(OrderListener l) { listeners.add(l); }
    void place(String id) {
        System.out.println("order " + id + " saved");
        for (OrderListener l : listeners) l.onPlaced(id);
    }
}

s.subscribe(id -> System.out.println("email for " + id));
s.subscribe(id -> System.out.println("inventory update for " + id));
s.place("A1");
// order A1 saved / email for A1 / inventory update for A1
```

<callout icon="⚠️" color="yellow_bg">
<b>Gotchas</b>

- No unsubscribe → listeners stay alive → memory leak
- Synchronous: a slow / throwing listener blocks or breaks the rest (try/catch or go async)
- Notification order is not a contract
- Observer = in-process · Pub/Sub (Kafka) = broker in between, across services
</callout>

### 🔴 Deep dive · SDE-2

- <b>A listener that unsubscribes during notification</b> (verified, nasty)

```java
Listener once = new Listener() {                       // anonymous class: in a lambda, `this` isn't the listener
    public void on(String e) { System.out.println("once got " + e); listeners.remove(this); }
};
listeners.add(once); listeners.add(audit);
for (Listener l : listeners) l.on("ORDER_PLACED");
// ArrayList → "once got ORDER_PLACED" … and audit is SILENTLY SKIPPED (no exception!)
// CopyOnWriteArrayList → once got it, audit got it ✅ (iterates a snapshot)
```

- <b>Why and fix</b>
  - why → removing shifts the list, the loop's cursor now equals the size, so it just stops
  - fix → <code>CopyOnWriteArrayList</code> (reads ≫ writes, typical for listeners) or copy the list before notifying
- <b>Isolate failures</b> → wrap each listener call in try/catch so one bad listener can't stop the rest
- <b>Sync vs async</b> → async (executor / queue) protects the publisher's latency, but you lose ordering and must handle errors and retries
- <b>Push vs pull</b> → push the data in the event vs send "something changed" and let listeners query → push is simpler, pull avoids stale or huge payloads
- <b>Spring</b> → <code>ApplicationEventPublisher</code> + <code>@EventListener</code> · <code>@TransactionalEventListener(AFTER_COMMIT)</code> so you never email about an order whose transaction rolled back
- <b>Across services</b> → publish to Kafka · to avoid "DB saved but event lost", use the Outbox pattern (System Design)

<callout icon="🎤" color="purple_bg">
<b>Interview answer</b> · "Observer defines a one-to-many dependency: when the subject changes, all registered observers are notified through a common interface. It decouples the publisher from its consumers, so new reactions don't change the subject. Pitfalls: leaks from missing unsubscribe, and slow observers blocking the subject. At system scale the same idea becomes Pub/Sub with a broker."
</callout>

---

## 31 · Command

<callout icon="💡" color="blue_bg">
<b>TL;DR</b>

- A request becomes an object with <code>execute()</code> (often <code>undo()</code>)
- As an object it can be stored, queued, logged, retried or undone
</callout>

### 🧠 Why it exists

- ❌ <b>Problem</b> → a method call is gone the instant it finishes → can't list it, delay it, or reverse it
- 🎯 <b>But we need</b> → undo (editors), queues (job systems), audit logs (banks) → the <i>request itself</i> must outlive the call
- ✅ <b>Fix</b> → wrap the call in an object: <b>what, on what, with which args</b> (+ how to reverse)
- <b>Roles</b> → invoker (button, worker) just calls <code>execute()</code> · receiver (editor, light) does the work
- <b>Undo for free</b> → stack of executed commands = history · pop + <code>undo()</code>
- 🔑 Separating <i>deciding</i> from <i>doing</i> is what makes delay, replay and reversal possible

<image source="notion-file-block://43835d09-e1ea-81ec-b178-dc0579411edb/799a0ea9-2df3-4615-b813-f361166b3943?space_id=87eebb4e-e9da-41ee-8abb-fc9e15040afc&name=beh-04-command-seq.svg">
Command: invoker → command object → receiver, history stack for undo
</image>

```java
interface Command { void execute(); void undo(); }
class Editor { StringBuilder text = new StringBuilder(); }

class Type implements Command {
    private final Editor e; private final String s;
    Type(Editor e, String s) { this.e = e; this.s = s; }
    public void execute() { e.text.append(s); }
    public void undo()    { e.text.setLength(e.text.length() - s.length()); }
}

Deque<Command> history = new ArrayDeque<>();
for (String w : List.of("Hello", " world")) { Command c = new Type(ed, w); c.execute(); history.push(c); }
System.out.println(ed.text);   // Hello world
history.pop().undo();
System.out.println(ed.text);   // Hello
```

<callout icon="⚠️" color="yellow_bg">
<b>Gotchas</b>

- Undo needs enough stored state to reverse (or pair with Memento)
- Redo = second stack: undo pushes onto it, any new command clears it
- <code>Runnable</code> / <code>Callable</code> in an <code>ExecutorService</code> are commands
</callout>

### 🔴 Deep dive · SDE-2

- <b>Undo + redo, verified</b>

```java
class History {
    private final Deque<Command> undo = new ArrayDeque<>(), redo = new ArrayDeque<>();
    void run(Command c) { c.execute(); undo.push(c); redo.clear(); }   // new action kills redo
    void undo() { if (!undo.isEmpty()) { Command c = undo.pop(); c.undo(); redo.push(c); } }
    void redo() { if (!redo.isEmpty()) { Command c = redo.pop(); c.execute(); undo.push(c); } }
}
// run Hello, run " world" → undo → Hello → redo → Hello world
// undo, run " Boss", redo → Hello Boss (redo stack was cleared)
```

- <b>Macro command</b> → a command holding a list of commands (Composite) → undo runs them in reverse
- <b>Commands over the network / in queues</b> → serialise them (Kafka message) → retries can deliver twice → give each an <b>idempotency key</b> and skip ones already applied
- <b>Event sourcing</b> → store every change as an event and rebuild state by replaying → Command's "log of operations" idea taken to the database
- <b>CQRS</b> → writes go through commands, reads through separate query models

<callout icon="🎤" color="purple_bg">
<b>Interview answer</b> · "Command encapsulates a request as an object, separating the invoker from the receiver. Because the request is an object, it can be queued, logged, scheduled or undone. Undo/redo is two stacks of commands. Real examples: <code>Runnable</code> in executors, job queues, transaction logs."
</callout>

---

## 32 · State

<callout icon="💡" color="blue_bg">
<b>TL;DR</b>

- Each state is a class
- Context delegates every action to its current state
- The state decides what happens and which state is next
</callout>

### 🧠 Why it exists

- ❌ <b>Problem</b> → behaviour depends on state → naive code: <b>every</b> method starts with <code>switch (state)</code>
- 💥 <b>Result</b> → new state (<code>OUT_OF_STOCK</code>) edits every method · one state's rules scattered everywhere → missed cases
- 🔑 <b>Flip the grouping</b> → not by <i>action</i> (one method, all states inside) but by <i>state</i> (one class, all actions inside)
- ✅ <b>Result</b>
  - everything about "has a coin" lives in <code>HasCoin</code>
  - context just holds <code>state</code> and forwards
  - transitions = return values (<code>return new Idle()</code>) → the state machine is visible in code

<image source="notion-file-block://43835d09-e1ea-816b-a31e-cbc8ec74d2fb/af5b77bb-efe2-408b-afdd-ee0c38714b76?space_id=87eebb4e-e9da-41ee-8abb-fc9e15040afc&name=beh-05-state.svg">
State: IdleState ↔ HasCoinState transitions
</image>

```java
interface State { State insertCoin(); State select(); String name(); }

class Idle implements State {
    public State insertCoin() { System.out.println("coin accepted"); return new HasCoin(); }
    public State select()     { System.out.println("insert coin first"); return this; }
    public String name() { return "IDLE"; }
}
class HasCoin implements State {
    public State insertCoin() { System.out.println("already have a coin"); return this; }
    public State select()     { System.out.println("dispensing"); return new Idle(); }
    public String name() { return "HAS_COIN"; }
}
class VendingMachine {
    private State state = new Idle();
    void insertCoin() { state = state.insertCoin(); }
    void select()     { state = state.select(); }
}
// select → "insert coin first" · insertCoin → "coin accepted" · select → "dispensing" · state = IDLE
```

<callout icon="⚠️" color="yellow_bg">
<b>Gotchas</b>

- Same shape as Strategy: Strategy = <b>client</b> picks · State = <b>states replace themselves</b>
- Few states, simple rules → an <code>enum</code> with abstract methods is enough
- Stateless state objects can be shared singletons
</callout>

### 🔴 Deep dive · SDE-2

- <b>Enum transition table</b> → for lifecycles where states differ mainly in <b>allowed transitions</b> (orders, bookings, payments)

```java
enum OrderState {
    CREATED { Set<OrderState> next() { return EnumSet.of(PAID, CANCELLED); } },
    PAID    { Set<OrderState> next() { return EnumSet.of(SHIPPED, REFUNDED); } },
    SHIPPED { Set<OrderState> next() { return EnumSet.of(DELIVERED); } },
    DELIVERED, CANCELLED, REFUNDED;
    Set<OrderState> next() { return EnumSet.noneOf(OrderState.class); }
}
void moveTo(OrderState to) {
    if (!state.next().contains(to)) throw new IllegalStateException(state + " -> " + to + " not allowed");
    state = to;
}
// PAID → SHIPPED → state SHIPPED · then CANCELLED → "SHIPPED -> CANCELLED not allowed"
```

- <b>Enum table vs State classes</b> → table when behaviour per state is small · classes when each state has real logic (vending machine, elevator)
- <b>Concurrent transitions</b> → two requests both move PAID → SHIPPED / REFUNDED → in memory: <code>AtomicReference.compareAndSet(old, new)</code> · in a DB: optimistic locking (<code>version</code> column) or <code>UPDATE … WHERE state = 'PAID'</code> and check rows updated
- <b>Persistence</b> → store the enum name in a column, rebuild the state object on load
- <b>Side effects on transition</b> → entering SHIPPED sends an event (Observer), entering REFUNDED triggers a refund (Command)

<callout icon="🎤" color="purple_bg">
<b>Interview answer</b> · "State lets an object change its behaviour when its internal state changes, by delegating to a state object. Each state is a class that handles every action and returns the next state, which removes repeated switch statements and keeps transitions explicit. Used in vending machines, elevators, order lifecycles, TCP connections."
</callout>

---

## 33 · Template Method

<callout icon="💡" color="blue_bg">
<b>TL;DR</b>

- A <code>final</code> parent method fixes the order of steps
- Subclasses fill only the varying steps: abstract = must, hook = may
</callout>

### 🧠 Why it exists

- ❌ <b>Problem</b> → email / SMS / push all do validate → log → format → deliver, in that order
- 💥 <b>Each class writes the whole flow</b> → shared steps copied (DRY) → one day a copy skips validation
- 🔑 <b>Insight</b> → the <b>order</b> must never vary, only some <b>steps</b> do
- ✅ <b>Fix</b> → parent owns the skeleton as a <code>final</code> method → children physically can't reorder or skip
  - <code>abstract</code> step → child must supply
  - hook with default → child may override
- <b>Inverted control</b> → parent calls child ("don't call us, we'll call you")
- <b>Why inheritance</b> → steps are tied to the type, fixed at compile time → that's the difference from Strategy

<image source="notion-file-block://43835d09-e1ea-81e4-9bba-e9d02f108e46/ff401b39-a6a5-4453-86c6-86d8f93f8592?space_id=87eebb4e-e9da-41ee-8abb-fc9e15040afc&name=beh-06-template-method.svg">
Template Method: final send() calls fixed, abstract and hook steps
</image>

```java
abstract class BaseNotifier {
    public final void send(String to, String msg) {   // the template
        validate(to);
        log(to);
        deliver(to, format(msg));
    }
    private void validate(String to) { /* fixed */ System.out.println("validated " + to); }
    private void log(String to) { System.out.println("log: sending to " + to); }
    protected String format(String msg) { return msg; }               // hook
    protected abstract void deliver(String to, String text);           // must implement
}
class SmsNotifier extends BaseNotifier {
    @Override protected String format(String msg) { return msg.toUpperCase(); }
    @Override protected void deliver(String to, String text) { System.out.println("[SMS] " + text); }
}
new SmsNotifier().send("neel", "paid 500");
// validated neel / log: sending to neel / [SMS] PAID 500
```

<callout icon="⚠️" color="yellow_bg">
<b>Gotchas</b>

- Forget <code>final</code> → a subclass can override the template and break the flow
- Fixed steps <code>private</code>, variable ones <code>protected</code>
- One variation per subclass → need runtime mix-and-match? Strategy
- JDK / Spring: <code>AbstractList</code>, <code>HttpServlet.service()</code> → <code>doGet/doPost</code>, <code>JdbcTemplate</code>
</callout>

### 🔴 Deep dive · SDE-2

- <b>Modern Java prefers the callback version</b> → <code>JdbcTemplate.query(sql, rowMapper)</code>: the template is a class you <b>use</b>, and the varying step is a lambda you pass → Template Method's idea with Strategy's composition (no subclass per query)
- <b>Hook design</b> → every hook is a promise to subclasses forever → add few, document when each is called
- <b>Testing</b> → test the skeleton once with a tiny test subclass · test each subclass's steps alone
- <b>Fragile-base-class risk</b> → changing the skeleton's order changes every subclass's behaviour → another reason to keep the template <code>final</code> and small

<callout icon="🎤" color="purple_bg">
<b>Interview answer</b> · "Template Method defines the skeleton of an algorithm in a final base-class method and lets subclasses override specific steps, either abstract steps or optional hooks. It removes duplicated flow and guarantees order. It's inheritance-based, so the variation is fixed per subclass; Strategy is the composition-based alternative that swaps the whole algorithm at runtime."
</callout>

---

## 34 · Chain of Responsibility

<callout icon="💡" color="blue_bg">
<b>TL;DR</b>

- Handlers linked in a chain
- Each handles the request or passes it on
- Sender only knows the first handler
</callout>

### 🧠 Why it exists

- ❌ <b>Problem</b> → expense approval: manager ≤ ₹10k, director ≤ ₹1L, else reject
- 💥 <b>if/else in the caller</b> → caller knows the whole org chart · adding a VP edits it · reordering = rewrite
- 🔑 <b>Insight</b> → "I can approve up to X" is a fact about the <b>handler</b>, not the caller
- ✅ <b>Fix</b> → each handler: own check + <code>next</code> pointer → request walks until someone accepts
- <b>Result</b> → caller holds only the head · chain length/order = <b>configuration</b> at startup, not branching
- ⚠️ Always decide the end-of-chain outcome, or requests silently vanish

<image source="notion-file-block://43835d09-e1ea-8159-a085-ddf9edcb5eb8/10bc1996-df5d-4e61-a9fe-6f1e772907e7?space_id=87eebb4e-e9da-41ee-8abb-fc9e15040afc&name=beh-07-chain.svg">
Chain: Manager passes, Director approves, VP never reached
</image>

```java
abstract class Approver {
    private Approver next;
    Approver then(Approver n) { next = n; return n; }
    void approve(int amount) {
        if (canApprove(amount)) System.out.println(getClass().getSimpleName() + " approved " + amount);
        else if (next != null) next.approve(amount);
        else System.out.println("rejected " + amount);          // end of chain
    }
    abstract boolean canApprove(int amount);
}
class Manager  extends Approver { boolean canApprove(int a) { return a <= 10000; } }
class Director extends Approver { boolean canApprove(int a) { return a <= 100000; } }

Approver chain = new Manager();
chain.then(new Director());
chain.approve(5000);     // Manager approved 5000
chain.approve(50000);    // Director approved 50000
chain.approve(500000);   // rejected 500000
```

<callout icon="⚠️" color="yellow_bg">
<b>Gotchas</b>

- Two flavours: <i>stop at first</i> (approvals) vs <i>all run</i> (Servlet filters, Spring Security filter chain)
- Long chains are hard to debug → log who handled it
- Watch for cycles when building the chain
</callout>

### 🔴 Deep dive · SDE-2

- <b>Pipeline flavour</b> = how Servlet filters and Spring Security work: each filter does work, calls <code>chain.proceed()</code>, and can act again on the way back

```java
class Chain {
    private final List<Filter> filters; private int pos = 0;
    void proceed(String req) {
        if (pos < filters.size()) filters.get(pos++).doFilter(req, this);
        else System.out.println("controller handled " + req);
    }
}
Filter log  = (r, c) -> { System.out.println("log in"); c.proceed(r); System.out.println("log out"); };
Filter auth = (r, c) -> { if (r.contains("token")) c.proceed(r); else System.out.println("401 blocked"); };
// "GET /orders token" → log in · controller handled … · log out
// "GET /orders"       → log in · 401 blocked · log out (auth short-circuits)
```

- <b>Order matters</b> → auth before rate-limit? logging outermost? → build the chain from an ordered config list
- <b>Short-circuit</b> → a handler that doesn't call <code>proceed</code> stops the request → that's how auth blocks
- <b>Where else</b> → Netty pipelines, middleware in API gateways, validation chains, ATM note dispensing (₹2000 → ₹500 → ₹100 handlers)

<callout icon="🎤" color="purple_bg">
<b>Interview answer</b> · "Chain of Responsibility passes a request along a chain of handlers until one handles it. The sender is decoupled from the receiver and handlers can be added or reordered without changing the sender. Variants: stop-at-first (approval workflows, ATM note dispensing) and pipeline where all run (servlet filters). Always define a default at the end."
</callout>

---

## 35 · Iterator

<callout icon="💡" color="blue_bg">
<b>TL;DR</b>

- A separate object walks the collection: <code>hasNext()</code> / <code>next()</code>
- Callers never depend on how it's stored
- for-each is built on it
</callout>

### 🧠 Why it exists

- ❌ <b>Problem</b> → each structure walks differently (index, nodes, stack, buckets)
- 💥 <b>Callers write the loops</b> → coupled to internals → change storage, every loop breaks · fields can't stay private
- ✅ <b>Fix</b> → the collection hands out an object that knows how to walk <i>it</i> → callers only ask "more? next"
- <b>Cursor lives in the iterator</b> → two loops can walk the same list independently
- ⚠️ <b>Why CME exists</b> → iterator has its own view of the list → must detect outside changes → tracks <code>modCount</code>, <b>fails fast</b> instead of returning wrong data
- <code>it.remove()</code> is safe → it updates its own expectation

<image source="notion-file-block://43835d09-e1ea-811e-9bea-d0bddcb397d6/d541ce1c-8809-4d9a-83fc-4b91f4b068c6?space_id=87eebb4e-e9da-41ee-8abb-fc9e15040afc&name=beh-08-iterator.svg">
Iterator: Iterable creates an Iterator with its own cursor
</image>

```java
List<String> names = new ArrayList<>(List.of("a", "b", "c"));
for (Iterator<String> it = names.iterator(); it.hasNext(); )
    if (it.next().equals("b")) it.remove();     // safe: through the iterator
System.out.println(names);                       // [a, c]

List<String> more = new ArrayList<>(List.of("x", "y", "z"));
for (String n : more) if (n.equals("x")) more.remove(n);
// ConcurrentModificationException: list changed behind the hidden iterator
```

<callout icon="⚠️" color="yellow_bg">
<b>Gotchas</b>

- Bulk removal → <code>removeIf</code>
- Fail-fast is best-effort, not thread safety
- <code>CopyOnWriteArrayList</code> / <code>ConcurrentHashMap</code> → weakly consistent iterators, never CME
- Implement <code>Iterable&lt;T&gt;</code> → your class works in for-each
</callout>

### 🔴 Deep dive · SDE-2

- <b>Write your own Iterable</b> → makes any class work in for-each

```java
record Range(int from, int to) implements Iterable<Integer> {
    public Iterator<Integer> iterator() {
        return new Iterator<>() {
            private int cur = from;
            public boolean hasNext() { return cur < to; }
            public Integer next() { if (!hasNext()) throw new NoSuchElementException(); return cur++; }
        };
    }
}
for (int x : new Range(1, 4)) …        // 1 2 3
a.next(); a.next(); a.next() vs b.next() // a=3 b=1 → each iterator has its own cursor
```

- <b>External vs internal iteration</b> → external: you drive (<code>hasNext/next</code>) · internal: the collection drives (<code>forEach</code>, streams) → internal lets the library parallelise (<code>Spliterator</code>)
- <b>Lazy iterators</b> (real SDE-2 use) → iterate a paginated API or a huge file one page at a time: <code>hasNext()</code> fetches the next page only when needed → constant memory
- <b>Fail-fast vs fail-safe</b> → fail-fast throws CME (<code>ArrayList</code>, <code>HashMap</code>) · fail-safe / weakly consistent iterates a snapshot or tolerates changes (<code>CopyOnWriteArrayList</code>, <code>ConcurrentHashMap</code>)

<callout icon="🎤" color="purple_bg">
<b>Interview answer</b> · "Iterator gives sequential access to a collection without exposing its internal representation. The iterator holds the cursor, so multiple traversals can run independently. Java's collection iterators are fail-fast: they compare a modification count and throw ConcurrentModificationException if the collection is changed outside the iterator; <code>iterator.remove()</code> or <code>removeIf</code> are the safe ways."
</callout>

---

## 36 · Mediator

<callout icon="💡" color="blue_bg">
<b>TL;DR</b>

- Objects talk to one hub, not to each other
- The hub holds the coordination rules
</callout>

### 🧠 Why it exists

- ❌ <b>Problem</b> → N users all referencing each other = N×(N−1) links
- 💥 <b>Result</b> → new rule (mute, admin view) edits every user · each knows too much · can't reuse or test alone
- 🔑 <b>Insight</b> → coordination is a responsibility of its own → deserves its own class
- ✅ <b>Fix</b> → users know only the room · room knows all users, decides who gets what → N links, rules in <b>one</b> place
- ⚖️ <b>Trade-off</b> → hub can become a god class → keep it to coordination only

<image source="notion-file-block://43835d09-e1ea-819f-82be-f79b1e5743ec/fa59b43a-71bd-462e-8453-d46607057aa2?space_id=87eebb4e-e9da-41ee-8abb-fc9e15040afc&name=beh-09-mediator.svg">
Mediator: N² links vs N links to a hub
</image>

```java
class ChatRoom {
    private final List<User> users = new ArrayList<>();
    void join(User u) { users.add(u); }
    void broadcast(User from, String msg) {
        for (User u : users) if (u != from) u.receive(from.name + ": " + msg);
    }
}
class User {
    final String name; private final ChatRoom room;
    User(String name, ChatRoom room) { this.name = name; this.room = room; room.join(this); }
    void send(String msg) { room.broadcast(this, msg); }
    void receive(String m) { System.out.println(name + " got [" + m + "]"); }
}
a.send("standup in 5");
// Riya got [Neel: standup in 5] / Arjun got [Neel: standup in 5]
```

<callout icon="⚠️" color="yellow_bg">
<b>Gotchas</b>

- Observer = one-way broadcast · Mediator = many-to-many with logic in the middle
- Business rules creeping in → god object
- LLD: chat room, air-traffic control, elevator controller
</callout>

### 🔴 Deep dive · SDE-2

- <b>LLD where it fits</b> → elevator system (controller assigns cars to requests), chat rooms, air-traffic control, auction (bidders talk through the auction)
- <b>Mediator vs Facade vs Observer</b> → mediator: colleagues talk <b>through</b> it, two-way · facade: one-way simplification · observer: one-way broadcast, no coordination logic
- <b>Event bus as mediator</b> → components publish and subscribe to a bus instead of referencing each other → decoupled, but the flow becomes hard to trace → add logging / correlation ids
- <b>Spring MVC</b> → <code>DispatcherServlet</code> mediates between handler mappings, controllers and view resolvers
- <b>Concurrency</b> → the mediator is a shared hub → its state (e.g. elevator assignments) needs thread safety

<callout icon="🎤" color="purple_bg">
<b>Interview answer</b> · "Mediator centralises communication between objects, so they reference the mediator instead of each other. It cuts N² dependencies to N and puts the interaction rules in one class. Example: a chat room or an air-traffic controller. The risk is the mediator turning into a god class."
</callout>

---

## 37 · Memento

<callout icon="💡" color="blue_bg">
<b>TL;DR</b>

- The object saves its own state into an immutable snapshot
- Someone else stores snapshots and hands one back to restore
- Nobody else reads the inside
</callout>

### 🧠 Why it exists

- 🎯 <b>Need</b> → undo needs the old state
- ❌ <b>Obvious way</b> → history code reads the editor's fields → needs public fields / getters for everything → <b>breaks encapsulation</b>, and breaks when fields change
- 🔑 <b>Insight</b> → only the editor knows its state → only it should pack/unpack it
- ✅ <b>Fix</b>
  - editor (originator) creates an opaque <code>Snapshot</code>
  - history (caretaker) pushes/pops without looking inside
  - restore = editor reads its own snapshot
- <b>Why immutable</b> → a snapshot that can change isn't a reliable past

<image source="notion-file-block://43835d09-e1ea-81e1-a169-ea9e244718b0/1e2232c8-9fe7-4956-a8b7-55d207c5339e?space_id=87eebb4e-e9da-41ee-8abb-fc9e15040afc&name=beh-10-memento.svg">
Memento: originator saves snapshot, caretaker stores, restore later
</image>

```java
class Editor {
    private String text = "";
    record Snapshot(String text) { }              // immutable
    void type(String s) { text += s; }
    Snapshot save() { return new Snapshot(text); }
    void restore(Snapshot s) { text = s.text(); }
    String text() { return text; }
}
Deque<Editor.Snapshot> history = new ArrayDeque<>();
e.type("Dear HR,");
history.push(e.save());
e.type(" I quit!!!");
System.out.println(e.text());   // Dear HR, I quit!!!
e.restore(history.pop());
System.out.println(e.text());   // Dear HR,
```

<callout icon="⚠️" color="yellow_bg">
<b>Gotchas</b>

- Big state = memory cost → cap history or store diffs
- Snapshot of mutable data must deep-copy, or changes leak into the "past"
- Undo: Command stores <i>how to reverse</i> · Memento stores <i>what it was</i>
</callout>

### 🔴 Deep dive · SDE-2

- <b>Keeping the snapshot opaque in Java</b> → make it a nested type with no public accessors, or expose only a narrow marker interface to the caretaker → only the originator can read it
- <b>Full vs incremental</b> → full snapshots are simple but costly · store diffs (or Commands) for big states, plus a periodic full checkpoint
- <b>Persisting snapshots</b> → serialise to disk/DB for crash recovery, game saves, draft autosave → version the format
- <b>Command + Memento</b> → a command saves a memento before executing, its <code>undo()</code> restores it → works even when the action isn't easily reversible
- <b>System-level echo</b> → DB snapshots, Kafka consumer offsets, event-sourcing snapshots

<callout icon="🎤" color="purple_bg">
<b>Interview answer</b> · "Memento captures an object's internal state in an opaque snapshot so it can be restored later without breaking encapsulation. The originator creates and restores snapshots, the caretaker only stores them. Used for undo, checkpoints and game saves; the cost is memory, so histories are usually capped."
</callout>

---

## 38 · Visitor

<callout icon="💡" color="blue_bg">
<b>TL;DR</b>

- Elements implement one <code>accept(visitor)</code>
- Each new operation = a visitor class with a <code>visit</code> per element type
- Add operations without editing the elements
</callout>

### 🧠 Why it exists

- ❌ <b>Problem</b> → stable types (<code>Circle</code>, <code>Square</code>), but new operations keep coming (area, JSON, render, tax)
- 💥 <b>Method per operation on every shape</b> → each new operation edits every class · shapes fill with unrelated concerns
- ✅ <b>Visitor flips which side changes</b> → an operation = one class with a method per shape
- ⚠️ <b>Catch</b> → Java picks an <b>overload</b> by static type → <code>visit(shape)</code> with <code>Shape shape</code> can't pick <code>visit(Circle)</code>
- 🔑 <b>Double dispatch</b>
  - <code>shape.accept(v)</code> → dynamic dispatch picks Circle's <code>accept</code>
  - inside, <code>this</code> is statically <code>Circle</code> → <code>v.visit(this)</code> picks the right overload
- ⚖️ <b>Mirror trade-off</b> → new operations cheap · new element types edit every visitor → use only when the type family is stable

<image source="notion-file-block://43835d09-e1ea-81d8-9dcd-d7d9b8e99375/1927a57a-241c-4198-beb2-e5e33ace49a4?space_id=87eebb4e-e9da-41ee-8abb-fc9e15040afc&name=beh-11-visitor.svg">
Visitor: accept() then visit(this) = double dispatch
</image>

```java
interface Shape { <R> R accept(ShapeVisitor<R> v); }
record Circle(double r) implements Shape { public <R> R accept(ShapeVisitor<R> v) { return v.visit(this); } }
record Square(double s) implements Shape { public <R> R accept(ShapeVisitor<R> v) { return v.visit(this); } }

interface ShapeVisitor<R> { R visit(Circle c); R visit(Square s); }
class AreaVisitor implements ShapeVisitor<Double> {
    public Double visit(Circle c) { return 3.0 * c.r() * c.r(); }
    public Double visit(Square s) { return s.s() * s.s(); }
}
class JsonVisitor implements ShapeVisitor<String> { /* visit(Circle), visit(Square) */ }

for (Shape s : List.of(new Circle(1), new Square(2)))
    System.out.println(s.accept(new AreaVisitor()) + " " + s.accept(new JsonVisitor()));
// 3.0 {"circle":1.0} / 4.0 {"square":2.0}
```

<callout icon="⚠️" color="yellow_bg">
<b>Gotchas</b>

- Overloads are compile-time → that's why <code>accept</code> exists
- Java 21: <code>sealed</code> interface + pattern-matching <code>switch</code> does the same with exhaustiveness checks → often replaces Visitor
- Visitors need element data → may force unwanted getters
</callout>

### 🔴 Deep dive · SDE-2

- <b>Java 21 alternative, verified</b>

```java
sealed interface Shape permits Circle, Square { }
record Circle(double r) implements Shape { }
record Square(double s) implements Shape { }
static double area(Shape s) {
    return switch (s) {
        case Circle c -> 3.0 * c.r() * c.r();
        case Square q -> q.s() * q.s();
    };
}
area(new Circle(1)) + " " + area(new Square(2))   // 3.0 4.0
// drop the Square case → ❌ "the switch expression does not cover all possible input values"
```

- <b>Why this beats Visitor today</b> → no <code>accept</code> boilerplate, and the compiler still forces every operation to handle every type (the safety Visitor gave)
- <b>When classic Visitor still wins</b> → pre-17 codebases, or element types you can't make <code>sealed</code>
- <b>Where it's used</b> → compilers and ASTs (javac's tree visitors), document export, tax / discount rules over a product catalogue

<callout icon="🎤" color="purple_bg">
<b>Interview answer</b> · "Visitor separates operations from the object structure they work on. Each element implements accept(visitor), which calls visitor.visit(this): double dispatch picks the method by both the element and visitor types. New operations are new visitors without touching elements; adding a new element type is expensive. In modern Java, sealed types with pattern-matching switch are often simpler."
</callout>

---

## 38.5 · Other patterns asked at SDE-2

<callout icon="💡" color="blue_bg">
<b>TL;DR</b>

- Not in the GoF 23 but common in interviews and real Java code
- Know each one's problem in one line and where you'd use it
</callout>

| Pattern | Problem it solves | Where |
| --- | --- | --- |
| Null Object | <code>null</code> checks everywhere for "nothing to do" | default discount, no-op logger |
| Repository | domain code tied to SQL / JPA | <code>OrderRepository</code> interface |
| Specification | combinable business rules (<code>and</code> / <code>or</code>) | search filters, eligibility rules |
| Producer–Consumer | different speeds of producing and processing | <code>BlockingQueue</code>, Kafka |
| Dependency Injection | classes creating their own dependencies | Spring |
| Interpreter | evaluating a small language / rules | rule engines, rarely asked |
| Outbox / Saga | consistency across DB + events / services | System Design section |

### Null Object (verified)

- ❌ <b>Problem</b> → <code>find(code)</code> returns <code>null</code> → every caller must remember <code>if (d != null)</code>
- ✅ <b>Fix</b> → return an object that does "nothing" correctly

```java
static final Discount NONE = amount -> amount;          // the Null Object
static Discount find(String code) { return coupons.getOrDefault(code, NONE); }
find("NEW10").apply(1000) + " " + find("BOGUS").apply(1000)   // 900 1000 → no null check anywhere
```

- ⚠️ Don't use it when "missing" must be noticed (e.g. user not found) → <code>Optional</code> or an exception is clearer

---

## 🧪 Practice

<embed source="notion-file-block://43835d09-e1ea-81f7-9b31-d9b5b339d2d9/2ddace6c-e1d5-4527-8ce2-2dc2f3baf61e?space_id=87eebb4e-e9da-41ee-8abb-fc9e15040afc&name=lld06-behavioral-practice.html">
Step through 9 verified programs: Strategy, Observer, Command undo, State, Chain, Iterator CME, Mediator, Memento, Visitor
</embed>

---

## 🎯 Traps

| Trap | Truth |
| --- | --- |
| "Strategy and State are the same" | Same shape. Strategy: the client picks the algorithm. State: states switch themselves as transitions. |
| "Template Method and Strategy are interchangeable" | Template = inheritance, varies some steps, fixed per subclass. Strategy = composition, swaps the whole algorithm at runtime. |
| "Observer = Pub/Sub" | Observer is direct and in-process. Pub/Sub has a broker in between and is async, across services. |
| "for-each lets me remove items" | Removing through the list throws ConcurrentModificationException. Use <code>iterator.remove()</code> or <code>removeIf</code>. |
| "Mediator and Observer both decouple, so pick either" | Observer = one-to-many broadcast. Mediator = many-to-many coordination with logic in the hub. |
| "Command and Memento both do undo the same way" | Command stores how to reverse an action. Memento stores the state as it was. |
| "Visitor makes adding anything easy" | Easy to add operations; adding an element type edits every visitor. |
| "Chain always stops at one handler" | Pipelines (servlet filters) run every handler. Decide the end-of-chain default either way. |
| "A switch on state in every method is fine" | That's what State removes: one class per state, transitions as return values. |
| A listener removes itself during a for-each over an <code>ArrayList</code> | The next listener can be silently skipped. Use <code>CopyOnWriteArrayList</code> or copy first. |
| "Send the order email inside the transaction" | Use <code>@TransactionalEventListener(AFTER_COMMIT)</code>, or a rollback still sends it. |
| New command after an undo, then redo | Nothing to redo: a new command clears the redo stack. |
| Two requests move the same order PAID → SHIPPED / REFUNDED | Needs CAS or optimistic locking, or both win. |
| Retried command from a queue | Can run twice: use an idempotency key. |
| Sealed switch missing a case | Compile error: the compiler checks exhaustiveness. |
| Null Object for "user not found" | No: hiding a real absence. Use <code>Optional</code> / exception. |
</content>
