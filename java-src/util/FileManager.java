package util;

import model.*;

import java.awt.Desktop;
import java.io.BufferedWriter;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * Handles all local file persistence for resources, users, library members,
 * reservations, transactions, fines, and formatted text reports.
 */
public class FileManager {
    private static final String DATA_DIR = "library_data";
    private static final String RESOURCES_FILE = "resources.txt";
    private static final String USERS_FILE = "users.txt";
    private static final String MEMBERS_FILE = "members.txt";
    private static final String RESERVATIONS_FILE = "reservations.txt";
    private static final String TRANSACTIONS_FILE = "transactions.txt";
    private static final String FINES_FILE = "fines.txt";
    private static final String REPORT_FILE = "library_records_report.txt";

    private final Path dataDirPath;

    public FileManager() {
        this.dataDirPath = Paths.get(DATA_DIR);
        ensureDataDirectory();
    }

    private void ensureDataDirectory() {
        try {
            if (!Files.exists(dataDirPath)) {
                Files.createDirectories(dataDirPath);
            }
        } catch (IOException e) {
            System.err.println("Could not initialize data directory: " + e.getMessage());
        }
    }

    public boolean hasExistingData() {
        return Files.exists(dataDirPath.resolve(RESOURCES_FILE))
                && Files.exists(dataDirPath.resolve(USERS_FILE))
                && Files.exists(dataDirPath.resolve(MEMBERS_FILE));
    }

    public static String escape(String value) {
        if (value == null) {
            return "";
        }
        return value.replace("\\", "\\\\")
                .replace("|", "\\p")
                .replace("\n", "\\n")
                .replace("\r", "");
    }

    public static String unescape(String value) {
        if (value == null) {
            return "";
        }
        StringBuilder sb = new StringBuilder();
        boolean escaped = false;
        for (int i = 0; i < value.length(); i++) {
            char c = value.charAt(i);
            if (escaped) {
                if (c == 'p') {
                    sb.append('|');
                } else if (c == 'n') {
                    sb.append('\n');
                } else {
                    sb.append(c);
                }
                escaped = false;
            } else if (c == '\\') {
                escaped = true;
            } else {
                sb.append(c);
            }
        }
        if (escaped) {
            sb.append('\\');
        }
        return sb.toString();
    }

    public void saveAll(
            List<LibraryResource> resources,
            List<User> users,
            List<LibraryMember> members,
            List<Reservation> reservations,
            List<Transaction> transactions,
            List<Fine> fines) {
        ensureDataDirectory();
        writeLines(RESOURCES_FILE, resources.stream().map(LibraryResource::toFileRecord).toList());
        writeLines(USERS_FILE, users.stream().map(User::toFileRecord).toList());
        writeLines(MEMBERS_FILE, members.stream().map(LibraryMember::toFileRecord).toList());
        writeLines(RESERVATIONS_FILE, reservations.stream().map(Reservation::toFileRecord).toList());
        writeLines(TRANSACTIONS_FILE, transactions.stream().map(Transaction::toFileRecord).toList());
        writeLines(FINES_FILE, fines.stream().map(Fine::toFileRecord).toList());
    }

    private void writeLines(String fileName, List<String> lines) {
        Path filePath = dataDirPath.resolve(fileName);
        try (BufferedWriter writer = Files.newBufferedWriter(filePath, StandardCharsets.UTF_8)) {
            for (String line : lines) {
                writer.write(line);
                writer.newLine();
            }
        } catch (IOException e) {
            System.err.println("Error writing " + fileName + ": " + e.getMessage());
        }
    }

    private List<String> readLines(String fileName) {
        Path filePath = dataDirPath.resolve(fileName);
        if (!Files.exists(filePath)) {
            return new ArrayList<>();
        }
        try {
            return Files.readAllLines(filePath, StandardCharsets.UTF_8);
        } catch (IOException e) {
            System.err.println("Error reading " + fileName + ": " + e.getMessage());
            return new ArrayList<>();
        }
    }

