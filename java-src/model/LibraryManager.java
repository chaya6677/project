package model;

import util.FileManager;

import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Central domain model and business-logic manager for the Digital Library Management System.
 * Enforces reservation exclusivity, 60-minute timestamp expiration, circulation rules,
 * overdue fine assessment, and automatic file persistence.
 */
public class LibraryManager {
    private final FileManager fileManager;
    private final List<LibraryResource> resources = new ArrayList<>();
    private final List<User> users = new ArrayList<>();
    private final List<LibraryMember> members = new ArrayList<>();
    private final List<Reservation> reservations = new ArrayList<>();
    private final List<Transaction> transactions = new ArrayList<>();
    private final List<Fine> fines = new ArrayList<>();

    public LibraryManager(FileManager fileManager) {
        this.fileManager = fileManager;
        loadOrInitialize();
    }

    public synchronized void loadOrInitialize() {
        resources.clear();
        users.clear();
        members.clear();
        reservations.clear();
        transactions.clear();
        fines.clear();

        if (fileManager.hasExistingData()) {
            resources.addAll(fileManager.loadResources());
            users.addAll(fileManager.loadUsers());
            members.addAll(fileManager.loadMembers());
            reservations.addAll(fileManager.loadReservations());
            transactions.addAll(fileManager.loadTransactions());
            fines.addAll(fileManager.loadFines());
            expireReservations();
        } else {
            seedSampleData();
            saveAll();
        }
    }

    public synchronized void clearAndResetSampleData() {
        resources.clear();
        users.clear();
        members.clear();
        reservations.clear();
        transactions.clear();
        fines.clear();
        seedSampleData();
        saveAll();
    }

    public synchronized void saveAll() {
        fileManager.saveAll(resources, users, members, reservations, transactions, fines);
    }

    public synchronized Path exportReport() throws IOException {
        saveAll();
        return fileManager.exportFormattedReport(resources, users, members, reservations, transactions, fines);
    }

    public boolean openReportFile() {
        return fileManager.openReportFile();
    }

    public Path getDataDirPath() {
        return fileManager.getDataDirPath();
    }

