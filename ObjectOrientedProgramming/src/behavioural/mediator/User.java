package behavioural.mediator;

public class User {
    private final String name;
    private ChatRoom chatRoom;

    User(String name, ChatRoom chatRoom) {
        this.name = name;
        this.chatRoom = chatRoom;
        this.chatRoom.subscribe(this);
    }

    public void sendMessage(String message) {
        chatRoom.broadcast(this, message);
    }

    public void receive(User user, String message) {
        System.out.println("Hi " + this.name + " , " + user.name + " said " + message);
    }
}
