package cli;

import java.util.Scanner;
import service.AuthService;
import java.util.List;
import model.TodoList;
import service.TodoService;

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
                    : "\n1) Logout  2) New list  3) My lists  4) Delete list  0) Exit");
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
                } else {
                    System.out.println("Invalid choice.");
                }
            } catch (IllegalArgumentException e) {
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
}