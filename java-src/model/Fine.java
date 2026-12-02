package model;

import util.FileManager;

import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

/**
 * Represents an overdue fine assessed upon late return of a library resource.
 */
public class Fine {
    private static final DateTimeFormatter DATE_FORMATTER =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm").withZone(ZoneId.systemDefault());

    private final String fineId;
    private final String transactionId;
    private final String userId;
    private final String userName;
    private final String resourceId;
    private final String resourceTitle;
    private final long overdueDays;
    private final double ratePerDay;
    private final double amount;
    private boolean paid;
    private final long assessedAtEpochMs;

    public Fine(
            String fineId,
            String transactionId,
            String userId,
            String userName,
            String resourceId,
            String resourceTitle,
            long overdueDays,
            double ratePerDay,
            double amount,
            boolean paid,
            long assessedAtEpochMs) {
        this.fineId = fineId;
        this.transactionId = transactionId;
        this.userId = userId;
        this.userName = userName;
        this.resourceId = resourceId;
        this.resourceTitle = resourceTitle;
        this.overdueDays = overdueDays;
        this.ratePerDay = ratePerDay;
        this.amount = amount;
        this.paid = paid;
        this.assessedAtEpochMs = assessedAtEpochMs;
    }

    public String getFineId() {
        return fineId;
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

    public String getResourceId() {
        return resourceId;
    }

    public String getResourceTitle() {
        return resourceTitle;
    }

    public long getOverdueDays() {
        return overdueDays;
    }

    public double getRatePerDay() {
        return ratePerDay;
    }

    public double getAmount() {
        return amount;
    }

    public boolean isPaid() {
        return paid;
    }

    public void setPaid(boolean paid) {
        this.paid = paid;
    }

    public long getAssessedAtEpochMs() {
        return assessedAtEpochMs;
    }

    public String getFormattedAssessedAt() {
        return DATE_FORMATTER.format(Instant.ofEpochMilli(assessedAtEpochMs));
    }

    public String toFileRecord() {
        return String.join("|",
                FileManager.escape(fineId),
                FileManager.escape(transactionId),
                FileManager.escape(userId),
                FileManager.escape(userName),
                FileManager.escape(resourceId),
                FileManager.escape(resourceTitle),
                String.valueOf(overdueDays),
                String.valueOf(ratePerDay),
                String.valueOf(amount),
                String.valueOf(paid),
                String.valueOf(assessedAtEpochMs)
        );
    }
}
