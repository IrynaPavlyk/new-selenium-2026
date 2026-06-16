package org.example2;

public class PasswordValidator {
    public void validate(String password) {
        if (password == null || password.length() < 8) {
            throw new PasswordValidationException("Password must be at least 8 characters long");
        }
        String passwordPattern = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[@$_\\-!%*#?&])[A-Za-z\\d@$_\\-!#*?&%]{8,}$";
        if (!password.matches(passwordPattern)) {
            throw new PasswordValidationException("Password does not meet complexity requirements");
        }
    }
}
