package service;

import model.User;
import repository.UserRepository;

public class AuthService implements CurrentUser {
    private final UserRepository users;
    private final PasswordHasher hasher;
    private User currentUser; // null = guest

    // constructor
    public AuthService(UserRepository users, PasswordHasher hasher) {
        this.users = users;
        this.hasher = hasher;
    }

    public void register(String username, String password) {
        String name = username.strip();
        if (name.isEmpty() || password.isEmpty()) {
            throw new IllegalArgumentException("Username and password are required.");
        }
        if (users.findByUsername(name).isPresent()) {
            throw new IllegalArgumentException("Username is already taken.");
        }
        if (password.length() < 8) {
            throw new IllegalArgumentException("Password must be at least 8 characters.");
        }
        users.save(new User(name, hasher.hash(password)));
    }

    public void login(String username, String password) {
        User user = users.findByUsername(username.strip()).orElse(null);
        if (user == null || !hasher.matches(password, user.getPasswordHash())) {
            throw new IllegalArgumentException("Wrong username or password.");
        }
        currentUser = user;
    }

    public void logout() {
        currentUser = null;
    }

    public User getCurrentUser() {
        return currentUser;
    }

    public String requireUsername() {
        if (currentUser == null) {
            throw new IllegalArgumentException("Please log in first.");
        }
        return currentUser.getUsername();
    }
}