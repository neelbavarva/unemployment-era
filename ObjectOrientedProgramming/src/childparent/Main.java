package childparent;

public class Main {
    public void main(String args[]) {
        AbstractParent pc = new AbstractChild("ChildName pc", "ParentName pc");
        AbstractChild c = new AbstractChild("ChildName c", "ParentName c");
        // AbstractParent p = new AbstractParent( "ParentName c"); ------ Can't initialized abstract class
        pc.parentInstanceMethod();
        pc.parentAbstractMethod();
        pc.parentOverrideableMethod();

        c.childInstanceMethod();
        c.parentInstanceMethod();
        c.parentAbstractMethod();
        c.parentOverrideableMethod();

        System.out.println(AbstractChild.parentStatic);
        AbstractChild.parentStaticMethod();
        AbstractParent.parentStaticMethod();

        ParentInterFace pcI = new ChildImplementation();
        pcI.printParentName();
        ChildImplementation cI = new ChildImplementation();
        cI.callParentDefault();
    }
}
