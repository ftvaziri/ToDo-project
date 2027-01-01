package service;

public interface CurrentUser {
    /** Returns the logged-in username, or throws IllegalArgumentException for a guest. */
    String requireUsername();
}