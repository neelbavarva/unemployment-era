package basics;

import java.util.Arrays;
import java.util.List;

/*
 * ═════════════════════════════════════════════════════════════════════
 *  Basics · 2/3 · ChatAnalyzer  (~30 min)
 * ═════════════════════════════════════════════════════════════════════
 *  Scenario: you exported your friends' WhatsApp group chat.
 *  Build the analyzer: clean senders, count words, find activity peaks,
 *  build a digest, and keep reply threads as a linked chain.
 *
 *  Covers (roadmap 01 · Java Basics)
 *   - Strings              → immutability, String pool, == vs equals, compile-time constants,
 *                            split is regex, strip vs trim, UTF-16 length vs code points
 *   - StringBuilder        → building in loops, O(n²) of +=, reverse, presizing
 *   - Arrays               → 1D / 2D / jagged, Arrays.toString/equals/sort/binarySearch,
 *                            asList traps, covariance (ArrayStoreException)
 *   - Methods              → pass-by-value (change vs replace), the swap trap, overloading
 *                            (widening > boxing > varargs, most specific, ambiguous null), varargs
 *   - References           → aliasing, shallow vs deep copy, linked chain rewiring, GC reachability
 *   - Operators & flow     → i++ vs ++i, j = j++, short-circuit, switch fall-through, labeled continue
 *
 *  How to work: same rules as WalletLedger (predict! → guess, real, why · replace TODOs).
 *  Done when: all ✅, every predict! answered, pushed.
 * ═════════════════════════════════════════════════════════════════════
 */
public class ChatAnalyzer {

    static final String[] CHAT = {
            "18/12/26, 09:05 - Neel: good morning 😀",
            "18/12/26, 09:07 -   RAHUL  : who's up for chai?",
            "18/12/26, 09:07 - aman: me.  also   need notes.for.java",
            "18/12/26, 13:30 - Neel: lunch?",
            "18/12/26, 13:31 - System: Rahul changed the group icon",
            "18/12/26, 21:45 - rahul: racecar is a palindrome",
            "18/12/26, 21:46 - Aman: 👍👍",
    };

    public static void main(String[] args) {

        // ── Part A · parsing lines (Strings) ──────────────────────────────
        check("sender", () -> sender(CHAT[1]).equals("Rahul"));
        check("message", () -> message(CHAT[2]).equals("me.  also   need notes.for.java"));
        check("hour", () -> hour(CHAT[3]) == 13);
        check("wordCount spaces", () -> wordCount(message(CHAT[2])) == 4);
        check("wordCount blank", () -> wordCount("   ") == 0);

        System.out.println("notes.for.java".split(".").length);       // predict! then fix it in your code
        System.out.println("a,b,,".split(",").length);                // predict!
        System.out.println("😀".length());                             // predict!
        check("visibleLength emoji", () -> visibleLength("👍👍") == 2);

        // ── Part B · the String pool ──────────────────────────────────────
        String a = "chai";
        String b = "chai";
        String c = new String("chai");
        String part = "ch";
        String d = part + "ai";
        final String constPart = "ch";
        String e = constPart + "ai";
        System.out.println(a == b);           // predict!
        System.out.println(a == c);           // predict!
        System.out.println(a == d);           // predict!
        System.out.println(a == e);           // predict!  why different from d?
        System.out.println(a == d.intern());  // predict!
        String msg = "hello";
        msg.toUpperCase();
        System.out.println(msg);              // predict!
        // One line: why is String immutable? (give 2 real reasons) →

        // ── Part C · StringBuilder ────────────────────────────────────────
        check("digest", () -> digest(CHAT).startsWith("[09] Neel: good morning"));
        check("palindrome", () -> isPalindrome("Race car"));
        check("not palindrome", () -> !isPalindrome("chai"));
        // TODO: time slowDigest vs digest on 20_000 repeated lines (System.nanoTime).
        //       Write the two timings here and why += is O(n²) →

        // ── Part D · arrays ───────────────────────────────────────────────
        check("perHour", () -> perHour(CHAT)[9] == 3 && perHour(CHAT)[13] == 2);
        int[] hours = {9, 13, 21};
        System.out.println(hours);                                   // predict! what is this?
        System.out.println(Arrays.equals(hours, new int[]{9, 13, 21})); // predict!
        System.out.println(hours.equals(new int[]{9, 13, 21}));      // predict!
        System.out.println(Arrays.asList(hours).size());              // predict!
        List<String> fixed = Arrays.asList("neel", "rahul");
        // TODO: uncomment → what's thrown and why? How do you get a list you CAN add to?
        // fixed.add("aman");
        String[] names = {"rahul", "aman", "neel"};
        Arrays.sort(names);
        System.out.println(Arrays.binarySearch(names, "zoya"));      // predict! what does the number mean?
        // TODO: uncomment → why does this compile but crash?
        // Object[] objs = new String[1]; objs[0] = 42;

        // jagged: replies[i] = the hours at which message i got replies (different lengths)
        int[][] replies = new int[3][];
        System.out.println(replies[0]);                              // predict!
        check("jagged", () -> totalReplies(new int[][]{{9}, {}, {13, 13, 21}}) == 4);

        // ── Part E · references & copies ──────────────────────────────────
        int[][] heat = {{1, 2}, {3, 4}};
        int[][] shallow = heat.clone();
        shallow[0][0] = 99;
        System.out.println(heat[0][0]);                              // predict!
        check("deepCopy independent", () -> {
            int[][] copy = deepCopy(heat);
            copy[1][1] = -1;
            return heat[1][1] == 4 && copy != heat && copy[0] != heat[0];
        });

        // ── Part F · pass-by-value ────────────────────────────────────────
        String[] group = {"neel", "rahul"};
        run(() -> capitaliseAll(group));
        System.out.println(Arrays.toString(group));                  // predict!
        run(() -> replaceAll(group));
        System.out.println(Arrays.toString(group));                  // predict!
        String x = "neel", y = "rahul";
        run(() -> swap(x, y));
        System.out.println(x + " " + y);                             // predict! why can't Java swap?

        // ── Part G · overloading ──────────────────────────────────────────
        ping(5);          // predict!
        ping('a');        // predict!
        label(null);      // predict! then add label(Integer) too: what does the compiler say?
        ping();           // predict!

        // ── Part H · reply thread as a linked chain ───────────────────────
        Msg thread = new Msg("chai?", new Msg("me", new Msg("me too", new Msg("👍", null))));
        check("length", () -> length(thread) == 4);
        check("deleteAfter", () -> {
            Msg t = new Msg("a", new Msg("b", new Msg("c", null)));
            deleteAfter(t);                    // removes "b"
            return t.next.text.equals("c") && length(t) == 2;
        });
        check("reverse", () -> {
            Msg r = reverse(new Msg("1", new Msg("2", new Msg("3", null))));
            return r.text.equals("3") && r.next.text.equals("2") && r.next.next.text.equals("1") && r.next.next.next == null;
        });
        // After deleteAfter, who still points at "b"? When can GC collect it? →

        // ── Part I · operators & control flow ─────────────────────────────
        int i = 5;
        int r = i++ + ++i;
        System.out.println(r + " " + i);      // predict!
        int j = 5;
        j = j++;
        System.out.println(j);                // predict!
        String maybe = null;
        System.out.println(maybe != null && maybe.length() > 0);   // predict!
        // TODO: uncomment → why does a single & crash?
        // System.out.println(maybe != null & maybe.length() > 0);
        System.out.println(badge(2));         // predict! (old switch, no breaks)
        System.out.println(badge(3));         // predict!
        check("humanCount", () -> humanCount(CHAT) == 6);     // skip "System:" lines with a labeled continue
    }

