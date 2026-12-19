package basics;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;

/*
 * ═════════════════════════════════════════════════════════════════════
 *  Basics · 1/3 · WalletLedger  (~30 min)
 * ═════════════════════════════════════════════════════════════════════
 *  Scenario: you're building the ledger for a UPI-style wallet.
 *  Amounts come in as text, live as paise (long), cashback is a %,
 *  user ids are Integers, and accounts are sharded by hash.
 *
 *  Covers (roadmap 01 · Java Basics)
 *   - Data Types        → ranges, primitives vs wrappers, Integer cache, unboxing NPE, NaN / Infinity
 *   - BigDecimal        → String ctor, immutability, scale, RoundingMode, equals vs compareTo in sets
 *   - Type Casting      → widening, narrowing, truncation, saturation, int division, compound assignment, char maths
 *   - Operators         → overflow, Math.addExact, %, floorMod, bit tricks, safe midpoint
 *
 *  How to work
 *   1. Every "predict!" → write your guess in the comment BEFORE running.
 *      After running, add the real output + a one-line WHY.
 *   2. Replace every `throw new UnsupportedOperationException("TODO")`.
 *   3. Lines marked "TODO: uncomment" crash or don't compile on purpose:
 *      uncomment, run, note what happened, comment back.
 *
 *  Done when
 *   - every predict! has guess + real + why
 *   - every method works (main prints ✅ for the self-checks)
 *   - pushed to GitHub
 * ═════════════════════════════════════════════════════════════════════
 */
public class WalletLedger {

    public static void main(String[] args) {

        // ── Part A · parse user input → paise (long) ──────────────────────
        check("toPaise 1299.50", () -> toPaise("1299.50") == 129950);
        check("toPaise 0.1", () -> toPaise("0.1") == 10);
        check("toPaise 7", () -> toPaise("7") == 700);
        // TODO: uncomment → must throw IllegalArgumentException (3 decimals isn't money)
        // toPaise("12.345");

        check("format 129950", () -> formatRupees(129950).equals("₹1299.50"));
        check("format 5", () -> formatRupees(5).equals("₹0.05"));

        // ── Part B · why double is banned for money ───────────────────────
        System.out.println(0.1 + 0.2 == 0.3);               // predict!
        System.out.println(new BigDecimal(0.1));            // predict! (what exactly prints?)
        System.out.println(new BigDecimal("0.1"));          // predict!
        BigDecimal wallet = new BigDecimal("100.00");
        wallet.add(new BigDecimal("50.00"));
        System.out.println(wallet);                          // predict!
        // TODO: uncomment → what's thrown, and why can't BigDecimal just answer?
        // System.out.println(new BigDecimal("100").divide(new BigDecimal("3")));

        // ── Part C · cashback ─────────────────────────────────────────────
        check("cashback 2.5% of 1299.50", () -> cashbackPaise(129950, "2.5") == 3249);   // 3248.75 → HALF_EVEN → 3249
        check("cashback 2.5% of 0.10", () -> cashbackPaise(10, "2.5") == 0);              // 0.25 → 0
        check("cashback 2.5% of 0.30", () -> cashbackPaise(30, "2.5") == 1);              // 0.75 → 1

        // ── Part D · overflow: a year of payments ─────────────────────────
        int[] daily = new int[365];
        Arrays.fill(daily, 9_000_000);                       // ₹90,000 a day, in paise
        show("int sum ", () -> sumInt(daily));    // predict!
        show("long sum", () -> sumLong(daily));   // predict!
        // TODO: uncomment → what's thrown? Why is this better than a silent wrong number?
        // System.out.println(sumExact(daily));
        long wrong = Integer.MAX_VALUE + 1;
        long right = Integer.MAX_VALUE + 1L;
        System.out.println(wrong + " vs " + right);          // predict! Why does the left side being long not help?

        // ── Part E · casting traps in reward points ───────────────────────
        System.out.println((int) 1e20);                      // predict!
        System.out.println((int) Double.NaN);                // predict!
        System.out.println((byte) 200);                      // predict! (show the bits)
        System.out.println((int) -7.8);                      // predict!
        System.out.println(Math.round(-2.5));                // predict!
        short pts = 10;
        pts += 5.7;                                          // compiles. Why does `pts = pts + 5.7;` not?
        System.out.println(pts);                             // predict!
        double avg = 7 / 2;
        System.out.println(avg);                             // predict!
        char grade = 'A';
        System.out.println(grade + 1);                       // predict!
        System.out.println((char) (grade + 1));              // predict!
        long bigId = 123_456_789L;
        float f = bigId;                                     // widening! but...
        System.out.println((long) f);                        // predict!

        // ── Part F · wrappers & the Integer cache (user ids) ──────────────
        Integer u1 = 127, u2 = 127, u3 = 1000, u4 = 1000;
        System.out.println(u1 == u2);                        // predict!
        System.out.println(u3 == u4);                        // predict!
        System.out.println(u3.equals(u4));                   // predict!
        System.out.println(u3 == 1000);                      // predict! (wrapper vs primitive)
        Long acc = 127L;
        System.out.println(acc.equals(127));                 // predict!
        System.out.println(acc == 127);                      // predict!

        Map<String, Integer> balances = new HashMap<>();
        balances.put("neel", 500);
        check("safeBalance existing", () -> safeBalance(balances, "neel") == 500);
        check("safeBalance missing", () -> safeBalance(balances, "ghost") == 0);
        // TODO: uncomment → why does a MAP LOOKUP throw NullPointerException?
        // int ghost = balances.get("ghost");
        // TODO: uncomment → why does this NPE even though no method is called on null?
        // Integer maybeBonus = null; int bonus = true ? maybeBonus : 0;

        // ── Part G · BigDecimal inside collections ────────────────────────
        List<BigDecimal> fees = List.of(new BigDecimal("2.0"), new BigDecimal("2.00"), new BigDecimal("2"));
        System.out.println(new HashSet<>(fees).size());     // predict!
        System.out.println(new TreeSet<>(fees).size());     // predict! Why different?
        check("normalised set has 1 fee", () -> {
            Set<BigDecimal> normalised = new HashSet<>();
            for (BigDecimal fee : fees) normalised.add(normalise(fee));
            return normalised.size() == 1;
        });

        // ── Part H · sharding accounts by hash ────────────────────────────
        System.out.println(-7 % 4);                          // predict!
        System.out.println(Math.abs(Integer.MIN_VALUE));     // predict!
        check("shard positive", () -> shard(10, 4) == 2);
        check("shard negative", () -> shard(-7, 4) == 1);
        check("shard MIN_VALUE", () -> shard(Integer.MIN_VALUE, 3) >= 0);
        check("pow2 16", () -> isPowerOfTwo(16));
        check("pow2 12", () -> !isPowerOfTwo(12));
        check("pow2 0", () -> !isPowerOfTwo(0));
        check("midpoint big", () -> midpoint(2_000_000_000, 2_100_000_000) == 2_050_000_000);
        System.out.println(1 << 32);                         // predict!
        System.out.println(Double.NaN == Double.NaN);        // predict!
        System.out.println(1.0 / 0);                         // predict!
        // TODO: uncomment → why does int division by zero throw but double doesn't?
        // System.out.println(1 / 0);

        // ── Part I · ranges ───────────────────────────────────────────────
        // Without running: how many values can a byte hold, and why is the range
        // −128..127 and not −127..127?  →
        // Which primitive would you store a balance in, and why not int?  →
    }

