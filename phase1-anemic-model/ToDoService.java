import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Phase 1: 貧血ドメインモデルのService
 *
 * 問題点：
 * - すべてのビジネスロジックがここにある
 * - ToDoクラスはただのデータ入れ物
 * - ビジネスルールを理解するにはこのServiceを読む必要がある
 */
public class ToDoService {
    private List<ToDo> todos = new ArrayList<>();
    private Long nextId = 1L;

    /**
     * 新しいToDoを作成する
     *
     * ビジネスルール：
     * - タイトルは空文字NG
     * - タイトルは50文字以内
     */
    public ToDo createToDo(String title, String description) {
        // バリデーションロジックがServiceにある
        if (title == null || title.trim().isEmpty()) {
            throw new IllegalArgumentException("タイトルは必須です");
        }

        if (title.length() > 50) {
            throw new IllegalArgumentException("タイトルは50文字以内にしてください");
        }

        ToDo todo = new ToDo(nextId++, title, description);
        todos.add(todo);

        System.out.println("✓ ToDoを作成しました: " + title);
        return todo;
    }

    /**
     * ToDoを完了にする
     *
     * ビジネスルール：
     * - すでに完了済みの場合はエラー
     */
    public void completeToDo(ToDo todo) {
        // ビジネスロジックがServiceにある
        if (todo.isCompleted()) {
            throw new IllegalStateException("すでに完了しています");
        }

        // ToDoのsetterを使って直接変更
        todo.setCompleted(true);
        todo.setCompletedAt(LocalDateTime.now());

        System.out.println("✓ ToDoを完了にしました: " + todo.getTitle());
    }

    /**
     * ToDoを再開する（未完了に戻す）
     *
     * ビジネスルール：
     * - 未完了の場合はエラー
     */
    public void reopenToDo(ToDo todo) {
        // ビジネスロジックがServiceにある
        if (!todo.isCompleted()) {
            throw new IllegalStateException("未完了のタスクは再開できません");
        }

        // ToDoのsetterを使って直接変更
        todo.setCompleted(false);
        todo.setCompletedAt(null);

        System.out.println("✓ ToDoを再開しました: " + todo.getTitle());
    }

    /**
     * ToDoを削除できるかチェック
     *
     * ビジネスルール：
     * - 完了済みのToDoのみ削除可能
     * - 作成から24時間以内は削除不可
     */
    public boolean canDelete(ToDo todo) {
        // ビジネスロジックがServiceにある
        if (!todo.isCompleted()) {
            return false;
        }

        LocalDateTime oneDayAgo = LocalDateTime.now().minusDays(1);
        if (todo.getCreatedAt().isAfter(oneDayAgo)) {
            return false;
        }

        return true;
    }

    /**
     * ToDoを削除する
     */
    public void deleteToDo(ToDo todo) {
        if (!canDelete(todo)) {
            throw new IllegalStateException("このToDoは削除できません");
        }

        todos.remove(todo);
        System.out.println("✓ ToDoを削除しました: " + todo.getTitle());
    }

    /**
     * すべてのToDoを取得
     */
    public List<ToDo> getAllToDos() {
        return new ArrayList<>(todos);
    }

    /**
     * 未完了のToDoの数を取得
     *
     * ビジネスロジックがServiceにある
     */
    public int getIncompleteCount() {
        return (int) todos.stream()
            .filter(todo -> !todo.isCompleted())
            .count();
    }

    /**
     * 完了率を計算
     *
     * ビジネスロジックがServiceにある
     */
    public double getCompletionRate() {
        if (todos.isEmpty()) {
            return 0.0;
        }

        long completedCount = todos.stream()
            .filter(ToDo::isCompleted)
            .count();

        return (double) completedCount / todos.size() * 100;
    }
}
