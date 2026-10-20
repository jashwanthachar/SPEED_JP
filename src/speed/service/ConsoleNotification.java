package speed.service;

public class ConsoleNotification implements NotificationService {

    @Override
    public void sendNotification(String message) {
        System.out.println("NOTIFICATION: " + message);
    }
}
