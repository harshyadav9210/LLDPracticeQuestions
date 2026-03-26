package com.example.LLD.NotificationService;

public class NotificationService {
    public static void main(String[] args){
        String message = "Huge Sale Alert";
        Notifier alertNotifier =new SMSNotifier( new EmailNotifier(new BasicNotifier()));

        System.out.println("Notifications sent to: " + alertNotifier.getChannels()+  "\n" + alertNotifier.send(message));
    }
}

interface Notifier{
    String send(String message);
    String getChannels();
}

class BasicNotifier implements Notifier{
    BasicNotifier(){}

    @Override
    public String send(String message){
        return "Notification sent to Basic with message " + message + "\n";
    }

    @Override
    public String getChannels(){
        return "BaseNotifier";
    }
}

abstract class NotificationDecorator implements Notifier{
    private final Notifier notifier;

    public NotificationDecorator(Notifier notifier){
        this.notifier = notifier;
    }

    public String getChannels(){
        return notifier.getChannels();
    }

    public String send(String message){
        return notifier.send(message);
    }
}

class EmailNotifier extends NotificationDecorator{
    public EmailNotifier(Notifier notifier) {
        super(notifier);
    }

    @Override
    public String send(String message) {
        return super.send(message) +  "Notification sent to Email with message " + message + "\n";
    }

    @Override
    public String getChannels(){
        return super.getChannels() + ", Email";
    }
}

class SMSNotifier extends NotificationDecorator{
    public SMSNotifier(Notifier notifier) {
        super(notifier);
    }

    @Override
    public String send(String message) {
        return super.send(message) +  "Notification sent to SMS with message " + message + "\n";
    }

    @Override
    public String getChannels(){
        return super.getChannels() + ", SMS";
    }
}
