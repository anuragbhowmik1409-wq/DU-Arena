package duarena.model;

public class User {
    private final String email;
    private final String name;
    private final String department;
    private final String passwordHash;

    public User(String email, String name, String department, String passwordHash) {
        this.email = email;
        this.name = name;
        this.department = department;
        this.passwordHash = passwordHash;
    }

    public String getEmail() {
        return email;
    }

    public String getName() {
        return name;
    }

    public String getDepartment() {
        return department;
    }

    public String getPasswordHash() {
        return passwordHash;
    }
}
