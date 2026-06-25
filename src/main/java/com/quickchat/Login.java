package com.quickchat;

public class Login {

    private String firstName;
    private String lastName;
    private String username;
    private String password;
    private String cellPhone;

    public Login(String firstName, String lastName,
                 String username, String password, String cellPhone) {
        this.firstName = firstName;
        this.lastName  = lastName;
        this.username  = username;
        this.password  = password;
        this.cellPhone = cellPhone;
    }

    public Login() {}

    public String getFirstName() { return firstName; }
    public String getLastName()  { return lastName;  }
    public String getUsername()  { return username;  }

    public void setFirstName(String firstName) { this.firstName = firstName; }
    public void setLastName(String lastName)   { this.lastName  = lastName;  }
    public void setUsername(String username)   { this.username  = username;  }
    public void setPassword(String password)   { this.password  = password;  }
    public void setCellPhone(String cellPhone) { this.cellPhone = cellPhone; }

    public boolean checkUserName(String username) {
        return username.contains("_") && username.length() <= 5;
    }

    public boolean checkPasswordComplexity(String password) {
        if (password.length() < 8) return false;
        boolean hasUpper = false, hasDigit = false, hasSpecial = false;
        for (char c : password.toCharArray()) {
            if (Character.isUpperCase(c))      hasUpper   = true;
            if (Character.isDigit(c))          hasDigit   = true;
            if (!Character.isLetterOrDigit(c)) hasSpecial = true;
        }
        return hasUpper && hasDigit && hasSpecial;
    }

    // Regex reference:
    // GeeksForGeeks (2023). Validating phone numbers using regex in Java.
    // https://www.geeksforgeeks.org/how-to-validate-mobile-number-in-java-using-regular-expressions/
    // [Accessed: June 2026]
    public boolean checkCellPhoneNumber(String cellPhone) {
        String regex = "^\\+[0-9]{10,12}$";
        return cellPhone.matches(regex);
    }

    public String registerUser(String firstName, String lastName,
                               String username, String password, String cellPhone) {
        StringBuilder sb = new StringBuilder();

        if (checkUserName(username)) {
            sb.append("Username successfully captured.\n");
            this.username = username;
        } else {
            sb.append("Username is not correctly formatted; please ensure that your username "
                    + "contains an underscore and is no more than five characters in length.\n");
        }

        if (checkPasswordComplexity(password)) {
            sb.append("Password successfully captured.\n");
            this.password = password;
        } else {
            sb.append("Password is not correctly formatted; please ensure that the password "
                    + "contains at least eight characters, a capital letter, a number, "
                    + "and a special character.\n");
        }

        if (checkCellPhoneNumber(cellPhone)) {
            sb.append("Cell phone number successfully added.\n");
            this.cellPhone = cellPhone;
        } else {
            sb.append("Cell phone number incorrectly formatted or does not contain "
                    + "international code.\n");
        }

        if (checkUserName(username) && checkPasswordComplexity(password)
                && checkCellPhoneNumber(cellPhone)) {
            this.firstName = firstName;
            this.lastName  = lastName;
            sb.append("Registration successful!");
        }

        return sb.toString().trim();
    }

    public boolean loginUser(String username, String password) {
        return this.username != null && this.password != null
                && this.username.equals(username)
                && this.password.equals(password);
    }

    public String returnLoginStatus(String username, String password) {
        if (loginUser(username, password)) {
            return "Welcome " + firstName + ", " + lastName
                    + " it is great to see you again.";
        }
        return "Username or password incorrect, please try again.";
    }
}