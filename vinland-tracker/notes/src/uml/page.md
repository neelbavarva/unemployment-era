<content>
<callout icon="📐" color="gray_bg">
<b>UML & Modeling</b> · LLD Roadmap #14–#16 · the bridge from concepts to LLD rounds · the Parking Lot code below was compiled and run · last-minute revision → <b>🎯 Traps</b> at the bottom
</callout>

<callout icon="🪜" color="gray_bg">
<b>How every topic is ordered: easy → deep</b>

- 🟢 <b>TL;DR + 🧠 Why it exists</b> → the core idea
- 🟡 <b>Script, tables, diagrams, code</b> → working level
- 🔴 <b>Deep dive · SDE-2</b> → what separates an SDE-2 answer
- 🏁 <b>The SDE-2 LLD round</b> at the end → time plan, rubric, concurrency, follow-ups
</callout>

<table-of-contents color="gray" />

---

## 🧭 Why this section exists

- 🎯 <b>LLD round is graded on the process</b> → vague problem → decide scope → model → prove it works → code, in \~1 hour
- <b>UML</b> = the shared drawing language for the middle steps → agree on the design <b>before</b> 40 minutes of coding the wrong thing

<image source="notion-file-block://43835d09-e1ea-81d1-87bb-c48964bb7386/7831f661-f486-42ee-831e-e17e5b35f7e9?space_id=87eebb4e-e9da-41ee-8abb-fc9e15040afc&name=uml-01-lld-flow.svg">
The six stages of an LLD round: requirements, entities, class diagram, sequence, code, extensions
</image>

---

## 14 · Requirements Gathering

<callout icon="💡" color="blue_bg">
<b>TL;DR</b>

- LLD prompts are deliberately vague: clarifying them is part of what's tested
- 5–10 minutes: restate → functional → non-functional → out of scope → assumptions
- Turn the requirements into a model: nouns → classes, verbs → methods, categories → enums / strategies
</callout>

### 🧠 Why it exists

- 🔑 <b>A design is only right relative to its requirements</b> → "parking lot" has no single answer (floors, vehicle types, pricing, gates → different classes)
- 💥 <b>Skip it</b> → build the wrong thing, or build for everything (YAGNI) and run out of time
- <b>Vague on purpose</b> → real requirements arrive vague too
- ✅ <b>What good questions show</b> → you know <b>which details drive the structure</b> → each answer = one design decision → ask specific, not generic

### The script

1. <b>Restate</b> the problem in one line
2. <b>Functional:</b> the 4–6 core use cases
3. <b>Non-functional:</b> concurrency? scale? persistence? (usually in-memory)
4. <b>Out of scope:</b> say what you won't build (auth, payments UI, DB)
5. <b>Assumptions:</b> write them down so the interviewer can correct you early

### Each question changes the design

| Question | Design decision it drives |
| --- | --- |
| Multiple floors? Multiple gates? | <code>ParkingLot</code> holds <code>List&lt;Floor&gt;</code> · gates mean concurrent access to spots |
| Which vehicle types? | <code>VehicleType</code> enum, spot sizes |
| Can a bike use a car spot? | spot-allocation strategy |
| Hourly, flat, by vehicle? | <code>PricingStrategy</code> interface (Strategy) |
| Live free-spot display? | Observer |
| EV / handicapped spots? | extensible <code>SpotType</code> |

### From sentences to a model

- Write requirements as sentences → <b>nouns</b> = classes · <b>verbs</b> = methods · <b>categories</b> = enums / strategies
- <b>Why it works</b> → a good model mirrors the problem's language: business says "ticket" → there's a <code>Ticket</code>

<image source="notion-file-block://43835d09-e1ea-81be-8cfe-e61a6739e960/e1316d11-6cf2-4ae5-b79f-7edd2aa4c016?space_id=87eebb4e-e9da-41ee-8abb-fc9e15040afc&name=uml-02-noun-verb.svg">
A requirement sentence with nouns, verbs and categories highlighted and mapped to classes, methods and enums
</image>

<callout icon="⚠️" color="yellow_bg">
<b>Gotchas</b>

- Jumping straight into code
- Designing for scale nobody asked for
- Assuming silently instead of saying it
- Spending 20 minutes on questions (aim for 5–10)
</callout>

### 🔴 Deep dive · SDE-2

- <b>Write the public API first</b> → one method signature per use case, before any class internals
  - <code>Ticket park(Vehicle v)</code> · <code>Receipt unpark(String ticketId)</code> · <code>int freeSpots(VehicleType t)</code>
  - interviewers judge this: it shows you think from the caller's side
- <b>Entity vs value object</b>
  - entity → has an identity that survives changes (<code>Ticket</code> with an id)
  - value object → defined only by its values, immutable (<code>Money</code>, <code>Address</code> as records)
