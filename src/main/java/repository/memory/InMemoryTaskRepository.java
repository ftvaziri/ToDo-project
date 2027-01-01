package repository.memory;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import model.Task;
import repository.TaskRepository;

public class InMemoryTaskRepository implements TaskRepository {
    private final Map<Integer, Task> tasks = new LinkedHashMap<>();
    private int lastId = 0;

    public int nextId() { return ++lastId; }

    public void save(Task task) { tasks.put(task.getId(), task); }

    public Optional<Task> findById(int id) {
        return Optional.ofNullable(tasks.get(id));
    }

    public List<Task> findByListId(int listId) {
        return tasks.values().stream()
                .filter(task -> task.getListId() == listId)
                .toList();
    }

    public void delete(int id) { tasks.remove(id); }
}