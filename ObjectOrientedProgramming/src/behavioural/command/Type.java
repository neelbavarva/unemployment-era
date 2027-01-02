package behavioural.command;

public class Type implements CommandInterface {
    private final Editor editor;
    private final String s;

    public Type(Editor editor, String s) {
        this.editor = editor;
        this.s = s;
    }

    @Override
    public void execute() {
        editor.stringBuilder.append(s);
    }

    @Override
    public void undo() {
        editor.stringBuilder.setLength(editor.stringBuilder.length() - s.length());
    }
}
