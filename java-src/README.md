# Digital Library Management System (Java Swing + OOP + MVC)

## Project Structure (`java-src/`)
- `Main.java` — Application entry point launching the MVC system on the Swing Event Dispatch Thread.
- `model/LibraryResource.java` — Abstract base class defining shared properties, polymorphism, loan rules, and fine rates.
- `model/Book.java`, `model/Journal.java`, `model/Magazine.java` — Concrete subclasses extending `LibraryResource`.
- `model/Person.java`, `model/User.java`, `model/LibraryMember.java` — User and Library Staff models demonstrating inheritance and encapsulation.
- `model/Reservation.java` — 60-minute timestamp-driven lock model (`expiresAtEpochMs - System.currentTimeMillis()`).
- `model/Transaction.java`, `model/Fine.java` — Circulation and overdue fine assessment models.
- `model/LibraryManager.java` — Core business logic, validation, automatic expiration, and sample data seeding.
- `util/FileManager.java` — Local persistence in `library_data/` (`resources.txt`, `users.txt`, `members.txt`, `reservations.txt`, `transactions.txt`, `fines.txt`) plus formatted report export (`library_records_report.txt`).
- `controller/LibraryController.java` — MVC controller with a 1-second Swing `Timer` for live countdowns and automatic reservation release.
- `view/LoginFrame.java`, `view/UserDashboardFrame.java`, `view/LibraryMemberDashboardFrame.java`, `view/ThemeConstants.java` — Complete Java Swing GUI.

## Compile & Run Instructions (JDK 17+)
From the `java-src` directory:

```bash
mkdir -p out
javac -d out Main.java model/*.java util/*.java controller/*.java view/*.java
java -cp out Main
```

## Sample Login Credentials
- **Library Member (Staff):** ID `S1` (name `chaya`) / Password `staff123` (or `S2` / `staff123`)
- **Regular User:** ID `U101` (name `Aarav Mehta`) / Password `user123` (or `U102` / `user123`)
