package childparent;

public class AbstractChild extends AbstractParent {
    String childName;
    static String parentStatic = "Child Static";

    AbstractChild(String childName, String parentName) {
        super(parentName);
        this.childName = childName;
        System.out.println("Child Init");
    }


    public void childInstanceMethod() {
        System.out.println("Child - Instance Method Call");
    }

    public void parentAbstractMethod() {
        System.out.println("Child - Abstract Method Call");
    }

    public static void parentStaticMethod() {
        System.out.println("Child - Static Method Call");
    }

    // @Override
    private void parentPrivateMethod() {
        System.out.println("Parent - Private Method Call");
    }

    @Override
    public void parentOverrideableMethod() {
        System.out.println("Child - Overrideable Method Call");
    }
}
