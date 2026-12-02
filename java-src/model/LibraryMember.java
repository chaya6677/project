package model;

import util.FileManager;

/**
 * Represents a library staff member / librarian with management and circulation permissions.
 */
public class LibraryMember extends Person {
    private String role;
    private String shift;
    private int itemsIssued;
    private int itemsReturned;

    public LibraryMember(
            String memberId,
            String name,
            String role,
            String shift,
            String password,
            int itemsIssued,
            int itemsReturned) {
        super(memberId, name, password);
        this.role = role;
        this.shift = shift;
        this.itemsIssued = itemsIssued;
        this.itemsReturned = itemsReturned;
    }

    public String getMemberId() {
        return getId();
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public String getShift() {
        return shift;
    }

    public void setShift(String shift) {
        this.shift = shift;
    }

    public int getItemsIssued() {
        return itemsIssued;
    }

    public void incrementItemsIssued() {
        this.itemsIssued++;
    }

    public int getItemsReturned() {
        return itemsReturned;
    }

    public void incrementItemsReturned() {
        this.itemsReturned++;
    }

    @Override
    public String getAccountRole() {
        return "Library member";
    }

    @Override
    public String toFileRecord() {
        return String.join("|",
                FileManager.escape(getMemberId()),
                FileManager.escape(getName()),
                FileManager.escape(role),
                FileManager.escape(shift),
                FileManager.escape(getPassword()),
                String.valueOf(itemsIssued),
                String.valueOf(itemsReturned)
        );
    }
}
