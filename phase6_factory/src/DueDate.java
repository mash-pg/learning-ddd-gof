import java.time.LocalDate;
import java.util.Objects;

public final class DueDate {
    private final LocalDate value;

    public DueDate(LocalDate value) {
        if (value == null) throw new IllegalArgumentException("期限日は必須です");
        this.value = value;
    }

    public static DueDate daysFromNow(int days) {
        return new DueDate(LocalDate.now().plusDays(days));
    }

    public static DueDate today() {
        return new DueDate(LocalDate.now());
    }

    public boolean isOverdue() { return value.isBefore(LocalDate.now()); }
    public boolean isDueToday() { return value.equals(LocalDate.now()); }
    public LocalDate getValue() { return value; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        return Objects.equals(value, ((DueDate) o).value);
    }

    @Override
    public int hashCode() { return Objects.hash(value); }

    @Override
    public String toString() { return value.toString(); }
}
