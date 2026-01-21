/**
 * コンソールに通知を出力する実装
 */
public class ConsoleNotificationService implements NotificationService {
    @Override
    public void notify(String message) {
        System.out.println("[通知] " + message);
    }
}
