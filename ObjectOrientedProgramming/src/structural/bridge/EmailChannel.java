package structural.bridge;

public class EmailChannel implements Channel {
    @Override
    public String deliver(String message) {
        return ("Email Channel " + message);
    }
}
