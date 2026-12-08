
package com.example.TaskManagement.Repository;

import com.example.TaskManagement.model.User;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@AutoConfigureTestDatabase(
        replace = AutoConfigureTestDatabase.Replace.NONE
)
class UserRepositoryTest {

    @Autowired
    private UserRepository userRepository;

    // Helper method to create a user
    private User createUser() {

        User user = new User();

        user.setName("Hu");
        user.setEmail("hu@example.com");

        return userRepository.save(user);
    }

    // Test saving a user
    @Test
    void saveUserTest() {

        User user = createUser();

        assertNotNull(user.getId());

        assertEquals("Hu", user.getName());

        assertEquals(
                "hu@example.com",
                user.getEmail()
        );
    }

    // Test finding user by ID
    @Test
    void findUserByIdTest() {

        User savedUser = createUser();

        Optional<User> result =
                userRepository.findById(savedUser.getId());

        assertTrue(result.isPresent());

        assertEquals(
                savedUser.getId(),
                result.get().getId()
        );

        assertEquals(
                "Hu",
                result.get().getName()
        );

        assertEquals(
                "hu@example.com",
                result.get().getEmail()
        );
    }

    // Test finding all users
    @Test
    void findAllUsersTest() {

        long beforeCount = userRepository.count();

        createUser();

        List<User> users =
                userRepository.findAll();

        assertEquals(
                beforeCount + 1,
                users.size()
        );
    }

    // Test finding user by email
    @Test
    void findUserByEmailTest() {

        createUser();

        Optional<User> result =
                userRepository.findByEmail("hu@example.com");

        assertTrue(result.isPresent());

        assertEquals(
                "hu@example.com",
                result.get().getEmail()
        );

        assertEquals(
                "Hu",
                result.get().getName()
        );
    }

    // Test deleting a user
    @Test
    void deleteUserTest() {

        User user = createUser();

        Long userId = user.getId();

        userRepository.deleteById(userId);

        Optional<User> result =
                userRepository.findById(userId);

        assertTrue(result.isEmpty());
    }
}
