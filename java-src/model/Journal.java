package model;

import util.FileManager;

/**
 * Concrete LibraryResource subclass representing an academic or technical Journal.
 */
public class Journal extends LibraryResource {
    private String issn;
    private int volume;
    private int issueNumber;
    private String fieldOfStudy;

    public Journal(
            String resourceId,
            String title,
            String author,
            int publicationYear,
            String category,
            ResourceStatus status,
            String issn,
            int volume,
            int issueNumber,
            String fieldOfStudy) {
        super(resourceId, title, author, publicationYear, category, status);
        this.issn = issn;
        this.volume = volume;
        this.issueNumber = issueNumber;
        this.fieldOfStudy = fieldOfStudy;
    }

    public String getIssn() {
        return issn;
    }

    public void setIssn(String issn) {
        this.issn = issn;
    }

    public int getVolume() {
        return volume;
    }

    public void setVolume(int volume) {
        this.volume = volume;
    }

    public int getIssueNumber() {
        return issueNumber;
    }

    public void setIssueNumber(int issueNumber) {
        this.issueNumber = issueNumber;
    }

    public String getFieldOfStudy() {
        return fieldOfStudy;
    }

    public void setFieldOfStudy(String fieldOfStudy) {
        this.fieldOfStudy = fieldOfStudy;
    }

    @Override
    public ResourceType getResourceType() {
        return ResourceType.JOURNAL;
    }

    @Override
    public String getCategoryDetails() {
        return String.format("ISSN: %s | Vol. %d, No. %d | Field: %s", issn, volume, issueNumber, fieldOfStudy);
    }

    @Override
    public String displayResourceInfo() {
        return String.format(
                "Type: Journal%nResource ID: %s%nTitle: %s%nEditor/Author: %s%nCategory: %s%nPublication Year: %d%nStatus: %s%nISSN: %s%nVolume: %d%nIssue Number: %d%nField of Study: %s%nLoan Period: %d days%nOverdue Fine Rate: $%.2f / day",
                getResourceId(), getTitle(), getAuthor(), getCategory(), getPublicationYear(),
                getStatus().getDisplayName(), issn, volume, issueNumber, fieldOfStudy,
                getLoanPeriodDays(), getDailyFineRate()
        );
    }

    @Override
    public int getLoanPeriodDays() {
        return 7;
    }

    @Override
    public double getDailyFineRate() {
        return 2.50;
    }

    @Override
    public String toFileRecord() {
        return String.join("|",
                "JOURNAL",
                FileManager.escape(getResourceId()),
                FileManager.escape(getTitle()),
                FileManager.escape(getAuthor()),
                String.valueOf(getPublicationYear()),
                FileManager.escape(getCategory()),
                getStatus().name(),
                FileManager.escape(issn),
                String.valueOf(volume),
                String.valueOf(issueNumber),
                FileManager.escape(fieldOfStudy)
        );
    }
}
