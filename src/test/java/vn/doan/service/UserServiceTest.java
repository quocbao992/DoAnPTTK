package vn.doan.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import vn.doan.domain.Customer;
import vn.doan.domain.User;
import vn.doan.repository.CustomerRepo;
import vn.doan.repository.UserRepo;

class UserServiceTest {
    private StubUserRepo userRepo;
    private StubCustomerRepo customerRepo;
    private PasswordEncoder passwordEncoder;
    private UserService userService;

    @BeforeEach
    void setUp() {
        userRepo = new StubUserRepo();
        customerRepo = new StubCustomerRepo();
        passwordEncoder = new BCryptPasswordEncoder();
        userService = new UserService(userRepo, customerRepo, passwordEncoder);
    }

    @Test
    void recoverUsernameByEmailReturnsUsername() {
        userRepo.users.add(userOf("U01", "nguyenvana", "a@example.com", "old-password"));

        assertEquals("nguyenvana", userService.recoverUsernameByEmail("a@example.com"));
    }

    @Test
    void recoverUsernameByEmailRejectsUnknownEmail() {
        assertThrows(RuntimeException.class,
                () -> userService.recoverUsernameByEmail("missing@example.com"));
    }

    @Test
    void resetForgottenPasswordUpdatesEncodedPassword() {
        User account = userOf("U01", "nguyenvana", "a@example.com", "old-password");
        userRepo.users.add(account);

        userService.resetForgottenPassword(
                "nguyenvana", "a@example.com", "new-password", "new-password");

        assertEquals(1, userRepo.passwordUpdateCount);
        assertNotEquals("new-password", account.getHashPassword());
        assertTrue(passwordEncoder.matches("new-password", account.getHashPassword()));
    }

    @Test
    void resetForgottenPasswordRejectsMismatchedEmail() {
        userRepo.users.add(userOf("U01", "nguyenvana", "a@example.com", "old-password"));

        assertThrows(RuntimeException.class,
                () -> userService.resetForgottenPassword(
                        "nguyenvana", "other@example.com", "new-password", "new-password"));
        assertEquals(0, userRepo.passwordUpdateCount);
    }

    @Test
    void registerUserLinksCustomerAndParsesDateOfBirth() {
        userService.registerUser(
                "nguyenvana", "password", "password", "Nguyễn Văn A", "2000-01-02",
                "0900000000", "a@example.com", true, "Hà Nội");

        assertEquals(userRepo.savedUser.getId(), customerRepo.savedCustomer.getUserId());
        assertEquals(LocalDate.of(2000, 1, 2), customerRepo.savedCustomer.getDateOfBirth());
        assertTrue(passwordEncoder.matches("password", userRepo.savedUser.getHashPassword()));
    }

    private User userOf(String id, String username, String email, String rawPassword) {
        User user = new User();
        user.setId(id);
        user.setUsername(username);
        user.setEmail(email);
        user.setHashPassword(passwordEncoder.encode(rawPassword));
        return user;
    }

    private static class StubUserRepo extends UserRepo {
        private final List<User> users = new ArrayList<>();
        private User savedUser;
        private int passwordUpdateCount;

        @Override
        public Optional<User> findByUsername(String username) {
            return users.stream().filter(u -> u.getUsername().equals(username)).findFirst();
        }

        @Override
        public Optional<User> findByEmail(String email) {
            return users.stream()
                    .filter(u -> u.getEmail() != null && u.getEmail().equalsIgnoreCase(email))
                    .findFirst();
        }

        @Override
        public boolean existsByUsername(String username) {
            return findByUsername(username).isPresent();
        }

        @Override
        public boolean existsByEmail(String email) {
            return findByEmail(email).isPresent();
        }

        @Override
        public void save(User user) {
            savedUser = user;
            users.add(user);
        }

        @Override
        public void updatePassword(String userId, String encodedPassword) {
            passwordUpdateCount++;
            users.stream()
                    .filter(u -> u.getId().equals(userId))
                    .findFirst()
                    .ifPresent(u -> u.setHashPassword(encodedPassword));
        }
    }

    private static class StubCustomerRepo extends CustomerRepo {
        private Customer savedCustomer;

        @Override
        public boolean existsByPhone(String phone) {
            return false;
        }

        @Override
        public void save(Customer customer) {
            savedCustomer = customer;
        }
    }
}
