package org.example2.mod10.data;

import lombok.extern.slf4j.Slf4j;

@Slf4j
public class UserRepository {
    private UserRepository() {
    }

    public static RegistrationData validUser() {
        RegistrationData user = new RegistrationData(uniqueEmail(), "TestUser", "Password123!", "Password123!");
        log.debug("Created valid user: {}", user.getEmail());
        return user;
    }

    public static RegistrationData invalidUserWithPassword(String password) {
        RegistrationData user = new RegistrationData(uniqueEmail(), "TestUser", password, password);
        log.debug("Invalid user with password was created; {}", user.getPassword());
        return user;
    }

    private static String uniqueEmail() {
        String chars = "abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
        StringBuilder email = new StringBuilder();
        for (int i = 0; i < 10; i++) {
            email.append(chars.charAt((int) (Math.random() * chars.length())));
        }
        return email.append("@gmail.com").toString();
    }
}
