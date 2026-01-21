import java.util.*;

public class InMemoryUserRepository implements UserRepository {
    private Map<Integer, User> storage = new HashMap<>();
    private int currentId = 0;

    @Override
    public int nextId() { return ++currentId; }

    @Override
    public void save(User user) { storage.put(user.getId().getValue(), user); }

    @Override
    public Optional<User> findById(UserId id) {
        return Optional.ofNullable(storage.get(id.getValue()));
    }

    @Override
    public List<User> findAll() { return new ArrayList<>(storage.values()); }
}
