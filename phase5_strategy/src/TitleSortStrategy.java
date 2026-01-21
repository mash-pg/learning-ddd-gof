import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * タイトルのアルファベット順にソートする戦略
 */
public class TitleSortStrategy implements ToDoSortStrategy {

    @Override
    public List<ToDo> sort(List<ToDo> todos) {
        List<ToDo> sorted = new ArrayList<>(todos);
        sorted.sort(Comparator.comparing(t -> t.getTitle().getValue()));
        return sorted;
    }

    @Override
    public String getDescription() {
        return "タイトル順（アルファベット/五十音順）";
    }
}
