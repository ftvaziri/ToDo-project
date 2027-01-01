package service;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import model.Task;
import model.TodoList;
import model.User;

public class TodoService {
    private final AuthService auth;
    private final Map<Integer, TodoList> lists = new LinkedHashMap<>();
    private final Map<Integer, Task> tasks = new LinkedHashMap<>();
    private int nextListId = 1;

    public TodoService(AuthService auth) {
        this.auth = auth;
    }

    public void createList(String name) {
        String owner = currentUsername();
        String trimmed = name.strip();
        if (trimmed.isEmpty() || trimmed.length() > 40) {
            throw new IllegalArgumentException("List name must be 1 to 40 characters.");
        }
        for (TodoList list : getLists()) {
            if (list.getName().equals(trimmed)) {
                throw new IllegalArgumentException("You already have a list with this name.");
            }
        }
        int id = nextListId++;
        lists.put(id, new TodoList(id, owner, trimmed));
    }

    public List<TodoList> getLists() {
        String owner = currentUsername();
        List<TodoList> result = new ArrayList<>();
        for (TodoList list : lists.values()) {
            if (list.getOwnerUsername().equals(owner)) {
                result.add(list);
            }
        }
        return result;
    }

    public int countPending(int listId) {
        findOwnList(listId);
        int count = 0;
        for (Task task : tasks.values()) {
            if (task.getListId() == listId && !task.isDone()) {
                count++;
            }
        }
        return count;
    }

    public void deleteList(int listId) {
        findOwnList(listId);
        for (Task task : tasks.values()) {
            if (task.getListId() == listId) {
                throw new IllegalArgumentException("Cannot delete: the list is not empty.");
            }
        }
        lists.remove(listId);
    }

    private TodoList findOwnList(int listId) {
        String owner = currentUsername();
        TodoList list = lists.get(listId);
        if (list == null || !list.getOwnerUsername().equals(owner)) {
            throw new IllegalArgumentException("Not found.");
        }
        return list;
    }

    private String currentUsername() {
        User user = auth.getCurrentUser();
        if (user == null) {
            throw new IllegalArgumentException("Please log in first.");
        }
        return user.getUsername();
    }
}