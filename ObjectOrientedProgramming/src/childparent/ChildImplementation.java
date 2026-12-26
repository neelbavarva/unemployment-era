package childparent;

public class ChildImplementation implements ParentInterFace {

    public void printParentName() {
        System.out.println(parentName);
        // parentName = "newName"; --- Can't change, Interface fields are final by defaults
    }

    public void callParentDefault() {
        System.out.println(getRandom());
    }

}
