package model;

import util.FileManager;

/**
 * Concrete LibraryResource subclass representing a Book.
 */
public class Book extends LibraryResource {
    private String isbn;
    private String publisher;
    private int pageCount;

    public Book(
            String resourceId,
            String title,
            String author,
            int publicationYear,
            String category,
            ResourceStatus status,
            String isbn,
            String publisher,
            int pageCount) {
        super(resourceId, title, author, publicationYear, category, status);
        this.isbn = isbn;
        this.publisher = publisher;
        this.pageCount = pageCount;
    }

    public String getIsbn() {
        return isbn;
    }

    public void setIsbn(String isbn) {
        this.isbn = isbn;
    }

    public String getPublisher() {
        return publisher;
    }

    public void setPublisher(String publisher) {
        this.publisher = publisher;
    }

    public int getPageCount() {
        return pageCount;
    }

    public void setPageCount(int pageCount) {
        this.pageCount = pageCount;
    }

    @Override
    public ResourceType getResourceType() {
        return ResourceType.BOOK;
    }

    @Override
    public String getCategoryDetails() {
        return String.format("ISBN: %s | Publisher: %s | %d pages", isbn, publisher, pageCount);
    }

    @Override
    public String displayResourceInfo() {
        return String.format(
                "Type: Book%nResource ID: %s%nTitle: %s%nAuthor: %s%nCategory: %s%nPublication Year: %d%nStatus: %s%nISBN: %s%nPublisher: %s%nPages: %d%nLoan Period: %d days%nOverdue Fine Rate: $%.2f / day",
                getResourceId(), getTitle(), getAuthor(), getCategory(), getPublicationYear(),
                getStatus().getDisplayName(), isbn, publisher, pageCount,
                getLoanPeriodDays(), getDailyFineRate()
        );
    }

    @Override
    public int getLoanPeriodDays() {
        return 14;
    }

    @Override
    public double getDailyFineRate() {
        return 1.50;
    }

    @Override
    public String toFileRecord() {
        return String.join("|",
                "BOOK",
                FileManager.escape(getResourceId()),
                FileManager.escape(getTitle()),
                FileManager.escape(getAuthor()),
                String.valueOf(getPublicationYear()),
                FileManager.escape(getCategory()),
                getStatus().name(),
                FileManager.escape(isbn),
                FileManager.escape(publisher),
                String.valueOf(pageCount)
        );
    }
}
