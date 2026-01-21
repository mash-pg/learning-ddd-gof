/**
 * Phase 1: 貧血ドメインモデルのデモ
 *
 * このクラスを実行して、貧血ドメインモデルの問題点を体感してください。
 */
public class Main {
    public static void main(String[] args) {
        System.out.println("========================================");
        System.out.println("Phase 1: 貧血ドメインモデル");
        System.out.println("========================================\n");

        ToDoService service = new ToDoService();

        // 1. ToDoを作成
        System.out.println("【1. ToDoを作成】");
        ToDo todo1 = service.createToDo("Java勉強", "デザインパターンを学ぶ");
        ToDo todo2 = service.createToDo("買い物", "牛乳とパンを買う");
        ToDo todo3 = service.createToDo("運動", "30分ジョギング");
        System.out.println();

        // 2. ToDoを完了にする
        System.out.println("【2. ToDoを完了にする】");
        service.completeToDo(todo1);
        service.completeToDo(todo2);
        System.out.println();

        // 3. 一覧表示
        System.out.println("【3. ToDo一覧】");
        for (ToDo todo : service.getAllToDos()) {
            System.out.println("  " + todo);
        }
        System.out.println();

        // 4. 統計情報
        System.out.println("【4. 統計情報】");
        System.out.println("  未完了タスク数: " + service.getIncompleteCount());
        System.out.printf("  完了率: %.1f%%\n", service.getCompletionRate());
        System.out.println();

        // 5. 再開
        System.out.println("【5. ToDoを再開】");
        service.reopenToDo(todo1);
        System.out.println();

        // ========================================
        // ここからが問題点のデモ！
        // ========================================
        System.out.println("========================================");
        System.out.println("【貧血ドメインモデルの問題点】");
        System.out.println("========================================\n");

        // 問題1：ビジネスルールを無視して直接変更できてしまう
        System.out.println("【問題1】Serviceを経由せずに直接変更できてしまう");
        System.out.println("  → todo3.setCompleted(true) を実行...");
        todo3.setCompleted(true);  // Serviceを経由していない！
        System.out.println("  → 完了日時が設定されていない！");
        System.out.println("  → completedAt = " + todo3.getCompletedAt());
        System.out.println();

        // 問題2：バリデーションを無視できてしまう
        System.out.println("【問題2】バリデーションを無視できてしまう");
        System.out.println("  → todo3.setTitle(\"\") を実行...");
        todo3.setTitle("");  // 空文字を設定できてしまう！
        System.out.println("  → 空文字のタスクができてしまった！");
        System.out.println("  → " + todo3);
        System.out.println();

        // 問題3：ビジネスロジックがToDoクラスから分からない
        System.out.println("【問題3】ビジネスロジックがToDoクラスから分からない");
        System.out.println("  → 「削除できるか？」を知るにはServiceを見る必要がある");
        System.out.println("  → service.canDelete(todo2) = " + service.canDelete(todo2));
        System.out.println("  → ToDoクラス自体には何も書かれていない");
        System.out.println();

        System.out.println("========================================");
        System.out.println("次のPhaseへ！");
        System.out.println("========================================");
        System.out.println("Phase 2では、これらの問題を解決します。");
        System.out.println("ビジネスロジックをToDoクラス内に移動して、");
        System.out.println("リッチドメインモデルに改善します。");
        
        System.out.println("===============");
        ToDo todo = new ToDo();
        todo.setTitle("");
        todo.setCompleted(true);
        System.out.println(todo.getTitle());
        System.out.println("===============");
        
        
    }
}
