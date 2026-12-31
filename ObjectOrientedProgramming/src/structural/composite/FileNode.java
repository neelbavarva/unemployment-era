package structural.composite;

public class FileNode implements Node {
    private final int size;

    public FileNode(int size) {
        this.size = size;
    }

    @Override
    public int size() {
        return this.size;
    }
}
