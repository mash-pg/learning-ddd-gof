import java.util.List;
import java.util.Optional;

public interface ToDoRepository {
    int nextId();
    void save(ToDo todo);
    Optional<ToDo> findById(int id);
    List<ToDo> findAll();
    List<ToDo> findByAssignee(UserId userId);
    int countByAssignee(UserId userId);
    void delete(int id);
}
