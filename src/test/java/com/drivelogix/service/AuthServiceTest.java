package com.drivelogix.service;

import com.drivelogix.exception.AuthException;
import com.drivelogix.exception.ValidationException;
import com.drivelogix.model.Role;
import com.drivelogix.model.User;
import com.drivelogix.store.DataStore;

import java.lang.reflect.Constructor;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AuthServiceTest {

    private DataStore newStore() throws Exception {
        Constructor<DataStore> ctor = DataStore.class.getDeclaredConstructor();
        ctor.setAccessible(true);
        return ctor.newInstance();
    }

    @Test
    void validLoginReturnsUser() throws Exception {
        AuthService service = new AuthService(newStore());
        User u = service.login("mustafa", "mustafa123");
        assertNotNull(u);
        assertTrue(u.canRent());
        assertEquals(Role.CUSTOMER, u.getRole());
    }

    @Test
    void wrongPasswordFails() throws Exception {
        AuthService service = new AuthService(newStore());
        assertThrows(AuthException.class, () -> service.login("mustafa", "wrong"));
    }

    @Test
    void registerCreatesCustomer() throws Exception {
        AuthService service = new AuthService(newStore());
        User u = service.register(Role.CUSTOMER, "newbie", "abcd",
                "New Bie", "DL-1");
        assertTrue(u.canRent());
        assertEquals(Role.CUSTOMER, u.getRole());
    }

    @Test
    void registerRejectsShortPassword() throws Exception {
        AuthService service = new AuthService(newStore());
        assertThrows(ValidationException.class,
                () -> service.register(Role.SELLER, "x", "ab", "X Y", "Co"));
    }

    @Test
    void duplicateUsernameRejected() throws Exception {
        AuthService service = new AuthService(newStore());
        assertThrows(ValidationException.class,
                () -> service.register(Role.CUSTOMER, "mustafa", "abcd", "Mustafa", ""));
    }
}
