package model;

import java.time.LocalDate;

public class Task {
    private final int id;
    private final int listId;
    private String title;
    private Priority priority;
    private LocalDate dueDate; // null = no due date
    private boolean done;

    public Task(int id, int listId, String title, Priority priority, LocalDate dueDate) {
        this.id = id;
        this.listId = listId;
        this.title = title;
        this.priority = priority;
        this.dueDate = dueDate;
    }

    public int getId() { return id; }
    public int getListId() { return listId; }
    public String getTitle() { return title; }
    public Priority getPriority() { return priority; }
    public LocalDate getDueDate() { return dueDate; }
    public boolean isDone() { return done; }

    public void setTitle(String title) { this.title = title; }
    public void setPriority(Priority priority) { this.priority = priority; }
    public void setDueDate(LocalDate dueDate) { this.dueDate = dueDate; }
    public void setDone(boolean done) { this.done = done; }
}