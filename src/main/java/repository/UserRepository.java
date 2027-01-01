package repository;

import java.util.Optional;
import model.User;

public interface UserRepository {
    /** Returns the user, or empty if none. Throws DataAccessException if data cannot be read. */
    Optional<User> findByUsername(String username);

    /** Inserts or replaces by username. Throws DataAccessException if data cannot be written. */
    void save(User user);
}