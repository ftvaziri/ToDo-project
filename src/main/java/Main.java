import cli.ConsoleApp;
import repository.memory.InMemoryTaskRepository;
import repository.memory.InMemoryTodoListRepository;
import repository.memory.InMemoryUserRepository;
import service.AuthService;
import service.ListService;
import service.Pbkdf2PasswordHasher;
import service.TaskService;

public class Main {
    public static void main(String[] args) {
        var taskRepo = new InMemoryTaskRepository();
        AuthService auth = new AuthService(new InMemoryUserRepository(), new Pbkdf2PasswordHasher());
        ListService lists = new ListService(auth, new InMemoryTodoListRepository(), taskRepo);
        new ConsoleApp(auth, lists, new TaskService(lists, taskRepo)).run();
    }
}