    public List<LibraryResource> loadResources() {
        List<LibraryResource> list = new ArrayList<>();
        for (String line : readLines(RESOURCES_FILE)) {
            if (line.isBlank()) continue;
            String[] p = line.split("\\|", -1);
            if (p.length < 7) continue;
            String type = p[0];
            String id = unescape(p[1]);
            String title = unescape(p[2]);
            String author = unescape(p[3]);
            int year = parseIntSafe(p[4], 2024);
            String category = unescape(p[5]);
            ResourceStatus status = ResourceStatus.valueOf(p[6]);
            switch (type) {
                case "BOOK" -> {
                    String isbn = p.length > 7 ? unescape(p[7]) : "";
                    String publisher = p.length > 8 ? unescape(p[8]) : "";
                    int pages = p.length > 9 ? parseIntSafe(p[9], 200) : 200;
                    list.add(new Book(id, title, author, year, category, status, isbn, publisher, pages));
                }
                case "JOURNAL" -> {
                    String issn = p.length > 7 ? unescape(p[7]) : "";
                    int volume = p.length > 8 ? parseIntSafe(p[8], 1) : 1;
                    int issue = p.length > 9 ? parseIntSafe(p[9], 1) : 1;
                    String field = p.length > 10 ? unescape(p[10]) : "";
                    list.add(new Journal(id, title, author, year, category, status, issn, volume, issue, field));
                }
                case "MAGAZINE" -> {
                    String issueMonth = p.length > 7 ? unescape(p[7]) : "";
                    String frequency = p.length > 8 ? unescape(p[8]) : "Monthly";
                    String editor = p.length > 9 ? unescape(p[9]) : "";
                    list.add(new Magazine(id, title, author, year, category, status, issueMonth, frequency, editor));
                }
            }
        }
        return list;
    }

    public List<User> loadUsers() {
        List<User> list = new ArrayList<>();
        for (String line : readLines(USERS_FILE)) {
            if (line.isBlank()) continue;
            String[] p = line.split("\\|", -1);
            if (p.length < 5) continue;
            list.add(new User(unescape(p[0]), unescape(p[1]), unescape(p[2]), unescape(p[3]), unescape(p[4])));
        }
        return list;
    }

    public List<LibraryMember> loadMembers() {
        List<LibraryMember> list = new ArrayList<>();
        for (String line : readLines(MEMBERS_FILE)) {
            if (line.isBlank()) continue;
            String[] p = line.split("\\|", -1);
            if (p.length < 7) continue;
            list.add(new LibraryMember(
                    unescape(p[0]),
                    unescape(p[1]),
                    unescape(p[2]),
                    unescape(p[3]),
                    unescape(p[4]),
                    parseIntSafe(p[5], 0),
                    parseIntSafe(p[6], 0)
            ));
        }
        return list;
    }

    public List<Reservation> loadReservations() {
        List<Reservation> list = new ArrayList<>();
        for (String line : readLines(RESERVATIONS_FILE)) {
            if (line.isBlank()) continue;
            String[] p = line.split("\\|", -1);
            if (p.length < 8) continue;
            list.add(new Reservation(
                    unescape(p[0]),
                    unescape(p[1]),
                    unescape(p[2]),
                    unescape(p[3]),
                    unescape(p[4]),
                    parseLongSafe(p[5], System.currentTimeMillis()),
                    parseLongSafe(p[6], System.currentTimeMillis()),
                    Reservation.Status.valueOf(p[7])
            ));
        }
        return list;
    }

    public List<Transaction> loadTransactions() {
        List<Transaction> list = new ArrayList<>();
        for (String line : readLines(TRANSACTIONS_FILE)) {
            if (line.isBlank()) continue;
            String[] p = line.split("\\|", -1);
            if (p.length < 11) continue;
            list.add(new Transaction(
                    unescape(p[0]),
                    unescape(p[1]),
                    unescape(p[2]),
                    unescape(p[3]),
                    unescape(p[4]),
                    unescape(p[5]),
                    unescape(p[6]),
                    parseLongSafe(p[7], 0L),
                    parseLongSafe(p[8], 0L),
                    parseLongSafe(p[9], 0L),
                    Transaction.Status.valueOf(p[10])
            ));
        }
        return list;
    }

    public List<Fine> loadFines() {
        List<Fine> list = new ArrayList<>();
        for (String line : readLines(FINES_FILE)) {
            if (line.isBlank()) continue;
            String[] p = line.split("\\|", -1);
            if (p.length < 11) continue;
            list.add(new Fine(
                    unescape(p[0]),
                    unescape(p[1]),
                    unescape(p[2]),
                    unescape(p[3]),
                    unescape(p[4]),
                    unescape(p[5]),
                    parseLongSafe(p[6], 0L),
                    parseDoubleSafe(p[7], 1.50),
                    parseDoubleSafe(p[8], 0.0),
                    Boolean.parseBoolean(p[9]),
                    parseLongSafe(p[10], 0L)
            ));
        }
        return list;
    }

