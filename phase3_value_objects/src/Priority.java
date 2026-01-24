/**
 * 値オブジェクト: 優先度（列挙型）
 *
 * ============================================================
 * 【enum とは？】
 * ============================================================
 *
 * 「取りうる値が最初から決まっているもの」を表現する型
 *
 * ■ 現実世界の例
 *
 *   曜日: 月、火、水、木、金、土、日（7つだけ）
 *   信号: 赤、黄、青（3つだけ）
 *   血液型: A、B、O、AB（4つだけ）
 *
 *   優先度: HIGH、MEDIUM、LOW（3つだけ）
 *
 * → 「それ以外の値は存在しない」
 *
 * ============================================================
 * 【なぜ int や String ではなく enum なのか？】
 * ============================================================
 *
 * ■ int の場合（危険）
 *
 *   private int priority;
 *
 *   task.setPriority(1);    // 高優先度？
 *   task.setPriority(999);  // 何これ？でもコンパイル通る
 *   task.setPriority(-1);   // これも通る
 *
 *   // 使う側
 *   if (task.getPriority() == 1) { ... }  // 1って何？マジックナンバー
 *
 * ■ String の場合（危険）
 *
 *   private String priority;
 *
 *   task.setPriority("HIGH");
 *   task.setPriority("high");    // 大文字小文字ミス
 *   task.setPriority("HGIH");    // タイポ
 *   task.setPriority("超高");     // 勝手な値
 *
 *   // ↑ 全部コンパイルは通る！実行時に初めてバグ発覚
 *
 * ■ enum の場合（安全）
 *
 *   private Priority priority;
 *
 *   task.setPriority(Priority.HIGH);    // OK
 *   task.setPriority(Priority.HGIH);    // コンパイルエラー！
 *   task.setPriority("HIGH");           // 型が違う！コンパイルエラー！
 *   task.setPriority(999);              // 型が違う！コンパイルエラー！
 *
 *   // ↑ 間違いはコンパイル時に全部検出される
 *
 * ============================================================
 * 【enum も「値オブジェクト」の一種】
 * ============================================================
 *
 * 値オブジェクトの3つの特徴を満たしている:
 *
 * 1. 不変（Immutable）
 *    → HIGH, MEDIUM, LOW は変更できない
 *    → 後から「VERY_HIGH」を勝手に追加することも不可
 *
 * 2. 等価性（値で識別）
 *    → Priority.HIGH == Priority.HIGH は true
 *    → 同じ値は常に同じインスタンスを指す（シングルトン）
 *
 * 3. 自己検証
 *    → 定義した値以外は入り込めない
 *    → enum に存在しない値を使おうとするとコンパイルエラー
 *
 * ============================================================
 * 【リッチな enum の利点】
 * ============================================================
 *
 * ■ シンプルな enum（フィールドなし）
 *
 *   enum Priority { HIGH, MEDIUM, LOW }
 *
 *   // 使う側でロジックを書く
 *   if (priority == Priority.HIGH) {
 *       displayName = "高";
 *   } else if (priority == Priority.MEDIUM) {
 *       displayName = "中";
 *   } else { ... }
 *
 *   // ↑ あちこちに同じif文が散らばる
 *
 * ■ リッチな enum（フィールド＋メソッドあり）
 *
 *   enum Priority {
 *       HIGH("高", 1), MEDIUM("中", 2), LOW("低", 3);
 *       ...
 *       public String getDisplayName() { return displayName; }
 *   }
 *
 *   // 使う側はシンプル
 *   String name = priority.getDisplayName();  // "高"
 *
 *   // ↑ ロジックがenumに集約
 *
 * ============================================================
 */
public enum Priority {

    // ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
    // 【enum 定数】- 取りうる値をここで定義
    // ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
    //
    // 形式: 定数名(コンストラクタ引数)
    //
    // HIGH("高", 1) は以下と同じ意味:
    //   public static final Priority HIGH = new Priority("高", 1);
    //
    // ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━

    HIGH("高", 1),      // 高優先度（sortOrderが小さいほど優先）
    MEDIUM("中", 2),    // 中優先度
    LOW("低", 3);       // 低優先度

    // ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
    // 【フィールド】- 各enum値が持つデータ
    // ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━

    // 表示用の日本語名
    private final String displayName;

    // ソート順（数字が小さいほど優先度が高い）
    // 例: HIGH(1) < MEDIUM(2) < LOW(3)
    private final int sortOrder;

    // ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
    // 【コンストラクタ】
    // ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
    //
    // 注意: enumのコンストラクタは暗黙的に private
    //       外部から new Priority() はできない
    //
    // → Priorityのインスタンスは上で定義した3つだけ
    // → 「4つ目の優先度を勝手に作る」ことは不可能
    //
    // ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━

    Priority(String displayName, int sortOrder) {
        this.displayName = displayName;
        this.sortOrder = sortOrder;
    }

    // ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
    // 【getter】
    // ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━

    /**
     * 表示名を取得
     *
     * UIでの表示に使用
     *   System.out.println(Priority.HIGH.getDisplayName());  // "高"
     */
    public String getDisplayName() {
        return displayName;
    }

    /**
     * ソート順を取得
     *
     * 優先度でソートする時に使用
     */
    public int getSortOrder() {
        return sortOrder;
    }

    // ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
    // 【振る舞いメソッド】- 優先度に関するロジックを集約
    // ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
    //
    // enum にも振る舞いを持たせることで、ロジックを集約
    //
    //   ❌ 使う側で判断
    //   if (task.getPriority() == Priority.HIGH) { ... }
    //
    //   ✅ enum に聞く
    //   if (task.getPriority().isHighPriority()) { ... }
    //
    // → 「高優先度とは何か」の定義がenumに集約
    // → 定義が変わってもenumだけ修正すればOK
    //
    // ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━

    /**
     * この優先度は高優先度か？
     *
     * 【Tell, Don't Ask原則】
     *
     *   ❌ データを取得して自分で判断
     *   if (priority == Priority.HIGH) { ... }
     *
     *   ✅ オブジェクトに聞く
     *   if (priority.isHighPriority()) { ... }
     *
     * メリット:
     *   - 「高優先度とは何か」がenumに集約
     *   - もし「HIGHとMEDIUMを高優先度とする」に仕様変更されても
     *     このメソッドだけ修正すればOK
     */
    public boolean isHighPriority() {
        return this == HIGH;
    }

    /**
     * 他の優先度より高いか？
     *
     * 使用例:
     *   Priority.HIGH.isHigherThan(Priority.MEDIUM)  // true
     *   Priority.LOW.isHigherThan(Priority.HIGH)     // false
     *
     * 注意: sortOrderが小さいほど優先度が「高い」
     */
    public boolean isHigherThan(Priority other) {
        return this.sortOrder < other.sortOrder;
    }

    // ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
    // 【toString】
    // ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━

    /**
     * 文字列表現
     *
     * デフォルト: "HIGH" （enum定数名）
     * オーバーライド: "[高]" （日本語表示名）
     */
    @Override
    public String toString() {
        return "[" + displayName + "]";
    }
}
