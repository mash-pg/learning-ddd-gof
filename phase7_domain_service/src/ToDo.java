/**
 * Phase 7: 担当者を持つToDo
 */
public class ToDo {
    private final int id;
    private TaskTitle title;
    private DueDate dueDate;
    private Priority priority;
    private boolean completed;
    private UserId assigneeId;  // 担当者

    public ToDo(int id, TaskTitle title, DueDate dueDate, Priority priority) {
        if (title == null) throw new IllegalArgumentException("タイトルは必須です");
        if (priority == null) throw new IllegalArgumentException("優先度は必須です");
        this.id = id;
        this.title = title;
        this.dueDate = dueDate;
        this.priority = priority;
        this.completed = false;
        this.assigneeId = null;  // 初期は未アサイン
    }

    public void complete() {
        if (this.completed) throw new IllegalStateException("既に完了しています");
        this.completed = true;
    }

    public void reopen() {
        if (!this.completed) throw new IllegalStateException("完了していません");
        this.completed = false;
    }

    /**
     * 担当者をアサインする
     * ※ルールチェックはドメインサービスで行う
     */
    public void assignTo(UserId userId) {
        this.assigneeId = userId;
    }

    /**
     * 担当者を解除する
     */
    public void unassign() {
        this.assigneeId = null;
    }

    public boolean isAssigned() {
        return assigneeId != null;
    }

    public boolean isAssignedTo(UserId userId) {
        return assigneeId != null && assigneeId.equals(userId);
    }

    public boolean canDelete() { return this.completed; }

    public int getId() { return id; }
    public TaskTitle getTitle() { return title; }
    public DueDate getDueDate() { return dueDate; }
    public Priority getPriority() { return priority; }
    public boolean isCompleted() { return completed; }
    public UserId getAssigneeId() { return assigneeId; }

    @Override
    public String toString() {
        String status = completed ? "[完了]" : "[未完了]";
        String due = dueDate != null ? " 期限:" + dueDate : "";
        String assignee = assigneeId != null ? " 担当:" + assigneeId : " [未アサイン]";
        return status + " " + priority + " " + title + due + assignee;
    }
}
