/**
 * Phase 7: ドメインサービス - 実行クラス
 */
public class Main {
    public static void main(String[] args) {
        System.out.println("========================================");
        System.out.println("Phase 7: ドメインサービス");
        System.out.println("========================================\n");

        // リポジトリ
        ToDoRepository todoRepo = new InMemoryToDoRepository();
        UserRepository userRepo = new InMemoryUserRepository();

        // ドメインサービス
        TaskAssignmentService assignmentService = new TaskAssignmentService(todoRepo, userRepo);
        TaskDuplicationCheckService duplicationService = new TaskDuplicationCheckService(todoRepo);

        // アプリケーションサービス
        ToDoService todoService = new ToDoService(todoRepo, duplicationService);

        // 1. ユーザーを作成
        System.out.println("【1. ユーザー作成】");
        User alice = new User(new UserId(userRepo.nextId()), "Alice", 3);  // 最大3タスク
        User bob = new User(new UserId(userRepo.nextId()), "Bob", 2);      // 最大2タスク
        userRepo.save(alice);
        userRepo.save(bob);
        System.out.println("  " + alice);
        System.out.println("  " + bob);

        // 2. タスクを作成
        System.out.println("\n【2. タスク作成】");
        ToDo task1 = todoService.create(new TaskTitle("設計書作成"), DueDate.daysFromNow(3), Priority.HIGH);
        ToDo task2 = todoService.create(new TaskTitle("コードレビュー"), DueDate.daysFromNow(1), Priority.MEDIUM);
        ToDo task3 = todoService.create(new TaskTitle("テスト作成"), DueDate.daysFromNow(5), Priority.LOW);
        ToDo task4 = todoService.create(new TaskTitle("ドキュメント更新"), DueDate.daysFromNow(7), Priority.LOW);
        System.out.println("4件のタスクを作成");

        // 3. 重複チェック（ドメインサービス）
        System.out.println("\n【3. 重複チェック（ドメインサービス）】");
        try {
            todoService.create(new TaskTitle("設計書作成"), DueDate.daysFromNow(3), Priority.HIGH);
        } catch (IllegalStateException e) {
            System.out.println("✓ " + e.getMessage());
        }

        // 4. タスクをアサイン（ドメインサービス）
        System.out.println("\n【4. タスクアサイン（ドメインサービス）】");
        assignmentService.assign(task1.getId(), alice.getId());
        System.out.println("task1 → Alice: " + todoService.findById(task1.getId()));

        assignmentService.assign(task2.getId(), alice.getId());
        System.out.println("task2 → Alice: " + todoService.findById(task2.getId()));

        assignmentService.assign(task3.getId(), bob.getId());
        System.out.println("task3 → Bob: " + todoService.findById(task3.getId()));

        // 5. 最大タスク数チェック
        System.out.println("\n【5. 最大タスク数チェック】");
        assignmentService.assign(task4.getId(), bob.getId());  // Bobの2件目
        try {
            // Bobの3件目 → エラー（最大2件）
            ToDo task5 = new ToDo(todoRepo.nextId(), new TaskTitle("追加タスク"), null, Priority.LOW);
            todoRepo.save(task5);
            assignmentService.assign(task5.getId(), bob.getId());
        } catch (IllegalStateException e) {
            System.out.println("✓ " + e.getMessage());
        }

        // 6. タスクの委譲
        System.out.println("\n【6. タスクの委譲（Bob → Alice）】");
        System.out.println("委譲前:");
        System.out.println("  task3: " + todoService.findById(task3.getId()));
        assignmentService.transfer(task3.getId(), bob.getId(), alice.getId());
        System.out.println("委譲後:");
        System.out.println("  task3: " + todoService.findById(task3.getId()));

        // 7. 最終状態
        System.out.println("\n【7. 最終状態】");
        System.out.println("Aliceのタスク: " + todoRepo.countByAssignee(alice.getId()) + "件");
        for (ToDo todo : todoRepo.findByAssignee(alice.getId())) {
            System.out.println("  " + todo);
        }
        System.out.println("Bobのタスク: " + todoRepo.countByAssignee(bob.getId()) + "件");
        for (ToDo todo : todoRepo.findByAssignee(bob.getId())) {
            System.out.println("  " + todo);
        }

        System.out.println("\n========================================");
        System.out.println("ドメインサービスのポイント:");
        System.out.println("- 複数エンティティにまたがるロジック");
        System.out.println("- エンティティに持たせると不自然なロジック");
        System.out.println("- TaskAssignmentService: アサインルール");
        System.out.println("- TaskDuplicationCheckService: 重複チェック");
        System.out.println("- 状態を持たない（ステートレス）");
        System.out.println("========================================");
    }
}
