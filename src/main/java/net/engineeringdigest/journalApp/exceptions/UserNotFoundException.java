package net.engineeringdigest.journalApp.exceptions;

public class UserNotFoundException extends RuntimeException {
    public UserNotFoundException() {
        super("User not Found");
    }
}