- <b>Enum or class hierarchy?</b> → enum when the set is fixed and behaviour is tiny (<code>VehicleType</code>) · interface + classes when behaviour varies or must be extendable (<code>PricingStrategy</code>)
- <b>Ask about concurrency explicitly</b> → "can two gates issue tickets at the same time?" → the answer decides your locking design (see 🏁 below)
- <b>LLD non-functionals</b> → thread safety, extensibility, testability · scale, sharding and replicas belong to HLD

<callout icon="🎤" color="purple_bg">
<b>Interview answer</b> → I restate the problem, list the core use cases, check non-functional needs like concurrency, state what's out of scope and say my assumptions out loud. I ask questions that change the design, like vehicle types or pricing rules, then map nouns to classes, verbs to methods and categories to enums or strategies.
</callout>

---

## 15 · Class Diagrams

<callout icon="💡" color="blue_bg">
<b>TL;DR</b>

- Shows the <b>static structure</b>: classes, their fields and methods, and how they relate
- Box = name / fields / methods · visibility <code>+ - # ~</code>
- Arrows = the relationships from 01 · OOP #6: composition, aggregation, association, dependency, inheritance, realization
- Multiplicity on line ends: <code>1</code>, <code>0..1</code>, <code>*</code>, <code>1..*</code>
</callout>

### 🧠 Why it exists

- ❌ <b>Code is linear, a design is a structure</b> → reading 300 lines to learn "lot owns floors" is slow, and too late to change your mind
- ✅ <b>Class diagram</b> → only the decisions that matter: which concepts, what each owns, who depends on whom
- 🔑 <b>Arrows carry the meaning</b> → each one = an <b>ownership / coupling</b> decision
  - filled ◆ → "lot creates and owns its floors"
  - interface + dashed ▷ → "pricing is pluggable"
  - → that's why interviewers care which arrow you draw
- <b>Multiplicity</b> → <code>0..1 parked</code> = spot can be empty → nullable field + <code>isFree()</code>

<image source="notion-file-block://43835d09-e1ea-8151-b0d7-d1f27d547652/e308dd3e-4624-45b3-a91d-435983426c49?space_id=87eebb4e-e9da-41ee-8abb-fc9e15040afc&name=uml-03-class-box.svg">
A Ticket class box labelled with its name, fields and methods sections, plus the four visibility symbols
</image>

| Arrow | Java |
| --- | --- |
| solid line, hollow triangle | <code>extends</code> |
| dashed line, hollow triangle | <code>implements</code> |
| filled diamond on the whole | composition: the whole creates and owns the part |
| hollow diamond on the whole | aggregation: shared part |
| solid arrow | association: a stored reference |
| dashed arrow | dependency: used in a method only |

<image source="notion-file-block://43835d09-e1ea-8189-8a19-e57ac1c84250/2d1c867d-b9b3-475b-9ec8-841385883dd0?space_id=87eebb4e-e9da-41ee-8abb-fc9e15040afc&name=uml-04-parking-lot.svg">
Parking Lot class diagram: ParkingLot owns Floors, Floors own ParkingSpots, Ticket points to a spot, Vehicle is abstract, PricingStrategy is an interface
</image>

### From diagram to code (verified)

```java
class ParkingLot {
    private final List<Floor> floors = new ArrayList<>();    // ◆ composition: the lot creates its floors
    private final PricingStrategy pricing;                    // → association through an interface
    ParkingLot(int floorCount, PricingStrategy pricing) {
        for (int i = 0; i < floorCount; i++) floors.add(new Floor(i, 1, 1));
        this.pricing = pricing;
    }
    Ticket park(Vehicle v, long hour) {
        for (Floor f : floors) {
            Optional<ParkingSpot> s = f.findFreeSpot(v.type());
            if (s.isPresent()) { s.get().assign(v); return new Ticket("T" + next++, v, s.get(), hour); }
        }
        throw new IllegalStateException("lot full for " + v.type());
    }
    int unpark(Ticket t, long hour) { t.spot().release(); return pricing.calculate(t, hour); }
}
abstract class Vehicle { abstract VehicleType type(); }      // «abstract»
class Car extends Vehicle { ... }                             // ▷ extends
class HourlyPricing implements PricingStrategy { ... }        // dashed ▷ implements

// 2 floors with 1 car spot each, 40 per hour:
// T1 at 0-C0, T2 at 1-C0 · unpark T1 after 3 hours → fee 120 · third + fourth car → lot full for CAR
```

<callout icon="⚠️" color="yellow_bg">
<b>Gotchas</b>

- Draw entities first, relationships second, methods last
- Leave out getters / setters: show only what explains the design
- The diamond goes on the <b>whole</b>, the triangle points at the <b>parent</b>
</callout>

