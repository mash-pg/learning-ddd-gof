/**
 * Phase 4: リポジトリパターン - 実行クラス
 */
public class Main {
    public static void main(String[] args) {
        System.out.println("========================================");
        System.out.println("Phase 4: リポジトリパターン");
        System.out.println("========================================\n");

        // リポジトリの実装を選択（今回はInMemory）
        ToDoRepository repository = new InMemoryToDoRepository();

        // Serviceにリポジトリを注入
        ToDoService service = new ToDoService(repository);

        // 1. ToDoを作成
        System.out.println("【1. ToDoを作成】");
        ToDo todo1 = service.create(
            new TaskTitle("Java勉強"),
            DueDate.daysFromNow(3),
            Priority.HIGH
        );
        ToDo todo2 = service.create(
            new TaskTitle("買い物"),
            DueDate.daysFromNow(1),
            Priority.MEDIUM
        );
        ToDo todo3 = service.create(
            new TaskTitle("映画を見る"),
            null,
            Priority.LOW
        );

        System.out.println("作成: " + todo1);
        System.out.println("作成: " + todo2);
        System.out.println("作成: " + todo3);

        // 2. リポジトリから直接取得
        System.out.println("\n【2. リポジトリから直接取得】");
        System.out.println("件数: " + repository.count());
        System.out.println("ID=1: " + repository.findById(1).orElse(null));

        // 3. 完了して保存
        System.out.println("\n【3. 完了して保存】");
        service.complete(1);
        System.out.println("todo1を完了: " + service.findById(1));

        // 4. フィルタリング
        System.out.println("\n【4. 未完了タスク】");
        for (ToDo todo : service.findIncomplete()) {
            System.out.println("  " + todo);
        }

        System.out.println("\n【5. 完了済みタスク】");
        for (ToDo todo : service.findCompleted()) {
            System.out.println("  " + todo);
        }

        // 5. 削除
        System.out.println("\n【6. 完了済みタスクを削除】");
        service.delete(1);
        System.out.println("削除後の件数: " + repository.count());

        // 6. 最終状態
        System.out.println("\n【7. 最終状態】");
        for (ToDo todo : service.findAll()) {
            System.out.println("  " + todo);
        }

        System.out.println("\n========================================");
        System.out.println("Phase 3との違い:");
        System.out.println("- ToDoRepository インターフェースを導入");
        System.out.println("- InMemoryToDoRepository で実装");
        System.out.println("- ServiceはRepositoryの実装を知らない");
        System.out.println("- 将来DBに変えてもServiceは変更不要");
        System.out.println("========================================");
    }
}
