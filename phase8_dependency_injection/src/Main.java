/**
 * Phase 8: DI（依存性注入）- 実行クラス
 */
public class Main {
    public static void main(String[] args) {
        System.out.println("========================================");
        System.out.println("Phase 8: DI（依存性注入）");
        System.out.println("========================================\n");

        // ========== 1. 手動DI（DIコンテナなし） ==========
        System.out.println("【1. 手動DI（DIコンテナなし）】");
        System.out.println("依存オブジェクトを手動で作成・注入\n");

        ToDoRepository manualRepo = new InMemoryToDoRepository();
        NotificationService manualNotification = new ConsoleNotificationService();
        ToDoService manualService = new ToDoService(manualRepo, manualNotification);

        manualService.create(new TaskTitle("手動DIタスク"), DueDate.daysFromNow(3), Priority.HIGH);

        // ========== 2. DIコンテナを使用（開発環境） ==========
        System.out.println("\n【2. DIコンテナ使用（開発環境）】");
        System.out.println("ConsoleNotificationServiceが使われる\n");

        DIContainer devContainer = AppConfig.createDevelopmentContainer();
        devContainer.printBindings();

        ToDoService devService = devContainer.resolve(ToDoService.class);
        devService.create(new TaskTitle("開発環境タスク"), DueDate.daysFromNow(5), Priority.MEDIUM);

        // ========== 3. DIコンテナを使用（本番環境） ==========
        System.out.println("\n【3. DIコンテナ使用（本番環境）】");
        System.out.println("EmailNotificationServiceが使われる\n");

        DIContainer prodContainer = AppConfig.createProductionContainer();
        prodContainer.printBindings();

        ToDoService prodService = prodContainer.resolve(ToDoService.class);
        prodService.create(new TaskTitle("本番環境タスク"), DueDate.daysFromNow(7), Priority.LOW);

        // ========== 4. テスト用モック注入 ==========
        System.out.println("\n【4. テスト用モック注入】");
        System.out.println("MockNotificationServiceが使われる\n");

        MockNotificationService mockNotification = new MockNotificationService();
        DIContainer testContainer = AppConfig.createTestContainer(mockNotification);

        ToDoService testService = testContainer.resolve(ToDoService.class);
        testService.create(new TaskTitle("テストタスク1"), null, Priority.HIGH);
        testService.create(new TaskTitle("テストタスク2"), null, Priority.LOW);

        System.out.println("\n記録された通知:");
        for (String msg : mockNotification.getMessages()) {
            System.out.println("  - " + msg);
        }

        // ========== 5. DIの利点まとめ ==========
        System.out.println("\n========================================");
        System.out.println("DIの利点:");
        System.out.println("----------------------------------------");
        System.out.println("1. 疎結合: ToDoServiceは実装を知らない");
        System.out.println("   → NotificationServiceインターフェースにのみ依存");
        System.out.println("");
        System.out.println("2. テスト容易性: モックを簡単に注入");
        System.out.println("   → 実際のメール送信なしでテスト可能");
        System.out.println("");
        System.out.println("3. 設定の分離: 環境ごとに設定を変更");
        System.out.println("   → 開発: Console, 本番: Email");
        System.out.println("");
        System.out.println("4. 単一責任: 生成と使用の分離");
        System.out.println("   → ToDoServiceは「使う」だけ、「作る」のはコンテナ");
        System.out.println("========================================");

        // ========== 6. Springへの橋渡し ==========
        System.out.println("\n【Springでは...】");
        System.out.println("----------------------------------------");
        System.out.println("// 手動DIコンテナの代わりに@Autowiredを使用");
        System.out.println("");
        System.out.println("@Service");
        System.out.println("public class ToDoService {");
        System.out.println("    @Autowired");
        System.out.println("    private ToDoRepository repository;");
        System.out.println("");
        System.out.println("    @Autowired");
        System.out.println("    private NotificationService notification;");
        System.out.println("}");
        System.out.println("");
        System.out.println("// 実装の切り替えは @Profile で");
        System.out.println("@Profile(\"production\")");
        System.out.println("@Service");
        System.out.println("public class EmailNotificationService {...}");
        System.out.println("");
        System.out.println("@Profile(\"development\")");
        System.out.println("@Service");
        System.out.println("public class ConsoleNotificationService {...}");
        System.out.println("========================================");
    }
}
