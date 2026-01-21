import java.util.Objects;

/**
 * 値オブジェクト: タスクタイトル
 *
 * 【値オブジェクトの3つの特徴】
 *
 * 1. 不変（Immutable）
 *    - final class → 継承禁止（ルールを破る子クラスを作れない）
 *    - private final フィールド → 値の変更禁止
 *    - setterなし → 外部からの変更手段がない
 *
 * 2. 自己検証
 *    - コンストラクタでバリデーション
 *    - このオブジェクトが存在する = 有効な値が入っている
 *    - 使う側は「本当に正しい？」と心配しなくていい
 *
 * 3. 等価性
 *    - 値が同じなら「同じもの」
 *    - new TaskTitle("買い物").equals(new TaskTitle("買い物")) → true
 *
 * 【なぜ String ではなく TaskTitle を使うのか？】
 *
 *   // Stringの場合（危険）
 *   void createTask(String title, String description, String category) { }
 *   createTask("説明", "タイトル", "カテゴリ");  // 順番間違えてもコンパイル通る！
 *
 *   // 値オブジェクトの場合（安全）
 *   void createTask(TaskTitle title, Description desc, Category cat) { }
 *   createTask(new Description("..."), new TaskTitle("..."), ...);  // 型が違う！エラー！
 *
 * → コンパイラが間違いを教えてくれる
 */
public final class TaskTitle {
    private static final int MAX_LENGTH = 50;
    private final String value;

    public TaskTitle(String value) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException("タイトルは必須です");
        }
        String trimmed = value.trim();
        if (trimmed.length() > MAX_LENGTH) {
            throw new IllegalArgumentException(
                "タイトルは" + MAX_LENGTH + "文字以内です（現在: " + trimmed.length() + "文字）"
            );
        }
        this.value = trimmed;
    }

    public String getValue() {
        return value;
    }

    // 値が同じなら同じオブジェクトとみなす
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        TaskTitle taskTitle = (TaskTitle) o;
        return Objects.equals(value, taskTitle.value);
    }

    @Override
    public int hashCode() {
        return Objects.hash(value);
    }

    @Override
    public String toString() {
        return value;
    }
}
