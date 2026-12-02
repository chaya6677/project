package model;

/**
 * Abstract base class representing any borrowable resource in the digital library.
 * Demonstrates Abstraction and Encapsulation; concrete subclasses (Book, Journal, Magazine)
 * implement resource-specific metadata, loan rules, and polymorphic display behavior.
 */
public abstract class LibraryResource {
    private String resourceId;
    private String title;
    private String author;
    private int publicationYear;
    private String category;
    private ResourceStatus status;

    protected LibraryResource(
            String resourceId,
            String title,
            String author,
            int publicationYear,
            String category,
            ResourceStatus status) {
        this.resourceId = resourceId;
        this.title = title;
        this.author = author;
        this.publicationYear = publicationYear;
        this.category = category;
        this.status = status != null ? status : ResourceStatus.AVAILABLE;
    }

    public String getResourceId() {
        return resourceId;
    }

    public void setResourceId(String resourceId) {
        this.resourceId = resourceId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getAuthor() {
        return author;
    }

    public void setAuthor(String author) {
        this.author = author;
    }

    public int getPublicationYear() {
        return publicationYear;
    }

    public void setPublicationYear(int publicationYear) {
        this.publicationYear = publicationYear;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public ResourceStatus getStatus() {
        return status;
    }

    public void setStatus(ResourceStatus status) {
        this.status = status;
    }

    public boolean isAvailable() {
        return status == ResourceStatus.AVAILABLE;
    }

    /**
     * Polymorphic resource type identifier.
     */
    public abstract ResourceType getResourceType();

    /**
     * Returns subclass-specific details as a formatted single-line summary.
     */
    public abstract String getCategoryDetails();

    /**
     * Returns full multi-line details for dialogs and inspection panels.
     */
    public abstract String displayResourceInfo();

    /**
     * Default borrowing duration in days, overridden by subclass rules.
     */
    public abstract int getLoanPeriodDays();

    /**
     * Daily overdue fine rate in USD, overridden by subclass rules.
     */
    public abstract double getDailyFineRate();

    /**
     * Serializes the resource into a delimited file record.
     */
    public abstract String toFileRecord();
}
