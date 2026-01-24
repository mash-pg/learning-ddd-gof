import java.time.LocalDate;
import java.util.Objects;

/**
 * 値オブジェクト: 期限日（DueDate）
 *
 * ============================================================
 * 【値オブジェクトとは？】
 * ============================================================
 *
 * 「値そのもので識別されるオブジェクト」
 *
 * ■ エンティティとの違い
 *
 *   エンティティ（ToDo）:
 *     - IDで識別: id=1 のToDoと id=2 のToDoは別物
 *     - 状態が変わる: タイトル変更、完了などで変化
 *
 *   値オブジェクト（DueDate）:
 *     - 値で識別: 2025年1月15日 と 2025年1月15日 は「同じ」
 *     - 不変: 一度作ったら変更不可
 *
 * ■ 現実世界の例
 *
 *   お金（Money）:
 *     - 1000円札Aと1000円札B → どちらも「1000円」として同じ
 *     - 1000円を500円に「変更」はできない → 別の500円を使う
 *
 *   日付（DueDate）:
 *     - 「1月15日」と「1月15日」 → 同じ日付
 *     - 1月15日を1月20日に「変更」はできない → 新しいDueDateを作る
 *
 * ============================================================
 * 【なぜ LocalDate ではなく DueDate を作るのか？】
 * ============================================================
 *
 * ■ LocalDateの問題
 *
 *   LocalDate dueDate = LocalDate.of(2020, 1, 1);  // 過去の日付OK！
 *   dueDate = LocalDate.MIN;  // 紀元前の日付も入る！
 *
 *   → 「期限日」として不正な値が入り込む余地がある
 *
 * ■ DueDateにすると
 *
 *   DueDate dueDate = new DueDate(LocalDate.of(2020, 1, 1));  // エラー！
 *
 *   → コンストラクタで「過去の日付は設定できません」とチェック
 *   → DueDateが存在する = 有効な期限日である
 *
 * ■ さらに「期限に関するロジック」も集約
 *
 *   // LocalDateの場合（使う側でロジックを書く）
 *   if (dueDate.isBefore(LocalDate.now())) { ... }  // 期限切れ？
 *
 *   // DueDateの場合（ロジックが内蔵）
 *   if (dueDate.isOverdue()) { ... }  // 期限切れ？と聞くだけ
 *
 * ============================================================
 * 【不変性を守る3つの仕組み】
 * ============================================================
 *
 * 1. final class      → 継承禁止（子クラスでルール破壊を防ぐ）
 * 2. private final    → フィールド変更禁止
 * 3. setterなし       → 外部からの変更手段がない
 *
 * ============================================================
 * 【ファクトリメソッドとは？】
 * ============================================================
 *
 * 「コンストラクタの代わりに使う、意図が明確な生成メソッド」
 *
 *   // コンストラクタ（意図が見えにくい）
 *   new DueDate(LocalDate.now().plusDays(3))
 *
 *   // ファクトリメソッド（意図が明確）
 *   DueDate.daysFromNow(3)  // 「今日から3日後」
 *
 * → コードを読む人に「何をしたいか」が伝わる
 *
 * ============================================================
 */
public final class DueDate {

    // ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
    // 【フィールド】
    // ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━

    // private = 外部から直接アクセス不可（getterを通す）
    // final = コンストラクタで一度セットしたら変更不可
    private final LocalDate value;

    // ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
    // 【コンストラクタ】- 自己検証
    // ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━

    /**
     * コンストラクタ（自己検証）
     *
     * このDueDateオブジェクトが存在する = 有効な期限日
     *
     * 【ビジネスルール】
     * - 期限日は必須（nullは不可）
     * - 過去の日付は設定不可（未来または今日のみ）
     */
    public DueDate(LocalDate value) {
        if (value == null) {
            throw new IllegalArgumentException("期限日は必須です");
        }
        if (value.isBefore(LocalDate.now())) {
            throw new IllegalArgumentException("過去の日付は設定できません");
        }
        this.value = value;
    }

    // ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
    // 【ファクトリメソッド】- 意図が明確な生成方法
    // ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━

