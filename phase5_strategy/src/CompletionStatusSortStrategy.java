import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * 完了状態でソートする戦略
 * 未完了 → 完了 の順
 */
public class CompletionStatusSortStrategy implements ToDoSortStrategy {

    @Override
    public List<ToDo> sort(List<ToDo> todos) {
        List<ToDo> sorted = new ArrayList<>(todos);
        sorted.sort(Comparator.comparing(ToDo::isCompleted));
        return sorted;
    }

    @Override
    public String getDescription() {
        return "完了状態順（未完了→完了）";
    }
}
