/**
 * 通知サービスのインターフェース
 * 実装を差し替え可能にする
 */
public interface NotificationService {
    void notify(String message);
}
