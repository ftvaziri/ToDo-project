package cli;

import java.util.List;
import java.util.Scanner;
import model.Task;
import model.TodoList;
import repository.DataAccessException;
import service.AuthService;
import service.ListService;
import service.TaskService;

public class ConsoleApp {
    private final Scanner scanner = new Scanner(System.in);
    private final AuthService auth;
    private final ListService lists;
    private final TaskService tasks;

    public ConsoleApp(AuthService auth, ListService lists, TaskService tasks) {
        this.auth = auth;
        this.lists = lists;
        this.tasks = tasks;
    }

    public void run() {
        while (true) {
            boolean guest = auth.getCurrentUser() == null;
            System.out.println(guest
                    ? "\n1) Register  2) Login  0) Exit"
                    : "\n1) Logout  2) New list  3) My lists  4) Delete list"
                    + "\n5) Add task  6) Show tasks  7) Edit task  8) Change status"
                    + "\n9) Delete task  10) Overdue tasks  0) Exit");
            String choice = ask("> ");
            if (choice.equals("0")) return;
            try {
                if (guest) {
                    handleGuest(choice);
                } else {
                    handleUser(choice);
                }
            } catch (IllegalArgumentException | DataAccessException e) {
                System.out.println(e.getMessage());
            }
        }
    }

    private void handleGuest(String choice) {
        switch (choice) {
            case "1" -> {
                auth.register(ask("Username: "), ask("Password: "));
                System.out.println("Account created.");
            }
            case "2" -> {
                auth.login(ask("Username: "), ask("Password: "));
                System.out.println("Logged in.");
            }
            default -> System.out.println("Invalid choice.");
        }
    }

    private void handleUser(String choice) {
        switch (choice) {
            case "1" -> {
                auth.logout();
                System.out.println("Logged out.");
            }
            case "2" -> {
                lists.createList(ask("List name: "));
                System.out.println("List created.");
            }
            case "3" -> showLists();
            case "4" -> {
                lists.deleteList(askId("List id: "));
                System.out.println("List deleted.");
            }
            case "5" -> addTask();
            case "6" -> showTasks(askId("List id: "));
            case "7" -> editTask();
            case "8" -> changeStatus();
            case "9" -> deleteTask();
            case "10" -> showOverdue();
            default -> System.out.println("Invalid choice.");
        }
    }

    private void addTask() {
        int listId = askId("List id: ");
        lists.getList(listId);
        tasks.addTask(listId, ask("Title: "),
                ask("Priority (1=low, 2=medium, 3=high): "),
                ask("Due date (YYYY-MM-DD, empty = none): "));
        System.out.println("Task added.");
    }

    private void editTask() {
        int id = askId("Task id: ");
        tasks.getTask(id);
        tasks.editTask(id, ask("New title (empty = keep): "),
                ask("New priority 1-3 (empty = keep): "),
                ask("New due date (empty = keep, - = remove): "));
        System.out.println("Task updated.");
    }

    private void changeStatus() {
        int id = askId("Task id: ");
        tasks.getTask(id);
        String status = ask("1=done, 2=not done: ");
        if (status.equals("1") || status.equals("2")) {
            tasks.setDone(id, status.equals("1"));
            System.out.println("Status changed.");
        } else {
            System.out.println("Invalid choice.");
        }
    }

    private void deleteTask() {
        int id = askId("Task id: ");
        tasks.getTask(id);
        if (ask("Delete this task? (y/n): ").equalsIgnoreCase("y")) {
            tasks.deleteTask(id);
            System.out.println("Task deleted.");
        } else {
            System.out.println("Cancelled.");
        }
    }

    private void showLists() {
        List<TodoList> items = lists.getLists();
        if (items.isEmpty()) {
            System.out.println("You have no lists.");
        }
        for (TodoList list : items) {
            System.out.println(list.getId() + ". " + list.getName()
                    + " (pending: " + lists.countPending(list.getId()) + ")");
        }
    }

    private void showTasks(int listId) {
        List<Task> items = tasks.getTasks(listId);
        if (items.isEmpty()) {
            System.out.println("This list is empty.");
        }
        for (Task task : items) {
            String due = task.getDueDate() == null ? "No due date" : task.getDueDate().toString();
            System.out.println(task.getId() + ". " + task.getTitle()
                    + " | " + task.getPriority() + " | " + due
                    + " | " + (task.isDone() ? "Done" : "Not done"));
        }
    }

    private void showOverdue() {
        List<Task> items = tasks.getOverdueTasks();
        if (items.isEmpty()) {
            System.out.println("No overdue tasks.");
        }
        for (Task task : items) {
            System.out.println(task.getId() + ". " + task.getTitle()
                    + " | " + lists.getListName(task.getListId())
                    + " | " + task.getDueDate());
        }
    }

    private int askId(String prompt) {
        try {
            return Integer.parseInt(ask(prompt).strip());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Not found.");
        }
    }

    private String ask(String prompt) {
        System.out.print(prompt);
        return scanner.nextLine();
    }
}