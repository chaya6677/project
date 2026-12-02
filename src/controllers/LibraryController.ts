import {
  Book,
  deserializeResource,
  Journal,
  LibraryResource,
  Magazine,
} from '../models/LibraryResource';
import {
  Fine,
  LibraryMember,
  LibrarySnapshot,
  Reservation,
  ReservationStatus,
  ResourceStatus,
  ResourceType,
  SerializedResource,
  Transaction,
  TransactionStatus,
  User,
} from '../models/types';
import { FileStorage } from '../storage/FileStorage';

export const ONE_HOUR_MS = 60 * 60 * 1000;
const DAY_MS = 24 * 60 * 60 * 1000;

export function createInitialSnapshot(): LibrarySnapshot {
  const now = Date.now();
  const lockCreated = now - 12 * 60 * 1000;

  const resources: SerializedResource[] = [
    new Book(
      'B101',
      'Effective Java (3rd Edition)',
      'Joshua Bloch',
      2018,
      'Software Engineering',
      ResourceStatus.AVAILABLE,
      '978-0134685991',
      'Addison-Wesley',
      416,
    ).toPlainObject(),
    new Book(
      'B102',
      'Design Patterns: Elements of Reusable OO Software',
      'Erich Gamma et al.',
      1994,
      'Software Architecture',
      ResourceStatus.AVAILABLE,
      '978-0201633610',
      'Addison-Wesley',
      395,
    ).toPlainObject(),
    new Book(
      'B103',
      'Clean Code',
      'Robert C. Martin',
      2008,
      'Software Engineering',
      ResourceStatus.ISSUED,
      '978-0132350884',
      'Prentice Hall',
      464,
    ).toPlainObject(),
    new Book(
      'B104',
      'Introduction to Algorithms',
      'Thomas H. Cormen',
      2022,
      'Computer Science',
      ResourceStatus.LOCKED,
      '978-0262046305',
      'MIT Press',
      1312,
    ).toPlainObject(),
    new Book(
      'B105',
      'Engineering Mathematics - I (VTU)',
      'Dr. B.S. Grewal',
      2023,
      'VTU Engineering',
      ResourceStatus.AVAILABLE,
      '978-8174091956',
      'Khanna Publishers',
      1080,
    ).toPlainObject(),
    new Book(
      'B106',
      'Data Structures and Applications (VTU)',
      'Ellis Horowitz & Sartaj Sahni',
      2022,
      'VTU Computer Science',
      ResourceStatus.AVAILABLE,
      '978-0929306407',
      'Universities Press',
      624,
    ).toPlainObject(),
    new Book(
      'B107',
      'Digital Design and Computer Organization (VTU)',
      'M. Morris Mano',
      2023,
      'VTU Electronics & CSE',
      ResourceStatus.AVAILABLE,
      '978-9353062019',
      'Pearson India',
      576,
    ).toPlainObject(),
    new Book(
      'B108',
      'Operating System Concepts (VTU)',
      'Abraham Silberschatz',
      2021,
      'VTU Computer Science',
      ResourceStatus.AVAILABLE,
      '978-1119800361',
      'Wiley',
      944,
    ).toPlainObject(),
    new Book(
      'B109',
      'Database Management Systems (VTU)',
      'Raghu Ramakrishnan & Johannes Gehrke',
      2022,
      'VTU Information Science',
      ResourceStatus.AVAILABLE,
      '978-0072465631',
      'McGraw-Hill',
      1065,
    ).toPlainObject(),
    new Book(
      'B110',
      'Strength of Materials (VTU)',
      'S.S. Bhavikatti',
      2021,
      'VTU Civil & Mechanical',
      ResourceStatus.AVAILABLE,
      '978-8125918820',
      'Vikas Publishing',
      498,
    ).toPlainObject(),
    new Journal(
      'J201',
      'IEEE Transactions on Software Engineering',
      'IEEE Computer Society',
      2025,
      'Computer Science',
      ResourceStatus.AVAILABLE,
      '0098-5589',
      51,
      4,
      'Distributed Systems',
    ).toPlainObject(),
    new Journal(
      'J202',
      'Journal of Machine Learning Research',
      'M. Jordan (Ed.)',
      2025,
      'Artificial Intelligence',
      ResourceStatus.AVAILABLE,
      '1532-4435',
      26,
      2,
      'Statistical Learning',
    ).toPlainObject(),
    new Magazine(
      'M301',
      'ACM Queue: Systems & Architecture',
      'ACM Publications',
      2026,
      'Technology',
      ResourceStatus.AVAILABLE,
      'November 2026',
      'Bi-Monthly',
      'Kate Matsudaira',
    ).toPlainObject(),
    new Magazine(
      'M302',
      'Scientific American',
      'Laura Helmuth',
      2026,
      'Science',
      ResourceStatus.ISSUED,
      'December 2026',
      'Monthly',
      'Laura Helmuth',
    ).toPlainObject(),
  ];

  const members: LibraryMember[] = [
    {
      memberId: 'S1',
      name: 'chaya',
      role: 'Head Librarian',
      shift: 'Morning (08:00 - 16:00)',
      password: 'staff123',
      itemsIssued: 2,
      itemsReturned: 1,
    },
    {
      memberId: 'S2',
      name: 'arjun',
      role: 'Circulation Officer',
      shift: 'Evening (14:00 - 22:00)',
      password: 'staff123',
      itemsIssued: 1,
      itemsReturned: 0,
    },
  ];

  const users: User[] = [
    {
      userId: 'U101',
      name: 'Aarav Mehta',
      email: 'aarav.mehta@campus.edu',
      phone: '+91-9876543210',
      password: 'user123',
    },
    {
      userId: 'U102',
      name: 'Priya Nair',
      email: 'priya.nair@campus.edu',
      phone: '+91-9845012345',
      password: 'user123',
    },
    {
      userId: 'U103',
      name: 'Rohan Verma',
      email: 'rohan.verma@campus.edu',
      phone: '+91-9900112233',
      password: 'user123',
    },
  ];

  const reservations: Reservation[] = [
    {
      requestId: 'REQ-1001',
      userId: 'U102',
      userName: 'Priya Nair',
      resourceId: 'B104',
      resourceTitle: 'Introduction to Algorithms',
      createdAtEpochMs: lockCreated,
      expiresAtEpochMs: lockCreated + ONE_HOUR_MS,
      status: ReservationStatus.ACTIVE,
    },
  ];

  const transactions: Transaction[] = [
    {
      transactionId: 'TX-5001',
      userId: 'U101',
      userName: 'Aarav Mehta',
      memberId: 'S1',
      memberName: 'chaya',
      resourceId: 'B101',
      resourceTitle: 'Effective Java (3rd Edition)',
      issueDateEpochMs: now - 18 * DAY_MS,
      dueDateEpochMs: now - 4 * DAY_MS,
      returnDateEpochMs: now - 6 * DAY_MS,
      status: TransactionStatus.RETURNED,
    },
    {
      transactionId: 'TX-5002',
      userId: 'U101',
      userName: 'Aarav Mehta',
      memberId: 'S1',
      memberName: 'chaya',
      resourceId: 'B103',
      resourceTitle: 'Clean Code',
      issueDateEpochMs: now - 3 * DAY_MS,
      dueDateEpochMs: now + 11 * DAY_MS,
      returnDateEpochMs: 0,
      status: TransactionStatus.ISSUED,
    },
    {
      transactionId: 'TX-5003',
      userId: 'U103',
      userName: 'Rohan Verma',
      memberId: 'S2',
      memberName: 'arjun',
      resourceId: 'M302',
      resourceTitle: 'Scientific American',
      issueDateEpochMs: now - 9 * DAY_MS,
      dueDateEpochMs: now - 4 * DAY_MS,
      returnDateEpochMs: 0,
      status: TransactionStatus.ISSUED,
    },
  ];

  return {
    resources,
    users,
    members,
    reservations,
    transactions,
    fines: [],
  };
}

