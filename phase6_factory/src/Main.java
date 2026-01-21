/**
 * Phase 6: ファクトリーパターン - 実行クラス
 */
public class Main {
    public static void main(String[] args) {
        System.out.println("========================================");
        System.out.println("Phase 6: ファクトリーパターン（GoF）");
        System.out.println("========================================\n");

        ToDoRepository repository = new InMemoryToDoRepository();
        ToDoFactory factory = new ToDoFactory(repository);
        ToDoService service = new ToDoService(repository, factory);

        // 1. 各種ファクトリーメソッドでToDo作成
        System.out.println("【1. ファクトリーメソッドで作成】\n");

        // 通常タスク（デフォルト: 中優先度、1週間後）
        ToDo normal = service.createNormal("報告書を書く");
        System.out.println("通常タスク: " + normal);

        // 緊急タスク（デフォルト: 高優先度、今日）
        ToDo urgent = service.createUrgent("バグ修正");
        System.out.println("緊急タスク: " + urgent);

        // 予定タスク（指定した期限）
        ToDo scheduled = service.createScheduled("会議準備", DueDate.daysFromNow(3));
        System.out.println("予定タスク: " + scheduled);

        // メモ（期限なし、低優先度）
        ToDo memo = service.createMemo("本を読む");
        System.out.println("メモ: " + memo);

        // 2. ファクトリーの利点を確認
        System.out.println("\n【2. ファクトリーの利点】");
        System.out.println("- createNormal() だけで適切なデフォルト値が設定される");
        System.out.println("- createUrgent() で緊急タスクに必要な設定が自動適用");
        System.out.println("- 呼び出し側は詳細を知る必要がない");

        // 3. 種類ごとの確認
        System.out.println("\n【3. タスクの種類】");
        for (ToDo todo : service.findAll()) {
            System.out.println("  " + todo.getType().getDisplayName() + ": " + todo.getTitle());
        }

        // 4. 直接コンストラクタを呼ぶ場合との比較
        System.out.println("\n【4. Before / After 比較】");
        System.out.println("Before（コンストラクタ直接呼び出し）:");
        System.out.println("  new ToDo(id, type, new TaskTitle(...), DueDate.daysFromNow(7), Priority.MEDIUM)");
        System.out.println("  → 毎回全パラメータを指定する必要がある");
        System.out.println("\nAfter（ファクトリー使用）:");
        System.out.println("  factory.createNormal(\"タイトル\")");
        System.out.println("  → 必要最小限のパラメータだけでOK");

        System.out.println("\n========================================");
        System.out.println("Factoryパターンのポイント:");
        System.out.println("- オブジェクト生成の詳細を隠蔽");
        System.out.println("- デフォルト値の設定を一箇所に集約");
        System.out.println("- 生成ルールの変更が簡単");
        System.out.println("- コンストラクタをprivate/package privateに");
        System.out.println("========================================");
    }
}