    public Path exportFormattedReport(
            List<LibraryResource> resources,
            List<User> users,
            List<LibraryMember> members,
            List<Reservation> reservations,
            List<Transaction> transactions,
            List<Fine> fines) throws IOException {
        ensureDataDirectory();
        Path reportPath = dataDirPath.resolve(REPORT_FILE);
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss").withZone(ZoneId.systemDefault());

        try (BufferedWriter w = Files.newBufferedWriter(reportPath, StandardCharsets.UTF_8)) {
            w.write("====================================================================\n");
            w.write("DIGITAL LIBRARY MANAGEMENT SYSTEM - RECORDS EXPORT\n");
            w.write("Generated: " + fmt.format(Instant.now()) + "\n");
            w.write("====================================================================\n\n");

            w.write("--- RESOURCES (" + resources.size() + ") ---\n");
            for (LibraryResource r : resources) {
                w.write(String.format("%s | %s | %s | %s | %d | %s | %s%n",
                        r.getResourceId(), r.getResourceType().getLabel(), r.getTitle(),
                        r.getAuthor(), r.getPublicationYear(), r.getStatus().getDisplayName(), r.getCategoryDetails()));
            }
            w.write("\n--- LIBRARY MEMBERS (" + members.size() + ") ---\n");
            for (LibraryMember m : members) {
                w.write(String.format("%s | %s | %s | Shift: %s | Issued: %d | Returned: %d%n",
                        m.getMemberId(), m.getName(), m.getRole(), m.getShift(), m.getItemsIssued(), m.getItemsReturned()));
            }
            w.write("\n--- USERS (" + users.size() + ") ---\n");
            for (User u : users) {
                w.write(String.format("%s | %s | %s%n", u.getUserId(), u.getName(), u.getContactInfo()));
            }
            w.write("\n--- RESERVATIONS (" + reservations.size() + ") ---\n");
            for (Reservation res : reservations) {
                w.write(String.format("%s | User: %s (%s) | Resource: %s (%s) | Created: %s | Status: %s%n",
                        res.getRequestId(), res.getUserName(), res.getUserId(),
                        res.getResourceTitle(), res.getResourceId(), res.getFormattedCreatedAt(), res.getStatus().getLabel()));
            }
            w.write("\n--- TRANSACTIONS (" + transactions.size() + ") ---\n");
            for (Transaction t : transactions) {
                w.write(String.format("%s | %s -> %s (%s) | Staff: %s | Issued: %s | Due: %s | Returned: %s | %s%n",
                        t.getTransactionId(), t.getResourceTitle(), t.getUserName(), t.getUserId(),
                        t.getMemberName(), t.getFormattedIssueDate(), t.getFormattedDueDate(),
                        t.getFormattedReturnDate(), t.getStatus().getLabel()));
            }
            w.write("\n--- FINES (" + fines.size() + ") ---\n");
            for (Fine f : fines) {
                w.write(String.format("%s | Tx: %s | %s (%s) | %s | %d days x $%.2f = $%.2f | %s%n",
                        f.getFineId(), f.getTransactionId(), f.getUserName(), f.getUserId(),
                        f.getResourceTitle(), f.getOverdueDays(), f.getRatePerDay(), f.getAmount(),
                        f.isPaid() ? "PAID" : "UNPAID"));
            }
        }
        return reportPath;
    }

    public boolean openReportFile() {
        File reportFile = dataDirPath.resolve(REPORT_FILE).toFile();
        if (!reportFile.exists()) {
            return false;
        }
        if (Desktop.isDesktopSupported()) {
            try {
                Desktop.getDesktop().open(reportFile);
                return true;
            } catch (IOException e) {
                return false;
            }
        }
        return false;
    }

    public Path getDataDirPath() {
        return dataDirPath.toAbsolutePath();
    }

    private int parseIntSafe(String raw, int fallback) {
        try {
            return Integer.parseInt(raw.trim());
        } catch (NumberFormatException e) {
            return fallback;
        }
    }

    private long parseLongSafe(String raw, long fallback) {
        try {
            return Long.parseLong(raw.trim());
        } catch (NumberFormatException e) {
            return fallback;
        }
    }

    private double parseDoubleSafe(String raw, double fallback) {
        try {
            return Double.parseDouble(raw.trim());
        } catch (NumberFormatException e) {
            return fallback;
        }
    }
}