export function generateNextId(prefix: string, existingIds: string[], startNum: number): string {
  let max = startNum - 1;
  for (const id of existingIds) {
    if (id.startsWith(prefix)) {
      const parsed = Number.parseInt(id.slice(prefix.length), 10);
      if (!Number.isNaN(parsed) && parsed > max) {
        max = parsed;
      }
    }
  }
  return `${prefix}${max + 1}`;
}

export function expireReservationsInSnapshot(snapshot: LibrarySnapshot, now: number = Date.now()): {
  snapshot: LibrarySnapshot;
  changed: boolean;
} {
  let changed = false;
  const expiredResourceIds = new Set<string>();

  const nextReservations = snapshot.reservations.map((res) => {
    if (res.status === ReservationStatus.ACTIVE && now >= res.expiresAtEpochMs) {
      changed = true;
      expiredResourceIds.add(res.resourceId);
      return { ...res, status: ReservationStatus.EXPIRED };
    }
    return res;
  });

  if (!changed) {
    return { snapshot, changed: false };
  }

  const nextResources = snapshot.resources.map((res) => {
    if (expiredResourceIds.has(res.resourceId) && res.status === ResourceStatus.LOCKED) {
      return { ...res, status: ResourceStatus.AVAILABLE };
    }
    return res;
  });

  return {
    snapshot: { ...snapshot, resources: nextResources, reservations: nextReservations },
    changed: true,
  };
}

