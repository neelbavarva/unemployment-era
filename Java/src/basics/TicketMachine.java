package basics;

import java.util.ArrayList;
import java.util.List;

/*
 * ═════════════════════════════════════════════════════════════════════
 *  Basics · 3/3 · TicketMachine  (~35 min) · STATIC-heavy + JVM
 * ═════════════════════════════════════════════════════════════════════
 *  Scenario: railway ticket machines across stations. Tickets, Tatkal
 *  tickets, a fare utility, a config singleton, and a fare table that
 *  fails to load.
 *
 *  Covers (roadmap 01 · Java Basics)
 *   - static & final (deep)  → static vs instance state, static methods & "static context",
 *                              utility classes, WHEN a class initialises (constant vs field),
 *                              init ORDER parent/child, hiding vs overriding, static nested vs
 *                              inner (hidden outer ref), holder singleton, static init failure,
 *                              final variable / method / class, immutable class recipe,
 *                              shared static state bugs
 *   - Code → Memory          → where statics, instance fields, locals and objects live
 *   - JDK vs JRE vs JVM      → javac / java / javap by hand, class-file version, --release
 *   - From Code to CPU       → class loading log, invokestatic vs invokevirtual, JIT compiling a hot static method
 *
 *  How to work: predict! → guess · real · why. Replace every TODO.
 *  Part K is done in the TERMINAL: paste outputs + answers in the comments.
 *  Done when: all ✅, every predict! + question answered, Part K filled in, pushed.
 * ═════════════════════════════════════════════════════════════════════
 */
public class TicketMachine {

    static void log(Object s) { System.out.println(s); }

