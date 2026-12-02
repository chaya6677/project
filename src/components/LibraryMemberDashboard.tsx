import React, { useMemo, useRef, useState } from 'react';
import { X } from 'lucide-react';
import {
  calculateOverdueDays,
  computeNextResourceId,
  formatDateTime,
  formatRemainingCountdown,
  instantiateResources,
} from '../controllers/LibraryController';
import { Book, Journal, LibraryResource, Magazine } from '../models/LibraryResource';
import {
  LibraryMember,
  LibrarySnapshot,
  ReservationStatus,
  ResourceStatus,
  ResourceType,
  SerializedResource,
  TransactionStatus,
  User,
} from '../models/types';

type StaffTab = 'RESOURCES' | 'MEMBERS' | 'USERS' | 'LOCKED' | 'ISSUE' | 'RETURN' | 'RECORDS';

interface LibraryMemberDashboardProps {
  member: LibraryMember;
  snapshot: LibrarySnapshot;
  now: number;
  onSaveResource: (resource: SerializedResource) => void;
  onDeleteResource: (resourceId: string) => string | null;
  onDeleteMember: (memberId: string) => string | null;
  onAddMember: (name: string, role: string, shift: string, password: string) => LibraryMember;
  onFulfillReservation: (requestId: string) => string | null;
  onCancelReservation: (requestId: string) => string | null;
  onIssueResource: (userId: string, resourceId: string) => string | null;
  onReturnResource: (resourceId: string) => { ok: boolean; message: string };
  onMarkFinePaid: (fineId: string) => void;
  onClearAllData: () => void;
  onSaveRecordsToFile: () => void;
  onImportRecordsFile: (snapshot: LibrarySnapshot) => void;
  onOpenJavaSource: () => void;
}

