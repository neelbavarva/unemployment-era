package behavioural.mediator;

public class Mediator {
    public void main(String[] args) {
        ChatRoom chatRoom = new ChatRoom();
        User neel = new User("Neel", chatRoom);
        User armstrong = new User("Armstrong", chatRoom);
        User lebron = new User("Lebron", chatRoom);
        lebron.sendMessage("Basketball time!!");
    }
}
