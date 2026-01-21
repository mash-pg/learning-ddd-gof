import java.util.Objects;

/**
 * 問題１: Description 値オブジェクト
 *
 * ============================================================
 * 【なぜ final class なのか？】
 * ============================================================
 *
 * 「final class」= このクラスを継承（extends）できなくする
 *
 * ■ もし final がなかったら？（悪い例）
 *
 *   public class Description { ... }  // finalなし
 *
 *   // 誰かが継承して、ルールを破壊できてしまう！
 *   public class EvilDescription extends Description {
 *       @Override
 *       public String getValue() {
 *           return "ハッキングされた値";  // 勝手に変えられる
 *       }
 *   }
 *
 * ■ final をつけると？
 *
 *   public final class Description { ... }
 *
 *   // 継承しようとするとコンパイルエラー！
 *   public class EvilDescription extends Description { }  // ← エラー！
 *
 * → 「このクラスのルールは絶対に変更させない」という宣言
 *
 * ============================================================
 * 【なぜ private final フィールドなのか？】
 * ============================================================
 *
 * 「private final String value」= 一度セットしたら二度と変更できない
 *
 * ■ もし final がなかったら？（悪い例）
 *
 *   private String value;  // finalなし
 *
 *   public void setValue(String newValue) {
 *       this.value = newValue;  // 後から変更できてしまう！
 *   }
 *
 *   // 使う側
 *   Description desc = new Description("正しい説明");
 *   desc.setValue("あ".repeat(1000));  // 500文字制限を破壊！
 *
 * ■ final をつけると？
 *
 *   private final String value;
 *
 *   // setValueメソッドを作ろうとしてもコンパイルエラー！
 *   public void setValue(String newValue) {
 *       this.value = newValue;  // ← エラー！finalは再代入不可
 *   }
 *
 * → 「コンストラクタで検証済みの値は、絶対に変更させない」という宣言
 *
 * ============================================================
 * 【不変（Immutable）のメリット - 実際の例】
 * ============================================================
 *
 * ■ シナリオ: タスクの説明を複数の処理で使う
 *
 *   Description desc = new Description("牛乳を買う");
 *
 *   // 処理A: 画面に表示
 *   displayOnScreen(desc);
 *
 *   // 処理B: データベースに保存
 *   saveToDatabase(desc);
 *
 *   // 処理C: ログに記録
 *   writeToLog(desc);
 *
 * ■ もし変更可能だったら？
 *
 *   処理Aの中で誰かが desc.setValue("") と書いたら…
 *   → 処理B、処理Cでは空文字が使われる！
 *   → バグの原因を探すのが超大変（どこで変わった？）
 *
 * ■ 不変なら？
 *
 *   処理A、B、Cのどこで使っても「牛乳を買う」のまま
 *   → 安心して使い回せる
 *   → マルチスレッドでも安全
 *
 * ============================================================
 */
public final class Description {

	// 定数: 説明文の最大文字数
	// static final = クラス全体で共有される変更不可の値
	private static final int MAX_LENGTH = 500;

	// 値を保持するフィールド
	// private = 外部から直接アクセス不可（getterを通す）
	// final = コンストラクタで一度セットしたら変更不可
	private final String value;

	/**
	 * コンストラクタ（自己検証）
	 *
	 * このDescriptionオブジェクトが存在する = 必ず有効な値
	 * → 使う側はいちいちチェックしなくていい
	 *
	 * 例:
	 *   Description desc = new Description("テスト");
	 *   // ↑ この時点で「500文字以内」が保証されている
	 *   // 使う側は安心して desc.getValue() できる
	 */
	public Description(String value) {
		// nullチェック: nullが来たら即エラー
		if (value == null) {
			throw new IllegalArgumentException("説明文にnullは設定できません");
		}

		// 前後の空白を除去
		String trimmed = value.trim();

		// 文字数チェック: 500文字を超えたらエラー
		if (trimmed.length() > MAX_LENGTH) {
			throw new IllegalArgumentException(
				"説明文は" + MAX_LENGTH + "文字以内です（現在: " + trimmed.length() + "文字）"
			);
		}

		// 検証OKなら値をセット（これ以降、変更不可）
		this.value = trimmed;
	}

	/**
	 * 値を取得（getterのみ、setterは作らない）
	 *
	 * setterがない = 外部から値を変更する手段がない = 不変
	 */
	public String getValue() {
		return value;
	}

	/**
	 * 等価性: 値が同じなら「同じもの」とみなす
	 *
	 * 例:
	 *   Description a = new Description("テスト");
	 *   Description b = new Description("テスト");
	 *
	 *   a == b        // false（インスタンスは別）
	 *   a.equals(b)   // true（値が同じなので「同じ」）
	 *
	 * これが「値オブジェクト」の特徴
	 * （対義語: 「エンティティ」はIDで同一性を判断）
	 */
	@Override
	public boolean equals(Object o) {
		if (o == null) return false;          // null との比較は false
		if (this == o) return true;           // 同じインスタンスなら true
		if (getClass() != o.getClass()) return false;  // 型が違えば false
		Description other = (Description) o;
		return Objects.equals(value, other.value);  // 値で比較
	}

	/**
	 * hashCode: equalsをオーバーライドしたら必ずセットで実装
	 *
	 * なぜ必要？
	 *   HashSet や HashMap は hashCode() を使って高速検索する
	 *   equals() が true なら hashCode() も同じ値を返す必要がある
	 *
	 * 例:
	 *   Set<Description> set = new HashSet<>();
	 *   set.add(new Description("テスト"));
	 *   set.contains(new Description("テスト"));  // hashCodeがないと正しく動かない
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
		return value;
	}
}
