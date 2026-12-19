public class Example {
    class Parent {
        private static String name = "Parent Field";

        static void describe() {
            System.out.println("Parent Method");
        }
    }

    class Child extends Parent {
        private static String name = "Child Field";

        static void describe() {
            System.out.println("Child Method");
        }
    }

    public void main(String[] args) {
        Parent c = new Child();
        System.out.println(c.name);
        c.describe();
    }
}