### 🔴 Deep dive · SDE-2

- <b>Avoid the god class</b> → don't put parking, pricing, payment and display into <code>ParkingLot</code> → split: domain objects (<code>Floor</code>, <code>Spot</code>, <code>Ticket</code>) + a service that coordinates the use case (GRASP Controller)
- <b>State behind repositories</b> → keep tickets in a <code>TicketRepository</code> interface backed by a <code>ConcurrentHashMap</code> → swapping to a DB later changes one class
- <b>IDs</b> → <code>UUID</code> or an <code>AtomicLong</code> counter · a plain <code>int next++</code> gives duplicate ids under concurrency
- <b>Show extension points on the diagram</b> → interfaces for what will vary (pricing, spot allocation, payment) → that's where follow-up questions land
- <b>Thread safety is part of the class design</b> → decide which object owns the lock (verified race in 🏁 below)

<callout icon="🎤" color="purple_bg">
<b>Interview answer</b> → a class diagram shows the static structure: each class with its key fields and methods, and the relationships between them. I use it to make ownership and extension points explicit: composition where the whole owns its parts, interfaces where behaviour is pluggable, and multiplicities that tell me what can be empty or many.
</callout>

---

## 16 · Sequence Diagrams

<callout icon="💡" color="blue_bg">
<b>TL;DR</b>

- Shows the <b>dynamic behaviour</b> of one flow: who calls whom, in what order
- Lifelines (objects over time), solid arrows (calls), dashed arrows (returns)
- Open arrowhead = async (fire and forget)
- Frames: <code>loop</code>, <code>alt</code> (if / else), <code>opt</code>
</callout>

### 🧠 Why it exists

- ❌ <b>A class diagram can look perfect and still not work</b> → doesn't show if the right object has the data at the right moment
- ✅ <b>Sequence diagram</b> → walks one real use case through the classes in time order
  - a step needs data no object has → visible
  - one class making every call (god class) → visible
  - → cheapest <b>proof the structure supports the behaviour</b>
- ⏱️ <b>Timing becomes visible</b> → solid arrow = caller waits · open arrowhead = doesn't → async (publish event, SMS later) is a design decision you can see

<image source="notion-file-block://43835d09-e1ea-8149-bc9b-f3fab251dde4/bd261870-88ea-4f65-9f67-aa376a5735cb?space_id=87eebb4e-e9da-41ee-8abb-fc9e15040afc&name=uml-05-seq-park.svg">
Sequence for a car entering: Driver, EntryGate, ParkingLot, Floor and ParkingSpot with a loop over floors and an alt for spot found versus lot full
</image>

<image source="notion-file-block://43835d09-e1ea-81aa-8345-e4dbac76626a/6f13898a-e9c0-40c7-a88f-38dfd0c12688?space_id=87eebb4e-e9da-41ee-8abb-fc9e15040afc&name=uml-06-seq-async.svg">
Async sequence: ExitGate pays PaymentService synchronously, then PaymentService publishes an event that NotificationService handles without blocking the gate
</image>

| Element | Meaning |
| --- | --- |
| Lifeline | one object over time |
| Solid arrow | a call: the caller waits |
| Dashed arrow | a return value |
| Open arrowhead | async message: the caller doesn't wait |
| <code>loop</code> / <code>alt</code> / <code>opt</code> | loop · if-else · optional |

### When to draw one

- For the 1–2 most important flows only (park and unpark, book a seat)
- When concurrency or async behaviour is part of the answer
- To prove the class diagram works end to end

### 🔴 Deep dive · SDE-2

- <b>State diagrams for lifecycles</b> → anything with a status (order, ticket, booking, elevator) → draw states + allowed transitions → becomes the State pattern or a transition table (06 · State)
- <b>Draw the failure path</b> → an <code>alt</code> frame for "payment fails → release the spot" · SDE-2 answers cover unhappy paths without being asked
- <b>Idempotency</b> → the exit gate retries <code>unpark(T1)</code> after a timeout → the second call must not charge twice → check the ticket's state first
- <b>Async means eventual consistency</b> → if the SMS is sent from an event, say what happens when it fails (retry, dead-letter) → bridges into HLD
- <b>Activity / use-case diagrams</b> → rarely asked in LLD rounds; class + sequence + state cover almost everything

<callout icon="🎤" color="purple_bg">
<b>Interview answer</b> → a sequence diagram shows one use case as messages between objects over time, with frames for loops and conditions. I draw it for the key flows to prove the class design supports them, and to make sync versus async calls explicit, like publishing a payment event so the gate isn't blocked by notifications.
</callout>

---

## 16.5 · The SDE-2 LLD round

<callout icon="💡" color="blue_bg">
<b>TL;DR</b>

