/**
 * Phase 5: ストラテジーパターン - 実行クラス
 */
public class Main {
    public static void main(String[] args) {
        System.out.println("========================================");
        System.out.println("Phase 5: ストラテジーパターン（GoF）");
        System.out.println("========================================\n");

        ToDoRepository repository = new InMemoryToDoRepository();
        ToDoService service = new ToDoService(repository);

        // 1. テストデータを作成
        System.out.println("【1. テストデータ作成】");
        service.create(new TaskTitle("C言語勉強"), DueDate.daysFromNow(5), Priority.MEDIUM);
        service.create(new TaskTitle("A買い物"), DueDate.daysFromNow(1), Priority.LOW);
        service.create(new TaskTitle("B運動"), DueDate.daysFromNow(3), Priority.HIGH);
        service.create(new TaskTitle("D映画"), null, Priority.LOW);
        service.complete(1);  // C言語勉強を完了

        System.out.println("4件のToDoを作成（1件は完了済み）\n");

        // 2. 優先度順（デフォルト）
        System.out.println("【2. 優先度順ソート】" + service.getSortStrategy().getDescription());
        printTodos(service.findAllSorted());

        // 3. 期限日順に変更
        System.out.println("\n【3. 期限日順ソート】");
        service.setSortStrategy(new DueDateSortStrategy());
        System.out.println(service.getSortStrategy().getDescription());
        printTodos(service.findAllSorted());

        // 4. タイトル順に変更
        System.out.println("\n【4. タイトル順ソート】");
        service.setSortStrategy(new TitleSortStrategy());
        System.out.println(service.getSortStrategy().getDescription());
        printTodos(service.findAllSorted());

        // 5. 完了状態順に変更
        System.out.println("\n【5. 完了状態順ソート】");
        service.setSortStrategy(new CompletionStatusSortStrategy());
        System.out.println(service.getSortStrategy().getDescription());
        printTodos(service.findAllSorted());

        // 6. 一時的に別の戦略を使用
        System.out.println("\n【6. 一時的に優先度順を使用（現在の戦略は変更しない）】");
        printTodos(service.findAllSortedBy(new PrioritySortStrategy()));
        System.out.println("現在の戦略: " + service.getSortStrategy().getDescription());

        System.out.println("\n========================================");
        System.out.println("Strategyパターンのポイント:");
        System.out.println("- ソートアルゴリズムをクラスとして分離");
        System.out.println("- 実行時に戦略を切り替え可能");
        System.out.println("- 新しいソート方法の追加が簡単");
        System.out.println("- if-elseの分岐を避けられる");
        System.out.println("========================================");
    }

    private static void printTodos(java.util.List<ToDo> todos) {
        for (ToDo todo : todos) {
            System.out.println("  " + todo);
        }
    }
}