    public static void main(String[] args) {
        log("1. main starts");

        // ── Part A · WHEN does a class initialise? ────────────────────────
        log("2. base fare = " + Ticket.BASE_FARE);   // predict! does "Ticket static block" print BEFORE this line?
        log("3. issued    = " + Ticket.issued);      // predict! and now?
        // Why the difference? (hint: what does javac do with a compile-time constant?) →

        // ── Part B · static (shared) vs instance (per object) ─────────────
        run(() -> {
            Ticket t1 = new Ticket("Neel");
            Ticket t2 = new Ticket("Rahul");
            log("t1 id = " + t1.id + ", t2 id = " + t2.id);   // predict!
            log("issued = " + Ticket.issued);                  // predict!
            // TODO: also log t1.issued → compiles? same value? why does IntelliJ warn?
        });

        // ── Part C · init ORDER with a parent and a child ─────────────────
        log("---- first Tatkal ----");
        run(() -> new Tatkal("Aman"));   // predict the FULL order of lines (parent/child static + instance + constructors)
        log("---- second Tatkal ----");
        run(() -> new Tatkal("Zoya"));   // predict! what's missing this time, and why?
        // Order rule in one line →

        // ── Part D · static context ───────────────────────────────────────
        // TODO: inside Ticket.describe() try returning `passenger`. Paste the compiler error, then undo.
        // →  Why can't a static method see instance fields (think: WHICH ticket's passenger?) →

        // ── Part E · hiding vs overriding ─────────────────────────────────
        run(() -> {
            Ticket t3 = new Tatkal("Kabir");
            log(t3.fare());          // predict! (instance → decided at RUN time by the object)
            log(t3.describe());      // predict! (static  → decided at COMPILE time by the variable type)
            log(Tatkal.describe());  // predict!
        });
        // TODO: put @Override on Tatkal.describe(). Compiler says? →

        // ── Part F · static nested vs inner ───────────────────────────────
        run(() -> {
            Ticket t = new Ticket("Neel");
            Ticket.Printer p = new Ticket.Printer();        // no Ticket needed. Why?
            log(p.print(t));
            Ticket.Seat seat = t.new Seat("B4");             // needs a Ticket. Why the odd syntax?
            log(seat.label());
        });
        // The Seat keeps a hidden reference to its Ticket (this$0). How can that cause a memory leak? →
        // Rule of thumb: nested classes should default to static or inner? →

        // ── Part G · utility class (all static) ───────────────────────────
        check("fare 0-50km", () -> Fares.forDistance(30) == 50);
        check("fare 51-200km", () -> Fares.forDistance(120) == 50 + 70 * 1);
        check("fare tatkal", () -> Fares.tatkal(120) == 2 * Fares.forDistance(120));
        // TODO: uncomment → why should a utility class have a private constructor?
        // Fares f = new Fares();

        // ── Part H · per-station vs global counters (shared state bug) ────
        check("station counters", () -> {
            Station blr = new Station("BLR");
            Station mum = new Station("MUM");
            blr.sell(); blr.sell(); mum.sell();
            return blr.sold() == 2 && mum.sold() == 1 && Station.totalSold() == 3;
        });
        // If `sold` were static, what would blr.sold() return? Why are static mutable fields
        // a bug magnet in servers and tests? →

        // ── Part I · lazy singleton (holder idiom) ────────────────────────
        log("before config");
        log(MachineConfig.version());          // predict! is the INSTANCE created here?
        check("same instance", () -> MachineConfig.getInstance() == MachineConfig.getInstance());
        // How many times did "MachineConfig created" print? Why is this lazy AND thread-safe
        // without `synchronized`? →

        // ── Part J · a static initialiser that throws ─────────────────────
        // TODO: call BrokenFareTable.fare() TWICE, each in its own try/catch (catch Throwable here,
        //       just for the experiment) and log e.getClass().getSimpleName() + the cause.
        // predict! 1st call → ?   2nd call → ?   Why is the class "dead" after the first failure? →

        // ── Part K · final ────────────────────────────────────────────────
        final List<String> stops = new ArrayList<>();
        stops.add("BLR");                       // compiles?  predict!
        // stops = new ArrayList<>();           // TODO: uncomment → compiles? why not?
        // What exactly does final lock: the arrow or the object? →
        check("route immutable", () -> {
            List<String> input = new ArrayList<>(List.of("BLR", "PUNE", "MUM"));
            Route r = new Route("Udyan Express", input);
            input.add("HACKED");                                 // caller changes their list
            boolean safeFromCaller = r.stops().size() == 3;
            boolean getterReadOnly;
            try { r.stops().add("X"); getterReadOnly = false; }
            catch (UnsupportedOperationException e) { getterReadOnly = true; }
            return safeFromCaller && getterReadOnly;
        });
        // final on a method means? on a class means? (name a JDK class that's final) →

        // ── Part L · memory map ───────────────────────────────────────────
        // For `Ticket t = new Ticket("Neel");` inside main, where does each live?
        //   Ticket.issued (static) →           the Ticket object →
        //   its `passenger` field →            the local variable t →
        //   "Neel" literal →                   Ticket's bytecode/metadata →

        // ── Part M · TERMINAL (JDK vs JRE vs JVM, Code → CPU) ─────────────
        // Run from the folder that contains src/:
        //  1) javac -d out src/basics/*.java && java -cp out basics.TicketMachine
        //     Which tool is the JDK and which only needs a JRE? →
        //  2) javap -c -cp out basics.TicketMachine | grep invoke
        //     Find a call to Fares.forDistance and a call to fare(). Which bytecode does each use
        //     (invokestatic / invokevirtual) and WHY the difference? →
        //  3) javap -v -cp out basics.Ticket | grep major      → version =   (which Java?)
        //     javac --release 17 -d out17 src/basics/*.java ; javap -v -cp out17 basics.Ticket | grep major → ?
        //     What error would a Java 17 JVM throw on the first one? →
        //  4) java -Xlog:class+init=info -cp out basics.TicketMachine | grep basics
        //     In which ORDER are basics classes initialised? Does it match Parts A, C, I? →
        //  5) java -XX:+PrintCompilation -cp out basics.TicketMachine | grep Fares
        //     (the loop below makes forDistance hot) Which tiers? Any `%` line? What does it mean? →
        long sum = 0;
        for (int i = 0; i < 2_000_000; i++) {
            try { sum += Fares.forDistance(i % 300); } catch (UnsupportedOperationException e) { break; }
        }
        log("hot loop sum = " + sum);
    }

    // ═══════════════════ helpers (given) ═══════════════════