    private void seedSampleData() {
        long now = System.currentTimeMillis();
        long dayMs = 24L * 60L * 60L * 1000L;

        // Staff / Library Members (including S1 chaya from reference UI)
        members.add(new LibraryMember("S1", "chaya", "Head Librarian", "Morning (08:00 - 16:00)", "staff123", 1, 1));
        members.add(new LibraryMember("S2", "arjun", "Circulation Officer", "Evening (14:00 - 22:00)", "staff123", 1, 0));

        // Regular Library Users
        users.add(new User("U101", "Aarav Mehta", "aarav.mehta@campus.edu", "+91-9876543210", "user123"));
        users.add(new User("U102", "Priya Nair", "priya.nair@campus.edu", "+91-9845012345", "user123"));
        users.add(new User("U103", "Rohan Verma", "rohan.verma@campus.edu", "+91-9900112233", "user123"));

        // Polymorphic Library Resources: Books, Journals, Magazines
        resources.add(new Book("B101", "Effective Java (3rd Edition)", "Joshua Bloch", 2018, "Software Engineering",
                ResourceStatus.AVAILABLE, "978-0134685991", "Addison-Wesley", 416));
        resources.add(new Book("B102", "Design Patterns: Elements of Reusable OO Software", "Erich Gamma et al.", 1994, "Software Architecture",
                ResourceStatus.AVAILABLE, "978-0201633610", "Addison-Wesley", 395));
        resources.add(new Book("B103", "Clean Code", "Robert C. Martin", 2008, "Software Engineering",
                ResourceStatus.ISSUED, "978-0132350884", "Prentice Hall", 464));
        resources.add(new Book("B104", "Introduction to Algorithms", "Thomas H. Cormen", 2022, "Computer Science",
                ResourceStatus.LOCKED, "978-0262046305", "MIT Press", 1312));
        resources.add(new Book("B105", "Engineering Mathematics - I (VTU)", "Dr. B.S. Grewal", 2023, "VTU Engineering",
                ResourceStatus.AVAILABLE, "978-8174091956", "Khanna Publishers", 1080));
        resources.add(new Book("B106", "Data Structures and Applications (VTU)", "Ellis Horowitz & Sartaj Sahni", 2022, "VTU Computer Science",
                ResourceStatus.AVAILABLE, "978-0929306407", "Universities Press", 624));
        resources.add(new Book("B107", "Digital Design and Computer Organization (VTU)", "M. Morris Mano", 2023, "VTU Electronics & CSE",
                ResourceStatus.AVAILABLE, "978-9353062019", "Pearson India", 576));
        resources.add(new Book("B108", "Operating System Concepts (VTU)", "Abraham Silberschatz", 2021, "VTU Computer Science",
                ResourceStatus.AVAILABLE, "978-1119800361", "Wiley", 944));
        resources.add(new Book("B109", "Database Management Systems (VTU)", "Raghu Ramakrishnan & Johannes Gehrke", 2022, "VTU Information Science",
                ResourceStatus.AVAILABLE, "978-0072465631", "McGraw-Hill", 1065));
        resources.add(new Book("B110", "Strength of Materials (VTU)", "S.S. Bhavikatti", 2021, "VTU Civil & Mechanical",
                ResourceStatus.AVAILABLE, "978-8125918820", "Vikas Publishing", 498));

        resources.add(new Journal("J201", "IEEE Transactions on Software Engineering", "IEEE Computer Society", 2025, "Computer Science",
                ResourceStatus.AVAILABLE, "0098-5589", 51, 4, "Distributed Systems"));
        resources.add(new Journal("J202", "Journal of Machine Learning Research", "M. Jordan (Ed.)", 2025, "Artificial Intelligence",
                ResourceStatus.AVAILABLE, "1532-4435", 26, 2, "Statistical Learning"));

        resources.add(new Magazine("M301", "ACM Queue: Systems & Architecture", "ACM Publications", 2026, "Technology",
                ResourceStatus.AVAILABLE, "November 2026", "Bi-Monthly", "Kate Matsudaira"));
        resources.add(new Magazine("M302", "Scientific American", "Laura Helmuth", 2026, "Science",
                ResourceStatus.ISSUED, "December 2026", "Monthly", "Laura Helmuth"));

        // Active 60-minute reservation on B104 for U102 (48 minutes remaining from startup)
        long lockCreated = now - (12L * 60L * 1000L);
        reservations.add(new Reservation(
                "REQ-1001", "U102", "Priya Nair", "B104", "Introduction to Algorithms",
                lockCreated, lockCreated + Reservation.ONE_HOUR_MILLIS, Reservation.Status.ACTIVE
        ));

        // Sample Transactions (1 returned, 1 active normal, 1 active overdue for immediate fine testing)
        transactions.add(new Transaction(
                "TX-5001", "U101", "Aarav Mehta", "S1", "chaya",
                "B101", "Effective Java (3rd Edition)",
                now - 18 * dayMs, now - 4 * dayMs, now - 6 * dayMs, Transaction.Status.RETURNED
        ));
        transactions.add(new Transaction(
                "TX-5002", "U101", "Aarav Mehta", "S1", "chaya",
                "B103", "Clean Code",
                now - 3 * dayMs, now + 11 * dayMs, 0L, Transaction.Status.ISSUED
        ));
        transactions.add(new Transaction(
                "TX-5003", "U103", "Rohan Verma", "S2", "arjun",
                "M302", "Scientific American",
                now - 9 * dayMs, now - 4 * dayMs, 0L, Transaction.Status.ISSUED
        ));
    }

    // --- Authentication & Registration ---

    public synchronized Optional<User> authenticateUser(String idOrName, String password) {
        String key = idOrName == null ? "" : idOrName.trim();
        return users.stream()
                .filter(u -> (u.getUserId().equalsIgnoreCase(key) || u.getName().equalsIgnoreCase(key))
                        && u.verifyPassword(password))
                .findFirst();
    }

    public synchronized Optional<LibraryMember> authenticateMember(String idOrName, String password) {
        String key = idOrName == null ? "" : idOrName.trim();
        return members.stream()
                .filter(m -> (m.getMemberId().equalsIgnoreCase(key) || m.getName().equalsIgnoreCase(key))
                        && m.verifyPassword(password))
                .findFirst();
    }