    // ═══════════════════ implement these ═══════════════════

    // "18/12/26, 09:07 -   RAHUL  : who's up..." → "Rahul" (strip, then Capitalise)
    static String sender(String line) { throw new UnsupportedOperationException("TODO"); }

    // everything after the FIRST ": " following the sender, untouched
    static String message(String line) { throw new UnsupportedOperationException("TODO"); }

    // "18/12/26, 13:30 - ..." → 13
    static int hour(String line) { throw new UnsupportedOperationException("TODO"); }

    // words separated by ANY amount of whitespace; blank → 0
    static int wordCount(String msg) { throw new UnsupportedOperationException("TODO"); }

    // what a human sees: emojis count as 1
    static int visibleLength(String s) { throw new UnsupportedOperationException("TODO"); }

    // one line per message: "[HH] Sender: message\n" using StringBuilder
    static String digest(String[] lines) { throw new UnsupportedOperationException("TODO"); }

    // same output as digest, but with String += in the loop (for the timing in Part C)
    static String slowDigest(String[] lines) { throw new UnsupportedOperationException("TODO"); }

    // ignore case and spaces · use StringBuilder.reverse
    static boolean isPalindrome(String s) { throw new UnsupportedOperationException("TODO"); }

    // int[24]: messages per hour
    static int[] perHour(String[] lines) { throw new UnsupportedOperationException("TODO"); }

    static int totalReplies(int[][] replies) { throw new UnsupportedOperationException("TODO"); }

    // every row must be a NEW array
    static int[][] deepCopy(int[][] grid) { throw new UnsupportedOperationException("TODO"); }

    // change each SLOT: names[i] = ...   (caller should see it)
    static void capitaliseAll(String[] names) { throw new UnsupportedOperationException("TODO"); }

    // reassign the PARAMETER: names = new String[]{"x", "y"};   (caller should NOT see it)
    static void replaceAll(String[] names) { throw new UnsupportedOperationException("TODO"); }

    // try to swap. It won't work for the caller. Write why in Part F.
    static void swap(String a, String b) { throw new UnsupportedOperationException("TODO"); }

    static int length(Msg head) { throw new UnsupportedOperationException("TODO"); }

    // unlink the node right after `node`
    static void deleteAfter(Msg node) { throw new UnsupportedOperationException("TODO"); }

    // reverse in place, return the new head
    static Msg reverse(Msg head) { throw new UnsupportedOperationException("TODO"); }

    // lines NOT sent by "System" · use `outer:` label + `continue outer;` inside an inner loop
    // over a String[] of blocked senders
    static int humanCount(String[] lines) { throw new UnsupportedOperationException("TODO"); }

    // ═══════════════════ given ═══════════════════

    static class Msg {
        String text;
        Msg next;
        Msg(String text, Msg next) { this.text = text; this.next = next; }
    }

    static void ping(long x)      { System.out.println("long"); }
    static void ping(Integer x)   { System.out.println("Integer"); }
    static void ping(int... x)    { System.out.println("varargs"); }

    static void label(Object x)   { System.out.println("Object"); }
    static void label(String x)   { System.out.println("String"); }

    static String badge(int level) {
        String s = "";
        switch (level) {
            case 1: s += "🥉";
            case 2: s += "🥈";
            case 3: s += "🥇"; break;
            default: s += "-";
        }
        return s;
    }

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
