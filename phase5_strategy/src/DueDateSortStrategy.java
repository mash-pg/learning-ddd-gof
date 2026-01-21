import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * 期限日順にソートする戦略
 * 期限が近い順（期限なしは最後）
 */
public class DueDateSortStrategy implements ToDoSortStrategy {

    @Override
    public List<ToDo> sort(List<ToDo> todos) {
        List<ToDo> sorted = new ArrayList<>(todos);
        sorted.sort((t1, t2) -> {
            // 期限なしは最後
            if (t1.getDueDate() == null && t2.getDueDate() == null) return 0;
            if (t1.getDueDate() == null) return 1;
            if (t2.getDueDate() == null) return -1;
            return t1.getDueDate().getValue().compareTo(t2.getDueDate().getValue());
        });
        return sorted;
    }

    @Override
    public String getDescription() {
        return "期限日順（近い順、期限なしは最後）";
    }
}
