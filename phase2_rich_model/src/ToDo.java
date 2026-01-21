import java.time.LocalDate;

/**
 * Phase 2: リッチドメインモデル & エンティティ
 *
 * ============================================================
 * 【エンティティ（Entity）とは？】
 * ============================================================
 *
 * 「IDで識別されるオブジェクト」
 *
 * ■ 特徴
 *   1. IDで識別される → 同じIDなら同じもの
 *   2. 状態が変わる → 可変（Mutable）
 *   3. 振る舞いを持つ → ビジネスロジックを内包
 *
 * ■ 現実世界の例
 *
 *   田中太郎さん（社員番号: 12345）
 *     - 名前を改名しても → 同じ人（IDが同じ）
 *     - 住所が変わっても → 同じ人
 *     - 社員番号が同じなら「同じ人」
 *
 *   このToDoも同じ:
 *     - タイトルを変更しても → 同じタスク（IDが同じ）
 *     - 完了にしても → 同じタスク
 *     - IDが同じなら「同じタスク」
 *
 * ============================================================
 * 【リッチドメインモデルとは？】
 * ============================================================
 *
 * 「エンティティがビジネスロジックを持つ設計」
 *
 * ■ 貧血モデル（Phase 1）
 *   - エンティティ: データだけ（getter/setter）
 *   - サービス: ロジックだらけ
 *   - 問題: ルールがあちこちに散らばる
 *
 * ■ リッチモデル（このPhase 2）
 *   - エンティティ: データ + ロジック
 *   - サービス: 調整役だけ
 *   - 利点: ルールがエンティティに集約される
 *
 * ============================================================
 * 【エンティティの設計ルール】
 * ============================================================
 *
 * 1. IDは final にする（変更不可）
 *    → private final int id;
 *
 * 2. setterは作らない
 *    → setTitle() ではなく changeTitle()
 *    → setCompleted() ではなく complete()
 *
 * 3. 振る舞いメソッドでルールを表現
 *    → complete() 内で「既に完了していたらエラー」をチェック
 *
 * 4. コンストラクタでバリデーション
 *    → 不正な状態でインスタンスを作らせない
 *
 * ============================================================
 */

public class ToDo {

    // ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
    // 【フィールド】
    // ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━

    // ID: エンティティの識別子
    // final = 一度セットしたら変更不可（エンティティのIDは不変）
    private final int id;

    // 状態: これらは振る舞いメソッド経由で変更される
    private String title;
    private boolean completed;
    private LocalDate dueDate;
    private boolean deleted;

    // ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
    // 【コンストラクタ】
    // ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━

    /**
     * コンストラクタでバリデーション（不正な状態で生成させない）
     *
     * ポイント:
     *   - このToDoオブジェクトが存在する = 有効な状態である
     *   - 使う側は「本当に正しい？」と心配しなくていい
     */
    public ToDo(int id, String title, LocalDate dueDate) {
        if (title == null || title.trim().isEmpty()) {
            throw new IllegalArgumentException("タイトルは必須です");
        }
        if (title.trim().length() > 50) {
            throw new IllegalArgumentException("タイトルは50文字以内");
        }
        this.dueDate = dueDate;
        this.id = id;
        this.title = title.trim();
        this.completed = false;  // 新規作成時は必ず未完了
        this.deleted = false;
    }

    // ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
    // 【振る舞いメソッド】- setterの代わりにこれを使う
    // ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
    //
    // なぜsetterではなく振る舞いメソッド？
    //
    //   ❌ setCompleted(true)
    //      → 「完了にセットする」= 何でもあり感
    //      → ルールを無視できてしまう
    //
    //   ✅ complete()
    //      → 「完了する」= 業務の意味がある
    //      → メソッド内でルールをチェックできる
    //
    // ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━

    /**
     * タスクを完了にする
     *
     * 【ビジネスルール】
     * - 既に完了しているタスクは完了にできない
     */
    public void complete() {
        if (this.completed) {
            throw new IllegalStateException("既に完了しています");
        }
        this.completed = true;
    }

    public void delete() {
        if (!canDelete()) {
            throw new IllegalStateException("未完了のタスクは削除できません");
        }
        this.deleted = true;
    }
    
    public boolean isDeleted() {
    	return deleted;
    }
    
    
    /**
     * タスクを再開する（完了→未完了に戻す）
     *
     * 【ビジネスルール】
     * - 未完了のタスクは再開できない（既に未完了だから）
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
     * 【ビジネスルール】
     * - 完了済みタスクのタイトルは変更不可
     * - タイトルは必須
     * - タイトルは50文字以内
     *
     * ※ setTitle() ではなく changeTitle() という名前
     *   → 「変更する」という業務の意図を表現
     */
    public void changeTitle(String newTitle) {
        if (this.completed) {
            throw new IllegalStateException("完了済みタスクのタイトルは変更できません");
        }
        if (newTitle == null || newTitle.trim().isEmpty()) {
            throw new IllegalArgumentException("タイトルは必須です");
        }
        if (newTitle.trim().length() > 50) {
            throw new IllegalArgumentException("タイトルは50文字以内");
        }
        this.title = newTitle.trim();
    }

    /**
     * このタスクは削除可能か？
     * 【ルール】完了済みのタスクのみ削除可能
     */
    public boolean canDelete() {
        return this.completed;
    }
    
    /**
     * このタスクは期限切れか？
     * 【ルール】
     * １．期限日が設定されている
     * ２．期限日が今日より前
     * ３．未完了である
     */
    public boolean isOverdue() {
    	if(this.dueDate == null) {
    		return false;
    	}
    	if(this.completed) {
    		return false;
    	}
    	return this.dueDate.isBefore(LocalDate.now());
    }
    
    

    // ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
    // 【getter】- 読み取り専用
    // ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
    //
    // getterは作るが、setterは作らない
    //
    //   ✅ getId(), getTitle(), isCompleted()
    //      → 読み取りは安全
    //      → リポジトリがDBに保存する時などに使う
    //
    //   ❌ setId(), setTitle(), setCompleted()
    //      → 作らない！
    //      → 状態変更は振る舞いメソッド経由のみ
    //
    // ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━

    public int getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public boolean isCompleted() {
        return completed;
    }

    @Override
    public String toString() {
        String status = completed ? "[完了]" : "[未完了]";
        return status + " " + title;
    }
}
