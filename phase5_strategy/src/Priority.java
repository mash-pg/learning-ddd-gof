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

    public String getDisplayName() { return displayName; }
    public int getSortOrder() { return sortOrder; }
    public boolean isHighPriority() { return this == HIGH; }

    @Override
    public String toString() { return "[" + displayName + "]"; }
}
