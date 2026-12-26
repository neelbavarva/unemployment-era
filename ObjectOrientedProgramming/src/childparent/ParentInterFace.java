package childparent;

public interface ParentInterFace {
    final String parentName = "ParentName";

    public void printParentName();

    default int getRandom() {
        return (int) (Math.random()*10);
    }
}