    static void run(Runnable r) {
        try { r.run(); } catch (UnsupportedOperationException e) { log("⏳ TODO"); }
    }

    static void check(String name, java.util.function.BooleanSupplier test) {
        try {
            log((test.getAsBoolean() ? "✅ " : "❌ ") + name);
        } catch (UnsupportedOperationException e) {
            log("⏳ " + name + " (TODO)");
        } catch (RuntimeException e) {
            log("💥 " + name + " → " + e);
        }
    }
}

// ═══════════════════ implement these ═══════════════════

class Ticket {
    static final int BASE_FARE = 50;   // compile-time constant
    static int issued = 0;             // shared counter

    // TODO: static block   → TicketMachine.log("Ticket static block")
    // TODO: instance block → TicketMachine.log("Ticket instance block")

    // TODO: make both final (and fix whatever breaks)
    int id;
    String passenger;

    Ticket(String passenger) {
        // TODO: log("Ticket constructor"), set passenger, id = next number from the shared counter
        throw new UnsupportedOperationException("TODO");
    }

    String fare() {
        // TODO: "fare " + BASE_FARE
        throw new UnsupportedOperationException("TODO");
    }

    static String describe() {
        // TODO: "Normal ticket"
        throw new UnsupportedOperationException("TODO");
    }

    // static nested → belongs to the CLASS, no Ticket attached
    static class Printer {
        String print(Ticket t) {
            // TODO: "#<id> <passenger>"
            throw new UnsupportedOperationException("TODO");
        }
    }

    // inner (NOT static) → every Seat is tied to one Ticket object
    class Seat {
        final String code;
        Seat(String code) { this.code = code; }
        String label() {
            // TODO: "Seat " + code + " for " + passenger   ← how can Seat read passenger directly?
            throw new UnsupportedOperationException("TODO");
        }
    }
}

class Tatkal extends Ticket {
    // TODO: static block   → log("Tatkal static block")
    // TODO: instance block → log("Tatkal instance block")

    Tatkal(String passenger) {
        super(passenger);
        // TODO: log("Tatkal constructor")
    }

    // TODO: override fare() → "fare " + (BASE_FARE * 2)

    // TODO: static String describe() → "Tatkal ticket"   (this HIDES, it doesn't override)
}

// utility class: only static members, cannot be instantiated
class Fares {
    // TODO: private constructor

    // ≤ 50 km → BASE_FARE · above → BASE_FARE + 1 per km beyond 50
    static int forDistance(int km) {
        throw new UnsupportedOperationException("TODO");
    }

    static int tatkal(int km) {
        throw new UnsupportedOperationException("TODO");
    }
}

class Station {
    // TODO: one counter shared by ALL stations, one counter per station
    final String code;

    Station(String code) { this.code = code; }

    void sell() { throw new UnsupportedOperationException("TODO"); }

    int sold() { throw new UnsupportedOperationException("TODO"); }

    static int totalSold() { throw new UnsupportedOperationException("TODO"); }
}

class MachineConfig {
    // TODO: private constructor that logs "MachineConfig created"
    // TODO: private static class Holder { static final MachineConfig INSTANCE = new MachineConfig(); }

    static MachineConfig getInstance() {
        throw new UnsupportedOperationException("TODO");
    }

    static String version() { return "v1"; }
}

// given: this class can never load. Don't fix it, observe it (Part J).
class BrokenFareTable {
    static final int FARE = Integer.parseInt("fifty");   // NOT a compile-time constant
    static int fare() { return FARE; }
}

// TODO: immutable class recipe → final class, private final fields, defensive copy in,
//       read-only out, no setters
class Route {
    String name;
    List<String> stops;

    Route(String name, List<String> stops) {
        this.name = name;
        this.stops = stops;
    }

    List<String> stops() { return stops; }
}

/*
 *  ═══ Answers (one line each) ═══
 *  A. constant vs field initialisation →
 *  C. init order rule →
 *  D. static context →
 *  E. hiding vs overriding →
 *  F. inner class leak →
 *  H. static mutable state →
 *  I. holder idiom →
 *  J. dead class →
 *  K. final →
 */
