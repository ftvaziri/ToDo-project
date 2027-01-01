package repository.memory;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import model.User;
import repository.UserRepository;

public class InMemoryUserRepository implements UserRepository {
    private final Map<String, User> users = new HashMap<>();

    public Optional<User> findByUsername(String username) {
        return Optional.ofNullable(users.get(username));
    }

    public void save(User user) {
        users.put(user.getUsername(), user);
    }
}