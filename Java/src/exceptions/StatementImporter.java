package exceptions;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/*
 * ═════════════════════════════════════════════════════════════════════
 *  Exceptions · 2/3 · StatementImporter  (~30 min)
 * ═════════════════════════════════════════════════════════════════════
 *  Scenario: import a bank-statement CSV into a database.
 *  Both the file and the DB connection are resources that MUST be closed,
 *  even when parsing blows up halfway.
 *
 *  Covers (roadmap 04 · Exceptions)
 *   - Why try-with-resources exists → leaks without finally, lost errors with finally
 *   - try ( ) mechanics → reverse close order, closed BEFORE your catch/finally,
 *     failed-to-open resources aren't closed, null resource, implicitly final variable
 *   - Suppressed exceptions → the real error wins, close() errors are attached
 *   - AutoCloseable vs Closeable
 *   - Checked exceptions inside lambdas → UncheckedIOException (keep the cause)
 *   - Real file I/O with BufferedReader in try-with-resources
 *
 *  How to work: predict! → guess · real · why. Replace every TODO.
 *  Done when: all ✅, every predict! + question answered, pushed.
 * ═════════════════════════════════════════════════════════════════════
 */
public class StatementImporter {

    static final List<String> EVENTS = new ArrayList<>();   // FakeResource writes open/close here

    public static void main(String[] args) throws IOException {

        // ── Part A · the leak (no finally) ────────────────────────────────
        reset();
        try { importLeaky(List.of("ok,100", "BROKEN", "ok,200")); } catch (RuntimeException ignoredOnPurpose) { }
        System.out.println(EVENTS);              // predict! is "close file" there?

        // ── Part B · finally hides the real error ─────────────────────────
        reset();
        try { importWithFinally(List.of("ok,100", "BROKEN")); }
        catch (RuntimeException e) {
            System.out.println("caller sees: " + e.getMessage());     // predict! parse error or close error?
            System.out.println("suppressed : " + e.getSuppressed().length);   // predict!
        }

        // ── Part C · try-with-resources fixes both ────────────────────────
        reset();
        try { importSafely(List.of("ok,100", "BROKEN")); }
        catch (RuntimeException e) {
            System.out.println("caller sees: " + e.getMessage());     // predict!
            for (Throwable s : e.getSuppressed()) System.out.println("  suppressed: " + s.getMessage());  // predict!
        }
        System.out.println(EVENTS);              // predict! the ORDER of open/close
        check("both closed, reverse order", () -> EVENTS.equals(List.of(
                "open file", "open db", "close db", "close file")));

        // ── Part D · ordering against YOUR catch / finally ───────────────
        reset();
        run(StatementImporter::orderDemo);
        System.out.println(EVENTS);              // predict! where do "catch" and "finally" land vs the closes?

        // ── Part E · edge cases ───────────────────────────────────────────
        reset();
        check("failed open isn't closed", () -> {
            try { openTwoWhereSecondFails(); } catch (IllegalStateException expected) { }
            return EVENTS.equals(List.of("open file", "close file"));    // db never opened → never closed
        });
        check("null resource allowed", StatementImporter::nullResourceIsFine);
        // TODO: inside importSafely, try `file = new FakeResource("other", false);` in the body.
        //       Compiler says? Why does Java forbid it (what would it close)? →
        // TODO: after importSafely's try block, try `file.close();` in a finally. Compiler says? →

        // ── Part F · real file I/O ────────────────────────────────────────
        Path csv = Files.createTempFile("statement", ".csv");
        Files.writeString(csv, "date,amount\n2026-12-01,1500\n2026-12-02,-250\n2026-12-03,999\n");
        check("sum real csv", () -> {
            try { return sumCsv(csv) == 2249; }
            catch (IOException e) { throw new UncheckedIOException(e); }
        });
        // BufferedReader wraps FileReader. Which one do you close, and does closing the outer
        // one close the inner? →

        // ── Part G · checked exceptions in lambdas ────────────────────────
        // TODO: uncomment → why doesn't it compile?
        // List.of("a", "b").forEach(name -> Files.readString(Path.of(name)));
        check("lambda wraps checked", () -> {
            try { readAll(List.of("/definitely/missing.csv")); return false; }
            catch (UncheckedIOException e) { return e.getCause() instanceof IOException; }
        });

        // ── Part H · answer only ──────────────────────────────────────────
        // AutoCloseable vs Closeable: which package, what does close() throw, what extra promise? →
        // A HikariCP connection in try ( ): does close() disconnect? What happens if you forget it? →
        // ReentrantLock isn't AutoCloseable. How do you release it safely? →
    }

    // ═══════════════════ implement these ═══════════════════

    // ❌ on purpose: open, parse every line, close at the end. NO try/finally.
    static void importLeaky(List<String> lines) {
        throw new UnsupportedOperationException("TODO");
    }

    // ❌ on purpose: old-style try/finally. Use FakeResource("file", true) so close() ALSO throws.
    static void importWithFinally(List<String> lines) {
        throw new UnsupportedOperationException("TODO");
    }

    // ✅ try-with-resources with TWO resources: file ("file", closeFails = true) then db ("db", false).
    //    Parse every line with parse(); insert into db with db.use(...)
    static void importSafely(List<String> lines) {
        throw new UnsupportedOperationException("TODO");
    }

    // try ( file, db ) { throw new RuntimeException("boom"); }
    // catch → EVENTS.add("catch")   finally → EVENTS.add("finally")
    static void orderDemo() {
        throw new UnsupportedOperationException("TODO");
    }

    // try ( FakeResource f = new FakeResource("file", false);
    //       FakeResource d = FakeResource.failingToOpen("db") ) { }
    static void openTwoWhereSecondFails() {
        throw new UnsupportedOperationException("TODO");
    }

    // try (FakeResource r = null) { ... } → must not throw. Return true.
    static boolean nullResourceIsFine() {
        throw new UnsupportedOperationException("TODO");
    }

    // REAL file: BufferedReader in try ( ), skip the header, sum the 2nd column.
    static long sumCsv(Path csv) throws IOException {
        throw new UnsupportedOperationException("TODO");
    }

    // Read every file with Files.readString inside a lambda/stream.
    // Wrap the checked IOException in UncheckedIOException (keep the cause).
    static List<String> readAll(List<String> paths) {
        throw new UnsupportedOperationException("TODO");
    }

    // ═══════════════════ given ═══════════════════

    // "ok,100" → 100 · anything else → IllegalArgumentException
    static long parse(String line) {
        String[] parts = line.split(",");
        if (parts.length != 2) throw new IllegalArgumentException("bad line: " + line);
        return Long.parseLong(parts[1].trim());
    }

    static class FakeResource implements AutoCloseable {
        final String name;
        final boolean closeFails;

        FakeResource(String name, boolean closeFails) {
            this.name = name;
            this.closeFails = closeFails;
            EVENTS.add("open " + name);
        }

        static FakeResource failingToOpen(String name) {
            throw new IllegalStateException("cannot open " + name);
        }

        void use(long value) { /* pretend to write */ }

        @Override
        public void close() {
            EVENTS.add("close " + name);
            if (closeFails) throw new IllegalStateException("close " + name + " failed");
        }
    }

    static void reset() { EVENTS.clear(); }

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
