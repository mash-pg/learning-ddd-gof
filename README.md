# DDDとGoFデザインパターン 学習プロジェクト

このプロジェクトは、**ToDoアプリ**を段階的に改善しながら、ドメイン駆動設計（DDD）とGoFデザインパターンを学ぶためのものです。

## なぜToDoアプリで学ぶのか？

- **シンプル**：誰でも知っているアプリなので、ビジネスロジックの理解が簡単
- **失敗OK**：本番コードを壊す心配がない
- **比較できる**：各Phaseで「改善前/後」を自分の目で確認できる

## 学習の流れ（8つのPhase）

各Phaseは独立したプロジェクトです。前のPhaseと比較しながら進めてください。

### Phase 1: 貧血ドメインモデル
**フォルダ**: `phase1-anemic-model/`

**何を学ぶか**：
- 貧血ドメインモデルとは何か
- getter/setterだけのクラスの問題点

**実装内容**：
- ToDoクラス（getter/setterのみ）
- ToDoService（すべてのビジネスロジックがここにある）

**問題点**：
- ビジネスルールが散らばっている
- データクラスになっている

---

### Phase 2: リッチドメインモデル
**フォルダ**: `phase2-rich-model/`

**何を学ぶか**：
- リッチドメインモデルとは何か
- ビジネスロジックをエンティティに持たせる方法

**実装内容**：
- ToDoクラスに `complete()`, `reopen()`, `canDelete()` などのメソッドを追加
- ToDoServiceからビジネスロジックを移動

**改善点**：
- ビジネスルールがToDoクラス内に集約
- 「このタスクは完了できるか？」がコードから明確

---

### Phase 3: 値オブジェクト
**フォルダ**: `phase3-value-objects/`

**何を学ぶか**：
- 値オブジェクト（Value Object）とは何か
- プリミティブ型の問題点（String, int の乱用）

**実装内容**：
- `TaskTitle`（タスク名）
- `DueDate`（期限日）
- `Priority`（優先度）

**改善点**：
- バリデーションロジックが値オブジェクト内に
- 型安全性の向上（間違った値を代入できない）

---

### Phase 4: Repositoryパターン
**フォルダ**: `phase4-repository/`

**何を学ぶか**：
- Repositoryパターンとは何か
- データアクセスの抽象化

**実装内容**：
- `ToDoRepository` インターフェース
- `InMemoryToDoRepository` 実装クラス（メモリ内保存）
- 将来的にDB実装に切り替え可能

**改善点**：
- ドメインロジックからデータアクセスを分離
- テストが簡単になる

---

### Phase 5: Strategyパターン
**フォルダ**: `phase5-strategy/`

**何を学ぶか**：
- Strategyパターンとは何か
- アルゴリズムの切り替えを柔軟にする方法

**実装内容**：
- `TaskSortStrategy` インターフェース
- `PrioritySortStrategy`（優先度順）
- `DueDateSortStrategy`（期限日順）

**改善点**：
- ソートロジックを簡単に切り替え可能
- 新しいソート方法を追加しやすい

---

### Phase 6: Factoryパターン
**フォルダ**: `phase6-factory/`

**何を学ぶか**：
- Factoryパターンとは何か
- オブジェクト生成ロジックの集約

**実装内容**：
- `ToDoFactory`
- 複雑な生成ロジックを隠蔽
- デフォルト値の設定など

**改善点**：
- オブジェクト生成が一箇所に集約
- 生成ルールの変更が簡単

---

### Phase 7: ドメインサービス
**フォルダ**: `phase7_domain_service/`

**何を学ぶか**：
- ドメインサービスとは何か
- 複数エンティティにまたがるロジックの扱い方

**実装内容**：
- `TaskAssignmentService`（タスク割り当てサービス）
- `TaskDuplicationCheckService`（重複チェックサービス）
- 複数のToDoにまたがる整合性チェック

**改善点**：
- 複雑なビジネスルールの置き場所が明確
- エンティティに無理やり詰め込まない

---

### Phase 8: DI（依存性注入）
**フォルダ**: `phase8_dependency_injection/`

**何を学ぶか**：
- 依存性注入（Dependency Injection）とは何か
- DIコンテナの仕組み
- Spring Frameworkへの準備

**実装内容**：
- `DIContainer`（自作DIコンテナ）
- `AppConfig`（環境別の設定クラス）
- `NotificationService`（通知サービスインターフェース）
- `ConsoleNotificationService`（開発用）
- `EmailNotificationService`（本番用）
- `MockNotificationService`（テスト用）

**改善点**：
- 依存オブジェクトを外部から注入
- 環境ごとに実装を切り替え可能
- テストが容易になる

---

## フェーズ一覧

| Phase | テーマ | 学習内容 | 分類 |
|-------|--------|----------|------|
| 1 | 貧血ドメインモデル | getter/setterだけのアンチパターン | DDD |
| 2 | リッチドメインモデル | ビジネスロジックをエンティティに持たせる | DDD |
| 3 | 値オブジェクト | プリミティブ型を意味のある型に置き換える | DDD |
| 4 | Repositoryパターン | データアクセスの抽象化 | DDD |
| 5 | Strategyパターン | アルゴリズムの切り替えを柔軟に | GoF |
| 6 | Factoryパターン | オブジェクト生成ロジックの集約 | GoF |
| 7 | ドメインサービス | 複数エンティティにまたがるロジック | DDD |
| 8 | DI（依存性注入） | 依存オブジェクトを外部から注入 | GoF/Spring |

---

## 学習の進め方

1. **Phase 1から順番に**：必ず順番通りに進めてください
2. **コードを読む**：各Phaseのコードをじっくり読む
3. **比較する**：前のPhaseと何が違うか確認する
4. **自分で書く**：コピペせず、自分の手で書く
5. **実験する**：変更してみて、何が起こるか試す

## 必要な知識

- Java基礎（クラス、インターフェース、継承）
- それだけ！デザインパターンの知識は不要です

---

## 開発環境のセットアップ

### Eclipse を使う場合（推奨）

**SETUP-ECLIPSE.md** を参照してください。

1. Eclipseを起動
2. **File** → **Open Projects from File System...**
3. `C:\dev\learning-ddd-gof\phase1-anemic-model` を選択
4. プロジェクトのエンコーディングを **UTF-8** に設定（重要）
5. Main.javaを右クリック → **Run As** → **Java Application**

詳細は **SETUP-ECLIPSE.md** を参照。

### VSCode を使う場合

**SETUP.md** を参照してください。

---

**次のステップ**：`phase1-anemic-model/` に移動して、最初のToDoアプリを作りましょう！
