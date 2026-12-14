package com.makanak.person3;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class AuthenticationServiceTest {

    private AuthenticationService authenticationService;
    private FakeEmployeeDAO employeeDAO;
    private PasswordHasher passwordHasher;

    private static final String PASSWORD = "Makanak123";

    @BeforeEach
    void setUp() {
        passwordHasher = new PasswordHasher();
        employeeDAO = new FakeEmployeeDAO();

        authenticationService =
                new AuthenticationService(employeeDAO, passwordHasher);

        String passwordHash = passwordHasher.hashPassword(PASSWORD);

        employeeDAO.employee = new Employee(
                1,
                "Fatma Test",
                "fatma_test",
                passwordHash,
                "Cashier",
                true
        );
    }

    @Test
    void shouldLoginWithCorrectCredentials() {
        Employee result =
                authenticationService.authenticate("fatma_test", PASSWORD);

        assertNotNull(result);
        assertEquals("Fatma Test", result.getFullName());
        assertEquals("Cashier", result.getRole());
    }

    @Test
    void shouldRejectWrongPassword() {
        Employee result =
                authenticationService.authenticate("fatma_test", "WrongPassword");

        assertNull(result);
    }

    @Test
    void shouldRejectUnknownUsername() {
        employeeDAO.employee = null;

        Employee result =
                authenticationService.authenticate("unknown_user", PASSWORD);

        assertNull(result);
    }

    @Test
    void shouldRejectInactiveEmployee() {
        employeeDAO.employee = new Employee(
                1,
                "Fatma Test",
                "fatma_test",
                passwordHasher.hashPassword(PASSWORD),
                "Cashier",
                false
        );

        Employee result =
                authenticationService.authenticate("fatma_test", PASSWORD);

        assertNull(result);
    }

    @Test
    void shouldRejectEmptyUsername() {
        Employee result =
                authenticationService.authenticate("", PASSWORD);

        assertNull(result);
    }

    @Test
    void shouldRejectEmptyPassword() {
        Employee result =
                authenticationService.authenticate("fatma_test", "");

        assertNull(result);
    }

    @Test
    void shouldRejectNullUsername() {
        Employee result =
                authenticationService.authenticate(null, PASSWORD);

        assertNull(result);
    }

    @Test
    void shouldRejectNullPassword() {
        Employee result =
                authenticationService.authenticate("fatma_test", null);

        assertNull(result);
    }

    // Fake DAO used to test authentication without MySQL
    private static class FakeEmployeeDAO extends EmployeeDAO {

        private Employee employee;

        @Override
        public Employee findByUsername(String username) {
            if (employee != null
                    && employee.getUsername().equals(username)) {
                return employee;
            }

            return null;
        }
    }
}