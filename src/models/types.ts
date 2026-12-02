export enum ResourceStatus {
  AVAILABLE = 'AVAILABLE',
  LOCKED = 'LOCKED',
  ISSUED = 'ISSUED',
}

export enum ResourceType {
  BOOK = 'BOOK',
  JOURNAL = 'JOURNAL',
  MAGAZINE = 'MAGAZINE',
}

export enum ReservationStatus {
  ACTIVE = 'ACTIVE',
  FULFILLED = 'FULFILLED',
  CANCELLED = 'CANCELLED',
  EXPIRED = 'EXPIRED',
}

export enum TransactionStatus {
  ISSUED = 'ISSUED',
  RETURNED = 'RETURNED',
}

export interface User {
  userId: string;
  name: string;
  email: string;
  phone: string;
  password: string;
}

export interface LibraryMember {
  memberId: string;
  name: string;
  role: string;
  shift: string;
  password: string;
  itemsIssued: number;
  itemsReturned: number;
}

export interface Reservation {
  requestId: string;
  userId: string;
  userName: string;
  resourceId: string;
  resourceTitle: string;
  createdAtEpochMs: number;
  expiresAtEpochMs: number;
  status: ReservationStatus;
}

export interface Transaction {
  transactionId: string;
  userId: string;
  userName: string;
  memberId: string;
  memberName: string;
  resourceId: string;
  resourceTitle: string;
  issueDateEpochMs: number;
  dueDateEpochMs: number;
  returnDateEpochMs: number;
  status: TransactionStatus;
}

export interface Fine {
  fineId: string;
  transactionId: string;
  userId: string;
  userName: string;
  resourceId: string;
  resourceTitle: string;
  overdueDays: number;
  ratePerDay: number;
  amount: number;
  paid: boolean;
  assessedAtEpochMs: number;
}

export type SerializedResource =
  | {
      type: ResourceType.BOOK;
      resourceId: string;
      title: string;
      author: string;
      publicationYear: number;
      category: string;
      status: ResourceStatus;
      isbn: string;
      publisher: string;
      pageCount: number;
    }
  | {
      type: ResourceType.JOURNAL;
      resourceId: string;
      title: string;
      author: string;
      publicationYear: number;
      category: string;
      status: ResourceStatus;
      issn: string;
      volume: number;
      issueNumber: number;
      fieldOfStudy: string;
    }
  | {
      type: ResourceType.MAGAZINE;
      resourceId: string;
      title: string;
      author: string;
      publicationYear: number;
      category: string;
      status: ResourceStatus;
      issueMonth: string;
      frequency: string;
      editor: string;
    };

export interface LibrarySnapshot {
  resources: SerializedResource[];
  users: User[];
  members: LibraryMember[];
  reservations: Reservation[];
  transactions: Transaction[];
  fines: Fine[];
}
