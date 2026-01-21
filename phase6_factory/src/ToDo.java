public class ToDo {
    private final int id;
    private final ToDoType type;
    private TaskTitle title;
    private DueDate dueDate;
    private Priority priority;
    private boolean completed;

    // パッケージプライベート：Factoryからのみ生成可能
    ToDo(int id, ToDoType type, TaskTitle title, DueDate dueDate, Priority priority) {
        if (title == null) throw new IllegalArgumentException("タイトルは必須です");
        if (type == null) throw new IllegalArgumentException("タイプは必須です");
        if (priority == null) throw new IllegalArgumentException("優先度は必須です");
        this.id = id;
        this.type = type;
        this.title = title;
        this.dueDate = dueDate;
        this.priority = priority;
        this.completed = false;
    }

    public void complete() {
        if (this.completed) throw new IllegalStateException("既に完了しています");
        this.completed = true;
    }

    public void reopen() {
        if (!this.completed) throw new IllegalStateException("完了していません");
        this.completed = false;
    }

    public void changeTitle(TaskTitle newTitle) {
        if (this.completed) throw new IllegalStateException("完了済みは変更不可");
        if (newTitle == null) throw new IllegalArgumentException("タイトルは必須");
        this.title = newTitle;
    }

    public boolean canDelete() { return this.completed; }

    public int getId() { return id; }
    public ToDoType getType() { return type; }
    public TaskTitle getTitle() { return title; }
    public DueDate getDueDate() { return dueDate; }
    public Priority getPriority() { return priority; }
    public boolean isCompleted() { return completed; }

    @Override
    public String toString() {
        String status = completed ? "[完了]" : "[未完了]";
        String due = dueDate != null ? " 期限:" + dueDate : "";
        return status + " " + priority + " [" + type.getDisplayName() + "] " + title + due;
    }
}
