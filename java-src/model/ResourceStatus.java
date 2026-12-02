package model;

/**
 * Represents the availability lifecycle of a library resource.
 */
public enum ResourceStatus {
    AVAILABLE("Available"),
    LOCKED("Locked"),
    ISSUED("Issued");

    private final String displayName;

    ResourceStatus(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
