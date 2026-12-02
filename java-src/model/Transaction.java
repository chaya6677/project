package model;

import util.FileManager;

import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

/**
 * Represents an issue/return circulation transaction handled by a LibraryMember.
 */
public class Transaction {
    public enum Status {
        ISSUED("Issued"),
        RETURNED("Returned");

        private final String label;

        Status(String label) {
            this.label = label;
        }

        public String getLabel() {
            return label;
        }
    }

    private static final DateTimeFormatter DATE_FORMATTER =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm").withZone(ZoneId.systemDefault());

    private final String transactionId;
    private final String userId;
    private final String userName;
    private final String memberId;
    private final String memberName;
    private final String resourceId;
    private final String resourceTitle;
    private final long issueDateEpochMs;
    private final long dueDateEpochMs;
    private long returnDateEpochMs;
    private Status status;

    public Transaction(
            String transactionId,
            String userId,
            String userName,
            String memberId,
            String memberName,
            String resourceId,
            String resourceTitle,
            long issueDateEpochMs,
            long dueDateEpochMs,
            long returnDateEpochMs,
            Status status) {
        this.transactionId = transactionId;
        this.userId = userId;
        this.userName = userName;
        this.memberId = memberId;
        this.memberName = memberName;
        this.resourceId = resourceId;
        this.resourceTitle = resourceTitle;
        this.issueDateEpochMs = issueDateEpochMs;
        this.dueDateEpochMs = dueDateEpochMs;
        this.returnDateEpochMs = returnDateEpochMs;
        this.status = status;
    }

    public String getTransactionId() {
        return transactionId;
    }

    public String getUserId() {
        return userId;
    }

    public String getUserName() {
        return userName;
    }

    public String getMemberId() {
        return memberId;
    }

    public String getMemberName() {
        return memberName;
    }

    public String getResourceId() {
        return resourceId;
    }

    public String getResourceTitle() {
        return resourceTitle;
    }

    public long getIssueDateEpochMs() {
        return issueDateEpochMs;
    }

    public long getDueDateEpochMs() {
        return dueDateEpochMs;
    }

    public long getReturnDateEpochMs() {
        return returnDateEpochMs;
    }

    public void setReturnDateEpochMs(long returnDateEpochMs) {
        this.returnDateEpochMs = returnDateEpochMs;
    }

    public Status getStatus() {
        return status;
    }

    public void setStatus(Status status) {
        this.status = status;
    }

    public boolean isOverdue(long nowEpochMs) {
        long checkTime = status == Status.RETURNED ? returnDateEpochMs : nowEpochMs;
        return checkTime > dueDateEpochMs;
    }

    public long getOverdueDays(long nowEpochMs) {
        long checkTime = status == Status.RETURNED ? returnDateEpochMs : nowEpochMs;
        if (checkTime <= dueDateEpochMs) {
            return 0L;
        }
        long diffMs = checkTime - dueDateEpochMs;
        return (long) Math.ceil(diffMs / (1000.0 * 60.0 * 60.0 * 24.0));
    }

    public String getFormattedIssueDate() {
        return DATE_FORMATTER.format(Instant.ofEpochMilli(issueDateEpochMs));
    }

    public String getFormattedDueDate() {
        return DATE_FORMATTER.format(Instant.ofEpochMilli(dueDateEpochMs));
    }

    public String getFormattedReturnDate() {
        return returnDateEpochMs > 0 ? DATE_FORMATTER.format(Instant.ofEpochMilli(returnDateEpochMs)) : "-";
    }

    public String toFileRecord() {
        return String.join("|",
                FileManager.escape(transactionId),
                FileManager.escape(userId),
                FileManager.escape(userName),
                FileManager.escape(memberId),
                FileManager.escape(memberName),
                FileManager.escape(resourceId),
                FileManager.escape(resourceTitle),
                String.valueOf(issueDateEpochMs),
                String.valueOf(dueDateEpochMs),
                String.valueOf(returnDateEpochMs),
                status.name()
        );
    }
}
