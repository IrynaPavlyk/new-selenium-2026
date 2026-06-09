package org.example2;

import java.util.Map;
import java.util.regex.Pattern;

public class LoginValidator {
    public static void main(String[] args) {
        System.out.println("Script");
    }
    private static final int MIN_PASSWORD_LENGTH = 8;
    private static final Pattern LOGIN_PATTERN = Pattern.compile("^[a-zA-Z0-9._-]{3,15}$");
    private static final Pattern PASSWORD_PATTERN = Pattern.compile(
            "^(?=.+[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[@$!*?&%])[A-Za-z\\d@$!*?&%]{"
                    + MIN_PASSWORD_LENGTH + ",}$");
    private final Map<String, String> users; //Map of; username and password

    public LoginValidator(Map<String, String> users) {
        this.users = users;
    }

    public boolean isValidLogin(String login) {
        return login !=null && LOGIN_PATTERN.matcher(login).matches();
    }
    public boolean isValidPassword(String password) {
        return password !=null && PASSWORD_PATTERN.matcher(password).matches();
    }

    public boolean authenticate(String login, String password) {
        if (!isValidLogin(login)|| (!isValidPassword(password))) {
            return false;
        }
        if (login == null || password == null) {
            throw new IllegalArgumentException("Login and password cannot be null!");
        }

        return password.equals(users.get(login));
    }
}
