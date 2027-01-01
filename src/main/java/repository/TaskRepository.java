package repository;

import java.util.List;
import java.util.Optional;
import model.Task;

/** Every method throws DataAccessException if the data cannot be accessed. */
public interface TaskRepository {
    /** Returns a new unique id. */
    int nextId();

    /** Inserts or replaces by id. */
    void save(Task task);

    /** Returns the task, or empty if none. */
    Optional<Task> findById(int id);

    /** Returns the list's tasks in creation order; empty list if none. */
    List<Task> findByListId(int listId);

    /** Removes the task; does nothing if the id does not exist. */
    void delete(int id);
}