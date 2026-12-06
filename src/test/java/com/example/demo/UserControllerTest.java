package com.example.demo;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

class UserControllerTest {

    private InMemoryUserRepository repo;
    private MockMvc mvc;

    @BeforeEach
    void setUp() {
        repo = new InMemoryUserRepository();
        mvc = MockMvcBuilders.standaloneSetup(new UserController(repo)).build();
    }

    private static final String ZHAINA = """
            {"username":"zhaina","email":"zhaina@example.com","age":20}""";

    @Test
    void createReturns201WithLocation() throws Exception {
        mvc.perform(post("/api/users").contentType(MediaType.APPLICATION_JSON).content(ZHAINA))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "/api/users/1"))
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.username").value("zhaina"));
        assertEquals(1, repo.users.size());
    }

    @Test
    void invalidUserReturns400AndIsNotSaved() throws Exception {
        mvc.perform(post("/api/users").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\" \",\"email\":\"not-an-email\",\"age\":-1}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.length()").value(3));
        assertEquals(0, repo.users.size());
    }

    @Test
    void getExistingAndMissingUser() throws Exception {
        repo.save(new User(0, "arman", "arman@example.com", 25));
        mvc.perform(get("/api/users/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("arman@example.com"));
        mvc.perform(get("/api/users/99")).andExpect(status().isNotFound());
    }

    @Test
    void updateAndDelete() throws Exception {
        repo.save(new User(0, "old", "old@example.com", 30));
        mvc.perform(put("/api/users/1").contentType(MediaType.APPLICATION_JSON).content(ZHAINA))
                .andExpect(status().isOk());
        assertEquals("zhaina", repo.users.get(1).getUsername());
        mvc.perform(put("/api/users/42").contentType(MediaType.APPLICATION_JSON).content(ZHAINA))
                .andExpect(status().isNotFound());

        mvc.perform(delete("/api/users/1")).andExpect(status().isNoContent());
        mvc.perform(delete("/api/users/1")).andExpect(status().isNotFound());
    }
}
