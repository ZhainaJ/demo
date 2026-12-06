package com.example.demo;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

/** Checks user input before it reaches the database. */
public final class UserValidator {

    private static final Pattern EMAIL = Pattern.compile("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");

    private UserValidator() {
    }

    /** Returns a list of problems; an empty list means the user is valid. */
    public static List<String> validate(User user) {
        List<String> errors = new ArrayList<>();
        if (user == null) {
            errors.add("request body is missing");
            return errors;
        }
        if (user.getUsername() == null || user.getUsername().isBlank()) {
            errors.add("username is required");
        } else if (user.getUsername().length() > 50) {
            errors.add("username must be at most 50 characters");
        }
        if (user.getEmail() == null || !EMAIL.matcher(user.getEmail()).matches()) {
            errors.add("email is not valid");
        }
        if (user.getAge() == null || user.getAge() < 0 || user.getAge() > 150) {
            errors.add("age must be between 0 and 150");
        }
        return errors;
    }
}
