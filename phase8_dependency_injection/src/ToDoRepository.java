import java.util.List;
import java.util.Optional;

public interface ToDoRepository {
    int nextId();
    void save(ToDo todo);
    Optional<ToDo> findById(int id);
    List<ToDo> findAll();
    void delete(int id);
}
