package repository;

import java.util.List;
import java.util.Optional;
import model.TodoList;

/** Every method throws DataAccessException if the data cannot be accessed. */
public interface TodoListRepository {
    /** Returns a new unique id. */
    int nextId();

    /** Inserts or replaces by id. */
    void save(TodoList list);

    /** Returns the list, or empty if none. */
    Optional<TodoList> findById(int id);

    /** Returns the owner's lists in creation order; empty list if none. */
    List<TodoList> findByOwner(String username);

    /** Removes the list; does nothing if the id does not exist. */
    void delete(int id);
}