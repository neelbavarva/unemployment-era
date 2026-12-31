package structural.composite;

import java.util.ArrayList;

public class Composite {
    public void main(String[] args) {
        Folder root = new Folder(new ArrayList<>());
        Folder f1 = new Folder(new ArrayList<>());
        Folder f2 = new Folder(new ArrayList<>());
        FileNode fn1 = new FileNode(10);
        FileNode fn2 = new FileNode(40);
        FileNode fn3 = new FileNode(10);
        f2.add(fn2);
        f2.add(fn3);
        f1.add(f2);
        f1.add(fn1);
        root.add(f1);
        System.out.println(root.size());
    }
}
