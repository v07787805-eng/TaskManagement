package com.example.TaskManagement.Repository;

import com.example.TaskManagement.model.User;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.cache.CacheManager;
import org.springframework.cache.concurrent.ConcurrentMapCacheManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@Import(UserRepositoryIntegrationTest.TestCacheConfiguration.class)
class UserRepositoryIntegrationTest {

    @TestConfiguration
    static class TestCacheConfiguration {

        @Bean
        CacheManager cacheManager() {
            return new ConcurrentMapCacheManager();
        }
    }

    @Autowired
    private UserRepository userRepository;

    @Test
    void saveUser_success() {

        User user = new User("Hu", "hu@example.com");

        User savedUser = userRepository.save(user);

        assertNotNull(savedUser.getId());
        assertEquals("Hu", savedUser.getName());
        assertEquals("hu@example.com", savedUser.getEmail());
    }

    @Test
    void findByEmail_success() {

        User user = new User("Hu", "hu@example.com");

        userRepository.save(user);

        Optional<User> result =
                userRepository.findByEmail("hu@example.com");

        assertTrue(result.isPresent());
        assertEquals("Hu", result.get().getName());
    }

    @Test
    void findByEmail_notFound() {

        Optional<User> result =
                userRepository.findByEmail("unknown@example.com");

        assertTrue(result.isEmpty());
    }

    @Test
    void existsByEmail_true() {

        User user = new User("Hu", "hu@example.com");

        userRepository.save(user);

        assertTrue(userRepository.existsByEmail("hu@example.com"));
    }

    @Test
    void existsByEmail_false() {

        assertFalse(
                userRepository.existsByEmail("unknown@example.com")
        );
    }

    @Test
    void findById_success() {

        User user = new User("Hu", "hu@example.com");

        User savedUser = userRepository.save(user);

        Optional<User> result =
                userRepository.findById(savedUser.getId());

        assertTrue(result.isPresent());
        assertEquals("Hu", result.get().getName());
    }

    @Test
    void deleteUser_success() {

        User user = new User("Hu", "hu@example.com");

        User savedUser = userRepository.save(user);

        userRepository.deleteById(savedUser.getId());

        assertFalse(userRepository.existsById(savedUser.getId()));
    }
}
