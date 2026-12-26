package childparent;

abstract class AbstractParent {
    String parentName;
    static String parentStatic = "Parent Static";

    AbstractParent(String parentName) {
        this.parentName = parentName;
        System.out.println("Parent Building Init");
    }

    public void parentInstanceMethod() {
        System.out.println("Parent - Instance Method Call");
    }

    public void parentOverrideableMethod() {
        System.out.println("Parent - Overrideable Method Call");
    }

    public static void parentStaticMethod() {
        System.out.println("Parent - Static Method Call");
    }

    private void parentPrivateMethod() {
        System.out.println("Parent - Private Method Call");
    }

    abstract public void parentAbstractMethod();
}
