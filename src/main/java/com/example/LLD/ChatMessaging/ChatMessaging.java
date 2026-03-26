package com.example.LLD.ChatMessaging;

/*
Entities
1. User
2. Chat
3. Message
4. Service
5. enum -> UserStatus, MessageStatus
*/


import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class ChatMessaging {

    public static void main(String[] args) {
        MessagingService service = new MessagingService();
        service.addObserver(new AppNotification());

        User alice = new User();
        alice.userId = UUID.randomUUID().toString();
        alice.name = "Alice";
        alice.email = "alice@email.com";
        alice.status = UserStatus.ONLINE;
        alice.chats = new ArrayList<>();

        User bob = new User();
        bob.userId = UUID.randomUUID().toString();
        bob.name = "Bob";
        bob.email = "bob@email.com";
        bob.status = UserStatus.ONLINE;
        bob.chats = new ArrayList<>();

        // Personal Chat
        System.out.println("=== Personal Chat ===");
        Chat personalChat = ChatFactory.createPersonalChat(alice, bob);
        service.sendMessage(alice, personalChat, "Hey Bob!");
        System.out.println("Status: " + personalChat.messages.get(0).messageStatus);

        service.markAsRead(personalChat, bob);
        System.out.println("After read: " + personalChat.messages.get(0).messageStatus);

        // Offline test
        System.out.println("\n=== Offline Test ===");
        bob.status = UserStatus.OFFLINE;
        service.sendMessage(alice, personalChat, "Are you there?");
        System.out.println("Status (bob offline): " + personalChat.messages.get(1).messageStatus);

    }
}

enum UserStatus { ONLINE, OFFLINE}
enum MessageStatus {SENT, DELIVERED, READ}

class User{
    String userId;
    String name;
    String email;
    UserStatus status;

    List<Chat> chats;
}

class ChatFactory {
    static Chat createPersonalChat(User u1, User u2){
        String chatId = UUID.randomUUID().toString();
        return new PersonalChat(chatId,u1, u2);
    }

    static Chat createGroupChat(User admin, String groupName){
        String chatId = UUID.randomUUID().toString();
        return new GroupChat(chatId,groupName, admin);
    }
}

abstract class Chat{
    String chatId;
    List<User> participants;
    List<Message> messages;
}

class PersonalChat extends Chat {
    PersonalChat(String chatId, User u1, User u2){
        this.chatId = chatId;
        this.participants = new ArrayList<>(List.of(u1, u2));
        this.messages = new ArrayList<>();
    }

}

class GroupChat extends Chat{
    User admin;
    String groupName;

    GroupChat(String chatId, String groupName, User admin) {
        this.chatId = chatId;
        this.admin = admin;
        this.groupName = groupName;
        this.participants = new ArrayList<>(List.of(admin));
        this.messages = new ArrayList<>();
    }

    void addMember(User user){}

    void removeMember(User user){}
}

interface NotificationObserver{
    void notify(User user, Message message);
}

class AppNotification implements NotificationObserver{
    @Override
    public void notify(User user, Message message){
        System.out.println("Notification to " + user.name + ": New message from " + message.sender.name + " -> " + message.content);
    }

}


class Message {
    String messageId;
    User sender;
    String content;
    MessageStatus messageStatus;
    LocalDateTime createdAt;

    Message(User sender, String content){
        this.messageId = UUID.randomUUID().toString();
        this.sender = sender;
        this.content = content;
        this.messageStatus = MessageStatus.SENT;
        this.createdAt = LocalDateTime.now();
    }

}

class MessagingService{
    List<NotificationObserver> observers = new ArrayList<>();

    void notifyUser(User user, Message message){
        for(NotificationObserver observer: observers){
            observer.notify(user, message);
        }
    }

    void addObserver(NotificationObserver observer){
        observers.add(observer);
    }

    void sendMessage(User sender, Chat chat, String content){

        Message message = new Message(sender, content);
        chat.messages.add(message);

        boolean delivered =false;
        for(User participant: chat.participants){
            if(!participant.equals(sender)){
                if(participant.status == UserStatus.ONLINE){
                    notifyUser(participant, message);
                    delivered = true;
                }
            }
        }

        if(delivered){
            message.messageStatus = MessageStatus.DELIVERED;
        }
    }

    void markAsRead(Chat chat, User reader) {
        for (Message message : chat.messages) {
            if (!message.sender.equals(reader) && message.messageStatus != MessageStatus.READ) {
                message.messageStatus = MessageStatus.READ;
            }
        }
    }


}



