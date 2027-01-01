import cli.ConsoleApp;
import service.AuthService;

public class Main {
    public static void main(String[] args) {
        new ConsoleApp(new AuthService()).run();
    }
}