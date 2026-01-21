import java.util.Objects;

public final class TaskTitle {
    private static final int MAX_LENGTH = 50;
    private final String value;

    public TaskTitle(String value) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException("タイトルは必須です");
        }
        String trimmed = value.trim();
        if (trimmed.length() > MAX_LENGTH) {
            throw new IllegalArgumentException(
                "タイトルは" + MAX_LENGTH + "文字以内です（現在: " + trimmed.length() + "文字）"
            );
        }
        this.value = trimmed;
    }

    public String getValue() {
        return value;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        TaskTitle taskTitle = (TaskTitle) o;
        return Objects.equals(value, taskTitle.value);
    }

    @Override
    public int hashCode() {
        return Objects.hash(value);
    }

    @Override
    public String toString() {
        return value;
    }
}
