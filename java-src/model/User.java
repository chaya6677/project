package model;

import util.FileManager;

/**
 * Represents a regular library user who can browse resources and reserve them for 1 hour.
 */
public class User extends Person {
    private String email;
    private String phone;

    public User(String userId, String name, String email, String phone, String password) {
        super(userId, name, password);
        this.email = email;
        this.phone = phone;
    }

    public String getUserId() {
        return getId();
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getContactInfo() {
        return email + " | " + phone;
    }

    @Override
    public String getAccountRole() {
        return "User";
    }

    @Override
    public String toFileRecord() {
        return String.join("|",
                FileManager.escape(getUserId()),
                FileManager.escape(getName()),
                FileManager.escape(email),
                FileManager.escape(phone),
                FileManager.escape(getPassword())
        );
    }
}
