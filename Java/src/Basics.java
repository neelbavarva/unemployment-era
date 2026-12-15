import java.io.FileNotFoundException;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.*;

public class Basics {
    static void f() {
        try {
            System.out.print("A");
            int x = 1 / 0;
            System.out.print("B");
        } catch (NullPointerException e) {
            System.out.print("C");
        } finally {
            System.out.print("D");
        }
        System.out.print("E");
    }

    void c() {
        try { System.out.println("hi"); }
        catch (Exception e) { }
    }

    public static void main(String[] args) {

        // Classes -> MetaSpace
        // Method Call -> Stack Frame
        // new Object -> Heap
        // new Literals "" -> String Pool
        // variables either hold values or Arrow

        System.out.println("Hi");
        // System.out.println(Math.powExact(2, 7));
        // 127 -> 1111111

        outer:
        for (int i = 0; i < 10; i++) {
            for (int j = 0; j < 10; j++) {
                if (j == 6) {
                    break outer;
                }
            }
        }

        int arr[] = {1, 3};
        System.out.println(Arrays.asList(arr).size() + " - Size");
        int a = 2;
        solve(a);

        BigDecimal sum = new BigDecimal("0.1").add(new BigDecimal("0.2"));
        System.out.println(sum + " " + (0.1 + 0.2));
    }

    private static void solve(int... arr) {
        int a[] = arr;
    }
}
