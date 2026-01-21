# Phase 8: DI（依存性注入 / Dependency Injection）

## Spring への準備

このフェーズは **Spring Framework** を学ぶ前の最重要ステップです。

---

## 依存性注入（DI）とは？

**「依存オブジェクトを外部から注入する」設計パターン**

```
【Before: DIなし】
┌─────────────┐
│ ToDoService │
├─────────────┤
│ repository = new InMemoryToDoRepository() │  ← 自分で作る
│ notification = new EmailService()         │  ← 自分で作る
└─────────────┘
   問題: 実装に依存、テストしにくい

【After: DIあり】
┌─────────────┐     ┌──────────────┐
│ ToDoService │←────│ DIコンテナ    │
├─────────────┤     │ （注入する）   │
│ repository  │     └──────────────┘
│ notification│
└─────────────┘
   利点: インターフェースに依存、テスト容易
```

---

## DIの種類

### 1. コンストラクタインジェクション（推奨）

```java
public class ToDoService {
    private final ToDoRepository repository;
    private final NotificationService notification;

    // コンストラクタで受け取る
    public ToDoService(ToDoRepository repository,
                       NotificationService notification) {
        this.repository = repository;
        this.notification = notification;
    }
}
```

### 2. セッターインジェクション

```java
public class ToDoService {
    private ToDoRepository repository;

    // Setterで受け取る
    public void setRepository(ToDoRepository repository) {
        this.repository = repository;
    }
}
```

### 3. フィールドインジェクション（Spring専用）

```java
public class ToDoService {
    @Autowired  // Springが自動注入
    private ToDoRepository repository;
}
```

---

## DIコンテナ

**オブジェクトの生成と依存関係の解決を自動化**

```java
// 手動の場合（面倒）
ToDoRepository repo = new InMemoryToDoRepository();
NotificationService notif = new EmailNotificationService("admin@example.com");
ToDoService service = new ToDoService(repo, notif);

// DIコンテナを使う場合（自動）
DIContainer container = AppConfig.createProductionContainer();
ToDoService service = container.resolve(ToDoService.class);
// 依存関係は自動で解決される
```

---

## 環境ごとの設定切り替え

```java
// 開発環境: コンソール出力
DIContainer devContainer = AppConfig.createDevelopmentContainer();

// 本番環境: メール送信
DIContainer prodContainer = AppConfig.createProductionContainer();

// テスト環境: モック
DIContainer testContainer = AppConfig.createTestContainer(mockService);
```

---

## なぜDIが重要か？

### 1. 疎結合（Loose Coupling）

```java
// Bad: 実装に依存
private NotificationService notification = new EmailService();

// Good: インターフェースに依存
private NotificationService notification;  // 実装は外から注入
```

### 2. テスト容易性

```java
// モックを注入してテスト
MockNotificationService mock = new MockNotificationService();
ToDoService service = new ToDoService(repo, mock);

service.create(new TaskTitle("テスト"), ...);

// 通知が呼ばれたことを確認
assertTrue(mock.hasMessage("タスク「テスト」が作成されました"));
```

### 3. 設定の外部化

```java
// 環境変数や設定ファイルで実装を切り替え
@Profile("production")
public class EmailNotificationService implements NotificationService { }

@Profile("development")
public class ConsoleNotificationService implements NotificationService { }
```

---

## Springとの対応

| このプロジェクト | Spring |
|----------------|--------|
| `DIContainer` | `ApplicationContext` |
| `AppConfig.create...()` | `@Configuration` + `@Bean` |
| `container.resolve()` | `@Autowired` |
| `bindSingleton()` | `@Scope("singleton")` |
| `bind()` | `@Scope("prototype")` |

---

## ファイル構成

```
phase8_dependency_injection/
├── src/
│   ├── TaskTitle.java
│   ├── DueDate.java
│   ├── Priority.java
│   ├── ToDo.java
│   ├── ToDoRepository.java
│   ├── InMemoryToDoRepository.java
│   ├── NotificationService.java          ← インターフェース
│   ├── ConsoleNotificationService.java   ← 開発用実装
│   ├── EmailNotificationService.java     ← 本番用実装
│   ├── MockNotificationService.java      ← テスト用モック
│   ├── ToDoService.java                  ← DIで依存を受け取る
│   ├── DIContainer.java                  ← 自作DIコンテナ
│   ├── AppConfig.java                    ← 設定クラス
│   └── Main.java
└── README.md
```

---

## 実行方法

1. `Main.java` を右クリック
2. **Run As** → **Java Application**

---

## 次のステップ：Spring / Spring Boot

Phase 8まで完了したら、Spring Frameworkを学ぶ準備が整いました！

### Springで学ぶこと

1. **Spring Core**: @Autowired, @Component, @Service
2. **Spring MVC**: REST API, Controller
3. **Spring Data JPA**: データベースアクセス
4. **Spring Boot**: 自動設定、スターター

### このプロジェクトとの対応

```java
// Phase 8 (手動DI)
DIContainer container = AppConfig.createProductionContainer();
ToDoService service = container.resolve(ToDoService.class);

// Spring Boot (自動DI)
@SpringBootApplication
public class Application {
    public static void main(String[] args) {
        SpringApplication.run(Application.class, args);
    }
}

@RestController
public class ToDoController {
    @Autowired  // 自動で注入される！
    private ToDoService service;
}
```

---

## おめでとうございます！

Phase 1〜8 を完了しました！

学んだこと:
- ✅ 貧血ドメインモデル vs リッチドメインモデル
- ✅ 値オブジェクト
- ✅ リポジトリパターン
- ✅ ストラテジーパターン（GoF）
- ✅ ファクトリーパターン（GoF）
- ✅ ドメインサービス（DDD）
- ✅ 依存性注入（DI）

**Spring/Spring Boot に進む準備が整いました！**
