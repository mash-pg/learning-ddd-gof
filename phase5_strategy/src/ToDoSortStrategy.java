import java.util.List;

/**
 * Phase 5: ソート戦略インターフェース（Strategy パターン）
 *
 * 【GoF: Strategy パターン】
 * - アルゴリズムをカプセル化して交換可能にする
 * - 実行時に戦略を切り替えられる
 *
 * 【役割】
 * - ToDoリストのソート方法を定義
 * - 実装によって異なるソート順を提供
 */
public interface ToDoSortStrategy {

    /**
     * ToDoリストをソートする
     * @param todos ソート対象のリスト
     * @return ソート済みのリスト（新しいリストを返す）
     */
    List<ToDo> sort(List<ToDo> todos);

    /**
     * この戦略の説明
     */
    String getDescription();
}
