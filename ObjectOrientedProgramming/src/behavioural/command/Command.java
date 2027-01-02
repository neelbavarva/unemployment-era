package behavioural.command;

import java.util.*;

public class Command {
    public void main(String[] args) {
        Editor editor = new Editor();
        Deque<CommandInterface> history = new ArrayDeque<>();

        CommandInterface command = new Type(editor, "Loremsum");
        command.execute();
        history.push(command);

        command = new Type(editor, " Ipsum");
        command.execute();
        history.push(command);

        System.out.println(editor.stringBuilder.toString());
        history.pop().undo();
        System.out.println(editor.stringBuilder.toString());
    }
}
