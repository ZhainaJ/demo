package com.example.demo;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class UserValidatorTest {

    @Test
    void validUser() {
        assertTrue(UserValidator.validate(new User(0, "ok", "ok@example.com", 18)).isEmpty());
    }

    @Test
    void reportsEveryProblem() {
        assertEquals(3, UserValidator.validate(new User(0, "", "bad", 200)).size());
        assertEquals(1, UserValidator.validate(null).size());
        assertEquals(1, UserValidator.validate(new User(0, "a".repeat(51), "ok@example.com", 1)).size());
    }
}
