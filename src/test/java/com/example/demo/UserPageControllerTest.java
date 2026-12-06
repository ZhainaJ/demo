package com.example.demo;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.servlet.view.InternalResourceViewResolver;

class UserPageControllerTest {

    private InMemoryUserRepository repo;
    private MockMvc mvc;

    @BeforeEach
    void setUp() {
        repo = new InMemoryUserRepository();
        mvc = MockMvcBuilders.standaloneSetup(new UserPageController(repo))
                .setViewResolvers(new InternalResourceViewResolver("/templates/", ".html"))
                .build();
    }

    @Test
    void createFromFormRedirectsToUserPage() throws Exception {
        mvc.perform(post("/users").param("username", "dana").param("email", "dana@example.com")
                        .param("age", "22"))
                .andExpect(redirectedUrl("/users/1"));
        assertEquals("dana", repo.users.get(1).getUsername());
    }

    @Test
    void invalidFormIsShownAgainWithErrors() throws Exception {
        mvc.perform(post("/users").param("username", "").param("email", "x").param("age", "5"))
                .andExpect(view().name("new_user"))
                .andExpect(model().attributeExists("errors"));
        assertTrue(repo.users.isEmpty());
    }

    @Test
    void viewEditDeleteFlow() throws Exception {
        repo.save(new User(0, "timur", "timur@example.com", 35));
        mvc.perform(get("/users/1")).andExpect(view().name("view_user"));
        mvc.perform(get("/users/edit/1")).andExpect(view().name("edit_user"));
        mvc.perform(post("/users/update/1").param("username", "timur_b")
                        .param("email", "timur@example.com").param("age", "36"))
                .andExpect(redirectedUrl("/users/1"));
        assertEquals(36, repo.users.get(1).getAge());
        mvc.perform(get("/users/delete/1")).andExpect(view().name("delete_user"));
        mvc.perform(post("/users/delete/1")).andExpect(redirectedUrl("/users/view"));
        assertTrue(repo.users.isEmpty());
    }

    @Test
    void missingUserShowsSearchPageWithMessage() throws Exception {
        mvc.perform(get("/users/7"))
                .andExpect(view().name("view_by_id"))
                .andExpect(model().attribute("error", "User 7 was not found."));
    }
}
