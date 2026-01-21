import java.time.LocalDate;
import java.util.Objects;

public final class DueDate {
    private final LocalDate value;

    public DueDate(LocalDate value) {
        if (value == null) {
            throw new IllegalArgumentException("期限日は必須です");
        }
        if (value.isBefore(LocalDate.now())) {
            throw new IllegalArgumentException("過去の日付は設定できません");
        }
        this.value = value;
    }

    public static DueDate daysFromNow(int days) {
        if (days < 0) {
            throw new IllegalArgumentException("日数は0以上を指定してください");
        }
        return new DueDate(LocalDate.now().plusDays(days));
    }

    public boolean isOverdue() {
        return value.isBefore(LocalDate.now());
    }

    public boolean isDueToday() {
        return value.equals(LocalDate.now());
    }

    public LocalDate getValue() {
        return value;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        DueDate dueDate = (DueDate) o;
        return Objects.equals(value, dueDate.value);
    }

    @Override
    public int hashCode() {
        return Objects.hash(value);
    }

    @Override
    public String toString() {
        return value.toString();
    }
}