    public synchronized User registerUser(String name, String email, String phone, String password) {
        String newId = generateNextId("U", users.stream().map(User::getUserId).toList(), 101);
        User user = new User(newId, name.trim(), email.trim(), phone.trim(), password);
        users.add(user);
        saveAll();
        return user;
    }

    public synchronized LibraryMember registerMember(String name, String role, String shift, String password) {
        String newId = generateNextId("S", members.stream().map(LibraryMember::getMemberId).toList(), 1);
        LibraryMember member = new LibraryMember(newId, name.trim(), role.trim(), shift.trim(), password, 0, 0);
        members.add(member);
        saveAll();
        return member;
    }

    // --- Expiration Sweep ---

    /**
     * Checks all active reservations against current system epoch time.
     * Any reservation whose expiry timestamp has passed is marked EXPIRED
     * and its locked resource is released back to AVAILABLE.
     */
    public synchronized boolean expireReservations() {
        long now = System.currentTimeMillis();
        boolean changed = false;
        for (Reservation res : reservations) {
            if (res.isExpired(now)) {
                res.setStatus(Reservation.Status.EXPIRED);
                findResourceById(res.getResourceId()).ifPresent(resource -> {
                    if (resource.getStatus() == ResourceStatus.LOCKED) {
                        resource.setStatus(ResourceStatus.AVAILABLE);
                    }
                });
                changed = true;
            }
        }
        if (changed) {
            saveAll();
        }
        return changed;
    }

    // --- Resource CRUD ---

    public synchronized void addOrUpdateResource(LibraryResource resource) {
        Optional<LibraryResource> existing = findResourceById(resource.getResourceId());
        if (existing.isPresent()) {
            int idx = resources.indexOf(existing.get());
            resources.set(idx, resource);
        } else {
            resources.add(resource);
        }
        saveAll();
    }

    public synchronized String deleteResource(String resourceId) {
        Optional<LibraryResource> targetOpt = findResourceById(resourceId);
        if (targetOpt.isEmpty()) {
            return "Resource not found.";
        }
        LibraryResource target = targetOpt.get();
        if (target.getStatus() == ResourceStatus.ISSUED) {
            return "Cannot delete an issued resource. Process its return first.";
        }
        if (target.getStatus() == ResourceStatus.LOCKED) {
            for (Reservation res : reservations) {
                if (res.getResourceId().equals(resourceId) && res.getStatus() == Reservation.Status.ACTIVE) {
                    res.setStatus(Reservation.Status.CANCELLED);
                }
            }
        }
        resources.remove(target);
        saveAll();
        return null;
    }

    public synchronized String deleteMember(String memberId, String currentLoggedInMemberId) {
        if (memberId.equalsIgnoreCase(currentLoggedInMemberId)) {
            return "You cannot delete the currently logged-in library member.";
        }
        Optional<LibraryMember> target = findMemberById(memberId);
        if (target.isEmpty()) {
            return "Library member not found.";
        }
        members.remove(target.get());
        saveAll();
        return null;
    }

    // --- Reservation Lifecycle (60 Minutes) ---

    public synchronized String lockResourceForUser(String userId, String resourceId) {
        expireReservations();
        Optional<User> userOpt = findUserById(userId);
        Optional<LibraryResource> resOpt = findResourceById(resourceId);
        if (userOpt.isEmpty() || resOpt.isEmpty()) {
            return "User or resource not found.";
        }
        LibraryResource resource = resOpt.get();
        if (resource.getStatus() != ResourceStatus.AVAILABLE) {
            return "Resource is currently " + resource.getStatus().getDisplayName() + " and cannot be locked.";
        }
        boolean alreadyActiveForResource = reservations.stream()
                .anyMatch(r -> r.getResourceId().equals(resourceId) && r.getStatus() == Reservation.Status.ACTIVE);
        if (alreadyActiveForResource) {
            return "This resource already has an active reservation.";
        }

        long now = System.currentTimeMillis();
        String reqId = generateNextId("REQ-", reservations.stream().map(Reservation::getRequestId).toList(), 1001);
        Reservation reservation = new Reservation(
                reqId,
                userOpt.get().getUserId(),
                userOpt.get().getName(),
                resource.getResourceId(),
                resource.getTitle(),
                now,
                now + Reservation.ONE_HOUR_MILLIS,
                Reservation.Status.ACTIVE
        );
        reservations.add(reservation);
        resource.setStatus(ResourceStatus.LOCKED);
        saveAll();
        return null;
    }

