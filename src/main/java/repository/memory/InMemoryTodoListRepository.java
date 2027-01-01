package repository.memory;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import model.TodoList;
import repository.TodoListRepository;

public class InMemoryTodoListRepository implements TodoListRepository {
    private final Map<Integer, TodoList> lists = new LinkedHashMap<>();
    private int lastId = 0;

    public int nextId() { return ++lastId; }

    public void save(TodoList list) { lists.put(list.getId(), list); }

    public Optional<TodoList> findById(int id) {
        return Optional.ofNullable(lists.get(id));
    }

    public List<TodoList> findByOwner(String username) {
        return lists.values().stream()
                .filter(list -> list.getOwnerUsername().equals(username))
                .toList();
    }

    public void delete(int id) { lists.remove(id); }
}