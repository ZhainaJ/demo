package com.example.demo;

import java.util.Objects;

public class User {

    // Integer (not int): a new user has no id yet, and JSON/forms may omit age.
    // Jackson 3 (Spring Boot 4) refuses to put a missing value into a primitive field.
    private Integer id;
    private String username;
    private String email;
    private Integer age;

    public User() {}

    public User(Integer id, String username, String email, Integer age) {
        this.id = id;
        this.username = username;
        this.email = email;
        this.age = age;
    }

    public Integer getId() { return id; }
    public String getUsername() { return username; }
    public String getEmail() { return email; }
    public Integer getAge() { return age; }

    public void setId(Integer id) { this.id = id; }
    public void setUsername(String username) { this.username = username; }
    public void setEmail(String email) { this.email = email; }
    public void setAge(Integer age) { this.age = age; }

    @Override
    public String toString() {
        return id + ", " + username + ", " + email + ", " + age;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (!(obj instanceof User other)) return false;
        return id != null && id.equals(other.id);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }
}
