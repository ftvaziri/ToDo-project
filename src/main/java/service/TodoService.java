package service;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import model.Task;
import model.TodoList;
import model.User;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import model.Priority;
import java.util.Comparator;

public class TodoService {
    private final AuthService auth;
    private final Map<Integer, TodoList> lists = new LinkedHashMap<>();
    private final Map<Integer, Task> tasks = new LinkedHashMap<>();
    private int nextListId = 1;
    private int nextTaskId = 1;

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

        public void addTask(int listId, String title, String priority, String due) {
        findOwnList(listId);
        String newTitle = parseTitle(title);
        Priority newPriority = parsePriority(priority);
        LocalDate newDue = due.isBlank() ? null : parseDue(due);
        int id = nextTaskId++;
        tasks.put(id, new Task(id, listId, newTitle, newPriority, newDue));
    }

    public List<Task> getTasks(int listId) {
        findOwnList(listId);
        List<Task> result = new ArrayList<>();
        for (Task task : tasks.values()) {
            if (task.getListId() == listId) {
                result.add(task);
            }
        }
        return result;
    }

    public Task getTask(int taskId) {
        String owner = currentUsername();
        Task task = tasks.get(taskId);
        if (task == null || !lists.get(task.getListId()).getOwnerUsername().equals(owner)) {
            throw new IllegalArgumentException("Not found.");
        }
        return task;
    }

    // blank = keep the current value, "-" = remove the due date
    public void editTask(int taskId, String title, String priority, String due) {
        Task task = getTask(taskId);
        if (task.isDone()) {
            throw new IllegalArgumentException("A completed task cannot be edited.");
        }
        // validate everything before changing anything
        String newTitle = title.isBlank() ? task.getTitle() : parseTitle(title);
        Priority newPriority = priority.isBlank() ? task.getPriority() : parsePriority(priority);
        LocalDate newDue = task.getDueDate();
        if (due.strip().equals("-")) {
            newDue = null;
        } else if (!due.isBlank()) {
            newDue = parseDue(due);
        }
        task.setTitle(newTitle);
        task.setPriority(newPriority);
        task.setDueDate(newDue);
    }

    public void setDone(int taskId, boolean done) {
        Task task = getTask(taskId);
        if (task.isDone() == done) {
            throw new IllegalArgumentException("The task already has this status.");
        }
        task.setDone(done);
    }

    public void deleteTask(int taskId) {
        getTask(taskId);
        tasks.remove(taskId);
    }

    private String parseTitle(String title) {
        String trimmed = title.strip();
        if (trimmed.isEmpty() || trimmed.length() > 80) {
            throw new IllegalArgumentException("Title must be 1 to 80 characters.");
        }
        return trimmed;
    }

    private Priority parsePriority(String priority) {
        return switch (priority.strip()) {
            case "1" -> Priority.LOW;
            case "2" -> Priority.MEDIUM;
            case "3" -> Priority.HIGH;
            default -> throw new IllegalArgumentException("Priority must be 1, 2 or 3.");
        };
    }

    private LocalDate parseDue(String due) {
        try {
            LocalDate date = LocalDate.parse(due.strip());
            if (date.isBefore(LocalDate.now())) {
                throw new IllegalArgumentException("Due date cannot be in the past.");
            }
            return date;
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("Invalid date. Use YYYY-MM-DD.");
        }
    }

        public List<Task> getOverdueTasks() {
        String owner = currentUsername();
        LocalDate today = LocalDate.now();
        List<Task> result = new ArrayList<>();
        for (Task task : tasks.values()) {
            if (lists.get(task.getListId()).getOwnerUsername().equals(owner)
                    && !task.isDone()
                    && task.getDueDate() != null
                    && task.getDueDate().isBefore(today)) {
                result.add(task);
            }
        }
        result.sort(Comparator.comparing(Task::getDueDate).thenComparingInt(Task::getId));
        return result;
    }

    public String getListName(int listId) {
        return findOwnList(listId).getName();
    }
}