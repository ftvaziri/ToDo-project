package cli;

import java.util.Scanner;
import service.AuthService;
import java.util.List;
import model.TodoList;
import service.TodoService;
import model.Task;
import repository.DataAccessException;

public class ConsoleApp {
    private final Scanner scanner = new Scanner(System.in);
    private final AuthService auth;
    private final TodoService todo;

    public ConsoleApp(AuthService auth, TodoService todo) {
        this.auth = auth;
        this.todo = todo;
    }

    public void run() {
        while (true) {
            boolean guest = auth.getCurrentUser() == null;
            System.out.println(guest
                    ? "\n1) Register  2) Login  0) Exit"
                    : "\n1) Logout  2) New list  3) My lists  4) Delete list"
                      + "\n5) Add task  6) Show tasks  7) Edit task  8) Change status"
                      + "\n9) Delete task   10) Overdue tasks 0) Exit");
            String choice = ask("> ");
            if (choice.equals("0")) return;
            try {
                if (guest && choice.equals("1")) {
                    auth.register(ask("Username: "), ask("Password: "));
                    System.out.println("Account created.");
                } else if (guest && choice.equals("2")) {
                    auth.login(ask("Username: "), ask("Password: "));
                    System.out.println("Logged in.");
                } else if (!guest && choice.equals("1")) {
                    auth.logout();
                    System.out.println("Logged out.");
                                } else if (!guest && choice.equals("2")) {
                    todo.createList(ask("List name: "));
                    System.out.println("List created.");
                } else if (!guest && choice.equals("3")) {
                    showLists();
                } else if (!guest && choice.equals("4")) {
                    todo.deleteList(askId("List id: "));
                    System.out.println("List deleted.");
                                } else if (!guest && choice.equals("5")) {
                    todo.addTask(askId("List id: "), ask("Title: "),
                            ask("Priority (1=low, 2=medium, 3=high): "),
                            ask("Due date (YYYY-MM-DD, empty = none): "));
                    System.out.println("Task added.");
                } else if (!guest && choice.equals("6")) {
                    showTasks(askId("List id: "));
                } else if (!guest && choice.equals("7")) {
                    int id = askId("Task id: ");
                    todo.getTask(id);
                    todo.editTask(id, ask("New title (empty = keep): "),
                            ask("New priority 1-3 (empty = keep): "),
                            ask("New due date (empty = keep, - = remove): "));
                    System.out.println("Task updated.");
                } else if (!guest && choice.equals("8")) {
                    int id = askId("Task id: ");
                    todo.getTask(id);
                    String status = ask("1=done, 2=not done: ");
                    if (status.equals("1") || status.equals("2")) {
                        todo.setDone(id, status.equals("1"));
                        System.out.println("Status changed.");
                    } else {
                        System.out.println("Invalid choice.");
                    }
                } else if (!guest && choice.equals("9")) {
                    int id = askId("Task id: ");
                    todo.getTask(id);
                    if (ask("Delete this task? (y/n): ").equalsIgnoreCase("y")) {
                        todo.deleteTask(id);
                        System.out.println("Task deleted.");
                    } else {
                        System.out.println("Cancelled.");
                    }
                } else if (!guest && choice.equals("10")) {
                    showOverdue();
                } else {
                    System.out.println("Invalid choice.");
                }
            } catch (IllegalArgumentException | DataAccessException e) {
                System.out.println(e.getMessage());
            }
        }
    }

    private String ask(String prompt) {
        System.out.print(prompt);
        return scanner.nextLine();
    }

        private void showLists() {
        List<TodoList> lists = todo.getLists();
        if (lists.isEmpty()) {
            System.out.println("You have no lists.");
        }
        for (TodoList list : lists) {
            System.out.println(list.getId() + ". " + list.getName()
                    + " (pending: " + todo.countPending(list.getId()) + ")");
        }
    }

    private int askId(String prompt) {
        try {
            return Integer.parseInt(ask(prompt).strip());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Not found.");
        }
    }

    private void showTasks(int listId) {
        List<Task> tasks = todo.getTasks(listId);
        if (tasks.isEmpty()) {
            System.out.println("This list is empty.");
        }
        for (Task task : tasks) {
            String due = task.getDueDate() == null ? "No due date" : task.getDueDate().toString();
            System.out.println(task.getId() + ". " + task.getTitle()
                    + " | " + task.getPriority() + " | " + due
                    + " | " + (task.isDone() ? "Done" : "Not done"));
        }
    }    

    private void showOverdue() {
        List<Task> tasks = todo.getOverdueTasks();
        if (tasks.isEmpty()) {
            System.out.println("No overdue tasks.");
        }
        for (Task task : tasks) {
            System.out.println(task.getId() + ". " + task.getTitle()
                    + " | " + todo.getListName(task.getListId())
                    + " | " + task.getDueDate());
        }
    }
}