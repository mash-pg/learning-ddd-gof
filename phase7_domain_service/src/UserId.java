import java.util.Objects;

/**
 * ユーザーIDを表す値オブジェクト
 */
public final class UserId {
    private final int value;

    public UserId(int value) {
        if (value <= 0) {
            throw new IllegalArgumentException("ユーザーIDは正の数である必要があります");
        }
        this.value = value;
    }

    public int getValue() { return value; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        return value == ((UserId) o).value;
    }

    @Override
    public int hashCode() { return Objects.hash(value); }

    @Override
    public String toString() { return String.valueOf(value); }
}
