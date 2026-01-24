import java.util.List;
import java.util.Optional;

/**
 * Phase 4: リポジトリインターフェース
 *
 * 【役割】
 * - データの永続化を抽象化
 * - 「どこに保存するか」を隠蔽
 *
 * 【利点】
 * - テスト時はInMemory実装を使用
 * - 本番ではDB実装を使用
 * - ドメインロジックはリポジトリの実装を知らない
 */
public interface ToDoRepository {

    /**
     * 次のIDを生成
     */
    int nextId();

    /**
     * ToDoを保存（新規作成・更新）
     */
    void save(ToDo todo);

    /**
     * IDで検索
     */
    Optional<ToDo> findById(int id);

    /**
     * 全件取得
     */
    List<ToDo> findAll();

    /**
     * 未完了のみ取得
     */
    List<ToDo> findIncomplete();

    /**
     * 完了済みのみ取得
     */
    List<ToDo> findCompleted();

    /**
     * 削除
     */
    void delete(int id);

    /**
     * 件数
     */
    int count();
    
    /**
     * 優先度でフィルタリング
     * */
    List<ToDo> findByPriority(Priority priority);
}
