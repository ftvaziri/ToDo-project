import cli.ConsoleApp;
import service.AuthService;
import service.TodoService;

public class Main {
    public static void main(String[] args) {
        AuthService auth = new AuthService();
        new ConsoleApp(auth, new TodoService(auth)).run();    }
}