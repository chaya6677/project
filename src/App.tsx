import { useEffect, useState } from 'react';
import { HeaderBanner } from './components/HeaderBanner';
import { JavaSourceModal } from './components/JavaSourceModal';
import { LibraryMemberDashboard } from './components/LibraryMemberDashboard';
import { LoginView } from './components/LoginView';
import { UserDashboard } from './components/UserDashboard';
import {
  calculateOverdueDays,
  createFineRecord,
  createInitialSnapshot,
  expireReservationsInSnapshot,
  generateNextId,
  instantiateResources,
  loadOrSeedSnapshot,
  ONE_HOUR_MS,
} from './controllers/LibraryController';
import {
  LibraryMember,
  LibrarySnapshot,
  ReservationStatus,
  ResourceStatus,
  SerializedResource,
  TransactionStatus,
  User,
} from './models/types';
import { FileStorage } from './storage/FileStorage';

type Session =
  | { kind: 'USER'; userId: string }
  | { kind: 'MEMBER'; memberId: string }
  | null;

export default function App() {
  const [snapshot, setSnapshot] = useState<LibrarySnapshot>(() => loadOrSeedSnapshot());
  const [session, setSession] = useState<Session>(null);
  const [now, setNow] = useState<number>(() => Date.now());
  const [showJavaSource, setShowJavaSource] = useState(false);

  // Persist snapshot changes to localStorage
  const commitSnapshot = (updater: (prev: LibrarySnapshot) => LibrarySnapshot) => {
    setSnapshot((prev) => {
      const next = updater(prev);
      FileStorage.save(next);
      return next;
    });
  };

  // 1-second timer for real system-timestamp countdown & automatic 60-min expiration
  useEffect(() => {
    const timer = window.setInterval(() => {
      const current = Date.now();
      setNow(current);
      setSnapshot((prev) => {
        const swept = expireReservationsInSnapshot(prev, current);
        if (swept.changed) {
          FileStorage.save(swept.snapshot);
          return swept.snapshot;
        }
        return prev;
      });
    }, 1000);
    return () => window.clearInterval(timer);
  }, []);

  const currentUser: User | undefined =
    session?.kind === 'USER'
      ? snapshot.users.find((u) => u.userId === session.userId)
      : undefined;

  const currentMember: LibraryMember | undefined =
    session?.kind === 'MEMBER'
      ? snapshot.members.find((m) => m.memberId === session.memberId)
      : undefined;

  // --- Auth Handlers ---

  const handleLoginUser = (idOrName: string, password: string): string | null => {
    const key = idOrName.trim().toLowerCase();
    const match = snapshot.users.find(
      (u) =>
        (u.userId.toLowerCase() === key || u.name.toLowerCase() === key) &&
        u.password === password,
    );
    if (!match) return 'Invalid User ID/Name or password.';
    setSession({ kind: 'USER', userId: match.userId });
    return null;
  };

  const handleLoginMember = (idOrName: string, password: string): string | null => {
    const key = idOrName.trim().toLowerCase();
    const match = snapshot.members.find(
      (m) =>
        (m.memberId.toLowerCase() === key || m.name.toLowerCase() === key) &&
        m.password === password,
    );
    if (!match) return 'Invalid Library Member ID/Name or password.';
    setSession({ kind: 'MEMBER', memberId: match.memberId });
    return null;
  };

  const handleRegisterUser = (name: string, email: string, phone: string, password: string): User => {
    const userId = generateNextId(
      'U',
      snapshot.users.map((u) => u.userId),
      101,
    );
    const created: User = { userId, name, email, phone, password };
    commitSnapshot((prev) => ({ ...prev, users: [...prev.users, created] }));
    return created;
  };

  const handleRegisterMember = (
    name: string,
    role: string,
    shift: string,
    password: string,
  ): LibraryMember => {
    const memberId = generateNextId(
      'S',
      snapshot.members.map((m) => m.memberId),
      1,
    );
    const created: LibraryMember = {
      memberId,
      name,
      role,
      shift,
      password,
      itemsIssued: 0,
      itemsReturned: 0,
    };
    commitSnapshot((prev) => ({ ...prev, members: [...prev.members, created] }));
    return created;
  };

  // --- Reservation Handlers ---

  const handleLockResource = (userId: string, resourceId: string): string | null => {
    const current = Date.now();
    const swept = expireReservationsInSnapshot(snapshot, current).snapshot;
    const resource = swept.resources.find((r) => r.resourceId === resourceId);
    const user = swept.users.find((u) => u.userId === userId);
    if (!resource || !user) return 'User or resource not found.';
    if (resource.status !== ResourceStatus.AVAILABLE) {
      return `Resource is currently ${resource.status} and cannot be locked.`;
    }
    const duplicateLock = swept.reservations.some(
      (r) => r.resourceId === resourceId && r.status === ReservationStatus.ACTIVE,
    );
    if (duplicateLock) return 'This resource is already reserved by another user.';

    const requestId = generateNextId(
      'REQ-',
      swept.reservations.map((r) => r.requestId),
      1001,
    );

    const newReservation = {
      requestId,
      userId: user.userId,
      userName: user.name,
      resourceId: resource.resourceId,
      resourceTitle: resource.title,
      createdAtEpochMs: current,
      expiresAtEpochMs: current + ONE_HOUR_MS,
      status: ReservationStatus.ACTIVE,
    };

    const nextSnapshot: LibrarySnapshot = {
      ...swept,
      resources: swept.resources.map((r) =>
        r.resourceId === resourceId ? { ...r, status: ResourceStatus.LOCKED } : r,
      ),
      reservations: [...swept.reservations, newReservation],
    };
    FileStorage.save(nextSnapshot);
    setSnapshot(nextSnapshot);
    return null;
  };

  const handleCancelReservation = (
    requestId: string,
    actingUserId: string | null,
  ): string | null => {
    const req = snapshot.reservations.find((r) => r.requestId === requestId);
    if (!req) return 'Reservation request not found.';
    if (actingUserId && req.userId !== actingUserId) {
      return 'You can only cancel your own reservations.';
    }
    if (req.status !== ReservationStatus.ACTIVE) {
      return 'Only active reservations can be cancelled.';
    }
    commitSnapshot((prev) => ({
      ...prev,
      reservations: prev.reservations.map((r) =>
        r.requestId === requestId ? { ...r, status: ReservationStatus.CANCELLED } : r,
      ),
      resources: prev.resources.map((res) =>
        res.resourceId === req.resourceId && res.status === ResourceStatus.LOCKED
          ? { ...res, status: ResourceStatus.AVAILABLE }
          : res,
      ),
    }));
    return null;
  };

  // --- Staff Resource & Member Handlers ---

  const handleSaveResource = (saved: SerializedResource) => {
    commitSnapshot((prev) => {
      const exists = prev.resources.some((r) => r.resourceId === saved.resourceId);
      return {
        ...prev,
        resources: exists
          ? prev.resources.map((r) => (r.resourceId === saved.resourceId ? saved : r))
          : [...prev.resources, saved],
      };
    });
  };

  const handleDeleteResource = (resourceId: string): string | null => {
    const target = snapshot.resources.find((r) => r.resourceId === resourceId);
    if (!target) return 'Resource not found.';
    if (target.status === ResourceStatus.ISSUED) {
      return 'Cannot delete an issued resource. Process its return first.';
    }
    commitSnapshot((prev) => ({
      ...prev,
      resources: prev.resources.filter((r) => r.resourceId !== resourceId),
      reservations: prev.reservations.map((res) =>
        res.resourceId === resourceId && res.status === ReservationStatus.ACTIVE
          ? { ...res, status: ReservationStatus.CANCELLED }
          : res,
      ),
    }));
    return null;
  };

  const handleDeleteMember = (memberId: string): string | null => {
    if (currentMember && currentMember.memberId === memberId) {
      return 'You cannot delete the currently logged-in library member.';
    }
    commitSnapshot((prev) => ({
      ...prev,
      members: prev.members.filter((m) => m.memberId !== memberId),
    }));
    return null;
  };

  // --- Staff Circulation Handlers ---

  const handleIssueResource = (
    userId: string,
    resourceId: string,
    memberId: string,
  ): string | null => {
    const current = Date.now();
    const swept = expireReservationsInSnapshot(snapshot, current).snapshot;
    const user = swept.users.find((u) => u.userId === userId);
    const rawRes = swept.resources.find((r) => r.resourceId === resourceId);
    const staff = swept.members.find((m) => m.memberId === memberId);

    if (!user || !rawRes || !staff) return 'Invalid user, resource, or staff member.';
    if (rawRes.status === ResourceStatus.ISSUED) {
      return 'This resource is already issued to another user.';
    }

    const activeLock = swept.reservations.find(
      (r) => r.resourceId === resourceId && r.status === ReservationStatus.ACTIVE,
    );
    if (rawRes.status === ResourceStatus.LOCKED && activeLock?.userId !== userId) {
      return `Resource is locked by ${activeLock?.userName ?? 'another user'}.`;
    }

    const [instantiated] = instantiateResources([rawRes]);
    const dueDateEpochMs = current + instantiated.getLoanPeriodDays() * 24 * 60 * 60 * 1000;
    const transactionId = generateNextId(
      'TX-',
      swept.transactions.map((t) => t.transactionId),
      5001,
    );

    const nextSnapshot: LibrarySnapshot = {
      ...swept,
      resources: swept.resources.map((r) =>
        r.resourceId === resourceId ? { ...r, status: ResourceStatus.ISSUED } : r,
      ),
      reservations: swept.reservations.map((r) =>
        activeLock && r.requestId === activeLock.requestId
          ? { ...r, status: ReservationStatus.FULFILLED }
          : r,
      ),
      transactions: [
        ...swept.transactions,
        {
          transactionId,
          userId: user.userId,
          userName: user.name,
          memberId: staff.memberId,
          memberName: staff.name,
          resourceId: rawRes.resourceId,
          resourceTitle: rawRes.title,
          issueDateEpochMs: current,
          dueDateEpochMs,
          returnDateEpochMs: 0,
          status: TransactionStatus.ISSUED,
        },
      ],
      members: swept.members.map((m) =>
        m.memberId === staff.memberId ? { ...m, itemsIssued: m.itemsIssued + 1 } : m,
      ),
    };
    FileStorage.save(nextSnapshot);
    setSnapshot(nextSnapshot);
    return null;
  };

  const handleFulfillReservation = (requestId: string, memberId: string): string | null => {
    const req = snapshot.reservations.find((r) => r.requestId === requestId);
    if (!req) return 'Reservation request not found.';
    if (req.status !== ReservationStatus.ACTIVE) {
      return `Reservation is no longer active (${req.status}).`;
    }
    return handleIssueResource(req.userId, req.resourceId, memberId);
  };

  const handleReturnResource = (
    resourceId: string,
    memberId: string,
  ): { ok: boolean; message: string } => {
    const current = Date.now();
    const tx = snapshot.transactions.find(
      (t) => t.resourceId === resourceId && t.status === TransactionStatus.ISSUED,
    );
    const rawRes = snapshot.resources.find((r) => r.resourceId === resourceId);
    if (!tx || !rawRes) {
      return { ok: false, message: 'Active issue transaction not found for this resource.' };
    }

    const [instantiated] = instantiateResources([rawRes]);
    const overdueDays = calculateOverdueDays(tx.dueDateEpochMs, current);
    const newFine =
      overdueDays > 0
        ? createFineRecord(snapshot.fines, tx, instantiated, overdueDays, current)
        : null;

    commitSnapshot((prev) => ({
      ...prev,
      resources: prev.resources.map((r) =>
        r.resourceId === resourceId ? { ...r, status: ResourceStatus.AVAILABLE } : r,
      ),
      transactions: prev.transactions.map((t) =>
        t.transactionId === tx.transactionId
          ? { ...t, returnDateEpochMs: current, status: TransactionStatus.RETURNED }
          : t,
      ),
      members: prev.members.map((m) =>
        m.memberId === memberId ? { ...m, itemsReturned: m.itemsReturned + 1 } : m,
      ),
      fines: newFine ? [...prev.fines, newFine] : prev.fines,
    }));

    if (newFine) {
      return {
        ok: true,
        message: `Returned ${rawRes.title}. Overdue by ${overdueDays} day(s); assessed fine $${newFine.amount.toFixed(2)} (${newFine.fineId}).`,
      };
    }
    return { ok: true, message: `Returned ${rawRes.title} on time with no overdue fine.` };
  };

  const handleMarkFinePaid = (fineId: string) => {
    commitSnapshot((prev) => ({
      ...prev,
      fines: prev.fines.map((f) => (f.fineId === fineId ? { ...f, paid: true } : f)),
    }));
  };

  const handleClearAllData = () => {
    const fresh = createInitialSnapshot();
    FileStorage.save(fresh);
    setSnapshot(fresh);
  };

  const sessionLabel = currentMember
    ? `Library member: ${currentMember.name} (${currentMember.memberId})`
    : currentUser
      ? `User: ${currentUser.name} (${currentUser.userId})`
      : undefined;

  return (
    <div className="min-h-screen bg-[#EEF1F6] text-slate-900 flex flex-col">
      <HeaderBanner sessionLabel={sessionLabel} onLogout={() => setSession(null)} />

      <div className="flex-1">
        {!session && (
          <LoginView
            onLoginUser={handleLoginUser}
            onLoginMember={handleLoginMember}
            onRegisterUser={handleRegisterUser}
            onRegisterMember={handleRegisterMember}
            onOpenJavaSource={() => setShowJavaSource(true)}
          />
        )}

        {currentUser && (
          <UserDashboard
            user={currentUser}
            snapshot={snapshot}
            now={now}
            onLockResource={(resourceId) => handleLockResource(currentUser.userId, resourceId)}
            onCancelReservation={(requestId) =>
              handleCancelReservation(requestId, currentUser.userId)
            }
            onOpenJavaSource={() => setShowJavaSource(true)}
          />
        )}

        {currentMember && (
          <LibraryMemberDashboard
            member={currentMember}
            snapshot={snapshot}
            now={now}
            onSaveResource={handleSaveResource}
            onDeleteResource={handleDeleteResource}
            onDeleteMember={handleDeleteMember}
            onAddMember={handleRegisterMember}
            onFulfillReservation={(reqId) =>
              handleFulfillReservation(reqId, currentMember.memberId)
            }
            onCancelReservation={(reqId) => handleCancelReservation(reqId, null)}
            onIssueResource={(userId, resId) =>
              handleIssueResource(userId, resId, currentMember.memberId)
            }
            onReturnResource={(resId) =>
              handleReturnResource(resId, currentMember.memberId)
            }
            onMarkFinePaid={handleMarkFinePaid}
            onClearAllData={handleClearAllData}
            onSaveRecordsToFile={() => FileStorage.downloadRecordsFile(snapshot)}
            onImportRecordsFile={(imported) => {
              FileStorage.save(imported);
              setSnapshot(imported);
            }}
            onOpenJavaSource={() => setShowJavaSource(true)}
          />
        )}
      </div>

      {showJavaSource && <JavaSourceModal onClose={() => setShowJavaSource(false)} />}
    </div>
  );
}
