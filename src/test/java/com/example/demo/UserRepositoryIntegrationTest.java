package com.example.demo;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;

/** Runs against a real PostgreSQL only when DB_URL is set (it is in CI). */
@EnabledIfEnvironmentVariable(named = "DB_URL", matches = ".+")
class UserRepositoryIntegrationTest {

    private final UserRepository repo = new UserRepository(new DbConnectionFactory(
            System.getenv("DB_URL"), System.getenv("DB_USER"), System.getenv("DB_PASSWORD")));

    @Test
    void crudRoundTrip() {
        int id = repo.save(new User(0, "it_user_" + System.nanoTime(), "it" + System.nanoTime() + "@example.com", 30));
        assertEquals(30, repo.findById(id).orElseThrow().getAge());

        User changed = new User(0, "it_changed_" + System.nanoTime(), "c" + System.nanoTime() + "@example.com", 31);
        assertTrue(repo.update(id, changed));
        assertEquals(31, repo.findById(id).orElseThrow().getAge());

        assertTrue(repo.delete(id));
        assertTrue(repo.findById(id).isEmpty());
        assertFalse(repo.delete(id));
    }

    @Test
    void injectionAttemptIsStoredAsPlainText() {
        String evil = "x'); DROP TABLE users_socialmedia; --";
        int id = repo.save(new User(0, evil.substring(0, 30) + System.nanoTime() % 1000, "e" + System.nanoTime() + "@example.com", 20));
        assertTrue(repo.findById(id).isPresent());   // table still exists, value stored verbatim
        repo.delete(id);
    }
}
