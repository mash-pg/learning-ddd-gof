import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * 優先度順にソートする戦略
 * HIGH → MEDIUM → LOW の順
 */
public class PrioritySortStrategy implements ToDoSortStrategy {

    @Override
    public List<ToDo> sort(List<ToDo> todos) {
        List<ToDo> sorted = new ArrayList<>(todos);
        sorted.sort(Comparator.comparingInt(t -> t.getPriority().getSortOrder()));
        return sorted;
    }

    @Override
    public String getDescription() {
        return "優先度順（高→中→低）";
    }
}
