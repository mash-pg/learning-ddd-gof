/**
 * ユーザーエンティティ
 */
public class User {
    private final UserId id;
    private String name;
    private int maxTasks;  // 最大担当タスク数

    public User(UserId id, String name, int maxTasks) {
        if (id == null) throw new IllegalArgumentException("IDは必須です");
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("名前は必須です");
        }
        if (maxTasks <= 0) {
            throw new IllegalArgumentException("最大タスク数は1以上です");
        }
        this.id = id;
        this.name = name.trim();
        this.maxTasks = maxTasks;
    }

    public UserId getId() { return id; }
    public String getName() { return name; }
    public int getMaxTasks() { return maxTasks; }

    @Override
    public String toString() {
        return name + "(最大" + maxTasks + "件)";
    }
}
