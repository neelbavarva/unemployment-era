import java.util.ArrayList;
import java.util.List;

public class Main {
    public void main(String[] args) {
        // javac Main.java → Main.class (bytecode, JDK)
        // java Main       → starts JVM → loads Main.class → interpreter/JIT → machine code → CPU
        System.out.println("Hello");

        outer:
        for (int i = 0; i < 10; i++) {
            for (int j = 0; j < 10; j++) {
                System.out.println(i + " " + j);
                methodOverloading(i);
                methodOverloading(Integer.valueOf(i));
                if (j == 3) {
                    break outer;
                }
            }
        }

        List<int[]> list = new ArrayList<>();
        list.add(new int[]{1, 3});

    }

    public void methodOverloading(int i) {
        System.out.println("int");
    }

    public void methodOverloading(long i) {
        System.out.println("long");
    }


    public void methodOverloading(Integer i) {
        System.out.println("Integer");
    }
}