    // "1299.50" → 129950. Reject more than 2 decimals with IllegalArgumentException.
    // Hint: BigDecimal from the String, then shift the point.
    static long toPaise(String rupees) {
        throw new UnsupportedOperationException("TODO");
    }

    // 129950 → "₹1299.50" · 5 → "₹0.05". No double anywhere.
    static String formatRupees(long paise) {
        throw new UnsupportedOperationException("TODO");
    }

    // percent is a String like "2.5". Result rounded to whole paise with HALF_EVEN.
    static long cashbackPaise(long paise, String percent) {
        throw new UnsupportedOperationException("TODO");
    }

    static int sumInt(int[] values) {
        throw new UnsupportedOperationException("TODO");
    }

    static long sumLong(int[] values) {
        throw new UnsupportedOperationException("TODO");
    }

    // same as sumInt, but must THROW on overflow instead of wrapping (Math.addExact)
    static int sumExact(int[] values) {
        throw new UnsupportedOperationException("TODO");
    }

    // missing user → 0, never an NPE
    static int safeBalance(Map<String, Integer> balances, String user) {
        throw new UnsupportedOperationException("TODO");
    }

    // make 2.0, 2.00 and 2 equal under equals()/hashCode()
    static BigDecimal normalise(BigDecimal amount) {
        throw new UnsupportedOperationException("TODO");
    }

    // shard index in [0, shards) for ANY int hash, including negatives and MIN_VALUE
    static int shard(int hash, int shards) {
        throw new UnsupportedOperationException("TODO");
    }

    // one-line bit trick, no loops
    static boolean isPowerOfTwo(int n) {
        throw new UnsupportedOperationException("TODO");
    }

    // must not overflow for big ints
    static int midpoint(int lo, int hi) {
        throw new UnsupportedOperationException("TODO");
    }

    // ── helpers (given) ──
    static void check(String name, java.util.function.BooleanSupplier test) {
        try {
            System.out.println((test.getAsBoolean() ? "✅ " : "❌ ") + name);
        } catch (UnsupportedOperationException e) {
            System.out.println("⏳ " + name + " (TODO)");
        } catch (RuntimeException e) {
            System.out.println("💥 " + name + " → " + e);
        }
    }

    static void show(String label, java.util.function.Supplier<Object> value) {
        try {
            System.out.println(label + ": " + value.get());
        } catch (UnsupportedOperationException e) {
            System.out.println(label + ": ⏳ TODO");
        }
    }
}
