package exceptions;

import java.sql.SQLException;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/*
 * ═════════════════════════════════════════════════════════════════════
 *  Exceptions · 1/3 · PaymentGateway  (~30 min)
 * ═════════════════════════════════════════════════════════════════════
 *  Scenario: a tiny payment service with three layers:
 *     Controller (handle → HTTP status)  ←  Service (pay)  ←  Repository (save → SQLException)
 *  You design the exception family, translate low-level errors at the layer
 *  boundary, map exceptions to HTTP codes, and retry only what's retryable.
 *
 *  Covers (roadmap 04 · Exceptions)
 *   - Custom exceptions   → unchecked domain family under a base class, context fields,
 *                           stable error codes, shortBy()-style data the catcher can ACT on
 *   - Translation         → SQLException → domain exception, keeping the cause
 *   - When NOT to create one → IllegalArgumentException / IllegalStateException
 *   - Catch rules         → child before parent, multi-catch (siblings only), first match wins
 *   - Checked vs unchecked → a checked exception the compiler forces you to handle or declare
 *   - Retryable vs non-retryable, never catch-and-ignore, no secrets in messages
 *
 *  How to work: predict! → guess · real · why. Replace every TODO.
 *  Done when: all ✅, every question answered, pushed.
 * ═════════════════════════════════════════════════════════════════════
 */
public class PaymentGateway {

    // ── given: in-memory "database" ──
    static final Map<String, Long> BALANCES = new HashMap<>(Map.of(
            "neel", 50_000L, "rahul", 1_000L, "aman", 90_000L, "zoya", 10_000L));
    static final Set<String> BLOCKED = new HashSet<>(Set.of("aman"));

    public static void main(String[] args) {

        // ── Part A · the controller maps every outcome to an HTTP status ──
        check("ok",              () -> handle("neel", 10_000).equals("200 OK"));
        check("low balance",     () -> handle("rahul", 5_000).equals("422 INSUFFICIENT_FUNDS short by 4000"));
        check("blocked",         () -> handle("aman", 100).equals("403 ACCOUNT_BLOCKED"));
        check("bad amount",      () -> handle("neel", -50).equals("400 amount must be > 0, got -50"));
        check("unknown account", () -> handle("ghost", 100).equals("404 ACCOUNT_NOT_FOUND"));
        check("db down",         () -> handle("zoya", 999).startsWith("503 PAYMENT_FAILED"));

        // ── Part B · translation keeps the cause ─────────────────────────
        check("cause kept", () -> {
            try { pay("zoya", 999); return false; }
            catch (PaymentFailedException e) {
                return e.getCause() instanceof SQLException && e.code() == ErrorCode.PAYMENT_FAILED;
            }
        });
        // Why must the service NOT let SQLException reach the controller? →
        // What would `new PaymentFailedException("save failed")` (no cause) cost you in prod at 3 a.m.? →

        // ── Part C · data the catcher can act on ─────────────────────────
        check("shortBy", () -> {
            try { pay("rahul", 5_000); return false; }
            catch (InsufficientFundsException e) { return e.shortBy() == 4_000 && e.accountId().equals("rahul"); }
        });
        check("balance untouched on failure", () -> {
            try { pay("rahul", 5_000); } catch (PaymentException ignored) { }
            return BALANCES.get("rahul") == 1_000L;
        });

        // ── Part D · retry only what's retryable ──────────────────────────
        check("retry gives up after 3 on db errors", () -> payWithRetry("zoya", 999, 3) == 3);
        check("no retry on insufficient funds",       () -> payWithRetry("rahul", 5_000, 3) == 1);

        // ── Part E · checked exceptions ───────────────────────────────────
        // fetchStatement throws a CHECKED exception.
        // TODO: uncomment → compile error? Then fix it two ways: (1) handle here (2) declare on main
        // fetchStatement("neel");
        // Why is StatementUnavailableException checked but InsufficientFundsException unchecked? →

        // ── Part F · catch rules (do these on paper first, then try) ──────
        // TODO 1: in handle(), move `catch (PaymentException e)` ABOVE `catch (InsufficientFundsException e)`.
        //         Compiler says? →
        // TODO 2: write `catch (InsufficientFundsException | PaymentException e)` somewhere. Compiler says? →
        // TODO 3: why is `catch (IllegalArgumentException | NullPointerException e)` fine? →
        // TODO 4: what's wrong with `catch (Exception e) { }` in handle()? Name 2 problems →

        // ── Part G · spring connection (answer only) ──────────────────────
        // A @Transactional method throws StatementUnavailableException (checked).
        // Does the DB transaction roll back by default? Why does that push teams to unchecked domain exceptions? →
        // Where does the "status mapping" in handle() live in a Spring Boot app? →
    }

