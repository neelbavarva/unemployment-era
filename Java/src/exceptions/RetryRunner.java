package exceptions;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

/*
 * ═════════════════════════════════════════════════════════════════════
 *  Exceptions · 3/3 · RetryRunner  (~30 min)
 * ═════════════════════════════════════════════════════════════════════
 *  Scenario: your service calls a flaky partner API (KYC check). Build a
 *  retry runner with backoff, then poke at how try / catch / finally really
 *  behave: the return box, propagation through frames, threads, and cost.
 *
 *  Covers (roadmap 04 · Exceptions)
 *   - Hierarchy           → Throwable / Error / Exception / RuntimeException, checked vs unchecked,
 *                           naming the exception from the line, StackOverflowError slips past catch (Exception)
 *   - try / catch / finally → first matching catch (subclasses match), handled → program continues,
 *                           unhandled → finally → caller, every frame's finally runs on the way up
 *   - The return box      → primitive copy vs object arrow, return/throw in finally replaces the box
 *   - Rethrow vs wrap     → keep the cause, log OR rethrow (not both)
 *   - InterruptedException → never swallow, restore the flag
 *   - Threads             → exceptions don't cross threads, UncaughtExceptionHandler
 *   - Cost                → stack-trace capture, stackless exceptions, helpful NPE messages
 *
 *  How to work: predict! → guess · real · why. Replace every TODO.
 *  Done when: all ✅, every predict! + question answered, pushed.
 * ═════════════════════════════════════════════════════════════════════
 */
public class RetryRunner {

    static final List<String> TRACE = new ArrayList<>();

    public static void main(String[] args) throws Exception {

        // ── Part A · classify any failure ─────────────────────────────────
        check("checked",   () -> classify(new IOException()).equals("checked"));
        check("unchecked", () -> classify(new IllegalStateException()).equals("unchecked"));
        check("error",     () -> classify(new StackOverflowError()).equals("error"));
        check("custom",    () -> classify(new PaymentGateway.StatementUnavailableException("x")).equals("checked"));
        // Name the exception each line throws, without running:
        //   String s = null; s.length();            →
        //   int[] a = new int[2]; a[5] = 1;         →
        //   Object o = "hi"; Integer i = (Integer) o; →
        //   int x = 10 / 0;                         →
        //   recursion with no base case             →

        // ── Part B · the retry runner ─────────────────────────────────────
        check("succeeds on 3rd try", () -> {
            FlakyKyc api = new FlakyKyc(2);                   // fails twice, then OK
            return retry(api::verify, 5, 10).equals("KYC OK") && api.calls == 3;
        });
        check("gives up, keeps last cause", () -> {
            FlakyKyc api = new FlakyKyc(10);
            try { retry(api::verify, 3, 1); return false; }
            catch (RetryExhaustedException e) {
                return api.calls == 3 && e.getCause() instanceof TimeoutLikeException;
            }
        });
        check("no retry on a bug", () -> {
            int[] calls = {0};
            try { retry(() -> { calls[0]++; throw new IllegalArgumentException("bad PAN"); }, 5, 1); return false; }
            catch (IllegalArgumentException e) { return calls[0] == 1; }
        });
        check("interrupt stops retry + keeps flag", () -> {
            Thread.currentThread().interrupt();               // someone cancelled us
            FlakyKyc api = new FlakyKyc(10);
            try { retry(api::verify, 5, 50); return false; }
            catch (RetryExhaustedException e) {
                boolean flagKept = Thread.interrupted();      // reads AND clears it
                return flagKept && api.calls == 1;
            } finally {
                Thread.interrupted();                         // clean up for the rest of main
            }
        });

        // ── Part C · the return box ───────────────────────────────────────
        run(() -> System.out.println(returnPrimitive()));        // predict!
        run(() -> System.out.println(returnBuilder()));          // predict!
        run(() -> System.out.println(returnInFinally()));        // predict! where did the exception go?
        // Why is `return` / `throw` inside finally banned in code review? →
        // TODO: put System.exit(0) inside a try with a finally that prints. Does finally run? Why? →

        // ── Part D · propagation through frames ───────────────────────────
        TRACE.clear();
        run(RetryRunner::layerA);
        System.out.println(TRACE);   // predict! full order of try/finally/catch across 3 frames

        // ── Part E · catch matching ───────────────────────────────────────
        run(() -> System.out.println(matchDemo(null)));          // predict!
        run(() -> System.out.println(matchDemo("x")));           // predict!
        run(() -> System.out.println(matchDemo("")));            // predict!
        // TODO: uncomment → compiles? why / why not?
        // try { System.out.println("hi"); } catch (IOException e) { }
        // try { System.out.println("hi"); } catch (Exception e) { }

        // ── Part F · Errors slip past catch (Exception) ───────────────────
        try {
            try { recurse(1); }
            catch (Exception e) { System.out.println("caught by Exception"); }
        } catch (StackOverflowError e) {
            System.out.println("caught by Error handler");     // predict! which line prints?
        }
        // Why shouldn't normal code catch Error / Throwable? →

        // ── Part G · exceptions don't cross threads ───────────────────────
        try {
            Thread worker = new Thread(() -> { throw new IllegalStateException("worker died"); });
            // TODO: give the worker an UncaughtExceptionHandler that prints "handler: " + message
            worker.start();
            worker.join();
            System.out.println("main: nothing reached my catch");   // predict! does this print?
        } catch (IllegalStateException e) {
            System.out.println("main caught it");                    // predict!
        }

        // ── Part H · wrap vs lose ─────────────────────────────────────────
        check("wrap keeps cause", () -> {
            try { loadProfile(); return false; }
            catch (ProfileException e) { return e.getCause() instanceof IOException; }
        });
        // TODO: write in one line why "log AND rethrow at every layer" is bad →

        // ── Part I · cost + helpful NPE ───────────────────────────────────
        run(() -> {
            long t1 = timeThrows(() -> new TimeoutLikeException("slow"), 200_000);
            long t2 = timeThrows(() -> new StacklessTimeout(), 200_000);
            System.out.println("with stack trace: " + t1 + " ms · stackless: " + t2 + " ms");   // predict the ratio!
        });
        try {
            Customer c = new Customer(null);
            c.address().city();
        } catch (NullPointerException e) {
            System.out.println(e.getMessage());                 // predict! what does Java 14+ tell you?
        }
        // Why should you never use exceptions for normal control flow? →
        // In prod logs you see bare `java.lang.NullPointerException` with no trace. Why? Which flag? →
    }

