package model;

public class TodoList {
    private final int id;
    private final String ownerUsername;
    private final String name;

    public TodoList(int id, String ownerUsername, String name) {
        this.id = id;
        this.ownerUsername = ownerUsername;
        this.name = name;
    }

    public int getId() { return id; }
    public String getOwnerUsername() { return ownerUsername; }
    public String getName() { return name; }
}