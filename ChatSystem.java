import java.util.*;

enum MessageType {
    TEXT,
    IMAGE,
    FILE
}

enum MessageStatus {
    SENT,
    DELIVERED,
    READ
}

interface Observer {
    void receiveMessage(Message message);
}

class User implements Observer {

    String id;
    String name;

    User(String name) {
        id = UUID.randomUUID().toString();
        this.name = name;
    }

    @Override
    public void receiveMessage(Message message) {
        if (!message.sender.id.equals(id))
            System.out.println(name + " received : " + message.content +
                    " from " + message.sender.name);
    }
}

class Message {

    String id;
    User sender;
    String content;
    MessageType type;
    MessageStatus status;

    Message(User sender, String content, MessageType type) {
        id = UUID.randomUUID().toString();
        this.sender = sender;
        this.content = content;
        this.type = type;
        status = MessageStatus.SENT;
    }
}

class ChatRoom {

    String id;
    String name;

    List<User> members;
    List<Message> history;

    ChatRoom(String name) {
        id = UUID.randomUUID().toString();
        this.name = name;
        members = new ArrayList<>();
        history = new ArrayList<>();
    }

    void addMember(User user) {
        members.add(user);
    }

    synchronized void broadcastMessage(Message message) {

        history.add(message);

        for (User user : members)
            user.receiveMessage(message);

        message.status = MessageStatus.DELIVERED;
    }

    void showHistory() {

        System.out.println("\n----- " + name + " -----");

        for (Message message : history)
            System.out.println(message.sender.name + " : "
                    + message.content + " [" + message.type + "]");
    }
}

class ChatApplication {

    Map<String, User> users = new HashMap<>();
    Map<String, ChatRoom> rooms = new HashMap<>();

    User addUser(String name) {

        User user = new User(name);
        users.put(user.id, user);
        return user;
    }

    ChatRoom createRoom(String name) {

        ChatRoom room = new ChatRoom(name);
        rooms.put(room.id, room);
        return room;
    }

    void addUserToRoom(User user, ChatRoom room) {
        room.addMember(user);
    }

    void sendPersonalMessage(User sender,
                             User receiver,
                             String content,
                             MessageType type) {

        Message message = new Message(sender, content, type);

        receiver.receiveMessage(message);

        message.status = MessageStatus.DELIVERED;
    }

    void sendGroupMessage(User sender,
                          ChatRoom room,
                          String content,
                          MessageType type) {

        Message message = new Message(sender, content, type);

        room.broadcastMessage(message);
    }
}

public class ChatSystem {

    public static void main(String[] args) {

        ChatApplication app = new ChatApplication();

        User bhola = app.addUser("Bhola");
        User rahul = app.addUser("Rahul");
        User amit = app.addUser("Amit");

        ChatRoom room = app.createRoom("LLD Group");

        app.addUserToRoom(bhola, room);
        app.addUserToRoom(rahul, room);
        app.addUserToRoom(amit, room);

        app.sendGroupMessage(
                bhola,
                room,
                "Hello Everyone!",
                MessageType.TEXT
        );

        app.sendGroupMessage(
                rahul,
                room,
                "Java Notes.pdf",
                MessageType.FILE
        );

        app.sendPersonalMessage(
                amit,
                bhola,
                "Can you send yesterday's notes?",
                MessageType.TEXT
        );

        room.showHistory();
    }
}