export function formatRemainingCountdown(expiresAtEpochMs: number, now: number): string {
  const remainingMs = Math.max(0, expiresAtEpochMs - now);
  const totalSec = Math.floor(remainingMs / 1000);
  const mins = Math.floor(totalSec / 60);
  const secs = totalSec % 60;
  return `${String(mins).padStart(2, '0')}:${String(secs).padStart(2, '0')}`;
}

export function formatDateTime(epochMs: number): string {
  if (!epochMs) return '—';
  return new Date(epochMs).toLocaleString(undefined, {
    year: 'numeric',
    month: 'short',
    day: '2-digit',
    hour: '2-digit',
    minute: '2-digit',
  });
}

export function calculateOverdueDays(dueDateEpochMs: number, checkEpochMs: number): number {
  if (checkEpochMs <= dueDateEpochMs) return 0;
  return Math.ceil((checkEpochMs - dueDateEpochMs) / DAY_MS);
}

export function instantiateResources(raw: SerializedResource[]): LibraryResource[] {
  return raw.map(deserializeResource);
}

export function loadOrSeedSnapshot(): LibrarySnapshot {
  const stored = FileStorage.load();
  if (stored && Array.isArray(stored.resources) && Array.isArray(stored.members)) {
    const swept = expireReservationsInSnapshot(stored);
    if (swept.changed) {
      FileStorage.save(swept.snapshot);
    }
    return swept.snapshot;
  }
  const initial = createInitialSnapshot();
  FileStorage.save(initial);
  return initial;
}

export function computeNextResourceId(type: ResourceType, resources: SerializedResource[]): string {
  const prefix = type === ResourceType.BOOK ? 'B' : type === ResourceType.JOURNAL ? 'J' : 'M';
  const start = type === ResourceType.BOOK ? 101 : type === ResourceType.JOURNAL ? 201 : 301;
  return generateNextId(
    prefix,
    resources.map((r) => r.resourceId),
    start,
  );
}

export function createFineRecord(
  existingFines: Fine[],
  tx: Transaction,
  resource: LibraryResource,
  overdueDays: number,
  now: number,
): Fine {
  const rate = resource.getDailyFineRate();
  return {
    fineId: generateNextId(
      'FINE-',
      existingFines.map((f) => f.fineId),
      3001,
    ),
    transactionId: tx.transactionId,
    userId: tx.userId,
    userName: tx.userName,
    resourceId: resource.resourceId,
    resourceTitle: resource.title,
    overdueDays,
    ratePerDay: rate,
    amount: Number((overdueDays * rate).toFixed(2)),
    paid: false,
    assessedAtEpochMs: now,
  };
}
