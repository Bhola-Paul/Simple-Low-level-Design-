import java.util.*;
import java.util.UUID;

class User{
    String id;
    String name;
    User(String name){
        this.id=UUID.randomUUID().toString();
        this.name=name;
    }
}
class Message{
    String id;
    User reciever;
    String content;
    Message(User reciever,String content){
        this.id=UUID.randomUUID().toString();
        this.reciever=reciever;
        this.content=content;
    }
}
interface NotificationChannel{
    void sendNotification(Message message);
}
class EmailNotificationChannel implements NotificationChannel{
    public void sendNotification(Message message){
        try {
            System.out.println("Message delivered to "+message.reciever.name+" via Email");
        } catch (Exception e) {
            System.out.println("Message couldn't be delivered due to "+e.getMessage());
        }
        
    }
}
class SMSNotificationChannel implements NotificationChannel{
    public void sendNotification(Message message){
       try {
            System.out.println("Message delivered to "+message.reciever.name+" via SMS");
        } catch (Exception e) {
            System.out.println("Message couldn't be delivered due to "+e.getMessage());
        }
    }
}
class NotificationService{
    List<NotificationChannel>channel;
    NotificationService(){
        channel=new ArrayList<>();
    }
    void addChannel(NotificationChannel nc){
        channel.add(nc);
    }
    void sendMessage(Message message){
        for(NotificationChannel nc:channel){
            nc.sendNotification(message);
        }
    }
}
public class NotificationServiceSystem {
    public static void main(String[] args) {
        NotificationService notificationService=new NotificationService();
        notificationService.addChannel(new EmailNotificationChannel());
        notificationService.addChannel(new SMSNotificationChannel());
        User user=new User("Bhola");
        notificationService.sendMessage(new Message(user, "Hii Bhola"));
    }
}
