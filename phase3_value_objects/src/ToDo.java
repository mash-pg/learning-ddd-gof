/**
 * Phase 3: 値オブジェクトを使ったエンティティ
 *
 * 【改善点】
 * - String title → TaskTitle（型で意味を表現）
 * - LocalDate dueDate → DueDate（ルールを内包）
 * - int priority → Priority（列挙型で安全）
 */
public class ToDo {
    private final int id;
    private TaskTitle title;	
    private DueDate dueDate;
    private Priority priority;
    private boolean completed;

    public ToDo(int id, TaskTitle title, DueDate dueDate, Priority priority) {
        if (title == null) {
            throw new IllegalArgumentException("タイトルは必須です");
        }
        if (priority == null) {
            throw new IllegalArgumentException("優先度は必須です");
        }
        // dueDateはnull許可（期限なしタスク）

        this.id = id;
        this.title = title;
        this.dueDate = dueDate;
        this.priority = priority;
        this.completed = false;
    }

    // ========== ビジネスロジック ==========

    public void complete() {
        if (this.completed) {
            throw new IllegalStateException("既に完了しています");
        }
        this.completed = true;
    }

    public void reopen() {
        if (!this.completed) {
            throw new IllegalStateException("完了していないタスクは再開できません");
        }
        this.completed = false;
    }

    public void changeTitle(TaskTitle newTitle) {
        if (this.completed) {
            throw new IllegalStateException("完了済みタスクのタイトルは変更できません");
        }
        if (newTitle == null) {
            throw new IllegalArgumentException("タイトルは必須です");
        }
        this.title = newTitle;
    }

    public void changePriority(Priority newPriority) {
        if (this.completed) {
            throw new IllegalStateException("完了済みタスクの優先度は変更できません");
        }
        if (newPriority == null) {
            throw new IllegalArgumentException("優先度は必須です");
        }
        this.priority = newPriority;
    }

    public void setDueDate(DueDate newDueDate) {
        if (this.completed) {
            throw new IllegalStateException("完了済みタスクの期限は変更できません");
        }
        this.dueDate = newDueDate;  // nullを許可（期限なしに変更）
    }

    /**
     * 期限切れかどうか
     */
    public boolean isOverdue() {
        if (dueDate == null || completed) {
            return false;
        }
        return dueDate.isOverdue();
    }

    /**
     * 緊急タスクかどうか（高優先度かつ今日が期限）
     */
    public boolean isUrgent() {
        if (completed || dueDate == null) {
            return false;
        }
        return priority.isHighPriority() && dueDate.isDueToday();
    }

    public boolean canDelete() {
        return this.completed;
    }

    // ========== 参照用メソッド ==========

    public int getId() {
        return id;
    }

    public TaskTitle getTitle() {
        return title;
    }

    public DueDate getDueDate() {
        return dueDate;
    }

    public Priority getPriority() {
        return priority;
    }

    public boolean isCompleted() {
        return completed;
    }

    @Override
    public String toString() {
        String status = completed ? "[完了]" : "[未完了]";
        String due = dueDate != null ? " 期限:" + dueDate : "";
        return status + " " + priority + " " + title + due;
    }
}
