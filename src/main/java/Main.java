import cli.ConsoleApp;
import repository.memory.InMemoryTaskRepository;
import repository.memory.InMemoryTodoListRepository;
import repository.memory.InMemoryUserRepository;
import service.AuthService;
import service.TodoService;

public class Main {
    public static void main(String[] args) {
        AuthService auth = new AuthService(new InMemoryUserRepository());
        TodoService todo = new TodoService(auth,
                new InMemoryTodoListRepository(), new InMemoryTaskRepository());
        new ConsoleApp(auth, todo).run();
    }
}