package behavioural.mediator;

import java.util.*;

public class ChatRoom {
    private final List<User> userList;

    public ChatRoom() {
        this.userList = new ArrayList<>();
    }

    public void subscribe(User user) {
        userList.add(user);
    }

    protected void broadcast(User user, String message) {
        for (User u : userList) {
            if (!Objects.equals(user, u)) {
                u.receive(user, message);
            }
        }
    }
}