- 45–60 minutes, judged on <b>process + design + code</b>, not a finished product
- SDE-2 bar: <b>you</b> drive the requirements, justify each pattern, and handle concurrency and extensions without prompting
</callout>

### 🧠 Why it exists

- 🎯 The round simulates the job: vague ask → working, extendable code
- 🔑 SDE-1 is expected to code a given design · SDE-2 is expected to <b>make the design decisions and defend the trade-offs</b>

### Time plan (60 min)

| Minutes | Do | Output |
| --- | --- | --- |
| 0–8 | requirements, assumptions, out of scope | short list on the board |
| 8–18 | entities, relationships, public API | class diagram + method signatures |
| 18–22 | key flow | one sequence (park / book) |
| 22–50 | code the core: models, services, 1–2 patterns | compiling, readable Java |
| 50–60 | concurrency, extensions, testing | spoken trade-offs |

### What gets scored

| Area | SDE-2 signal |
| --- | --- |
| Requirements | asks questions that change the design, states assumptions |
| Modelling | right responsibilities, no god class, clear ownership |
| Patterns | used where variation exists, and <b>named with the reason</b> |
| Extensibility | new vehicle type / pricing = a new class, no edits |
| Concurrency | identifies the race and picks a lock granularity |
| Code quality | small methods, good names, immutability, enums, no magic values |
| Testability | dependencies injected, could unit-test the service |
| Communication | thinks aloud, takes hints, discusses trade-offs |

### Concurrency in LLD (verified)

- ❌ <b>Check-then-act</b> on a spot ("is it free? then take it") lets two gates take the same spot
- ✅ <b>Atomic claim</b> → <code>compareAndSet(true, false)</code> succeeds for exactly one thread

```java
class UnsafeSpot { boolean free = true;
    boolean tryPark() { if (free) { /* gap */ free = false; return true; } return false; } }
class SafeSpot { private final AtomicBoolean free = new AtomicBoolean(true);
    boolean tryPark() { return free.compareAndSet(true, false); } }
// 50 threads on one UnsafeSpot → usually MORE than 1 car gets the same spot (race)
// 100 threads, 10 SafeSpots → safe: 10 cars parked in 10 spots, every run
```

| Option | Granularity | Use when |
| --- | --- | --- |
| <code>synchronized</code> on the lot's <code>park()</code> | whole lot | simplest, low traffic — say it's coarse |
| <code>ReentrantLock</code> per floor | per floor | gates on different floors shouldn't block each other |
| <code>AtomicBoolean</code> CAS per spot | per spot | lock-free, high contention |
| <code>BlockingQueue</code> of free spots per type | per type | O(1) "next free spot" + thread-safe |
| <code>ConcurrentHashMap</code> for tickets | per bucket | active-ticket store |

### Follow-ups to expect

- "Add an EV spot / a truck" → new enum value or class + allocation strategy, no edits elsewhere
- "Two gates at once?" → the table above
- "Persist it" → repositories behind interfaces, swap the in-memory one
- "Change pricing at night" → Strategy chosen by time, maybe Decorator for surcharges
- "How do you test it?" → inject a fake clock and fake payment, unit-test the service
- "Undo / audit" → Command + log

<callout icon="🎤" color="purple_bg">
<b>Interview answer</b> → I spend the first few minutes fixing scope and assumptions, then model entities and the public API, walk one flow, and code the core with patterns only where behaviour varies. Before time runs out I cover concurrency, for example claiming a spot atomically or locking per floor, and explain how new vehicle types or pricing rules plug in without changing existing classes.
</callout>

---

## 🎯 Traps

<callout icon="🎯" color="red_bg">
<b>Read this before an interview</b> → the questions that catch people on modeling
</callout>

| Question | Answer |
| --- | --- |
| First thing in an LLD round? | clarify requirements and state assumptions, not code |
| How long on questions? | 5–10 minutes |
| Where does the composition diamond go? | on the whole (ParkingLot ◆— Floor) |
| Which way does the inheritance triangle point? | at the parent / interface |
| <code>0..1</code> on Spot → Vehicle means? | a spot may be empty: nullable field + <code>isFree()</code> |
| Solid vs open arrowhead in a sequence diagram? | sync call (waits) vs async message (doesn't wait) |
| Class vs sequence diagram? | static structure vs one flow over time |
| Show getters / setters on the diagram? | no, only what explains the design |
| What do you design first, classes or API? | the public API (one method per use case) |
| <code>if (spot.free) spot.free = false;</code> from two gates | race: two cars, one spot → atomic CAS or a lock |
| Ticket ids from <code>int next++</code> under concurrency | duplicates → <code>AtomicLong</code> / <code>UUID</code> |
| Retried <code>unpark</code> charges twice? | it mustn't: make it idempotent (check ticket state) |
| Scale / sharding in an LLD round? | out of scope, that's HLD |
</content>
