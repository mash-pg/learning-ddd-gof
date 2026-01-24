/**
 * Phase 3: 値オブジェクトを使ったエンティティ
 *
 * ============================================================
 * 【Phase 2 → Phase 3 の変化】
 * ============================================================
 *
 * ■ Phase 2（プリミティブ型）
 *
 *   public class ToDo {
 *       private String title;       // どんな文字列でも入る
 *       private LocalDate dueDate;  // 過去の日付も入る
 *       private int priority;       // 999とかも入る
 *   }
 *
 * ■ Phase 3（値オブジェクト）
 *
 *   public class ToDo {
 *       private TaskTitle title;    // 有効なタイトルのみ
 *       private DueDate dueDate;    // 有効な期限のみ
 *       private Priority priority;  // HIGH/MEDIUM/LOWのみ
 *   }
 *
 * ============================================================
 * 【値オブジェクトを使う3つのメリット】
 * ============================================================
 *
 * 1. 型安全性（コンパイル時チェック）
 *
 *   ❌ Stringの場合（危険）
 *   void createTask(String title, String description, String category) { }
 *   createTask("説明文", "タイトル", "カテゴリ");  // 順番間違えてもOK
 *
 *   ✅ 値オブジェクトの場合（安全）
 *   void createTask(TaskTitle title, Description desc, Category cat) { }
 *   createTask(new Description("..."), new TaskTitle("..."), ...);  // コンパイルエラー！
 *
 * 2. バリデーションの集約（DRY原則）
 *
 *   ❌ Phase 2（重複あり）
 *   // コンストラクタ
 *   if (title == null || title.isEmpty()) { throw ... }
 *   if (title.length() > 50) { throw ... }
 *
 *   // changeTitle
 *   if (newTitle == null || newTitle.isEmpty()) { throw ... }  // 同じチェック！
 *   if (newTitle.length() > 50) { throw ... }                  // 同じチェック！
 *
 *   ✅ Phase 3（値オブジェクトに集約）
 *   // TaskTitleが1箇所でバリデーション
 *   // ToDoはnullチェックだけでOK
 *
 * 3. ロジックの集約
 *
 *   ❌ LocalDateの場合（使う側でロジック）
 *   if (dueDate.isBefore(LocalDate.now())) { ... }  // 期限切れ判定
 *
 *   ✅ DueDateの場合（ロジック内蔵）
 *   if (dueDate.isOverdue()) { ... }  // 聞くだけ
 *
 * ============================================================
 * 【エンティティ + 値オブジェクト の関係】
 * ============================================================
 *
 * ┌─────────────────────────────────────────────────────────┐
 * │  ToDo（エンティティ）                                    │
 * │  - IDで識別される                                        │
 * │  - 状態が変わる（完了/未完了など）                        │
 * │                                                         │
 * │   ┌───────────────────────────────────────────────┐    │
 * │   │  値オブジェクト群（交換可能な部品）              │    │
 * │   │                                                 │    │
 * │   │  TaskTitle   DueDate   Priority                │    │
 * │   │  "買い物"    1/15      HIGH                    │    │
 * │   │                                                 │    │
 * │   │  ↓ 変更時は「交換」                            │    │
 * │   │                                                 │    │
 * │   │  TaskTitle   DueDate   Priority                │    │
 * │   │  "牛乳買う"  1/20      MEDIUM                  │    │
 * │   └───────────────────────────────────────────────┘    │
 * └─────────────────────────────────────────────────────────┘
 *
 * → 値オブジェクトは「交換」される
 * → エンティティは同じIDのまま状態が変化
 *
 * ============================================================
 */
public class ToDo {

    // ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
    // 【フィールド】
    // ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━

    // ID: エンティティの識別子（final = 不変）
    private final int id;

    // 以下は値オブジェクト
    // Phase 2: String title       → Phase 3: TaskTitle title
    // Phase 2: LocalDate dueDate  → Phase 3: DueDate dueDate
    // Phase 2: int priority       → Phase 3: Priority priority
    private TaskTitle title;
    private DueDate dueDate;
    private Priority priority;

    // 状態フラグ
    private boolean completed;

    // ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
    // 【コンストラクタ】
    // ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━

    /**
     * コンストラクタ
     *
     * 【Phase 2との違い】
     *
     * Phase 2:
     *   public ToDo(int id, String title, LocalDate dueDate) {
     *       if (title == null || title.isEmpty()) { throw ... }
     *       if (title.length() > 50) { throw ... }
     *       // ↑ タイトルのバリデーションをここで全部やる
     *   }
     *
     * Phase 3:
     *   public ToDo(int id, TaskTitle title, DueDate dueDate, Priority priority) {
     *       if (title == null) { throw ... }
     *       // ↑ nullチェックだけでOK！
     *       // TaskTitleが存在する時点で「有効なタイトル」が保証されている
     *   }
     *
     * → バリデーションが値オブジェクトに移動した
     * → エンティティのコンストラクタがシンプルに
     */
    public ToDo(int id, TaskTitle title, DueDate dueDate, Priority priority) {
        // 値オブジェクトのnullチェックのみ
        // 値オブジェクト自体が有効な値を保証しているので、
        // 細かいバリデーション（50文字以内、過去日付禁止など）は不要
        if (title == null) {
            throw new IllegalArgumentException("タイトルは必須です");
        }
        if (priority == null) {
            throw new IllegalArgumentException("優先度は必須です");
        }
        // dueDateはnull許可（期限なしタスク）

        this.id = id;
        this.title = title;
        this.dueDate = dueDate;
        this.priority = priority;
        this.completed = false;  // 新規作成時は必ず未完了
    }

    // ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
    // 【振る舞いメソッド】- ビジネスロジック
    // ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━

    /**
     * タスクを完了にする
     *
     * 【ビジネスルール】既に完了しているタスクは完了にできない
     */
    public void complete() {
        if (this.completed) {
            throw new IllegalStateException("既に完了しています");
        }
        this.completed = true;
    }

    /**
     * タスクを再開する（完了→未完了に戻す）
     *
     * 【ビジネスルール】未完了のタスクは再開できない
     */
    public void reopen() {
        if (!this.completed) {
            throw new IllegalStateException("完了していないタスクは再開できません");
        }
        this.completed = false;
    }

    /**
     * タイトルを変更する
     *
     * 【Phase 2との違い】
     *
     * Phase 2: void changeTitle(String newTitle)
     *   if (newTitle == null || newTitle.isEmpty()) { throw ... }
     *   if (newTitle.length() > 50) { throw ... }
     *   this.title = newTitle.trim();
     *   // ↑ バリデーション + trim処理が必要
     *
     * Phase 3: void changeTitle(TaskTitle newTitle)
     *   if (newTitle == null) { throw ... }
     *   this.title = newTitle;
     *   // ↑ nullチェックだけ！TaskTitleが検証済み
     *
     * → バリデーションの重複が解消（DRY原則）
     *
     * 【値オブジェクトの「交換」】
     *
     * 値オブジェクトは不変なので「変更」ではなく「交換」する
     *
     *   this.title = newTitle;  // 新しいTaskTitleに交換
     *
     * → 古いTaskTitleオブジェクトは参照されなくなり、GCで回収
     */
    public void changeTitle(TaskTitle newTitle) {
        if (this.completed) {
            throw new IllegalStateException("完了済みタスクのタイトルは変更できません");
        }
        if (newTitle == null) {
            throw new IllegalArgumentException("タイトルは必須です");
        }
        this.title = newTitle;  // 新しい値オブジェクトに「交換」
    }

    /**
     * 優先度を変更する
     */
    public void changePriority(Priority newPriority) {
        if (this.completed) {
            throw new IllegalStateException("完了済みタスクの優先度は変更できません");
        }
        if (newPriority == null) {
            throw new IllegalArgumentException("優先度は必須です");
        }
        this.priority = newPriority;
    }

    /**
     * 期限を変更する
     *
     * 【注意】メソッド名は setDueDate だが、中身は振る舞いメソッド
     *
     * ❌ 本当のsetter（無条件で設定）
     * public void setDueDate(DueDate d) { this.dueDate = d; }
     *
     * ✅ 振る舞いメソッド（ルールあり）
     * public void setDueDate(DueDate d) {
     *     if (this.completed) { throw ... }  // ← ルールを強制
     *     this.dueDate = d;
     * }
     *
     * → 名前は changeDueDate の方がベター（改善案）
     */
    public void setDueDate(DueDate newDueDate) {
        if (this.completed) {
            throw new IllegalStateException("完了済みタスクの期限は変更できません");
        }
        this.dueDate = newDueDate;  // nullを許可（期限なしに変更）
    }

    // ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
    // 【判定メソッド】- 値オブジェクトに「聞く」
    // ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
    //
    // 【Tell, Don't Ask原則】
    //
    // ❌ データを取得して自分で判断
    // if (dueDate.getValue().isBefore(LocalDate.now())) { ... }
    //
    // ✅ 値オブジェクトに聞く
    // if (dueDate.isOverdue()) { ... }
    //
    // → 判定ロジックが値オブジェクトに集約
    // → エンティティは値オブジェクトを「組み合わせる」だけ
    //
    // ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━

    /**
     * 期限切れかどうか
     *
     * 【ポイント】dueDate.isOverdue() に聞いている
     *
     * Phase 2:
     *   return dueDate.isBefore(LocalDate.now());  // 自分で判断
     *
     * Phase 3:
     *   return dueDate.isOverdue();  // DueDateに聞く
     *
     * → 「期限切れとは何か」の知識がDueDateに集約
     */
    public boolean isOverdue() {
        if (dueDate == null || completed) {
            return false;
        }
        return dueDate.isOverdue();  // 値オブジェクトに聞く
    }

    /**
     * 緊急タスクかどうか（高優先度かつ今日が期限）
     *
     * 【ポイント】複数の値オブジェクトに聞いて組み合わせる
     *
     *   priority.isHighPriority()  // Priorityに聞く
     *   dueDate.isDueToday()       // DueDateに聞く
     *
     * → エンティティは値オブジェクトの判定を「組み合わせる」役割
     */
    public boolean isUrgent() {
        if (completed || dueDate == null) {
            return false;
        }
        return priority.isHighPriority() && dueDate.isDueToday();
    }

    /**
     * このタスクは削除可能か？
     */
    public boolean canDelete() {
        return this.completed;
    }

    // ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
    // 【getter】- 読み取り専用
    // ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
    //
    // 値オブジェクトを返しても安全（不変だから）
    //
    //   TaskTitle title = todo.getTitle();
    //   title.??? // setterがないので変更できない
    //
    // → 防御的コピーは不要
    //
    // ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━

    public int getId() {
        return id;
    }

    public TaskTitle getTitle() {
        return title;
    }

    public DueDate getDueDate() {
        return dueDate;
    }

    public Priority getPriority() {
        return priority;
    }

    public boolean isCompleted() {
        return completed;
    }

    @Override
    public String toString() {
        String status = completed ? "[完了]" : "[未完了]";
        String due = dueDate != null ? " 期限:" + dueDate : "";
        return status + " " + priority + " " + title + due;
    }
}