    // ═══════════════════ implement these ═══════════════════

    // "checked" / "unchecked" / "error" using instanceof, ORDER matters
    static String classify(Throwable t) {
        throw new UnsupportedOperationException("TODO");
    }

    // Call task up to maxAttempts times.
    //  - success → return the value
    //  - TimeoutLikeException → retry after Thread.sleep(backoffMs * attempt)   (linear backoff)
    //  - anything else → don't retry, let it propagate as-is
    //  - InterruptedException from sleep → restore the flag, stop, throw RetryExhaustedException(cause = it)
    //  - out of attempts → RetryExhaustedException(message with attempt count, cause = LAST failure)
    static <T> T retry(Supplier<T> task, int maxAttempts, long backoffMs) {
        throw new UnsupportedOperationException("TODO");
    }

    // int x = 10; try { return x; } finally { x = 20; }
    static int returnPrimitive() {
        throw new UnsupportedOperationException("TODO");
    }

    // StringBuilder sb = new StringBuilder("a"); try { return sb; } finally { sb.append("b"); }
    static StringBuilder returnBuilder() {
        throw new UnsupportedOperationException("TODO");
    }

    // try { throw new IllegalStateException("lost"); } finally { return 7; }   (IntelliJ will warn: why?)
    static int returnInFinally() {
        throw new UnsupportedOperationException("TODO");
    }

    // layerA: try { TRACE "A try"; layerB(); TRACE "A after" } catch (IllegalStateException) { TRACE "A catch" } finally { TRACE "A finally" }
    // layerB: try { TRACE "B try"; layerC(); TRACE "B after" } finally { TRACE "B finally" }
    // layerC: try { TRACE "C try"; throw new IllegalStateException(); } finally { TRACE "C finally" }
    static void layerA() { throw new UnsupportedOperationException("TODO"); }

    static void layerB() { throw new UnsupportedOperationException("TODO"); }

    static void layerC() { throw new UnsupportedOperationException("TODO"); }

    // s.charAt(0) inside try; catch (StringIndexOutOfBoundsException) → "SIOOBE";
    // catch (RuntimeException) → "RTE"; finally TRACE.add("f") ; after the try → return "ok " + c
    static String matchDemo(String s) {
        throw new UnsupportedOperationException("TODO");
    }

    // read a file that doesn't exist (Files.readString) and translate the IOException
    // into ProfileException WITH the cause
    static String loadProfile() {
        throw new UnsupportedOperationException("TODO");
    }

    // create (and throw + catch) n exceptions from the factory, return elapsed ms
    static long timeThrows(Supplier<RuntimeException> factory, int n) {
        throw new UnsupportedOperationException("TODO");
    }

    // ═══════════════════ given ═══════════════════

    static class TimeoutLikeException extends RuntimeException {
        TimeoutLikeException(String msg) { super(msg); }
    }

    // TODO: make this stackless → super(message, cause, enableSuppression, writableStackTrace)
    static class StacklessTimeout extends RuntimeException {
        StacklessTimeout() { super("slow"); }
    }

    static class RetryExhaustedException extends RuntimeException {
        RetryExhaustedException(String msg, Throwable cause) { super(msg, cause); }
    }

    static class ProfileException extends RuntimeException {
        ProfileException(String msg, Throwable cause) { super(msg, cause); }
    }

    static class FlakyKyc {
        final int failuresBeforeSuccess;
        int calls = 0;
        FlakyKyc(int failuresBeforeSuccess) { this.failuresBeforeSuccess = failuresBeforeSuccess; }
        String verify() {
            calls++;
            if (calls <= failuresBeforeSuccess) throw new TimeoutLikeException("KYC timeout #" + calls);
            return "KYC OK";
        }
    }

    record Address(String city) { }
    record Customer(Address address) { }

    static void recurse(int n) { recurse(n + 1); }

    static void run(Runnable r) {
        try { r.run(); } catch (UnsupportedOperationException e) { System.out.println("⏳ TODO"); }
    }

    static void check(String name, java.util.function.BooleanSupplier test) {
        try {
            System.out.println((test.getAsBoolean() ? "✅ " : "❌ ") + name);
        } catch (UnsupportedOperationException e) {
            System.out.println("⏳ " + name + " (TODO)");
        } catch (RuntimeException e) {
            System.out.println("💥 " + name + " → " + e);
        }
    }
}
