package com.example.demo;

import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;

/** Test double: keeps users in a map instead of PostgreSQL. */
class InMemoryUserRepository extends UserRepository {

    final Map<Integer, User> users = new TreeMap<>();
    private int nextId = 1;

    InMemoryUserRepository() {
        super(null);
    }

    @Override
    public Optional<User> findById(int id) {
        return Optional.ofNullable(users.get(id));
    }

    @Override
    public int save(User user) {
        int id = nextId++;
        users.put(id, new User(id, user.getUsername(), user.getEmail(), user.getAge()));
        return id;
    }

    @Override
    public boolean update(int id, User user) {
        if (!users.containsKey(id)) {
            return false;
        }
        users.put(id, new User(id, user.getUsername(), user.getEmail(), user.getAge()));
        return true;
    }

    @Override
    public boolean delete(int id) {
        return users.remove(id) != null;
    }
}
