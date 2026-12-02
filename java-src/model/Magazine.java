package model;

import util.FileManager;

/**
 * Concrete LibraryResource subclass representing a periodical Magazine.
 */
public class Magazine extends LibraryResource {
    private String issueMonth;
    private String frequency;
    private String editor;

    public Magazine(
            String resourceId,
            String title,
            String author,
            int publicationYear,
            String category,
            ResourceStatus status,
            String issueMonth,
            String frequency,
            String editor) {
        super(resourceId, title, author, publicationYear, category, status);
        this.issueMonth = issueMonth;
        this.frequency = frequency;
        this.editor = editor;
    }

    public String getIssueMonth() {
        return issueMonth;
    }

    public void setIssueMonth(String issueMonth) {
        this.issueMonth = issueMonth;
    }

    public String getFrequency() {
        return frequency;
    }

    public void setFrequency(String frequency) {
        this.frequency = frequency;
    }

    public String getEditor() {
        return editor;
    }

    public void setEditor(String editor) {
        this.editor = editor;
    }

    @Override
    public ResourceType getResourceType() {
        return ResourceType.MAGAZINE;
    }

    @Override
    public String getCategoryDetails() {
        return String.format("Issue: %s | Frequency: %s | Editor: %s", issueMonth, frequency, editor);
    }

    @Override
    public String displayResourceInfo() {
        return String.format(
                "Type: Magazine%nResource ID: %s%nTitle: %s%nPublisher/Author: %s%nCategory: %s%nPublication Year: %d%nStatus: %s%nIssue Month: %s%nFrequency: %s%nEditor: %s%nLoan Period: %d days%nOverdue Fine Rate: $%.2f / day",
                getResourceId(), getTitle(), getAuthor(), getCategory(), getPublicationYear(),
                getStatus().getDisplayName(), issueMonth, frequency, editor,
                getLoanPeriodDays(), getDailyFineRate()
        );
    }

    @Override
    public int getLoanPeriodDays() {
        return 5;
    }

    @Override
    public double getDailyFineRate() {
        return 1.00;
    }

    @Override
    public String toFileRecord() {
        return String.join("|",
                "MAGAZINE",
                FileManager.escape(getResourceId()),
                FileManager.escape(getTitle()),
                FileManager.escape(getAuthor()),
                String.valueOf(getPublicationYear()),
                FileManager.escape(getCategory()),
                getStatus().name(),
                FileManager.escape(issueMonth),
                FileManager.escape(frequency),
                FileManager.escape(editor)
        );
    }
}
