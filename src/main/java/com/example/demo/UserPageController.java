package com.example.demo;

import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;

/** Server-rendered pages (Thymeleaf templates in src/main/resources/templates). */
@Controller
public class UserPageController {

    private final UserRepository userRepository;

    public UserPageController(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @GetMapping("/")
    public String home() {
        return "redirect:/users/view";
    }

    @GetMapping("/users/view")
    public String viewById() {
        return "view_by_id";
    }

    @GetMapping("/users/new")
    public String newUserForm(Model model) {
        model.addAttribute("user", new User());
        return "new_user";
    }

    @PostMapping("/users")
    public String createUser(@ModelAttribute User user, Model model) {
        List<String> errors = UserValidator.validate(user);
        if (!errors.isEmpty()) {
            model.addAttribute("errors", errors);
            return "new_user";
        }
        int id = userRepository.save(user);
        return "redirect:/users/" + id;
    }

    @GetMapping("/users/{id}")
    public String viewUser(@PathVariable int id, Model model) {
        return userRepository.findById(id).map(user -> {
            model.addAttribute("user", user);
            return "view_user";
        }).orElseGet(() -> notFound(id, model));
    }

    @GetMapping("/users/edit/{id}")
    public String editForm(@PathVariable int id, Model model) {
        return userRepository.findById(id).map(user -> {
            model.addAttribute("user", user);
            return "edit_user";
        }).orElseGet(() -> notFound(id, model));
    }

    @PostMapping("/users/update/{id}")
    public String update(@PathVariable int id, @ModelAttribute User user, Model model) {
        List<String> errors = UserValidator.validate(user);
        if (!errors.isEmpty()) {
            user.setId(id);
            model.addAttribute("errors", errors);
            return "edit_user";
        }
        if (!userRepository.update(id, user)) {
            return notFound(id, model);
        }
        return "redirect:/users/" + id;
    }

    @GetMapping("/users/delete/{id}")
    public String confirmDelete(@PathVariable int id, Model model) {
        return userRepository.findById(id).map(user -> {
            model.addAttribute("user", user);
            return "delete_user";
        }).orElseGet(() -> notFound(id, model));
    }

    @PostMapping("/users/delete/{id}")
    public String delete(@PathVariable int id) {
        userRepository.delete(id);
        return "redirect:/users/view";
    }

    private String notFound(int id, Model model) {
        model.addAttribute("error", "User " + id + " was not found.");
        return "view_by_id";
    }
}
