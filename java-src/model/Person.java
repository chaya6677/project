package model;

/**
 * Abstract base class for people interacting with the library system.
 * Demonstrates inheritance and polymorphism across User and LibraryMember.
 */
public abstract class Person {
    private String id;
    private String name;
    private String password;

    protected Person(String id, String name, String password) {
        this.id = id;
        this.name = name;
        this.password = password;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public boolean verifyPassword(String inputPassword) {
        return password != null && password.equals(inputPassword);
    }

    public abstract String getAccountRole();

    public abstract String toFileRecord();
}
