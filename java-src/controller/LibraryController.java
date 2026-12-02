package controller;

import model.*;

import javax.swing.Timer;
import java.io.IOException;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * MVC Controller connecting LibraryManager (Model) with Swing Dashboard frames (View).
 * Runs a 1-second background Swing Timer to evaluate reservation expirations
 * against real system timestamps and notify active views.
 */
public class LibraryController {
    private final LibraryManager model;
    private final List<Runnable> refreshListeners = new CopyOnWriteArrayList<>();
    private final Timer countdownTimer;

    public LibraryController(LibraryManager model) {
        this.model = model;
        this.countdownTimer = new Timer(1000, e -> {
            model.expireReservations();
            notifyListeners();
        });
        this.countdownTimer.start();
    }

    public void addRefreshListener(Runnable listener) {
        refreshListeners.add(listener);
    }

    public void removeRefreshListener(Runnable listener) {
        refreshListeners.remove(listener);
    }

    public void notifyListeners() {
        for (Runnable r : refreshListeners) {
            r.run();
        }
    }

    // --- Authentication ---

    public Optional<User> loginUser(String idOrName, String password) {
        return model.authenticateUser(idOrName, password);
    }

    public Optional<LibraryMember> loginMember(String idOrName, String password) {
        return model.authenticateMember(idOrName, password);
    }

    public User registerUser(String name, String email, String phone, String password) {
        User created = model.registerUser(name, email, phone, password);
        notifyListeners();
        return created;
    }

    public LibraryMember registerMember(String name, String role, String shift, String password) {
        LibraryMember created = model.registerMember(name, role, shift, password);
        notifyListeners();
        return created;
    }

    // --- Resources ---

    public List<LibraryResource> getAllResources() {
        model.expireReservations();
        return model.getResources();
    }

    public String generateNextResourceId(ResourceType type) {
        return model.generateNextResourceId(type);
    }

    public void saveResource(LibraryResource resource) {
        model.addOrUpdateResource(resource);
        notifyListeners();
    }

    public String deleteResource(String resourceId) {
        String err = model.deleteResource(resourceId);
        if (err == null) {
            notifyListeners();
        }
        return err;
    }

    // --- Users & Members ---

    public List<User> getAllUsers() {
        return model.getUsers();
    }

    public List<LibraryMember> getAllMembers() {
        return model.getMembers();
    }

    public String deleteMember(String memberId, String currentLoggedInMemberId) {
        String err = model.deleteMember(memberId, currentLoggedInMemberId);
        if (err == null) {
            notifyListeners();
        }
        return err;
    }

    // --- Reservations ---

    public String lockResource(String userId, String resourceId) {
        String err = model.lockResourceForUser(userId, resourceId);
        if (err == null) {
            notifyListeners();
        }
        return err;
    }

    public String cancelReservation(String requestId, String actingUserIdOrNull) {
        String err = model.cancelReservation(requestId, actingUserIdOrNull);
        if (err == null) {
            notifyListeners();
        }
        return err;
    }

    public List<Reservation> getAllReservations() {
        model.expireReservations();
        return model.getReservations();
    }

    public List<Reservation> getActiveReservations() {
        model.expireReservations();
        return model.getActiveReservations();
    }

    // --- Circulation (Issue / Return / Records) ---

    public String issueResource(String userId, String resourceId, String memberId) {
        String err = model.issueResource(userId, resourceId, memberId);
        if (err == null) {
            notifyListeners();
        }
        return err;
    }

    public String fulfillReservation(String requestId, String memberId) {
        String err = model.fulfillReservation(requestId, memberId);
        if (err == null) {
            notifyListeners();
        }
        return err;
    }

    public LibraryManager.ReturnOutcome returnResource(String resourceId, String memberId) {
        LibraryManager.ReturnOutcome outcome = model.returnResource(resourceId, memberId);
        if (outcome.isSuccess()) {
            notifyListeners();
        }
        return outcome;
    }

    public List<Transaction> getAllTransactions() {
        return model.getTransactions();
    }

    public List<Fine> getAllFines() {
        return model.getFines();
    }

    public void markFinePaid(String fineId) {
        model.markFinePaid(fineId);
        notifyListeners();
    }

    // --- File Operations ---

    public void saveAllToFiles() {
        model.saveAll();
    }

    public Path exportRecordsReport() throws IOException {
        return model.exportReport();
    }

    public boolean openRecordsReport() {
        return model.openReportFile();
    }

    public void resetAllData() {
        model.clearAndResetSampleData();
        notifyListeners();
    }

    public Path getDataDirectoryPath() {
        return model.getDataDirPath();
    }
}
