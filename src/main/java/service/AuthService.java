package service;

import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import model.User;
import repository.UserRepository;

public class AuthService {
    private final UserRepository users;
    public AuthService(UserRepository users) {
        this.users = users;
    }
    private User currentUser; // null = guest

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
        byte[] salt = new byte[16];
        new SecureRandom().nextBytes(salt);
        String stored = encode(salt) + ":" + encode(hash(password, salt));
        users.save(new User(name, stored));
    }

    public void login(String username, String password) {
        User user = users.findByUsername(username.strip()).orElse(null);
        if (user == null || !matches(password, user.getPasswordHash())) {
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

    private boolean matches(String password, String stored) {
        if (password.isEmpty()) return false;
        String[] parts = stored.split(":");
        byte[] salt = Base64.getDecoder().decode(parts[0]);
        byte[] expected = Base64.getDecoder().decode(parts[1]);
        return MessageDigest.isEqual(expected, hash(password, salt));
    }

    private byte[] hash(String password, byte[] salt) {
        try {
            PBEKeySpec spec = new PBEKeySpec(password.toCharArray(), salt, 65536, 256);
            return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
                    .generateSecret(spec).getEncoded();
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException(e);
        }
    }

    private String encode(byte[] bytes) {
        return Base64.getEncoder().encodeToString(bytes);
    }
}