    public synchronized String cancelReservation(String requestId, String actingUserIdOrNull) {
        expireReservations();
        Optional<Reservation> reqOpt = reservations.stream()
                .filter(r -> r.getRequestId().equals(requestId))
                .findFirst();
        if (reqOpt.isEmpty()) {
            return "Reservation request not found.";
        }
        Reservation res = reqOpt.get();
        if (actingUserIdOrNull != null && !res.getUserId().equals(actingUserIdOrNull)) {
            return "You can only cancel your own reservations.";
        }
        if (res.getStatus() != Reservation.Status.ACTIVE) {
            return "Only active reservations can be cancelled.";
        }
        res.setStatus(Reservation.Status.CANCELLED);
        findResourceById(res.getResourceId()).ifPresent(resource -> {
            if (resource.getStatus() == ResourceStatus.LOCKED) {
                resource.setStatus(ResourceStatus.AVAILABLE);
            }
        });
        saveAll();
        return null;
    }

    // --- Issue & Return (Staff Only) ---

    public synchronized String issueResource(String userId, String resourceId, String memberId) {
        expireReservations();
        Optional<User> userOpt = findUserById(userId);
        Optional<LibraryResource> resOpt = findResourceById(resourceId);
        Optional<LibraryMember> memOpt = findMemberById(memberId);
        if (userOpt.isEmpty() || resOpt.isEmpty() || memOpt.isEmpty()) {
            return "Invalid user, resource, or staff member.";
        }

        LibraryResource resource = resOpt.get();
        if (resource.getStatus() == ResourceStatus.ISSUED) {
            return "This resource is already issued to another user.";
        }

        Optional<Reservation> activeResOpt = reservations.stream()
                .filter(r -> r.getResourceId().equals(resourceId) && r.getStatus() == Reservation.Status.ACTIVE)
                .findFirst();

        if (resource.getStatus() == ResourceStatus.LOCKED) {
            if (activeResOpt.isEmpty() || !activeResOpt.get().getUserId().equals(userId)) {
                return "This resource is locked by another user and cannot be issued to " + userOpt.get().getName() + ".";
            }
            activeResOpt.get().setStatus(Reservation.Status.FULFILLED);
        }

        long now = System.currentTimeMillis();
        long dueMs = now + (resource.getLoanPeriodDays() * 24L * 60L * 60L * 1000L);
        String txId = generateNextId("TX-", transactions.stream().map(Transaction::getTransactionId).toList(), 5001);

        Transaction tx = new Transaction(
                txId,
                userOpt.get().getUserId(),
                userOpt.get().getName(),
                memOpt.get().getMemberId(),
                memOpt.get().getName(),
                resource.getResourceId(),
                resource.getTitle(),
                now,
                dueMs,
                0L,
                Transaction.Status.ISSUED
        );
        transactions.add(tx);
        resource.setStatus(ResourceStatus.ISSUED);
        memOpt.get().incrementItemsIssued();
        saveAll();
        return null;
    }

    public synchronized String fulfillReservation(String requestId, String memberId) {
        expireReservations();
        Optional<Reservation> reqOpt = reservations.stream()
                .filter(r -> r.getRequestId().equals(requestId))
                .findFirst();
        if (reqOpt.isEmpty()) {
            return "Reservation request not found.";
        }
        Reservation res = reqOpt.get();
        if (res.getStatus() != Reservation.Status.ACTIVE) {
            return "Reservation is no longer active (status: " + res.getStatus().getLabel() + ").";
        }
        return issueResource(res.getUserId(), res.getResourceId(), memberId);
    }

