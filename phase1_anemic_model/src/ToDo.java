import java.time.LocalDateTime;

/**
 * Phase 1: 貧血ドメインモデル
 *
 * 問題点：
 * - getter/setterだけでビジネスロジックが無い
 * - ただのデータ入れ物になっている
 * - どこからでも好き勝手に値を変更できてしまう
 */
public class ToDo {
    private Long id;
    private String title;
    private String description;
    private boolean completed;
    private LocalDateTime createdAt;
    private LocalDateTime completedAt;

    // コンストラクタ
    public ToDo() {
    }

    public ToDo(Long id, String title, String description) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.completed = false;
        this.createdAt = LocalDateTime.now();
    }

    // ========================================
    // getter/setterだけ！
    // ビジネスロジックが無い！
    // ========================================

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        // バリデーションも無い！
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public boolean isCompleted() {
        return completed;
    }

    public void setCompleted(boolean completed) {
        // いつでも好き勝手に変更できてしまう！
        this.completed = completed;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getCompletedAt() {
        return completedAt;
    }

    public void setCompletedAt(LocalDateTime completedAt) {
        this.completedAt = completedAt;
    }

    @Override
    public String toString() {
        return String.format("[%s] %s - %s (作成: %s)",
            completed ? "完了" : "未完了",
            title,
            description,
            createdAt
        );
    }
}
