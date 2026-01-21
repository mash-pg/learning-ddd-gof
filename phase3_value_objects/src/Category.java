/**
 * 問題２: Category 値オブジェクト（列挙型）
 *
 * ============================================================
 * 【なぜ enum なのか？】
 * ============================================================
 *
 * 「enum」= 取りうる値が最初から決まっているもの
 *
 * ■ もし String で表現したら？（悪い例）
 *
 *   public class Task {
 *       private String category;  // "WORK", "PERSONAL" など
 *   }
 *
 *   // 使う側
 *   task.setCategory("WORK");      // OK
 *   task.setCategory("work");      // 大文字小文字ミス
 *   task.setCategory("WROK");      // タイポ
 *   task.setCategory("仕事");       // 日本語で書いちゃった
 *   task.setCategory("GAMING");    // 存在しないカテゴリ
 *
 *   // ↑ 全部コンパイルは通る！実行時に初めてバグが発覚
 *
 * ■ enum なら？
 *
 *   task.setCategory(Category.WORK);     // OK
 *   task.setCategory(Category.WROK);     // コンパイルエラー！
 *   task.setCategory("WORK");            // 型が違う！コンパイルエラー！
 *
 *   // ↑ 間違いはコンパイル時に全部検出される
 *
 * → 「決まった選択肢以外は絶対に入れさせない」という宣言
 *
 * ============================================================
 * 【enum も「不変」で「自己検証済み」】
 * ============================================================
 *
 * enum の各値（WORK, PERSONAL など）は：
 *   - プログラム起動時に1回だけ作られる
 *   - 後から追加・変更・削除できない
 *   - 常に同じインスタンスを指す（シングルトン）
 *
 * 例:
 *   Category a = Category.WORK;
 *   Category b = Category.WORK;
 *
 *   a == b           // true（同じインスタンス）
 *   a.equals(b)      // true
 *
 * → 値オブジェクトの究極形態とも言える
 *
 * ============================================================
 * 【enum に振る舞いを持たせるメリット】
 * ============================================================
 *
 * ■ displayName を持たせる理由
 *
 *   // enumだけだと
 *   System.out.println(Category.WORK);  // → "WORK"（英語）
 *
 *   // displayNameがあると
 *   System.out.println(Category.WORK.getDisplayName());  // → "仕事"
 *
 *   // UIで使う時に便利
 *   for (Category c : Category.values()) {
 *       dropdown.addItem(c.getDisplayName());  // "仕事", "個人", ...
 *   }
 *
 * ============================================================
 */
public enum Category {

	// 各カテゴリの定義
	// 形式: 定数名(コンストラクタ引数)
	WORK("仕事"),
	PERSONAL("個人"),
	SHOPPING("買い物"),
	HEALTH("健康");

	// 表示用の日本語名
	// private final = 外部から変更不可
	private final String displayName;

	/**
	 * enumのコンストラクタ
	 *
	 * 注意: enumのコンストラクタは暗黙的に private
	 *      （外部から new Category() できない）
	 *
	 * → Categoryのインスタンスは上で定義した4つだけ
	 * → 「5つ目のカテゴリを勝手に作る」ことは不可能
	 */
	private Category(String displayName) {
		this.displayName = displayName;
	}

	/**
	 * 表示名を取得
	 */
	public String getDisplayName() {
		return displayName;
	}

	/**
	 * 文字列表現
	 *
	 * 例: Category.WORK.toString() → "[仕事]"
	 */
	@Override
	public String toString() {
		return "[" + displayName + "]";
	}

	// ============================================================
	// 【発展】必要に応じて振る舞いを追加できる
	// ============================================================
	//
	// 例1: 仕事関連かどうか判定
	//
	//   public boolean isWorkRelated() {
	//       return this == WORK;
	//   }
	//
	// 例2: アイコン名を返す
	//
	//   public String getIconName() {
	//       switch (this) {
	//           case WORK:     return "briefcase";
	//           case PERSONAL: return "user";
	//           case SHOPPING: return "cart";
	//           case HEALTH:   return "heart";
	//           default:       return "folder";
	//       }
	//   }
	//
	// → ロジックがCategoryに集約される = 変更が1箇所で済む
	// ============================================================
}
