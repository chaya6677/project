package model;

/**
 * Discriminator enum for polymorphic library resource subclasses.
 */
public enum ResourceType {
    BOOK("Book"),
    JOURNAL("Journal"),
    MAGAZINE("Magazine");

    private final String label;

    ResourceType(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
