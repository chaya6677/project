package model;

import util.FileManager;

import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

/**
 * Represents a 60-minute resource lock/reservation created by a User.
 * Remaining time is always computed against System.currentTimeMillis() and expiresAtEpochMs.
 */
public class Reservation {
    public enum Status {
        ACTIVE("Active"),
        FULFILLED("Fulfilled"),
        CANCELLED("Cancelled"),
        EXPIRED("Expired");

        private final String label;

        Status(String label) {
            this.label = label;
        }

        public String getLabel() {
            return label;
        }
    }

    public static final long ONE_HOUR_MILLIS = 60L * 60L * 1000L;
    private static final DateTimeFormatter FORMATTER =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss").withZone(ZoneId.systemDefault());

    private final String requestId;
    private final String userId;
    private final String userName;
    private final String resourceId;
    private final String resourceTitle;
    private final long createdAtEpochMs;
    private final long expiresAtEpochMs;
    private Status status;

    public Reservation(
            String requestId,
            String userId,
            String userName,
            String resourceId,
            String resourceTitle,
            long createdAtEpochMs,
            long expiresAtEpochMs,
            Status status) {
        this.requestId = requestId;
        this.userId = userId;
        this.userName = userName;
        this.resourceId = resourceId;
        this.resourceTitle = resourceTitle;
        this.createdAtEpochMs = createdAtEpochMs;
        this.expiresAtEpochMs = expiresAtEpochMs;
        this.status = status;
    }

    public String getRequestId() {
        return requestId;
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

    public long getCreatedAtEpochMs() {
        return createdAtEpochMs;
    }

    public long getExpiresAtEpochMs() {
        return expiresAtEpochMs;
    }

    public Status getStatus() {
        return status;
    }

    public void setStatus(Status status) {
        this.status = status;
    }

    public boolean isExpired(long currentEpochMs) {
        return status == Status.ACTIVE && currentEpochMs >= expiresAtEpochMs;
    }

    public long getRemainingMillis(long currentEpochMs) {
        if (status != Status.ACTIVE) {
            return 0L;
        }
        return Math.max(0L, expiresAtEpochMs - currentEpochMs);
    }

    public String getFormattedRemainingTime(long currentEpochMs) {
        if (status != Status.ACTIVE) {
            return "00:00";
        }
        long remainingSec = getRemainingMillis(currentEpochMs) / 1000L;
        long minutes = remainingSec / 60L;
        long seconds = remainingSec % 60L;
        return String.format("%02d:%02d", minutes, seconds);
    }

    public String getFormattedCreatedAt() {
        return FORMATTER.format(Instant.ofEpochMilli(createdAtEpochMs));
    }

    public String toFileRecord() {
        return String.join("|",
                FileManager.escape(requestId),
                FileManager.escape(userId),
                FileManager.escape(userName),
                FileManager.escape(resourceId),
                FileManager.escape(resourceTitle),
                String.valueOf(createdAtEpochMs),
                String.valueOf(expiresAtEpochMs),
                status.name()
        );
    }
}
