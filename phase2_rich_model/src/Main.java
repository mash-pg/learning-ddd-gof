import java.time.LocalDate;

/**
 * Phase 2: リッチドメインモデル - 実行クラス
 */
public class Main {
    public static void main(String[] args) {
        System.out.println("========================================");
        System.out.println("Phase 2: リッチドメインモデル");
        System.out.println("========================================\n");

        ToDoService service = new ToDoService();

        // 1. ToDoを作成
        System.out.println("【1. ToDoを作成】");
        ToDo todo1 = service.create("Java勉強");
        ToDo todo2 = service.create("買い物");
        ToDo todo3 = service.create("運動");

        System.out.println("作成: " + todo1);
        System.out.println("作成: " + todo2);
        System.out.println("作成: " + todo3);

        // 2. 不正な状態を作ろうとする（Phase 1との違い）
        System.out.println("\n【2. 不正な状態を作ろうとする】");

        // 空のタイトルで作成しようとする
        try {
            service.create("");
        } catch (IllegalArgumentException e) {
            System.out.println("✓ 空タイトルはエラー: " + e.getMessage());
        }

        // nullで作成しようとする
        try {
            service.create(null);
        } catch (IllegalArgumentException e) {
            System.out.println("✓ nullタイトルはエラー: " + e.getMessage());
        }

        // 3. タスクを完了
        System.out.println("\n【3. タスクを完了】");
        service.complete(1);
        System.out.println("todo1を完了: " + service.findById(1));

        // 既に完了したタスクを完了しようとする
        try {
            service.complete(1);
        } catch (IllegalStateException e) {
            System.out.println("✓ 二重完了はエラー: " + e.getMessage());
        }

        // 4. 完了済みタスクのタイトル変更を試みる
        System.out.println("\n【4. 完了済みタスクのタイトル変更】");
        try {
            service.changeTitle(1, "新しいタイトル");
        } catch (IllegalStateException e) {
            System.out.println("✓ 完了済みの変更はエラー: " + e.getMessage());
        }

        // 未完了タスクのタイトルは変更可能
        service.changeTitle(2, "スーパーで買い物");
        //デバック用
//        service.changeTitle(2, "<terminated, exit value: 0>C:\\Users\\user\\Documents\\eclipse\\plugins\\org.eclipse.justj.openjdk.hotspot.jre.full.win32.x86_64_21.0.6.v20250130-0529\\jre\\bin\\javaw.exe (2026/01/21 7:22:15) [pid: 26160]	\r\n"
//        		+ "<terminated, exit value: 0>C:\\Users\\user\\Documents\\eclipse\\plugins\\org.eclipse.justj.openjdk.hotspot.jre.full.win32.x86_64_21.0.6.v20250130-0529\\jre\\bin\\javaw.exe (2026/01/21 7:22:15) [pid: 26160]	\r\n"
//        		+ "<terminated, exit value: 0>C:\\Users\\user\\Documents\\eclipse\\plugins\\org.eclipse.justj.openjdk.hotspot.jre.full.win32.x86_64_21.0.6.v20250130-0529\\jre\\bin\\javaw.exe (2026/01/21 7:22:15) [pid: 26160]	\r\n"
//        		+ "");
        System.out.println("todo2のタイトル変更成功: " + service.findById(2));

        // 5. 削除ルール
        System.out.println("\n【5. 削除ルール】");

        // 未完了タスクは削除不可
        try {
            service.delete(2);
        } catch (IllegalStateException e) {
            System.out.println("✓ 未完了の削除はエラー: " + e.getMessage());
        }

        // 完了済みタスクは削除可能
        service.delete(1);
        System.out.println("✓ 完了済みtodo1を削除成功");

        // 6. 最終状態
        System.out.println("\n【6. 最終状態】");
        for (ToDo todo : service.findAll()) {
            System.out.println("  " + todo);
        }

        System.out.println("\n========================================");
        System.out.println("Phase 1との違い:");
        System.out.println("- setterがない → 不正な状態を作れない");
        System.out.println("- ビジネスロジックがToDoクラス内にある");
        System.out.println("- バリデーションが一箇所に集約されている");
        System.out.println("========================================");
        
        System.out.println("========================================");
        System.out.println("演習問題の問題２");
        ToDo todo4 =  new ToDo(1,"レポート提出", LocalDate.of(2025, 1, 15));
        System.out.println(todo4.isOverdue());
        
        todo4.complete();
        System.out.println(todo4.isOverdue());
    }
}