export const LibraryMemberDashboard: React.FC<LibraryMemberDashboardProps> = ({
  member,
  snapshot,
  now,
  onSaveResource,
  onDeleteResource,
  onDeleteMember,
  onAddMember,
  onFulfillReservation,
  onCancelReservation,
  onIssueResource,
  onReturnResource,
  onMarkFinePaid,
  onClearAllData,
  onSaveRecordsToFile,
  onImportRecordsFile,
  onOpenJavaSource,
}) => {
  const [activeTab, setActiveTab] = useState<StaffTab>('MEMBERS');
  const [feedback, setFeedback] = useState<{ kind: 'ok' | 'err'; text: string } | null>(null);

  // Searches & filters
  const [resourceQuery, setResourceQuery] = useState('');
  const [memberQuery, setMemberQuery] = useState('');
  const [userQuery, setUserQuery] = useState('');
  const [lockedQuery, setLockedQuery] = useState('');
  const [lockedShowAll, setLockedShowAll] = useState(false);
  const [returnQuery, setReturnQuery] = useState('');
  const [recordsQuery, setRecordsQuery] = useState('');
  const [recordsFilter, setRecordsFilter] = useState<
    'ALL_TX' | 'ISSUED' | 'RETURNED' | 'OVERDUE' | 'RESERVATIONS' | 'EXPIRED' | 'FINES'
  >('ALL_TX');

  // Issue form
  const [issueUserId, setIssueUserId] = useState(snapshot.users[0]?.userId ?? '');
  const [issueResourceId, setIssueResourceId] = useState('');

  // Modals
  const [inspectResource, setInspectResource] = useState<LibraryResource | null>(null);
  const [editingResource, setEditingResource] = useState<LibraryResource | null>(null);
  const [showAddResourceModal, setShowAddResourceModal] = useState(false);
  const [inspectMember, setInspectMember] = useState<LibraryMember | null>(null);
  const [inspectUser, setInspectUser] = useState<User | null>(null);
  const [showAddMemberModal, setShowAddMemberModal] = useState(false);

  const fileInputRef = useRef<HTMLInputElement>(null);

  const resources = useMemo(() => instantiateResources(snapshot.resources), [snapshot.resources]);
  const activeReservations = useMemo(
    () => snapshot.reservations.filter((r) => r.status === ReservationStatus.ACTIVE),
    [snapshot.reservations],
  );

  const navButtons: { key: StaffTab; label: string }[] = [
    { key: 'RESOURCES', label: 'Resources' },
    { key: 'MEMBERS', label: 'Library Members' },
    { key: 'USERS', label: 'User Info' },
    { key: 'LOCKED', label: `Locked Requests (${activeReservations.length})` },
    { key: 'ISSUE', label: 'Issue' },
    { key: 'RETURN', label: 'Return' },
    { key: 'RECORDS', label: 'Records' },
  ];

  // Filtered lists
  const filteredResources = useMemo(() => {
    const q = resourceQuery.trim().toLowerCase();
    return resources.filter(
      (r) =>
        !q ||
        r.resourceId.toLowerCase().includes(q) ||
        r.title.toLowerCase().includes(q) ||
        r.author.toLowerCase().includes(q) ||
        r.category.toLowerCase().includes(q) ||
        r.status.toLowerCase().includes(q),
    );
  }, [resources, resourceQuery]);

  const filteredMembers = useMemo(() => {
    const q = memberQuery.trim().toLowerCase();
    return snapshot.members.filter(
      (m) => !q || m.memberId.toLowerCase().includes(q) || m.name.toLowerCase().includes(q),
    );
  }, [snapshot.members, memberQuery]);

  const filteredUsers = useMemo(() => {
    const q = userQuery.trim().toLowerCase();
    return snapshot.users.filter(
      (u) =>
        !q ||
        u.userId.toLowerCase().includes(q) ||
        u.name.toLowerCase().includes(q) ||
        u.email.toLowerCase().includes(q),
    );
  }, [snapshot.users, userQuery]);

  const filteredLocked = useMemo(() => {
    const q = lockedQuery.trim().toLowerCase();
    return snapshot.reservations.filter((r) => {
      if (!lockedShowAll && r.status !== ReservationStatus.ACTIVE) return false;
      return (
        !q ||
        r.requestId.toLowerCase().includes(q) ||
        r.userId.toLowerCase().includes(q) ||
        r.userName.toLowerCase().includes(q) ||
        r.resourceTitle.toLowerCase().includes(q)
      );
    });
  }, [snapshot.reservations, lockedQuery, lockedShowAll]);

  const issuableResources = useMemo(
    () => resources.filter((r) => r.status !== ResourceStatus.ISSUED),
    [resources],
  );

  const effectiveIssueResourceId = useMemo(() => {
    if (issuableResources.some((r) => r.resourceId === issueResourceId)) {
      return issueResourceId;
    }
    return issuableResources[0]?.resourceId ?? '';
  }, [issuableResources, issueResourceId]);

  const issuedTransactions = useMemo(() => {
    const q = returnQuery.trim().toLowerCase();
    return snapshot.transactions.filter((tx) => {
      if (tx.status !== TransactionStatus.ISSUED) return false;
      return (
        !q ||
        tx.resourceId.toLowerCase().includes(q) ||
        tx.resourceTitle.toLowerCase().includes(q) ||
        tx.userName.toLowerCase().includes(q) ||
        tx.userId.toLowerCase().includes(q)
      );
    });
  }, [snapshot.transactions, returnQuery]);

  const handleOpenFileChange = (e: React.ChangeEvent<HTMLInputElement>) => {
    const file = e.target.files?.[0];
    if (!file) return;
    const reader = new FileReader();
    reader.onload = () => {
      try {
        const parsed = JSON.parse(String(reader.result)) as LibrarySnapshot;
        if (parsed && Array.isArray(parsed.resources) && Array.isArray(parsed.members)) {
          onImportRecordsFile(parsed);
          setFeedback({ kind: 'ok', text: `Loaded records from ${file.name}.` });
        } else {
          setFeedback({ kind: 'err', text: 'Invalid records file format.' });
        }
      } catch {
        setFeedback({ kind: 'err', text: 'Could not parse the selected JSON records file.' });
      }
    };
    reader.readAsText(file);
    e.target.value = '';
  };

  return (
    <div className="max-w-6xl mx-auto px-6 py-6">
      {/* Navigation Bar matching reference screenshot */}
      <nav className="flex flex-wrap items-center gap-2.5 mb-5">
        {navButtons.map((btn) => {
          const active = activeTab === btn.key;
          return (
            <button
              key={btn.key}
              type="button"
              onClick={() => {
                setActiveTab(btn.key);
                setFeedback(null);
              }}
              className={`px-4 py-2 rounded text-sm font-semibold transition-colors cursor-pointer whitespace-nowrap shrink-0 ${
                active
                  ? 'bg-[#D9822B] text-slate-900'
                  : 'bg-[#1D4D9F] hover:bg-[#173E82] text-white'
              }`}
            >
              {btn.label}
            </button>
          );
        })}
      </nav>

      {/* Main White Card Container */}
      <section className="bg-white rounded-md border border-slate-200 p-7 shadow-xs">
        {feedback && (
          <div
            className={`mb-5 px-4 py-2.5 rounded text-sm border flex items-center justify-between gap-3 ${
              feedback.kind === 'ok'
                ? 'bg-emerald-50 border-emerald-200 text-emerald-800'
                : 'bg-red-50 border-red-200 text-red-800'
            }`}
          >
            <span>{feedback.text}</span>
            <button
              type="button"
              onClick={() => setFeedback(null)}
              className="text-xs underline cursor-pointer"
            >
              Dismiss
            </button>
          </div>
        )}

        {/* TAB 1: RESOURCES */}
        {activeTab === 'RESOURCES' && (
          <div>
            <div className="flex flex-wrap items-start justify-between gap-4">
              <div>
                <h2 className="text-2xl font-bold text-slate-900">Resources</h2>
                <p className="text-sm text-slate-600 mt-1">
                  Add, edit, delete, and monitor all books, journals, and magazines across available, locked, and issued states.
                </p>
              </div>
              <button
                type="button"
                onClick={() => {
                  setEditingResource(null);
                  setShowAddResourceModal(true);
                }}
                className="px-4 py-2 rounded bg-[#1D4D9F] hover:bg-[#173E82] text-white text-sm font-semibold cursor-pointer whitespace-nowrap shrink-0"
              >
                + Add Resource
              </button>
            </div>

            <input
              type="text"
              value={resourceQuery}
              onChange={(e) => setResourceQuery(e.target.value)}
              placeholder="Search by ID, title, author, category, or status"
              className="mt-4 w-full px-3.5 py-2.5 rounded bg-[#DCE5F2] border border-slate-300 text-sm text-slate-900 placeholder:text-slate-600 focus:outline-none focus:ring-2 focus:ring-[#1D4D9F]"
            />

            <div className="mt-5 overflow-x-auto">
              <table className="w-full text-left border-collapse">
                <thead>
                  <tr className="border-b border-slate-200 text-xs font-semibold text-slate-600">
                    <th className="py-3 pr-4">ID</th>
                    <th className="py-3 pr-4">Type</th>
                    <th className="py-3 pr-4">Title</th>
                    <th className="py-3 pr-4">Author</th>
                    <th className="py-3 pr-4">Year</th>
                    <th className="py-3 pr-4">Status</th>
                    <th className="py-3 text-right">Action</th>
                  </tr>
                </thead>
                <tbody className="divide-y divide-slate-100 text-sm">
                  {filteredResources.map((r) => (
                    <tr key={r.resourceId} className="hover:bg-slate-50/70">
                      <td className="py-3 pr-4 font-mono-tabular font-medium">{r.resourceId}</td>
                      <td className="py-3 pr-4 text-slate-600">{r.getTypeLabel()}</td>
                      <td className="py-3 pr-4 font-medium text-slate-900">{r.title}</td>
                      <td className="py-3 pr-4 text-slate-700">{r.author}</td>
                      <td className="py-3 pr-4 font-mono-tabular text-slate-600">{r.publicationYear}</td>
                      <td className="py-3 pr-4 font-semibold">
                        <span
                          className={
                            r.status === ResourceStatus.AVAILABLE
                              ? 'text-emerald-700'
                              : r.status === ResourceStatus.LOCKED
                                ? 'text-amber-700'
                                : 'text-red-700'
                          }
                        >
                          {r.status}
                        </span>
                      </td>
                      <td className="py-3 text-right whitespace-nowrap space-x-2">
                        <button
                          type="button"
                          onClick={() => setInspectResource(r)}
                          className="px-3 py-1.5 rounded bg-[#1D4D9F] hover:bg-[#173E82] text-white text-xs font-semibold cursor-pointer"
                        >
                          View info
                        </button>
                        <button
                          type="button"
                          onClick={() => {
                            setEditingResource(r);
                            setShowAddResourceModal(true);
                          }}
                          className="px-3 py-1.5 rounded bg-slate-600 hover:bg-slate-700 text-white text-xs font-semibold cursor-pointer"
                        >
                          Edit
                        </button>
                        <button
                          type="button"
                          onClick={() => {
                            const err = onDeleteResource(r.resourceId);
                            setFeedback(
                              err
                                ? { kind: 'err', text: err }
                                : { kind: 'ok', text: `Deleted resource ${r.resourceId}.` },
                            );
                          }}
                          className="px-3 py-1.5 rounded bg-[#B91C1C] hover:bg-[#991B1B] text-white text-xs font-semibold cursor-pointer"
                        >
                          Delete
                        </button>
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          </div>
        )}

        {/* TAB 2: LIBRARY MEMBERS (Exact layout from screenshot) */}
        {activeTab === 'MEMBERS' && (
          <div>
            <div className="flex flex-wrap items-start justify-between gap-4">
              <div>
                <h2 className="text-2xl font-bold text-slate-900">Library Members</h2>
                <p className="text-sm text-slate-600 mt-1">
                  Everyone who registers as a library member appears here. Open a member to see the items they issued and the returns they handled during their shift.
                </p>
              </div>
              <button
                type="button"
                onClick={() => setShowAddMemberModal(true)}
                className="px-4 py-2 rounded bg-[#1D4D9F] hover:bg-[#173E82] text-white text-sm font-semibold cursor-pointer whitespace-nowrap shrink-0"
              >
                + Add Member
              </button>
            </div>

            <input
              type="text"
              value={memberQuery}
              onChange={(e) => setMemberQuery(e.target.value)}
              placeholder="Search by ID or name"
              className="mt-4 w-full px-3.5 py-2.5 rounded bg-[#DCE5F2] border border-slate-300 text-sm text-slate-900 placeholder:text-slate-600 focus:outline-none focus:ring-2 focus:ring-[#1D4D9F]"
            />

            <div className="mt-5 overflow-x-auto">
              <table className="w-full text-left border-collapse">
                <thead>
                  <tr className="border-b border-slate-200 text-xs font-semibold text-slate-600">
                    <th className="py-3 pr-4">ID</th>
                    <th className="py-3 pr-4">Name</th>
                    <th className="py-3 pr-4">Items issued</th>
                    <th className="py-3 pr-4">Items received back</th>
                    <th className="py-3">Action</th>
                  </tr>
                </thead>
                <tbody className="divide-y divide-slate-100 text-sm">
                  {filteredMembers.map((m) => (
                    <tr key={m.memberId} className="hover:bg-slate-50/70">
                      <td className="py-3.5 pr-4 font-mono-tabular text-slate-800">{m.memberId}</td>
                      <td className="py-3.5 pr-4 text-slate-900 font-medium">{m.name}</td>
                      <td className="py-3.5 pr-4 font-mono-tabular text-slate-700">{m.itemsIssued}</td>
                      <td className="py-3.5 pr-4 font-mono-tabular text-slate-700">{m.itemsReturned}</td>
                      <td className="py-3.5 whitespace-nowrap space-x-2">
                        <button
                          type="button"
                          onClick={() => setInspectMember(m)}
                          className="px-3.5 py-1.5 rounded bg-[#1D4D9F] hover:bg-[#173E82] text-white text-xs font-semibold cursor-pointer"
                        >
                          View info
                        </button>
                        <button
                          type="button"
                          onClick={() => {
                            const err = onDeleteMember(m.memberId);
                            setFeedback(
                              err
                                ? { kind: 'err', text: err }
                                : { kind: 'ok', text: `Deleted library member ${m.memberId}.` },
                            );
                          }}
                          className="px-3.5 py-1.5 rounded bg-[#B91C1C] hover:bg-[#991B1B] text-white text-xs font-semibold cursor-pointer"
                        >
                          Delete
                        </button>
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          </div>
        )}

        {/* TAB 3: USER INFO */}
        {activeTab === 'USERS' && (
          <div>
            <h2 className="text-2xl font-bold text-slate-900">User Info</h2>
            <p className="text-sm text-slate-600 mt-1">
              View registered library users, contact details, currently locked resources, and borrowing history.
            </p>

            <input
              type="text"
              value={userQuery}
              onChange={(e) => setUserQuery(e.target.value)}
              placeholder="Search by User ID, name, or email"
              className="mt-4 w-full px-3.5 py-2.5 rounded bg-[#DCE5F2] border border-slate-300 text-sm text-slate-900 placeholder:text-slate-600 focus:outline-none focus:ring-2 focus:ring-[#1D4D9F]"
            />

            <div className="mt-5 overflow-x-auto">
              <table className="w-full text-left border-collapse">
                <thead>
                  <tr className="border-b border-slate-200 text-xs font-semibold text-slate-600">
                    <th className="py-3 pr-4">User ID</th>
                    <th className="py-3 pr-4">Name</th>
                    <th className="py-3 pr-4">Contact</th>
                    <th className="py-3 pr-4">Active Locks</th>
                    <th className="py-3 pr-4">Issued</th>
                    <th className="py-3 pr-4">Returned</th>
                    <th className="py-3 text-right">Action</th>
                  </tr>
                </thead>
                <tbody className="divide-y divide-slate-100 text-sm">
                  {filteredUsers.map((u) => {
                    const locks = activeReservations.filter((r) => r.userId === u.userId).length;
                    const issued = snapshot.transactions.filter(
                      (t) => t.userId === u.userId && t.status === TransactionStatus.ISSUED,
                    ).length;
                    const returned = snapshot.transactions.filter(
                      (t) => t.userId === u.userId && t.status === TransactionStatus.RETURNED,
                    ).length;
                    return (
                      <tr key={u.userId} className="hover:bg-slate-50/70">
                        <td className="py-3 pr-4 font-mono-tabular font-medium">{u.userId}</td>
                        <td className="py-3 pr-4 font-medium text-slate-900">{u.name}</td>
                        <td className="py-3 pr-4 text-slate-600 text-xs">
                          {u.email} · {u.phone}
                        </td>
                        <td className="py-3 pr-4 font-mono-tabular">{locks}</td>
                        <td className="py-3 pr-4 font-mono-tabular">{issued}</td>
                        <td className="py-3 pr-4 font-mono-tabular">{returned}</td>
                        <td className="py-3 text-right">
                          <button
                            type="button"
                            onClick={() => setInspectUser(u)}
                            className="px-3.5 py-1.5 rounded bg-[#1D4D9F] hover:bg-[#173E82] text-white text-xs font-semibold cursor-pointer"
                          >
                            View info
                          </button>
                        </td>
                      </tr>
                    );
                  })}
                </tbody>
              </table>
            </div>
          </div>
        )}

        {/* TAB 4: LOCKED REQUESTS */}
        {activeTab === 'LOCKED' && (
          <div>
            <div className="flex flex-wrap items-start justify-between gap-4">
              <div>
                <h2 className="text-2xl font-bold text-slate-900">Locked Requests</h2>
                <p className="text-sm text-slate-600 mt-1">
                  Confirm collection to convert LOCKED resources to ISSUED, or cancel pending requests. Expired locks release automatically after 60 minutes.
                </p>
              </div>
              <button
                type="button"
                onClick={() => setLockedShowAll((v) => !v)}
                className="px-3.5 py-2 rounded bg-slate-200 hover:bg-slate-300 text-slate-800 text-xs font-semibold cursor-pointer"
              >
                {lockedShowAll ? 'Show Active Only' : 'Show All History'}
              </button>
            </div>

            <input
              type="text"
              value={lockedQuery}
              onChange={(e) => setLockedQuery(e.target.value)}
              placeholder="Search by user ID, user name, or resource name"
              className="mt-4 w-full px-3.5 py-2.5 rounded bg-[#DCE5F2] border border-slate-300 text-sm text-slate-900 placeholder:text-slate-600 focus:outline-none focus:ring-2 focus:ring-[#1D4D9F]"
            />

            <div className="mt-5 overflow-x-auto">
              <table className="w-full text-left border-collapse">
                <thead>
                  <tr className="border-b border-slate-200 text-xs font-semibold text-slate-600">
                    <th className="py-3 pr-3">Request ID</th>
                    <th className="py-3 pr-3">User</th>
                    <th className="py-3 pr-3">Resource</th>
                    <th className="py-3 pr-3">Reserved At</th>
                    <th className="py-3 pr-3">Remaining</th>
                    <th className="py-3 pr-3">Status</th>
                    <th className="py-3 text-right">Action</th>
                  </tr>
                </thead>
                <tbody className="divide-y divide-slate-100 text-sm">
                  {filteredLocked.length === 0 ? (
                    <tr>
                      <td colSpan={7} className="py-8 text-center text-slate-500">
                        No locked reservation requests match the current filter.
                      </td>
                    </tr>
                  ) : (
                    filteredLocked.map((req) => (
                      <tr key={req.requestId} className="hover:bg-slate-50/70">
                        <td className="py-3 pr-3 font-mono-tabular font-medium">{req.requestId}</td>
                        <td className="py-3 pr-3">
                          {req.userName} <span className="text-slate-500 font-mono-tabular">({req.userId})</span>
                        </td>
                        <td className="py-3 pr-3 font-medium text-slate-900">
                          {req.resourceTitle} <span className="text-slate-500 font-mono-tabular">({req.resourceId})</span>
                        </td>
                        <td className="py-3 pr-3 font-mono-tabular text-xs text-slate-600">
                          {formatDateTime(req.createdAtEpochMs)}
                        </td>
                        <td className="py-3 pr-3 font-mono-tabular font-semibold text-[#1D4D9F]">
                          {req.status === ReservationStatus.ACTIVE
                            ? formatRemainingCountdown(req.expiresAtEpochMs, now)
                            : '—'}
                        </td>
                        <td className="py-3 pr-3 font-semibold text-slate-700">{req.status}</td>
                        <td className="py-3 text-right whitespace-nowrap space-x-2">
                          {req.status === ReservationStatus.ACTIVE && (
                            <>
                              <button
                                type="button"
                                onClick={() => {
                                  const err = onFulfillReservation(req.requestId);
                                  setFeedback(
                                    err
                                      ? { kind: 'err', text: err }
                                      : { kind: 'ok', text: `Issued ${req.resourceId} to ${req.userName}.` },
                                  );
                                }}
                                className="px-3 py-1.5 rounded bg-[#1D4D9F] hover:bg-[#173E82] text-white text-xs font-semibold cursor-pointer"
                              >
                                Confirm Issue
                              </button>
                              <button
                                type="button"
                                onClick={() => {
                                  const err = onCancelReservation(req.requestId);
                                  setFeedback(
                                    err
                                      ? { kind: 'err', text: err }
                                      : { kind: 'ok', text: `Cancelled reservation ${req.requestId}.` },
                                  );
                                }}
                                className="px-3 py-1.5 rounded bg-[#B91C1C] hover:bg-[#991B1B] text-white text-xs font-semibold cursor-pointer"
                              >
                                Cancel
                              </button>
                            </>
                          )}
                        </td>
                      </tr>
                    ))
                  )}
                </tbody>
              </table>
            </div>
          </div>
        )}

        {/* TAB 5: ISSUE */}
        {activeTab === 'ISSUE' && (
          <div>
            <h2 className="text-2xl font-bold text-slate-900">Issue Resource</h2>
            <p className="text-sm text-slate-600 mt-1">
              Verify availability or reservation ownership and issue a resource to a registered user.
            </p>

            <div className="mt-5 max-w-2xl bg-slate-50 border border-slate-200 rounded-md p-6 space-y-4">
              <div>
                <label className="block text-xs font-semibold text-slate-700 mb-1">
                  Select User
                </label>
                <select
                  value={issueUserId}
                  onChange={(e) => setIssueUserId(e.target.value)}
                  className="w-full px-3 py-2.5 rounded bg-white border border-slate-300 text-sm"
                >
                  {snapshot.users.map((u) => (
                    <option key={u.userId} value={u.userId}>
                      {u.userId} — {u.name}
                    </option>
                  ))}
                </select>
              </div>

              <div>
                <label className="block text-xs font-semibold text-slate-700 mb-1">
                  Select Resource (Available or Reserved)
                </label>
                <select
                  value={effectiveIssueResourceId}
                  onChange={(e) => setIssueResourceId(e.target.value)}
                  className="w-full px-3 py-2.5 rounded bg-white border border-slate-300 text-sm"
                >
                  {issuableResources.length === 0 ? (
                    <option value="">No available or reserved resources</option>
                  ) : (
                    issuableResources.map((r) => (
                      <option key={r.resourceId} value={r.resourceId}>
                        {r.resourceId} — {r.title} [{r.status}]
                      </option>
                    ))
                  )}
                </select>
              </div>

              {effectiveIssueResourceId && (() => {
                const res = resources.find((r) => r.resourceId === effectiveIssueResourceId);
                if (!res) return null;
                const lock = activeReservations.find((r) => r.resourceId === res.resourceId);
                const blockedByOther = res.status === ResourceStatus.LOCKED && lock?.userId !== issueUserId;
                return (
                  <div className="p-3.5 rounded bg-white border border-slate-200 text-xs space-y-1 text-slate-700">
                    <p>
                      <strong>Eligibility:</strong>{' '}
                      {blockedByOther ? (
                        <span className="text-red-700 font-semibold">
                          Blocked — locked by {lock?.userName} ({lock?.userId})
                        </span>
                      ) : res.status === ResourceStatus.LOCKED ? (
                        <span className="text-emerald-700 font-semibold">
                          Ready — reserved by selected user ({lock?.requestId})
                        </span>
                      ) : (
                        <span className="text-emerald-700 font-semibold">Ready — resource is AVAILABLE</span>
                      )}
                    </p>
                    <p>
                      <strong>Loan Period:</strong> {res.getLoanPeriodDays()} days ·{' '}
                      <strong>Expected Return:</strong>{' '}
                      {formatDateTime(now + res.getLoanPeriodDays() * 24 * 60 * 60 * 1000)}
                    </p>
                  </div>
                );
              })()}

              <div className="pt-2">
                <button
                  type="button"
                  disabled={!effectiveIssueResourceId || !issueUserId}
                  onClick={() => {
                    const err = onIssueResource(issueUserId, effectiveIssueResourceId);
                    setFeedback(
                      err
                        ? { kind: 'err', text: err }
                        : { kind: 'ok', text: `Issued ${effectiveIssueResourceId} to ${issueUserId}.` },
                    );
                  }}
                  className="px-5 py-2.5 rounded bg-[#1D4D9F] hover:bg-[#173E82] disabled:bg-slate-400 text-white text-sm font-semibold cursor-pointer"
                >
                  Confirm Issue
                </button>
              </div>
            </div>
          </div>
        )}

        {/* TAB 6: RETURN */}
        {activeTab === 'RETURN' && (
          <div>
            <h2 className="text-2xl font-bold text-slate-900">Return Resource</h2>
            <p className="text-sm text-slate-600 mt-1">
              Process returned items, restore availability to AVAILABLE, and calculate overdue fines automatically.
            </p>

            <input
              type="text"
              value={returnQuery}
              onChange={(e) => setReturnQuery(e.target.value)}
              placeholder="Search issued resources by ID, title, or borrower"
              className="mt-4 w-full px-3.5 py-2.5 rounded bg-[#DCE5F2] border border-slate-300 text-sm text-slate-900 placeholder:text-slate-600 focus:outline-none focus:ring-2 focus:ring-[#1D4D9F]"
            />

            <div className="mt-5 overflow-x-auto">
              <table className="w-full text-left border-collapse">
                <thead>
                  <tr className="border-b border-slate-200 text-xs font-semibold text-slate-600">
                    <th className="py-3 pr-3">Resource</th>
                    <th className="py-3 pr-3">Borrower</th>
                    <th className="py-3 pr-3">Issued</th>
                    <th className="py-3 pr-3">Due Date</th>
                    <th className="py-3 pr-3">Overdue / Est. Fine</th>
                    <th className="py-3 text-right">Action</th>
                  </tr>
                </thead>
                <tbody className="divide-y divide-slate-100 text-sm">
                  {issuedTransactions.length === 0 ? (
                    <tr>
                      <td colSpan={6} className="py-8 text-center text-slate-500">
                        No issued resources awaiting return.
                      </td>
                    </tr>
                  ) : (
                    issuedTransactions.map((tx) => {
                      const res = resources.find((r) => r.resourceId === tx.resourceId);
                      const overdueDays = calculateOverdueDays(tx.dueDateEpochMs, now);
                      const estFine = res ? (overdueDays * res.getDailyFineRate()).toFixed(2) : '0.00';
                      return (
                        <tr key={tx.transactionId} className="hover:bg-slate-50/70">
                          <td className="py-3 pr-3 font-medium text-slate-900">
                            {tx.resourceTitle} <span className="font-mono-tabular text-slate-500">({tx.resourceId})</span>
                          </td>
                          <td className="py-3 pr-3">
                            {tx.userName} <span className="font-mono-tabular text-slate-500">({tx.userId})</span>
                          </td>
                          <td className="py-3 pr-3 font-mono-tabular text-xs text-slate-600">
                            {formatDateTime(tx.issueDateEpochMs)}
                          </td>
                          <td className="py-3 pr-3 font-mono-tabular text-xs text-slate-600">
                            {formatDateTime(tx.dueDateEpochMs)}
                          </td>
                          <td className="py-3 pr-3 font-mono-tabular">
                            {overdueDays > 0 ? (
                              <span className="text-red-700 font-semibold">
                                {overdueDays}d overdue (${estFine})
                              </span>
                            ) : (
                              <span className="text-emerald-700">On time ($0.00)</span>
                            )}
                          </td>
                          <td className="py-3 text-right">
                            <button
                              type="button"
                              onClick={() => {
                                const result = onReturnResource(tx.resourceId);
                                setFeedback({
                                  kind: result.ok ? 'ok' : 'err',
                                  text: result.message,
                                });
                              }}
                              className="px-3.5 py-1.5 rounded bg-[#1D4D9F] hover:bg-[#173E82] text-white text-xs font-semibold cursor-pointer"
                            >
                              Process Return
                            </button>
                          </td>
                        </tr>
                      );
                    })
                  )}
                </tbody>
              </table>
            </div>
          </div>
        )}

        {/* TAB 7: RECORDS */}
        {activeTab === 'RECORDS' && (
          <div>
            <h2 className="text-2xl font-bold text-slate-900">Records</h2>
            <p className="text-sm text-slate-600 mt-1">
              Complete audit log of issued and returned resources, reservations, expired locks, overdue items, and assessed fines.
            </p>

            <div className="mt-4 flex flex-col sm:flex-row gap-3">
              <input
                type="text"
                value={recordsQuery}
                onChange={(e) => setRecordsQuery(e.target.value)}
                placeholder="Search records by ID, user, or resource"
                className="flex-1 px-3.5 py-2.5 rounded bg-[#DCE5F2] border border-slate-300 text-sm text-slate-900 placeholder:text-slate-600 focus:outline-none focus:ring-2 focus:ring-[#1D4D9F]"
              />
              <select
                value={recordsFilter}
                onChange={(e) => setRecordsFilter(e.target.value as typeof recordsFilter)}
                className="px-3.5 py-2.5 rounded bg-white border border-slate-300 text-sm text-slate-800"
              >
                <option value="ALL_TX">All Transactions</option>
                <option value="ISSUED">Issued Resources</option>
                <option value="RETURNED">Returned Resources</option>
                <option value="OVERDUE">Overdue Resources</option>
                <option value="RESERVATIONS">Reservation History</option>
                <option value="EXPIRED">Expired Reservations</option>
                <option value="FINES">Fine Records</option>
              </select>
            </div>

            <div className="mt-5 overflow-x-auto">
              {(recordsFilter === 'RESERVATIONS' || recordsFilter === 'EXPIRED') && (
                <table className="w-full text-left border-collapse">
                  <thead>
                    <tr className="border-b border-slate-200 text-xs font-semibold text-slate-600">
                      <th className="py-3 pr-3">Request ID</th>
                      <th className="py-3 pr-3">User</th>
                      <th className="py-3 pr-3">Resource</th>
                      <th className="py-3 pr-3">Created</th>
                      <th className="py-3">Status</th>
                    </tr>
                  </thead>
                  <tbody className="divide-y divide-slate-100 text-sm">
                    {snapshot.reservations
                      .filter((r) =>
                        recordsFilter === 'EXPIRED' ? r.status === ReservationStatus.EXPIRED : true,
                      )
                      .filter((r) => {
                        const q = recordsQuery.trim().toLowerCase();
                        return (
                          !q ||
                          r.requestId.toLowerCase().includes(q) ||
                          r.userName.toLowerCase().includes(q) ||
                          r.resourceTitle.toLowerCase().includes(q)
                        );
                      })
                      .map((r) => (
                        <tr key={r.requestId}>
                          <td className="py-3 pr-3 font-mono-tabular">{r.requestId}</td>
                          <td className="py-3 pr-3">{r.userName} ({r.userId})</td>
                          <td className="py-3 pr-3">{r.resourceTitle} ({r.resourceId})</td>
                          <td className="py-3 pr-3 font-mono-tabular text-xs">{formatDateTime(r.createdAtEpochMs)}</td>
                          <td className="py-3 font-semibold">{r.status}</td>
                        </tr>
                      ))}
                  </tbody>
                </table>
              )}

              {recordsFilter === 'FINES' && (
                <table className="w-full text-left border-collapse">
                  <thead>
                    <tr className="border-b border-slate-200 text-xs font-semibold text-slate-600">
                      <th className="py-3 pr-3">Fine ID</th>
                      <th className="py-3 pr-3">User</th>
                      <th className="py-3 pr-3">Resource</th>
                      <th className="py-3 pr-3">Calculation</th>
                      <th className="py-3 pr-3">Status</th>
                      <th className="py-3 text-right">Action</th>
                    </tr>
                  </thead>
                  <tbody className="divide-y divide-slate-100 text-sm">
                    {snapshot.fines.length === 0 ? (
                      <tr>
                        <td colSpan={6} className="py-8 text-center text-slate-500">
                          No overdue fine records yet. Process an overdue return (e.g. M302) to assess a fine.
                        </td>
                      </tr>
                    ) : (
                      snapshot.fines
                        .filter((f) => {
                          const q = recordsQuery.trim().toLowerCase();
                          return (
                            !q ||
                            f.fineId.toLowerCase().includes(q) ||
                            f.userName.toLowerCase().includes(q) ||
                            f.resourceTitle.toLowerCase().includes(q)
                          );
                        })
                        .map((f) => (
                          <tr key={f.fineId}>
                            <td className="py-3 pr-3 font-mono-tabular">{f.fineId}</td>
                            <td className="py-3 pr-3">{f.userName} ({f.userId})</td>
                            <td className="py-3 pr-3">{f.resourceTitle}</td>
                            <td className="py-3 pr-3 font-mono-tabular">
                              {f.overdueDays} days × ${f.ratePerDay.toFixed(2)} = ${f.amount.toFixed(2)}
                            </td>
                            <td className="py-3 pr-3 font-semibold">
                              <span className={f.paid ? 'text-emerald-700' : 'text-red-700'}>
                                {f.paid ? 'Paid' : 'Unpaid'}
                              </span>
                            </td>
                            <td className="py-3 text-right">
                              {!f.paid && (
                                <button
                                  type="button"
                                  onClick={() => onMarkFinePaid(f.fineId)}
                                  className="px-3 py-1 rounded bg-[#D9822B] hover:bg-[#C7731E] text-slate-900 text-xs font-semibold cursor-pointer"
                                >
                                  Mark Paid
                                </button>
                              )}
                            </td>
                          </tr>
                        ))
                    )}
                  </tbody>
                </table>
              )}

              {recordsFilter !== 'RESERVATIONS' &&
                recordsFilter !== 'EXPIRED' &&
                recordsFilter !== 'FINES' && (
                  <table className="w-full text-left border-collapse">
                    <thead>
                      <tr className="border-b border-slate-200 text-xs font-semibold text-slate-600">
                        <th className="py-3 pr-3">Tx ID</th>
                        <th className="py-3 pr-3">User</th>
                        <th className="py-3 pr-3">Resource</th>
                        <th className="py-3 pr-3">Handled By</th>
                        <th className="py-3 pr-3">Issue / Due / Return</th>
                        <th className="py-3">Status</th>
                      </tr>
                    </thead>
                    <tbody className="divide-y divide-slate-100 text-sm">
                      {snapshot.transactions
                        .filter((tx) => {
                          if (recordsFilter === 'ISSUED') return tx.status === TransactionStatus.ISSUED;
                          if (recordsFilter === 'RETURNED') return tx.status === TransactionStatus.RETURNED;
                          if (recordsFilter === 'OVERDUE') {
                            return tx.status === TransactionStatus.ISSUED && now > tx.dueDateEpochMs;
                          }
                          return true;
                        })
                        .filter((tx) => {
                          const q = recordsQuery.trim().toLowerCase();
                          return (
                            !q ||
                            tx.transactionId.toLowerCase().includes(q) ||
                            tx.userName.toLowerCase().includes(q) ||
                            tx.resourceTitle.toLowerCase().includes(q)
                          );
                        })
                        .map((tx) => {
                          const overdue =
                            tx.status === TransactionStatus.ISSUED && now > tx.dueDateEpochMs;
                          return (
                            <tr key={tx.transactionId}>
                              <td className="py-3 pr-3 font-mono-tabular font-medium">
                                {tx.transactionId}
                              </td>
                              <td className="py-3 pr-3">{tx.userName} ({tx.userId})</td>
                              <td className="py-3 pr-3">{tx.resourceTitle} ({tx.resourceId})</td>
                              <td className="py-3 pr-3 text-slate-600">{tx.memberName} ({tx.memberId})</td>
                              <td className="py-3 pr-3 font-mono-tabular text-xs text-slate-600">
                                Issued: {formatDateTime(tx.issueDateEpochMs)} · Due:{' '}
                                {formatDateTime(tx.dueDateEpochMs)} · Return:{' '}
                                {formatDateTime(tx.returnDateEpochMs)}
                              </td>
                              <td className="py-3 font-semibold">
                                <span
                                  className={
                                    overdue
                                      ? 'text-red-700'
                                      : tx.status === TransactionStatus.ISSUED
                                        ? 'text-amber-700'
                                        : 'text-emerald-700'
                                  }
                                >
                                  {overdue ? 'OVERDUE' : tx.status}
                                </span>
                              </td>
                            </tr>
                          );
                        })}
                    </tbody>
                  </table>
                )}
            </div>
          </div>
        )}
      </section>

      {/* Bottom Utility Buttons matching the reference screenshot */}
      <div className="mt-6 flex flex-wrap items-center justify-center gap-3">
        <button
          type="button"
          onClick={() => {
            onClearAllData();
            setFeedback({ kind: 'ok', text: 'All library data reset to initial sample records.' });
          }}
          className="px-4 py-2 rounded bg-slate-600 hover:bg-slate-700 text-white text-xs font-semibold transition-colors cursor-pointer"
        >
          Clear all data
        </button>
        <button
          type="button"
          onClick={() => {
            onSaveRecordsToFile();
            setFeedback({ kind: 'ok', text: 'Saved and exported library records JSON file.' });
          }}
          className="px-4 py-2 rounded bg-slate-600 hover:bg-slate-700 text-white text-xs font-semibold transition-colors cursor-pointer"
        >
          Save records to file
        </button>
        <button
          type="button"
          onClick={() => fileInputRef.current?.click()}
          className="px-4 py-2 rounded bg-slate-600 hover:bg-slate-700 text-white text-xs font-semibold transition-colors cursor-pointer"
        >
          Open records file
        </button>
        <button
          type="button"
          onClick={onOpenJavaSource}
          className="px-4 py-2 rounded bg-[#1D4D9F] hover:bg-[#173E82] text-white text-xs font-semibold transition-colors cursor-pointer"
        >
          Java Swing Source
        </button>
        <input
          ref={fileInputRef}
          type="file"
          accept=".json,application/json"
          onChange={handleOpenFileChange}
          className="hidden"
        />
      </div>

      {/* Resource View Info Modal */}
      {inspectResource && (
        <ModalFrame
          title={`${inspectResource.getTypeLabel()} Details (${inspectResource.resourceId})`}
          onClose={() => setInspectResource(null)}
        >
          <div className="space-y-2 text-sm text-slate-700">
            <p><strong>Title:</strong> {inspectResource.title}</p>
            <p><strong>Author / Publisher:</strong> {inspectResource.author}</p>
            <p><strong>Category:</strong> {inspectResource.category}</p>
            <p><strong>Year:</strong> {inspectResource.publicationYear}</p>
            <p><strong>Subclass Details:</strong> {inspectResource.getCategoryDetails()}</p>
            <p><strong>Status:</strong> {inspectResource.status}</p>
            <p><strong>Loan Period:</strong> {inspectResource.getLoanPeriodDays()} days</p>
            <p><strong>Overdue Fine Rate:</strong> ${inspectResource.getDailyFineRate().toFixed(2)} / day</p>
          </div>
        </ModalFrame>
      )}

      {/* Member View Info Modal */}
      {inspectMember && (
        <ModalFrame
          title={`Library Member: ${inspectMember.name} (${inspectMember.memberId})`}
          onClose={() => setInspectMember(null)}
        >
          <div className="space-y-2 text-sm text-slate-700 mb-4">
            <p><strong>Role:</strong> {inspectMember.role}</p>
            <p><strong>Shift:</strong> {inspectMember.shift}</p>
            <p>
              <strong>Handled Counts:</strong> {inspectMember.itemsIssued} issued · {inspectMember.itemsReturned} returned
            </p>
          </div>
          <h4 className="text-xs font-semibold text-slate-500 mb-2">Shift Circulation History</h4>
          <div className="max-h-56 overflow-y-auto border border-slate-200 rounded">
            <table className="w-full text-left text-xs">
              <thead className="bg-slate-50 border-b border-slate-200">
                <tr>
                  <th className="p-2">Tx ID</th>
                  <th className="p-2">Resource</th>
                  <th className="p-2">User</th>
                  <th className="p-2">Status</th>
                </tr>
              </thead>
              <tbody className="divide-y divide-slate-100">
                {snapshot.transactions
                  .filter((t) => t.memberId === inspectMember.memberId)
                  .map((t) => (
                    <tr key={t.transactionId}>
                      <td className="p-2 font-mono-tabular">{t.transactionId}</td>
                      <td className="p-2">{t.resourceTitle}</td>
                      <td className="p-2">{t.userName}</td>
                      <td className="p-2 font-semibold">{t.status}</td>
                    </tr>
                  ))}
              </tbody>
            </table>
          </div>
        </ModalFrame>
      )}

      {/* User View Info Modal */}
      {inspectUser && (
        <ModalFrame
          title={`User Info: ${inspectUser.name} (${inspectUser.userId})`}
          onClose={() => setInspectUser(null)}
        >
          <div className="space-y-1.5 text-sm text-slate-700 mb-4">
            <p><strong>Email:</strong> {inspectUser.email}</p>
            <p><strong>Phone:</strong> {inspectUser.phone}</p>
          </div>
          <h4 className="text-xs font-semibold text-slate-500 mb-2">Currently Locked Resources</h4>
          <ul className="text-xs space-y-1 mb-4">
            {activeReservations.filter((r) => r.userId === inspectUser.userId).length === 0 ? (
              <li className="text-slate-500">None</li>
            ) : (
              activeReservations
                .filter((r) => r.userId === inspectUser.userId)
                .map((r) => (
                  <li key={r.requestId} className="font-mono-tabular">
                    {r.resourceId} · {r.resourceTitle} (Remaining:{' '}
                    {formatRemainingCountdown(r.expiresAtEpochMs, now)})
                  </li>
                ))
            )}
          </ul>
          <h4 className="text-xs font-semibold text-slate-500 mb-2">Borrowing History</h4>
          <div className="max-h-48 overflow-y-auto border border-slate-200 rounded">
            <table className="w-full text-left text-xs">
              <thead className="bg-slate-50 border-b border-slate-200">
                <tr>
                  <th className="p-2">Tx ID</th>
                  <th className="p-2">Resource</th>
                  <th className="p-2">Issue Date</th>
                  <th className="p-2">Status</th>
                </tr>
              </thead>
              <tbody className="divide-y divide-slate-100">
                {snapshot.transactions
                  .filter((t) => t.userId === inspectUser.userId)
                  .map((t) => (
                    <tr key={t.transactionId}>
                      <td className="p-2 font-mono-tabular">{t.transactionId}</td>
                      <td className="p-2">{t.resourceTitle}</td>
                      <td className="p-2 font-mono-tabular">{formatDateTime(t.issueDateEpochMs)}</td>
                      <td className="p-2 font-semibold">{t.status}</td>
                    </tr>
                  ))}
              </tbody>
            </table>
          </div>
        </ModalFrame>
      )}

      {/* Add / Edit Resource Modal */}
      {showAddResourceModal && (
        <ResourceFormModal
          existing={editingResource}
          allResources={snapshot.resources}
          onClose={() => setShowAddResourceModal(false)}
          onSave={(saved) => {
            onSaveResource(saved);
            setShowAddResourceModal(false);
            setFeedback({ kind: 'ok', text: `Saved resource ${saved.resourceId}.` });
          }}
        />
      )}

      {/* Add Member Modal */}
      {showAddMemberModal && (
        <AddMemberModal
          onClose={() => setShowAddMemberModal(false)}
          onCreate={(name, role, shift, password) => {
            const created = onAddMember(name, role, shift, password);
            setShowAddMemberModal(false);
            setFeedback({
              kind: 'ok',
              text: `Added library member ${created.name} (${created.memberId}).`,
            });
          }}
        />
      )}
    </div>
  );
};

const ModalFrame: React.FC<{ title: string; onClose: () => void; children: React.ReactNode }> = ({
  title,
  onClose,
  children,
}) => (
  <div className="fixed inset-0 z-50 bg-slate-900/50 flex items-center justify-center p-4">
    <div className="bg-white rounded-md border border-slate-200 shadow-lg max-w-xl w-full p-6">
      <div className="flex items-center justify-between gap-4 pb-3 border-b border-slate-100 mb-4">
        <h3 className="text-lg font-bold text-slate-900">{title}</h3>
        <button type="button" onClick={onClose} className="text-slate-400 hover:text-slate-700 cursor-pointer">
          <X className="w-5 h-5" />
        </button>
      </div>
      {children}
      <div className="mt-5 flex justify-end">
        <button
          type="button"
          onClick={onClose}
          className="px-4 py-2 rounded bg-[#1D4D9F] text-white text-xs font-semibold cursor-pointer"
        >
          Close
        </button>
      </div>
    </div>
  </div>
);

const ResourceFormModal: React.FC<{
  existing: LibraryResource | null;
  allResources: SerializedResource[];
  onClose: () => void;
  onSave: (resource: SerializedResource) => void;
}> = ({ existing, allResources, onClose, onSave }) => {
  const [type, setType] = useState<ResourceType>(existing?.getResourceType() ?? ResourceType.BOOK);
  const [title, setTitle] = useState(existing?.title ?? '');
  const [author, setAuthor] = useState(existing?.author ?? '');
  const [year, setYear] = useState(String(existing?.publicationYear ?? 2026));
  const [category, setCategory] = useState(existing?.category ?? 'Computer Science');

  // Subclass fields
  const [isbn, setIsbn] = useState(existing instanceof Book ? existing.isbn : '978-0-00-000000-0');
  const [publisher, setPublisher] = useState(existing instanceof Book ? existing.publisher : 'MIT Press');
  const [pages, setPages] = useState(existing instanceof Book ? String(existing.pageCount) : '320');

  const [issn, setIssn] = useState(existing instanceof Journal ? existing.issn : '1234-5678');
  const [volume, setVolume] = useState(existing instanceof Journal ? String(existing.volume) : '12');
  const [issueNum, setIssueNum] = useState(existing instanceof Journal ? String(existing.issueNumber) : '1');
  const [field, setField] = useState(existing instanceof Journal ? existing.fieldOfStudy : 'Software Systems');

  const [issueMonth, setIssueMonth] = useState(existing instanceof Magazine ? existing.issueMonth : 'December 2026');
  const [frequency, setFrequency] = useState(existing instanceof Magazine ? existing.frequency : 'Monthly');
  const [editor, setEditor] = useState(existing instanceof Magazine ? existing.editor : 'Editorial Board');

  const handleSubmit = (e: React.FormEvent) => {
    e.preventDefault();
    if (!title.trim() || !author.trim()) return;
    const resourceId = existing?.resourceId ?? computeNextResourceId(type, allResources);
    const status = existing?.status ?? ResourceStatus.AVAILABLE;
    const publicationYear = Number.parseInt(year, 10) || 2026;

    if (type === ResourceType.BOOK) {
      onSave({
        type,
        resourceId,
        title: title.trim(),
        author: author.trim(),
        publicationYear,
        category: category.trim(),
        status,
        isbn: isbn.trim(),
        publisher: publisher.trim(),
        pageCount: Number.parseInt(pages, 10) || 250,
      });
    } else if (type === ResourceType.JOURNAL) {
      onSave({
        type,
        resourceId,
        title: title.trim(),
        author: author.trim(),
        publicationYear,
        category: category.trim(),
        status,
        issn: issn.trim(),
        volume: Number.parseInt(volume, 10) || 1,
        issueNumber: Number.parseInt(issueNum, 10) || 1,
        fieldOfStudy: field.trim(),
      });
    } else {
      onSave({
        type,
        resourceId,
        title: title.trim(),
        author: author.trim(),
        publicationYear,
        category: category.trim(),
        status,
        issueMonth: issueMonth.trim(),
        frequency: frequency.trim(),
        editor: editor.trim(),
      });
    }
  };

  return (
    <div className="fixed inset-0 z-50 bg-slate-900/50 flex items-center justify-center p-4">
      <form
        onSubmit={handleSubmit}
        className="bg-white rounded-md border border-slate-200 shadow-lg max-w-lg w-full p-6 space-y-3"
      >
        <div className="flex items-center justify-between pb-2 border-b border-slate-100">
          <h3 className="text-lg font-bold text-slate-900">
            {existing ? `Edit Resource (${existing.resourceId})` : 'Add New Library Resource'}
          </h3>
          <button type="button" onClick={onClose} className="text-slate-400 hover:text-slate-700 cursor-pointer">
            <X className="w-5 h-5" />
          </button>
        </div>

        <div className="grid grid-cols-2 gap-3 text-sm">
          <div>
            <label className="block text-xs font-semibold text-slate-700 mb-1">Type</label>
            <select
              disabled={Boolean(existing)}
              value={type}
              onChange={(e) => setType(e.target.value as ResourceType)}
              className="w-full px-3 py-2 rounded bg-slate-50 border border-slate-300"
            >
              <option value={ResourceType.BOOK}>Book</option>
              <option value={ResourceType.JOURNAL}>Journal</option>
              <option value={ResourceType.MAGAZINE}>Magazine</option>
            </select>
          </div>
          <div>
            <label className="block text-xs font-semibold text-slate-700 mb-1">Publication Year</label>
            <input
              type="number"
              value={year}
              onChange={(e) => setYear(e.target.value)}
              className="w-full px-3 py-2 rounded bg-[#DCE5F2] border border-slate-300"
            />
          </div>
        </div>

        <div>
          <label className="block text-xs font-semibold text-slate-700 mb-1">Title</label>
          <input
            required
            type="text"
            value={title}
            onChange={(e) => setTitle(e.target.value)}
            className="w-full px-3 py-2 rounded bg-[#DCE5F2] border border-slate-300 text-sm"
          />
        </div>

        <div className="grid grid-cols-2 gap-3 text-sm">
          <div>
            <label className="block text-xs font-semibold text-slate-700 mb-1">Author / Publisher</label>
            <input
              required
              type="text"
              value={author}
              onChange={(e) => setAuthor(e.target.value)}
              className="w-full px-3 py-2 rounded bg-[#DCE5F2] border border-slate-300"
            />
          </div>
          <div>
            <label className="block text-xs font-semibold text-slate-700 mb-1">Category</label>
            <input
              type="text"
              value={category}
              onChange={(e) => setCategory(e.target.value)}
              className="w-full px-3 py-2 rounded bg-[#DCE5F2] border border-slate-300"
            />
          </div>
        </div>

        {type === ResourceType.BOOK && (
          <div className="grid grid-cols-3 gap-2.5 text-sm">
            <div>
              <label className="block text-xs font-semibold text-slate-700 mb-1">ISBN</label>
              <input value={isbn} onChange={(e) => setIsbn(e.target.value)} className="w-full px-2.5 py-2 rounded bg-slate-50 border border-slate-300" />
            </div>
            <div>
              <label className="block text-xs font-semibold text-slate-700 mb-1">Publisher</label>
              <input value={publisher} onChange={(e) => setPublisher(e.target.value)} className="w-full px-2.5 py-2 rounded bg-slate-50 border border-slate-300" />
            </div>
            <div>
              <label className="block text-xs font-semibold text-slate-700 mb-1">Pages</label>
              <input type="number" value={pages} onChange={(e) => setPages(e.target.value)} className="w-full px-2.5 py-2 rounded bg-slate-50 border border-slate-300" />
            </div>
          </div>
        )}

        {type === ResourceType.JOURNAL && (
          <div className="grid grid-cols-2 gap-2.5 text-sm">
            <div>
              <label className="block text-xs font-semibold text-slate-700 mb-1">ISSN</label>
              <input value={issn} onChange={(e) => setIssn(e.target.value)} className="w-full px-2.5 py-2 rounded bg-slate-50 border border-slate-300" />
            </div>
            <div>
              <label className="block text-xs font-semibold text-slate-700 mb-1">Field of Study</label>
              <input value={field} onChange={(e) => setField(e.target.value)} className="w-full px-2.5 py-2 rounded bg-slate-50 border border-slate-300" />
            </div>
            <div>
              <label className="block text-xs font-semibold text-slate-700 mb-1">Volume</label>
              <input type="number" value={volume} onChange={(e) => setVolume(e.target.value)} className="w-full px-2.5 py-2 rounded bg-slate-50 border border-slate-300" />
            </div>
            <div>
              <label className="block text-xs font-semibold text-slate-700 mb-1">Issue #</label>
              <input type="number" value={issueNum} onChange={(e) => setIssueNum(e.target.value)} className="w-full px-2.5 py-2 rounded bg-slate-50 border border-slate-300" />
            </div>
          </div>
        )}

        {type === ResourceType.MAGAZINE && (
          <div className="grid grid-cols-3 gap-2.5 text-sm">
            <div>
              <label className="block text-xs font-semibold text-slate-700 mb-1">Issue Month</label>
              <input value={issueMonth} onChange={(e) => setIssueMonth(e.target.value)} className="w-full px-2.5 py-2 rounded bg-slate-50 border border-slate-300" />
            </div>
            <div>
              <label className="block text-xs font-semibold text-slate-700 mb-1">Frequency</label>
              <input value={frequency} onChange={(e) => setFrequency(e.target.value)} className="w-full px-2.5 py-2 rounded bg-slate-50 border border-slate-300" />
            </div>
            <div>
              <label className="block text-xs font-semibold text-slate-700 mb-1">Editor</label>
              <input value={editor} onChange={(e) => setEditor(e.target.value)} className="w-full px-2.5 py-2 rounded bg-slate-50 border border-slate-300" />
            </div>
          </div>
        )}

        <div className="pt-3 flex justify-end gap-2">
          <button
            type="button"
            onClick={onClose}
            className="px-4 py-2 rounded bg-slate-200 hover:bg-slate-300 text-slate-800 text-xs font-semibold cursor-pointer"
          >
            Cancel
          </button>
          <button
            type="submit"
            className="px-4 py-2 rounded bg-[#1D4D9F] hover:bg-[#173E82] text-white text-xs font-semibold cursor-pointer"
          >
            Save Resource
          </button>
        </div>
      </form>
    </div>
  );
};

const AddMemberModal: React.FC<{
  onClose: () => void;
  onCreate: (name: string, role: string, shift: string, password: string) => void;
}> = ({ onClose, onCreate }) => {
  const [name, setName] = useState('');
  const [role, setRole] = useState('Librarian');
  const [shift, setShift] = useState('Morning (08:00 - 16:00)');
  const [password, setPassword] = useState('staff123');

  return (
    <div className="fixed inset-0 z-50 bg-slate-900/50 flex items-center justify-center p-4">
      <form
        onSubmit={(e) => {
          e.preventDefault();
          if (!name.trim() || !password.trim()) return;
          onCreate(name.trim(), role.trim(), shift.trim(), password);
        }}
        className="bg-white rounded-md border border-slate-200 shadow-lg max-w-md w-full p-6 space-y-3"
      >
        <div className="flex items-center justify-between pb-2 border-b border-slate-100">
          <h3 className="text-lg font-bold text-slate-900">Register Library Member</h3>
          <button type="button" onClick={onClose} className="text-slate-400 hover:text-slate-700 cursor-pointer">
            <X className="w-5 h-5" />
          </button>
        </div>
        <div>
          <label className="block text-xs font-semibold text-slate-700 mb-1">Member Name</label>
          <input required value={name} onChange={(e) => setName(e.target.value)} className="w-full px-3 py-2 rounded bg-[#DCE5F2] border border-slate-300 text-sm" />
        </div>
        <div>
          <label className="block text-xs font-semibold text-slate-700 mb-1">Role</label>
          <input value={role} onChange={(e) => setRole(e.target.value)} className="w-full px-3 py-2 rounded bg-[#DCE5F2] border border-slate-300 text-sm" />
        </div>
        <div>
          <label className="block text-xs font-semibold text-slate-700 mb-1">Shift</label>
          <input value={shift} onChange={(e) => setShift(e.target.value)} className="w-full px-3 py-2 rounded bg-[#DCE5F2] border border-slate-300 text-sm" />
        </div>
        <div>
          <label className="block text-xs font-semibold text-slate-700 mb-1">Password</label>
          <input required type="password" value={password} onChange={(e) => setPassword(e.target.value)} className="w-full px-3 py-2 rounded bg-[#DCE5F2] border border-slate-300 text-sm" />
        </div>
        <div className="pt-2 flex justify-end gap-2">
          <button type="button" onClick={onClose} className="px-4 py-2 rounded bg-slate-200 text-slate-800 text-xs font-semibold cursor-pointer">
            Cancel
          </button>
          <button type="submit" className="px-4 py-2 rounded bg-[#1D4D9F] text-white text-xs font-semibold cursor-pointer">
            Add Member
          </button>
        </div>
      </form>
    </div>
  );
};