    /**
     * 今日から指定日数後の期限を作成
     *
     * 【ファクトリメソッドの利点】
     *
     *   // コンストラクタだけの場合（意図が読みにくい）
     *   new DueDate(LocalDate.now().plusDays(3));
     *
     *   // ファクトリメソッドがある場合（意図が明確）
     *   DueDate.daysFromNow(3);  // 「3日後」
     *
     * 【他のファクトリメソッドの例】（必要に応じて追加可能）
     *   DueDate.weeksFromNow(2)    // 2週間後
     *   DueDate.endOfMonth()       // 月末
     *   DueDate.nextBusinessDay()  // 次の営業日
     *
     * @param days 今日から何日後か（0以上）
     * @return 指定日数後の期限
     */
    public static DueDate daysFromNow(int days) {
        if (days < 0) {
            throw new IllegalArgumentException("日数は0以上を指定してください");
        }
        return new DueDate(LocalDate.now().plusDays(days));
    }

    // ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
    // 【振る舞いメソッド】- 期限に関するロジックを集約
    // ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
    //
    // 値オブジェクトもリッチに！
    //
    //   ❌ 貧血な値オブジェクト（ただのラッパー）
    //   public LocalDate getValue() { return value; }
    //   // 使う側: if (dueDate.getValue().isBefore(LocalDate.now()))
    //
    //   ✅ リッチな値オブジェクト（振る舞いを持つ）
    //   public boolean isOverdue() { ... }
    //   // 使う側: if (dueDate.isOverdue())
    //
    // → 「期限切れか？」という知識がDueDateに集約される
    // → 使う側は内部実装を知らなくていい
    //
    // ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━

    /**
     * 期限切れかどうか
     *
     * 【Tell, Don't Ask原則】
     *
     *   ❌ データを取得して自分で判断
     *   if (dueDate.getValue().isBefore(LocalDate.now())) { ... }
     *
     *   ✅ オブジェクトに聞く
     *   if (dueDate.isOverdue()) { ... }
     *
     * → オブジェクトに「〇〇ですか？」と聞くだけ
     * → 判定ロジックの変更があってもここだけ修正
     */
    public boolean isOverdue() {
        return value.isBefore(LocalDate.now());
    }

    /**
     * 今日が期限かどうか
     *
     * 使用例: 緊急タスクの判定（高優先度 かつ 今日が期限）
     */
    public boolean isDueToday() {
        return value.equals(LocalDate.now());
    }

    /**
     * 期限まであと何日か
     *
     * 使用例: 「あと3日で期限です」のような表示
     *
     * 注意: 期限切れの場合は負の値が返る
     */
    public long daysUntilDue() {
        return LocalDate.now().until(value).getDays();
    }

    // ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
    // 【getter】- 読み取り専用
    // ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━

    /**
     * 内部の値を取得
     *
     * 注意: LocalDateは不変なので、直接返しても安全
     *       （もし可変オブジェクトなら防御的コピーが必要）
     */
    public LocalDate getValue() {
        return value;
    }

    // ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
    // 【等価性】- 値が同じなら「同じもの」
    // ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
    //
    // 値オブジェクトの重要な特徴:
    //
    //   DueDate a = new DueDate(LocalDate.of(2025, 1, 15));
    //   DueDate b = new DueDate(LocalDate.of(2025, 1, 15));
    //
    //   a == b        // false（インスタンスは別々）
    //   a.equals(b)   // true（値が同じなので「同じ」）
    //
    // エンティティとの違い:
    //
    //   ToDo todoA = new ToDo(1, ...);
    //   ToDo todoB = new ToDo(2, ...);  // 内容が同じでも
    //   todoA.equals(todoB)  // false（IDが違うから別物）
    //
    // ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━

    /**
     * 等価性: 値が同じなら「同じもの」とみなす
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        DueDate dueDate = (DueDate) o;
        return Objects.equals(value, dueDate.value);
    }

    /**
     * hashCode: equalsをオーバーライドしたら必ずセットで実装
     *
     * Javaの契約:
     *   equals() が true を返すなら、hashCode() も同じ値を返す
     *
     * これがないと HashSet や HashMap で正しく動作しない
     */
    @Override
    public int hashCode() {
        return Objects.hash(value);
    }

    /**
     * 文字列表現: デバッグやログ出力で便利
     */
    @Override
    public String toString() {
        return value.toString();
    }
}
