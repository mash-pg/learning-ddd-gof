/**
 * Phase 6: ToDoファクトリー（Factory パターン）
 *
 * 【GoF: Factory Method パターン】
 * - オブジェクトの生成ロジックを一箇所に集約
 * - 生成の詳細をクライアントから隠蔽
 * - 種類に応じた適切なデフォルト値を設定
 *
 * 【役割】
 * - ToDoの生成方法を提供
 * - デフォルト値の設定
 * - 複雑な初期化ロジックの隠蔽
 */
public class ToDoFactory {
    private final ToDoRepository repository;

    public ToDoFactory(ToDoRepository repository) {
        this.repository = repository;
    }

    /**
     * 通常のToDoを作成
     * デフォルト: 優先度=中、期限=1週間後
     */
    public ToDo createNormal(String title) {
        return new ToDo(
            repository.nextId(),
            ToDoType.NORMAL,
            new TaskTitle(title),
            DueDate.daysFromNow(7),  // デフォルト: 1週間後
            Priority.MEDIUM          // デフォルト: 中
        );
    }

    /**
     * 緊急のToDoを作成
     * デフォルト: 優先度=高、期限=今日
     */
    public ToDo createUrgent(String title) {
        return new ToDo(
            repository.nextId(),
            ToDoType.URGENT,
            new TaskTitle(title),
            DueDate.today(),         // 今日が期限
            Priority.HIGH            // 高優先度
        );
    }

    /**
     * 予定タスクを作成
     * 指定した期限日で作成
     */
    public ToDo createScheduled(String title, DueDate dueDate) {
        if (dueDate == null) {
            throw new IllegalArgumentException("予定タスクには期限が必須です");
        }
        return new ToDo(
            repository.nextId(),
            ToDoType.SCHEDULED,
            new TaskTitle(title),
            dueDate,
            Priority.MEDIUM
        );
    }

    /**
     * メモ（期限なし・低優先度）を作成
     */
    public ToDo createMemo(String title) {
        return new ToDo(
            repository.nextId(),
            ToDoType.MEMO,
            new TaskTitle(title),
            null,                    // 期限なし
            Priority.LOW             // 低優先度
        );
    }

    /**
     * 完全カスタマイズして作成
     */
    public ToDo createCustom(String title, ToDoType type, DueDate dueDate, Priority priority) {
        return new ToDo(
            repository.nextId(),
            type,
            new TaskTitle(title),
            dueDate,
            priority
        );
    }
}
