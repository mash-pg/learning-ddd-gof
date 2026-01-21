import java.util.ArrayList;
import java.util.List;

/**
 * テスト用のモック通知サービス
 * 実際には何も送信せず、メッセージを記録する
 */
public class MockNotificationService implements NotificationService {
    private List<String> messages = new ArrayList<>();

    @Override
    public void notify(String message) {
        messages.add(message);
        System.out.println("[Mock通知] " + message);
    }

    /**
     * 記録されたメッセージを取得
     */
    public List<String> getMessages() {
        return new ArrayList<>(messages);
    }

    /**
     * 記録をクリア
     */
    public void clear() {
        messages.clear();
    }

    /**
     * 特定のメッセージが記録されているか
     */
    public boolean hasMessage(String message) {
        return messages.contains(message);
    }
}
