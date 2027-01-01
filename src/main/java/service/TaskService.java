package service;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import model.Priority;
import model.Task;
import model.TodoList;
import repository.TaskRepository;

public class TaskService {
    private final ListService lists;
    private final TaskRepository tasks;

    public TaskService(ListService lists, TaskRepository tasks) {
        this.lists = lists;
        this.tasks = tasks;
    }

    public void addTask(int listId, String title, String priority, String due) {
        lists.getList(listId);
        String newTitle = parseTitle(title);
        Priority newPriority = parsePriority(priority);
        LocalDate newDue = due.isBlank() ? null : parseDue(due);
        tasks.save(new Task(tasks.nextId(), listId, newTitle, newPriority, newDue));
    }

    public List<Task> getTasks(int listId) {
        lists.getList(listId);
        return tasks.findByListId(listId);
    }

    public Task getTask(int taskId) {
        Task task = tasks.findById(taskId)
                .orElseThrow(() -> new IllegalArgumentException("Not found."));
        lists.getList(task.getListId());
        return task;
    }

    // blank = keep the current value, "-" = remove the due date
    public void editTask(int taskId, String title, String priority, String due) {
        Task task = getTask(taskId);
        if (task.isDone()) {
            throw new IllegalArgumentException("A completed task cannot be edited.");
        }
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
        tasks.save(task);
    }

    public void setDone(int taskId, boolean done) {
        Task task = getTask(taskId);
        if (task.isDone() == done) {
            throw new IllegalArgumentException("The task already has this status.");
        }
        task.setDone(done);
        tasks.save(task);
    }

    public void deleteTask(int taskId) {
        getTask(taskId);
        tasks.delete(taskId);
    }

    public List<Task> getOverdueTasks() {
        LocalDate today = LocalDate.now();
        List<Task> result = new ArrayList<>();
        for (TodoList list : lists.getLists()) {
            for (Task task : tasks.findByListId(list.getId())) {
                if (!task.isDone() && task.getDueDate() != null
                        && task.getDueDate().isBefore(today)) {
                    result.add(task);
                }
            }
        }
        result.sort(Comparator.comparing(Task::getDueDate).thenComparingInt(Task::getId));
        return result;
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
}