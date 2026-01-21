/**
 * Phase 3: 値オブジェクト - 実行クラス
 */
public class Main {
    public static void main(String[] args) {
        System.out.println("========================================");
        System.out.println("Phase 3: 値オブジェクト");
        System.out.println("========================================\n");

        ToDoService service = new ToDoService();

        // 1. 値オブジェクトを使ってToDo作成
        System.out.println("【1. 値オブジェクトでToDo作成】");

        ToDo todo1 = service.create(
            new TaskTitle("Java勉強"),
            DueDate.daysFromNow(3),
            Priority.HIGH
        );
        System.out.println("作成: " + todo1);

        ToDo todo2 = service.create(
            new TaskTitle("買い物"),
            DueDate.daysFromNow(1),
            Priority.MEDIUM
        );
        System.out.println("作成: " + todo2);

        ToDo todo3 = service.create(
            new TaskTitle("映画を見る"),
            null,  // 期限なし
            Priority.LOW
        );
        System.out.println("作成: " + todo3);

        // 2. 値オブジェクトのバリデーション
        System.out.println("\n【2. 値オブジェクトのバリデーション】");

        // 空タイトル
        try {
            new TaskTitle("");
        } catch (IllegalArgumentException e) {
            System.out.println("✓ TaskTitle: " + e.getMessage());
        }

        // 長すぎるタイトル
        try {
            new TaskTitle("あ".repeat(51));
        } catch (IllegalArgumentException e) {
            System.out.println("✓ TaskTitle: " + e.getMessage());
        }

        // 過去の日付
        try {
            new DueDate(java.time.LocalDate.now().minusDays(1));
        } catch (IllegalArgumentException e) {
            System.out.println("✓ DueDate: " + e.getMessage());
        }

        // 3. Priority（列挙型）の安全性
        System.out.println("\n【3. Priority の型安全性】");
        System.out.println("HIGH > MEDIUM ? " + Priority.HIGH.isHigherThan(Priority.MEDIUM));
        System.out.println("LOW > HIGH ? " + Priority.LOW.isHigherThan(Priority.HIGH));

        // 4. 値オブジェクトの等価性
        System.out.println("\n【4. 値オブジェクトの等価性】");
        TaskTitle title1 = new TaskTitle("テスト");
        TaskTitle title2 = new TaskTitle("テスト");
        System.out.println("同じ値のTaskTitleは等しい: " + title1.equals(title2));

        // 5. 高優先度タスクの検索
        System.out.println("\n【5. 高優先度タスク】");
        for (ToDo todo : service.findHighPriority()) {
            System.out.println("  " + todo);
        }

        // 6. 最終状態
        System.out.println("\n【6. 全タスク一覧】");
        for (ToDo todo : service.findAll()) {
            System.out.println("  " + todo);
        }

        System.out.println("\n========================================");
        System.out.println("Phase 2との違い:");
        System.out.println("- String → TaskTitle（バリデーション内蔵）");
        System.out.println("- LocalDate → DueDate（期限ロジック内蔵）");
        System.out.println("- int → Priority（型安全な列挙型）");
        System.out.println("- 「間違った値」が型レベルで防げる");
        System.out.println("========================================");
    }
}