    public synchronized ReturnOutcome returnResource(String resourceId, String memberId) {
        Optional<LibraryResource> resOpt = findResourceById(resourceId);
        Optional<LibraryMember> memOpt = findMemberById(memberId);
        if (resOpt.isEmpty() || memOpt.isEmpty()) {
            return new ReturnOutcome(false, "Resource or library member not found.", null);
        }

        Optional<Transaction> txOpt = transactions.stream()
                .filter(t -> t.getResourceId().equals(resourceId) && t.getStatus() == Transaction.Status.ISSUED)
                .findFirst();
        if (txOpt.isEmpty()) {
            return new ReturnOutcome(false, "No active issue record found for this resource.", null);
        }

        long now = System.currentTimeMillis();
        Transaction tx = txOpt.get();
        tx.setReturnDateEpochMs(now);
        tx.setStatus(Transaction.Status.RETURNED);

        LibraryResource resource = resOpt.get();
        resource.setStatus(ResourceStatus.AVAILABLE);
        memOpt.get().incrementItemsReturned();

        Fine assessedFine = null;
        long overdueDays = tx.getOverdueDays(now);
        if (overdueDays > 0) {
            double rate = resource.getDailyFineRate();
            double amount = overdueDays * rate;
            String fineId = generateNextId("FINE-", fines.stream().map(Fine::getFineId).toList(), 3001);
            assessedFine = new Fine(
                    fineId,
                    tx.getTransactionId(),
                    tx.getUserId(),
                    tx.getUserName(),
                    resource.getResourceId(),
                    resource.getTitle(),
                    overdueDays,
                    rate,
                    amount,
                    false,
                    now
            );
            fines.add(assessedFine);
        }

        saveAll();
        return new ReturnOutcome(true, "Resource returned successfully.", assessedFine);
    }

    public synchronized void markFinePaid(String fineId) {
        fines.stream()
                .filter(f -> f.getFineId().equals(fineId))
                .findFirst()
                .ifPresent(f -> {
                    f.setPaid(true);
                    saveAll();
                });
    }

    // --- Queries & Lookups ---

    public synchronized List<LibraryResource> getResources() {
        return Collections.unmodifiableList(new ArrayList<>(resources));
    }

    public synchronized List<User> getUsers() {
        return Collections.unmodifiableList(new ArrayList<>(users));
    }

    public synchronized List<LibraryMember> getMembers() {
        return Collections.unmodifiableList(new ArrayList<>(members));
    }

    public synchronized List<Reservation> getReservations() {
        return Collections.unmodifiableList(new ArrayList<>(reservations));
    }

    public synchronized List<Reservation> getActiveReservations() {
        return reservations.stream()
                .filter(r -> r.getStatus() == Reservation.Status.ACTIVE)
                .collect(Collectors.toList());
    }

    public synchronized List<Transaction> getTransactions() {
        return Collections.unmodifiableList(new ArrayList<>(transactions));
    }

    public synchronized List<Fine> getFines() {
        return Collections.unmodifiableList(new ArrayList<>(fines));
    }

    public synchronized Optional<LibraryResource> findResourceById(String id) {
        return resources.stream().filter(r -> r.getResourceId().equalsIgnoreCase(id)).findFirst();
    }

    public synchronized Optional<User> findUserById(String id) {
        return users.stream().filter(u -> u.getUserId().equalsIgnoreCase(id)).findFirst();
    }

    public synchronized Optional<LibraryMember> findMemberById(String id) {
        return members.stream().filter(m -> m.getMemberId().equalsIgnoreCase(id)).findFirst();
    }

    public synchronized String generateNextResourceId(ResourceType type) {
        String prefix = switch (type) {
            case BOOK -> "B";
            case JOURNAL -> "J";
            case MAGAZINE -> "M";
        };
        int start = switch (type) {
            case BOOK -> 101;
            case JOURNAL -> 201;
            case MAGAZINE -> 301;
        };
        return generateNextId(prefix, resources.stream().map(LibraryResource::getResourceId).toList(), start);
    }

    private String generateNextId(String prefix, List<String> existingIds, int startNum) {
        int max = startNum - 1;
        for (String id : existingIds) {
            if (id != null && id.startsWith(prefix)) {
                try {
                    int n = Integer.parseInt(id.substring(prefix.length()));
                    if (n > max) {
                        max = n;
                    }
                } catch (NumberFormatException ignored) {
                }
            }
        }
        return prefix + (max + 1);
    }

    public static class ReturnOutcome {
        private final boolean success;
        private final String message;
        private final Fine fine;

        public ReturnOutcome(boolean success, String message, Fine fine) {
            this.success = success;
            this.message = message;
            this.fine = fine;
        }

        public boolean isSuccess() {
            return success;
        }

        public String getMessage() {
            return message;
        }

        public Fine getFine() {
            return fine;
        }
    }
}
