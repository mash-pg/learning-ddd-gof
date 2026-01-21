/**
 * ToDoの種類
 * ファクトリーで異なるデフォルト値を設定するために使用
 */
public enum ToDoType {
    NORMAL("通常タスク"),
    URGENT("緊急タスク"),
    SCHEDULED("予定タスク"),
    MEMO("メモ");

    private final String displayName;

    ToDoType(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
