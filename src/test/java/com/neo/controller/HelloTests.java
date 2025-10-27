package com.neo.controller;

import java.util.Optional;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.junit4.SpringRunner;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import com.neo.entity.User;
import com.neo.repository.UserRepository;

import org.mockito.Mockito;

import static org.hamcrest.Matchers.equalTo;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@RunWith(SpringRunner.class)
@SpringBootTest
public class HelloTests {

    private MockMvc mvc;
    private UserRepository userRepository;

    @Before
    public void setUp() throws Exception {
        userRepository = Mockito.mock(UserRepository.class);
        mvc = MockMvcBuilders.standaloneSetup(new HelloWorldController(userRepository)).build();
    }

    @Test
    public void getHello() throws Exception {
        mvc.perform(MockMvcRequestBuilders.get("/hello").accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().string(equalTo("Hello World")));
    }

    @Test
    public void loginSuccess() throws Exception {
        Mockito.when(userRepository.findByUsernameAndEmail("neo", "neo@example.com"))
                .thenReturn(Optional.of(new User("neo", "neo@example.com")));

        mvc.perform(MockMvcRequestBuilders.post("/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"neo\",\"email\":\"neo@example.com\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message", equalTo("Login successful")));
    }

    @Test
    public void loginInvalidCredentials() throws Exception {
        Mockito.when(userRepository.findByUsernameAndEmail("neo", "wrong@example.com"))
                .thenReturn(Optional.empty());

        mvc.perform(MockMvcRequestBuilders.post("/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"neo\",\"email\":\"wrong@example.com\"}"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message", equalTo("Invalid credentials")));
    }
}
