/**
 * 値オブジェクト: 優先度（列挙型）
 *
 * 【特徴】
 * - 取りうる値が限定されている
 * - 不正な値が入り込む余地がない
 * - 振る舞いを持てる
 */
public enum Priority {
    HIGH("高", 1),
    MEDIUM("中", 2),
    LOW("低", 3);

    private final String displayName;
    private final int sortOrder;

    Priority(String displayName, int sortOrder) {
        this.displayName = displayName;
        this.sortOrder = sortOrder;
    }

    public String getDisplayName() {
        return displayName;
    }

    public int getSortOrder() {
        return sortOrder;
    }

    /**
     * この優先度は高優先度か？
     */
    public boolean isHighPriority() {
        return this == HIGH;
    }

    /**
     * 他の優先度より高いか？
     */
    public boolean isHigherThan(Priority other) {
        return this.sortOrder < other.sortOrder;
    }

    @Override
    public String toString() {
        return "[" + displayName + "]";
    }
}