    // ═══════════════════ implement these ═══════════════════

    // Controller: call pay(), turn every outcome into "STATUS TEXT".
    //   success                  → "200 OK"
    //   InsufficientFunds        → "422 INSUFFICIENT_FUNDS short by <n>"
    //   AccountBlocked           → "403 ACCOUNT_BLOCKED"
    //   AccountNotFound          → "404 ACCOUNT_NOT_FOUND"
    //   PaymentFailed            → "503 PAYMENT_FAILED <message>"
    //   IllegalArgumentException → "400 <message>"
    //   Child catches FIRST. Never expose stack traces in the response.
    static String handle(String account, long amountPaise) {
        throw new UnsupportedOperationException("TODO");
    }

    // Service:
    //   1. amount <= 0 → IllegalArgumentException("amount must be > 0, got " + amount)   (no custom class!)
    //   2. unknown account → AccountNotFoundException · blocked → AccountBlockedException
    //   3. balance < amount → InsufficientFundsException(account, amount, balance)
    //   4. Repository.save(...) → if it throws SQLException, translate to PaymentFailedException
    //      WITH the cause. Only deduct the balance after save succeeds.
    static void pay(String account, long amountPaise) {
        throw new UnsupportedOperationException("TODO");
    }

    // Try up to maxAttempts. Retry ONLY if the exception isRetryable(). Return how many attempts were made.
    // Non-retryable → stop immediately (still count that 1 attempt).
    static int payWithRetry(String account, long amountPaise, int maxAttempts) {
        throw new UnsupportedOperationException("TODO");
    }

    // given: a CHECKED exception from an external statement service
    static String fetchStatement(String account) throws StatementUnavailableException {
        throw new StatementUnavailableException("statement service timed out for " + account);
    }

    // ═══════════════════ the exception family ═══════════════════

    enum ErrorCode { INSUFFICIENT_FUNDS, ACCOUNT_BLOCKED, ACCOUNT_NOT_FOUND, PAYMENT_FAILED }

    // TODO: base of the family. Unchecked. Carries an ErrorCode. Has (code, message) and
    //       (code, message, cause) constructors. isRetryable() → false by default.
    static class PaymentException extends RuntimeException {
        PaymentException(ErrorCode code, String message) {
            super(message);
            // TODO
        }

        PaymentException(ErrorCode code, String message, Throwable cause) {
            super(message);   // TODO: something important is missing here
        }

        ErrorCode code() { throw new UnsupportedOperationException("TODO"); }

        boolean isRetryable() { return false; }
    }

    // TODO: final fields accountId, required, available · readable message with ids + amounts
    //       · shortBy() · accountId()
    static class InsufficientFundsException extends PaymentException {
        InsufficientFundsException(String accountId, long required, long available) {
            super(ErrorCode.INSUFFICIENT_FUNDS, "TODO");
        }

        long shortBy() { throw new UnsupportedOperationException("TODO"); }

        String accountId() { throw new UnsupportedOperationException("TODO"); }
    }

    // TODO
    static class AccountBlockedException extends PaymentException {
        AccountBlockedException(String accountId) { super(ErrorCode.ACCOUNT_BLOCKED, "TODO"); }
    }

    // TODO
    static class AccountNotFoundException extends PaymentException {
        AccountNotFoundException(String accountId) { super(ErrorCode.ACCOUNT_NOT_FOUND, "TODO"); }
    }

    // TODO: keeps the cause · retryable
    static class PaymentFailedException extends PaymentException {
        PaymentFailedException(String message, Throwable cause) { super(ErrorCode.PAYMENT_FAILED, message, cause); }
    }

    // given: CHECKED (extends Exception, not RuntimeException)
    static class StatementUnavailableException extends Exception {
        StatementUnavailableException(String message) { super(message); }
    }

    // ═══════════════════ given: repository ═══════════════════

    static class Repository {
        // zoya's row is locked: every save for zoya fails like a real DB would
        static void save(String account, long newBalance) throws SQLException {
            if (account.equals("zoya")) throw new SQLException("deadlock detected on accounts row 'zoya'", "40P01");
            BALANCES.put(account, newBalance);
        }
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
