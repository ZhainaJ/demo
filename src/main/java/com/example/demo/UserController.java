package com.example.demo;
import org.springframework.web.bind.annotation.*;

@RestController
public class UserController {

    private final UserRepository userRepository;

    public UserController(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @GetMapping("/users/{id}")
    public User getUser(@PathVariable int id) {
        return userRepository.findById(id);
    }

    @PostMapping("/usersо")
    public String createUser(@RequestBody User user) {
        System.out.println("Received user: " + user);
        userRepository.save(user);
        return "User created";
    }

    @PutMapping("/users/{id}")
    public String updateUser(@PathVariable int id, @RequestBody User user) {
        userRepository.update(id, user);
        return "User updated";
    }

    @DeleteMapping("/users/{id}")
    public String deleteUser(@PathVariable int id) {
        userRepository.delete(id);
        return "User deleted";
    }

}
