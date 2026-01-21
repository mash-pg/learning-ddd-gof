/**
 * Phase 8: アプリケーション設定クラス
 *
 * 【役割】
 * - DIコンテナにバインディングを登録
 * - Springの @Configuration クラスに相当
 *
 * 【Springでは】
 * - @Bean アノテーションで定義
 * - @Autowired で自動注入
 */
public class AppConfig {

    /**
     * 本番環境用の設定
     */
    public static DIContainer createProductionContainer() {
        DIContainer container = new DIContainer();

        // リポジトリ（シングルトン）
        container.bindSingleton(ToDoRepository.class,
            () -> new InMemoryToDoRepository()
        );

        // 通知サービス（本番はメール）
        container.bindSingleton(NotificationService.class,
            () -> new EmailNotificationService("admin@example.com")
        );

        // ToDoService（依存を自動解決）
        container.bindSingleton(ToDoService.class,
            () -> new ToDoService(
                container.resolve(ToDoRepository.class),
                container.resolve(NotificationService.class)
            )
        );

        return container;
    }

    /**
     * 開発環境用の設定
     */
    public static DIContainer createDevelopmentContainer() {
        DIContainer container = new DIContainer();

        // リポジトリ（シングルトン）
        container.bindSingleton(ToDoRepository.class,
            () -> new InMemoryToDoRepository()
        );

        // 通知サービス（開発はコンソール）
        container.bindSingleton(NotificationService.class,
            () -> new ConsoleNotificationService()
        );

        // ToDoService
        container.bindSingleton(ToDoService.class,
            () -> new ToDoService(
                container.resolve(ToDoRepository.class),
                container.resolve(NotificationService.class)
            )
        );

        return container;
    }

    /**
     * テスト用の設定（モック使用）
     */
    public static DIContainer createTestContainer(NotificationService mockNotification) {
        DIContainer container = new DIContainer();

        container.bindSingleton(ToDoRepository.class,
            () -> new InMemoryToDoRepository()
        );

        // モックを注入
        container.bindSingleton(NotificationService.class,
            () -> mockNotification
        );

        container.bindSingleton(ToDoService.class,
            () -> new ToDoService(
                container.resolve(ToDoRepository.class),
                container.resolve(NotificationService.class)
            )
        );

        return container;
    }
}
