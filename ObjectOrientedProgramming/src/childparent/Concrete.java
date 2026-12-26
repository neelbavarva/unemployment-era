package childparent;

public class Concrete {
    public class Parent {
        int parentField = 0;
        static int parentFieldStatic;

        Parent(int parentFieldStatic) {
            Parent.parentFieldStatic = parentFieldStatic;
            System.out.println("Parent Init");
        }

        final void parentFinalMethod() {
            System.out.println("Parent Final Method");
        }

        private void parentPrivateMethod() {
            System.out.println("Parent Private Method");
        }
    }

    public class Child extends Parent {
        int childField = 0;
        static int childFieldStatic;

        Child(int childFieldStatic, int parentFieldStatic) {
            super(parentFieldStatic);
            Child.childFieldStatic = childFieldStatic;
            System.out.println("Child Init");
        }

//        final void parentFinalMethod() { --------- Can't Override Fianl Methods
//            System.out.println("Child Final Method");
//        }

        private void parentPrivateMethod() {
            System.out.println("Child Private Method");
        }
    }

    public void main(String[] args) {
        System.out.println(Parent.parentFieldStatic);
        Parent p = new Parent(2);
        System.out.println(Parent.parentFieldStatic);
        Parent pc = new Child(5, 6);
        Child c = new Child(8, 9);
        System.out.println(c.childField + " " + Child.childFieldStatic + " " + c.parentField + " " + Parent.parentFieldStatic);

        p.parentFinalMethod();
        pc.parentFinalMethod();
        c.parentFinalMethod();

        p.parentPrivateMethod();
        pc.parentPrivateMethod();
        c.parentPrivateMethod();
    }
}
