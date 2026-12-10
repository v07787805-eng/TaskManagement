
package com.example.TaskManagement.controller;

import com.example.TaskManagement.Repository.UserRepository;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import com.example.TaskManagement.model.User;
@SpringBootTest
@AutoConfigureMockMvc
class UserControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository userRepository;

    // TEST 1: Create user with valid data
    @Test
    void createUserTest() throws Exception {

        String requestBody = """
                {
                    "name": "Hu",
                    "email": "hu@example.com"
                }
                """;

        mockMvc.perform(post("/api/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))

                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("Hu"))
                .andExpect(jsonPath("$.email").value("hu@example.com"));

        // Verify that user is saved in H2 database
        assertTrue(userRepository.existsByEmail("hu@example.com"));
    }

    // TEST 2: Create user with invalid email
    @Test
    void createUserWithInvalidEmailTest() throws Exception {

        String requestBody = """
                {
                    "name": "Hu",
                    "email": "invalid-email"
                }
                """;

        mockMvc.perform(post("/api/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))

                .andExpect(status().isBadRequest());
    }

    // TEST 3: Create user with blank name
    @Test
    void createUserWithBlankNameTest() throws Exception {

        String requestBody = """
                {
                    "name": "",
                    "email": "hu2@example.com"
                }
                """;

        mockMvc.perform(post("/api/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))

                .andExpect(status().isBadRequest());
    }

    // TEST 4: Create user with duplicate email
    @Test
    void createUserWithDuplicateEmailTest() throws Exception {

        String requestBody = """
                {
                    "name": "Hu",
                    "email": "duplicate@example.com"
                }
                """;

        // First request: create the user
        mockMvc.perform(post("/api/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))

                .andExpect(status().isCreated());

        // Second request: same email
        mockMvc.perform(post("/api/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))

                .andExpect(status().isConflict());
    }

    // TEST 5: Get all users
    @Test
    void getAllUsersTest() throws Exception {

        mockMvc.perform(get("/api/users"))

                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray());
    }


    @Test
    void getUserByIdTest() throws Exception {

        String requestBody = """
            {
                "name": "Hu",
                "email": "getbyid@example.com"
            }
            """;

        // Create user first
        mockMvc.perform(post("/api/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isCreated());

        // Get user by ID
        Long userId = userRepository.findByEmail("getbyid@example.com")
                .orElseThrow()
                .getId();

        mockMvc.perform(get("/api/users/" + userId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Hu"))
                .andExpect(jsonPath("$.email").value("getbyid@example.com"));
    }


    @Test
    void getUserByIdNotFoundTest() throws Exception {

        mockMvc.perform(get("/api/users/99999"))
                .andExpect(status().isNotFound());
    }

    // TEST 8: Update user successfully
    @Test
    void updateUserTest() throws Exception {

        // Step 1: Create a user
        String createRequest = """
            {
                "name": "Hu",
                "email": "update@example.com"
            }
            """;

        mockMvc.perform(post("/api/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createRequest))
                .andExpect(status().isCreated());

        // Step 2: Get the user's ID
        Long userId = userRepository.findByEmail("update@example.com")
                .orElseThrow()
                .getId();

        // Step 3: Update the user
        String updateRequest = """
            {
                "name": "Hu Updated",
                "email": "updated@example.com"
            }
            """;

        mockMvc.perform(
                        org.springframework.test.web.servlet.request.MockMvcRequestBuilders
                                .put("/api/users/" + userId)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(updateRequest))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Hu Updated"))
                .andExpect(jsonPath("$.email").value("updated@example.com"));
    }

    // TEST 9: Delete user successfully
    @Test
    void deleteUserTest() throws Exception {

        // Step 1: Create a user
        String requestBody = """
            {
                "name": "Hu",
                "email": "delete@example.com"
            }
            """;

        mockMvc.perform(post("/api/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isCreated());

        // Step 2: Get the user's ID
        Long userId = userRepository.findByEmail("delete@example.com")
                .orElseThrow()
                .getId();

        // Step 3: Delete the user
        mockMvc.perform(
                        org.springframework.test.web.servlet.request.MockMvcRequestBuilders
                                .delete("/api/users/" + userId))
                .andExpect(status().isOk());

        // Step 4: Verify user is deleted from database
        assertTrue(userRepository.findById(userId).isEmpty());
    }

    // TEST 10: Delete user not found
    @Test
    void deleteUserNotFoundTest() throws Exception {

        mockMvc.perform(
                        org.springframework.test.web.servlet.request.MockMvcRequestBuilders
                                .delete("/api/users/99999"))
                .andExpect(status().isNotFound());
    }

}
