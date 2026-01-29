public class ToDo {
    private final int id;
    private TaskTitle title;
    private DueDate dueDate;
    private Priority priority;
    private boolean completed;
    private boolean deleted = false;

    public ToDo(int id, TaskTitle title, DueDate dueDate, Priority priority) {
        if (title == null) {
            throw new IllegalArgumentException("タイトルは必須です");
        }
        if (priority == null) {
            throw new IllegalArgumentException("優先度は必須です");
        }
        this.id = id;
        this.title = title;
        this.dueDate = dueDate;
        this.priority = priority;
        this.completed = false;
        this.deleted = false;
    }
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

    //代替案
    public void markAsDeleted() {
    	if(!this.canDelete()) {
    		throw new IllegalArgumentException("未完了のタスクは削除できません");
    	}
    }
    
    public boolean canDelete() {
        return this.completed;
    }

    public int getId() { return id; }
    public TaskTitle getTitle() { return title; }
    public DueDate getDueDate() { return dueDate; }
    public Priority getPriority() { return priority; }
    public boolean isCompleted() { return completed; }

    @Override
    public String toString() {
        String status = completed ? "[完了]" : "[未完了]";
        String due = dueDate != null ? " 期限:" + dueDate : "";
        return status + " " + priority + " " + title + due;
    }
}
