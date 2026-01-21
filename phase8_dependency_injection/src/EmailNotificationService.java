/**
 * メール通知の実装（実際には送信しない）
 */
public class EmailNotificationService implements NotificationService {
    private final String recipientEmail;

    public EmailNotificationService(String recipientEmail) {
        this.recipientEmail = recipientEmail;
    }

    @Override
    public void notify(String message) {
        System.out.println("[メール送信] 宛先:" + recipientEmail + " 内容:" + message);
    }
}
