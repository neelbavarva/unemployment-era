package structural.composite;

import java.util.List;

public class Folder implements Node {
    private final List<Node> folderItems;

    public Folder(List<Node> folderItems) {
        this.folderItems = folderItems;
    }

    public void add(Node node) {
        if (node == this) {
            throw new IllegalArgumentException("folder cannot contain itself");
        }
        folderItems.add(node);
    }

    @Override
    public int size() {
        int count = 0;
        for (Node n : folderItems) {
            count += n.size();
        }
        return count;
    }
}
