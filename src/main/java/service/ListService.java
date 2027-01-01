package service;

import java.util.List;
import model.TodoList;
import repository.TaskRepository;
import repository.TodoListRepository;

public class ListService {
    private final CurrentUser user;
    private final TodoListRepository lists;
    private final TaskRepository tasks;

    public ListService(CurrentUser user, TodoListRepository lists, TaskRepository tasks) {
        this.user = user;
        this.lists = lists;
        this.tasks = tasks;
    }

    public void createList(String name) {
        String owner = user.requireUsername();
        String trimmed = name.strip();
        if (trimmed.isEmpty() || trimmed.length() > 40) {
            throw new IllegalArgumentException("List name must be 1 to 40 characters.");
        }
        if (getLists().stream().anyMatch(l -> l.getName().equals(trimmed))) {
            throw new IllegalArgumentException("You already have a list with this name.");
        }
        lists.save(new TodoList(lists.nextId(), owner, trimmed));
    }

    public List<TodoList> getLists() {
        return lists.findByOwner(user.requireUsername());
    }

    public TodoList getList(int listId) {
        String owner = user.requireUsername();
        return lists.findById(listId)
                .filter(l -> l.getOwnerUsername().equals(owner))
                .orElseThrow(() -> new IllegalArgumentException("Not found."));
    }

    public String getListName(int listId) {
        return getList(listId).getName();
    }

    public int countPending(int listId) {
        getList(listId);
        return (int) tasks.findByListId(listId).stream()
                .filter(t -> !t.isDone())
                .count();
    }

    public void deleteList(int listId) {
        getList(listId);
        if (!tasks.findByListId(listId).isEmpty()) {
            throw new IllegalArgumentException("Cannot delete: the list is not empty.");
        }
        lists.delete(listId);
    }
}