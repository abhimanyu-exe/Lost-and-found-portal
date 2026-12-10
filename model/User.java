package model;
import java.util.regex.Pattern;

public class User implements UserOperations {

    private String username;
    private String password;
    private String email;

    public User(String username, String password, String email) {

    this.username = username;
    this.password = password;
    this.email = email;
}
public boolean isUsernameValid() {
        return username != null && !username.trim().isEmpty();
    }
public boolean isEmailValid() {

        String emailRegex = "^[a-zA-Z0-9.!#$%&'*+/=?^_`{|}~-]+@" +
                    "[a-zA-Z0-9-]+(?:\\.[a-zA-Z0-9-]+)*$";

        return email != null && email.matches(emailRegex);    
    }
public boolean isPasswordValid() {

        String passwordRegex = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[@#$%^&+=]).{8,}$";

        return password != null && password.matches(passwordRegex);
    }
    private String getPasswordValidationErrors() {

    if (password == null || password.isEmpty()) {
        return "Password is required.\n";
    }

    String errors = "";

    if (!password.matches(".*[a-z].*")) {
        errors += "Password must contain at least one lowercase letter (a-z).\n";
    }

    if (!password.matches(".*[A-Z].*")) {
        errors += "Password must contain at least one uppercase letter (A-Z).\n";
    }

    if (!password.matches(".*\\d.*")) {
        errors += "Password must contain at least one digit (0-9).\n";
    }

    if (!password.matches(".*[@#$%^&+=].*")) {
        errors += "Password must contain at least one special character (@, #, $, %, ^, &, +, =).\n";
    }

    if (password.length() < 8) {
        errors += "Password must be at least 8 characters long.\n";
    }

    return errors;
}
@Override
public boolean ValidateUser() throws UserValidationException {

    String errors = "";

    if (!isUsernameValid()) {
        errors += "Invalid Username\n";
    }

    if (!isPasswordValid()) {
        errors += "Invalid Password\n";
    }

    if (!isEmailValid()) {
        errors += "Invalid Email\n";
    }

    if (!errors.isEmpty()) {
        throw new UserValidationException(errors);
    }
    
    return true;
}
}