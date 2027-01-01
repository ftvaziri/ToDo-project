package cli;

import java.util.Scanner;
import service.AuthService;

public class ConsoleApp {
    private final Scanner scanner = new Scanner(System.in);
    private final AuthService auth;

    public ConsoleApp(AuthService auth) {
        this.auth = auth;
    }

    public void run() {
        while (true) {
            boolean guest = auth.getCurrentUser() == null;
            System.out.println(guest
                    ? "\n1) Register  2) Login  0) Exit"
                    : "\n1) Logout  0) Exit");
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
}