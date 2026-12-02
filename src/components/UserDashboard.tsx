import React, { useMemo, useRef, useState } from 'react';
import { X } from 'lucide-react';
import {
  formatDateTime,
  formatRemainingCountdown,
  instantiateResources,
} from '../controllers/LibraryController';
import { LibraryResource } from '../models/LibraryResource';
import {
  LibrarySnapshot,
  ReservationStatus,
  ResourceStatus,
  ResourceType,
  TransactionStatus,
  User,
} from '../models/types';

type UserTab = 'RESOURCES' | 'SEARCH' | 'RESERVATIONS' | 'HISTORY' | 'PROFILE';

interface UserDashboardProps {
  user: User;
  snapshot: LibrarySnapshot;
  now: number;
  onLockResource: (resourceId: string) => string | null;
  onCancelReservation: (requestId: string) => string | null;
  onOpenJavaSource: () => void;
}

export const UserDashboard: React.FC<UserDashboardProps> = ({
  user,
  snapshot,
  now,
  onLockResource,
  onCancelReservation,
  onOpenJavaSource,
}) => {
  const [activeTab, setActiveTab] = useState<UserTab>('RESOURCES');
  const [searchQuery, setSearchQuery] = useState('');
  const [typeFilter, setTypeFilter] = useState<'ALL' | ResourceType>('ALL');
  const [selectedResource, setSelectedResource] = useState<LibraryResource | null>(null);
  const [feedback, setFeedback] = useState<{ kind: 'ok' | 'err'; text: string } | null>(null);
  const searchInputRef = useRef<HTMLInputElement>(null);

  const resources = useMemo(() => instantiateResources(snapshot.resources), [snapshot.resources]);

  const myActiveReservations = useMemo(
    () =>
      snapshot.reservations.filter(
        (r) => r.userId === user.userId && r.status === ReservationStatus.ACTIVE,
      ),
    [snapshot.reservations, user.userId],
  );

  const myAllReservations = useMemo(
    () => snapshot.reservations.filter((r) => r.userId === user.userId),
    [snapshot.reservations, user.userId],
  );

  const myTransactions = useMemo(
    () => snapshot.transactions.filter((t) => t.userId === user.userId),
    [snapshot.transactions, user.userId],
  );

  const filteredResources = useMemo(() => {
    const q = searchQuery.trim().toLowerCase();
    return resources.filter((r) => {
      const matchesType = typeFilter === 'ALL' || r.getResourceType() === typeFilter;
      const matchesQuery =
        !q ||
        r.resourceId.toLowerCase().includes(q) ||
        r.title.toLowerCase().includes(q) ||
        r.author.toLowerCase().includes(q) ||
        r.category.toLowerCase().includes(q);
      return matchesType && matchesQuery;
    });
  }, [resources, searchQuery, typeFilter]);

  const handleLock = (resourceId: string) => {
    const err = onLockResource(resourceId);
    if (err) {
      setFeedback({ kind: 'err', text: err });
    } else {
      setFeedback({
        kind: 'ok',
        text: `Resource ${resourceId} is locked for 60 minutes. Collect it from the desk before the countdown expires.`,
      });
    }
  };

  const handleCancel = (requestId: string) => {
    const err = onCancelReservation(requestId);
    if (err) {
      setFeedback({ kind: 'err', text: err });
    } else {
      setFeedback({ kind: 'ok', text: `Reservation ${requestId} cancelled and resource released.` });
    }
  };

  const navItems: { key: UserTab; label: string }[] = [
    { key: 'RESOURCES', label: 'Resources' },
    { key: 'SEARCH', label: 'Search' },
    { key: 'RESERVATIONS', label: `My Reservations (${myActiveReservations.length})` },
    { key: 'HISTORY', label: 'My History' },
    { key: 'PROFILE', label: 'My Profile' },
  ];

  const statusTextClass = (status: ResourceStatus) => {
    if (status === ResourceStatus.AVAILABLE) return 'text-emerald-700 font-semibold';
    if (status === ResourceStatus.LOCKED) return 'text-amber-700 font-semibold';
    return 'text-red-700 font-semibold';
  };

  return (
    <div className="max-w-6xl mx-auto px-6 py-6">
      {/* Navigation Bar */}
      <nav className="flex flex-wrap items-center gap-2.5 mb-4">
        {navItems.map((item) => {
          const active = activeTab === item.key;
          return (
            <button
              key={item.key}
              type="button"
              onClick={() => {
                setActiveTab(item.key);
                setFeedback(null);
                if (item.key === 'SEARCH') {
                  setTimeout(() => searchInputRef.current?.focus(), 50);
                }
              }}
              className={`px-4 py-2 rounded text-sm font-semibold transition-colors cursor-pointer whitespace-nowrap shrink-0 ${
                active
                  ? 'bg-[#D9822B] text-slate-900'
                  : 'bg-[#1D4D9F] hover:bg-[#173E82] text-white'
              }`}
            >
              {item.label}
            </button>
          );
        })}
      </nav>

      {/* Main White Card */}
      <section className="bg-white rounded-md border border-slate-200 p-7 shadow-xs">
        {feedback && (
          <div
            className={`mb-4 px-4 py-2.5 rounded text-sm border flex items-center justify-between gap-3 ${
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

        {(activeTab === 'RESOURCES' || activeTab === 'SEARCH') && (
          <div>
            <h2 className="text-2xl font-bold text-slate-900">
              {activeTab === 'SEARCH' ? 'Search Library Catalog' : 'Resources'}
            </h2>
            <p className="text-sm text-slate-600 mt-1">
              Browse available books, journals, and magazines. Lock an available resource for exactly 60 minutes while you pick it up.
            </p>

            <div className="mt-4 flex flex-col sm:flex-row gap-3">
              <input
                ref={searchInputRef}
                type="text"
                value={searchQuery}
                onChange={(e) => setSearchQuery(e.target.value)}
                placeholder="Search by ID, title, author, or category"
                className="flex-1 px-3.5 py-2.5 rounded bg-[#DCE5F2] border border-slate-300 text-sm text-slate-900 placeholder:text-slate-600 focus:outline-none focus:ring-2 focus:ring-[#1D4D9F]"
              />
              <select
                value={typeFilter}
                onChange={(e) => setTypeFilter(e.target.value as 'ALL' | ResourceType)}
                className="px-3.5 py-2.5 rounded bg-white border border-slate-300 text-sm text-slate-800 focus:outline-none focus:ring-2 focus:ring-[#1D4D9F]"
              >
                <option value="ALL">All Types</option>
                <option value={ResourceType.BOOK}>Books</option>
                <option value={ResourceType.JOURNAL}>Journals</option>
                <option value={ResourceType.MAGAZINE}>Magazines</option>
              </select>
            </div>

            <div className="mt-5 overflow-x-auto">
              <table className="w-full text-left border-collapse">
                <thead>
                  <tr className="border-b border-slate-200 text-xs font-semibold text-slate-600">
                    <th className="py-3 pr-4">ID</th>
                    <th className="py-3 pr-4">Type</th>
                    <th className="py-3 pr-4">Title</th>
                    <th className="py-3 pr-4">Author</th>
                    <th className="py-3 pr-4">Category</th>
                    <th className="py-3 pr-4">Availability</th>
                    <th className="py-3 text-right">Action</th>
                  </tr>
                </thead>
                <tbody className="divide-y divide-slate-100 text-sm">
                  {filteredResources.length === 0 ? (
                    <tr>
                      <td colSpan={7} className="py-8 text-center text-slate-500">
                        No matching library resources found.
                      </td>
                    </tr>
                  ) : (
                    filteredResources.map((r) => {
                      const activeLockForMe = myActiveReservations.find(
                        (res) => res.resourceId === r.resourceId,
                      );
                      return (
                        <tr key={r.resourceId} className="hover:bg-slate-50/70">
                          <td className="py-3 pr-4 font-mono-tabular font-medium text-slate-800">
                            {r.resourceId}
                          </td>
                          <td className="py-3 pr-4 text-slate-700">{r.getTypeLabel()}</td>
                          <td className="py-3 pr-4 font-medium text-slate-900">{r.title}</td>
                          <td className="py-3 pr-4 text-slate-700">{r.author}</td>
                          <td className="py-3 pr-4 text-slate-600">{r.category}</td>
                          <td className="py-3 pr-4">
                            <span className={statusTextClass(r.status)}>
                              {r.status === ResourceStatus.AVAILABLE
                                ? 'Available'
                                : r.status === ResourceStatus.LOCKED
                                  ? activeLockForMe
                                    ? `Locked by you (${formatRemainingCountdown(activeLockForMe.expiresAtEpochMs, now)})`
                                    : 'Locked'
                                  : 'Issued'}
                            </span>
                          </td>
                          <td className="py-3 text-right whitespace-nowrap space-x-2">
                            <button
                              type="button"
                              onClick={() => setSelectedResource(r)}
                              className="px-3 py-1.5 rounded bg-[#1D4D9F] hover:bg-[#173E82] text-white text-xs font-semibold cursor-pointer"
                            >
                              View info
                            </button>
                            {r.status === ResourceStatus.AVAILABLE && (
                              <button
                                type="button"
                                onClick={() => handleLock(r.resourceId)}
                                className="px-3 py-1.5 rounded bg-[#D9822B] hover:bg-[#C7731E] text-slate-900 text-xs font-semibold cursor-pointer"
                              >
                                Lock (1 hr)
                              </button>
                            )}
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

        {activeTab === 'RESERVATIONS' && (
          <div>
            <h2 className="text-2xl font-bold text-slate-900">My Reservations</h2>
            <p className="text-sm text-slate-600 mt-1">
              Each reservation lasts 60 minutes from its creation timestamp. Uncollected items automatically expire and return to available status.
            </p>

            <div className="mt-5 overflow-x-auto">
              <table className="w-full text-left border-collapse">
                <thead>
                  <tr className="border-b border-slate-200 text-xs font-semibold text-slate-600">
                    <th className="py-3 pr-4">Request ID</th>
                    <th className="py-3 pr-4">Resource ID</th>
                    <th className="py-3 pr-4">Title</th>
                    <th className="py-3 pr-4">Reserved At</th>
                    <th className="py-3 pr-4">Time Remaining</th>
                    <th className="py-3 pr-4">Status</th>
                    <th className="py-3 text-right">Action</th>
                  </tr>
                </thead>
                <tbody className="divide-y divide-slate-100 text-sm">
                  {myAllReservations.length === 0 ? (
                    <tr>
                      <td colSpan={7} className="py-8 text-center text-slate-500">
                        You have no reservation requests yet. Browse Resources to lock an item for 1 hour.
                      </td>
                    </tr>
                  ) : (
                    myAllReservations.map((res) => (
                      <tr key={res.requestId} className="hover:bg-slate-50/70">
                        <td className="py-3 pr-4 font-mono-tabular font-medium">{res.requestId}</td>
                        <td className="py-3 pr-4 font-mono-tabular">{res.resourceId}</td>
                        <td className="py-3 pr-4 font-medium text-slate-900">{res.resourceTitle}</td>
                        <td className="py-3 pr-4 text-slate-600 font-mono-tabular text-xs">
                          {formatDateTime(res.createdAtEpochMs)}
                        </td>
                        <td className="py-3 pr-4 font-mono-tabular font-semibold text-[#1D4D9F]">
                          {res.status === ReservationStatus.ACTIVE
                            ? formatRemainingCountdown(res.expiresAtEpochMs, now)
                            : '—'}
                        </td>
                        <td className="py-3 pr-4 font-medium text-slate-700">{res.status}</td>
                        <td className="py-3 text-right">
                          {res.status === ReservationStatus.ACTIVE && (
                            <button
                              type="button"
                              onClick={() => handleCancel(res.requestId)}
                              className="px-3 py-1.5 rounded bg-[#B91C1C] hover:bg-[#991B1B] text-white text-xs font-semibold cursor-pointer"
                            >
                              Cancel
                            </button>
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

        {activeTab === 'HISTORY' && (
          <div>
            <h2 className="text-2xl font-bold text-slate-900">My Borrowing History</h2>
            <p className="text-sm text-slate-600 mt-1">
              Resources currently issued to you and items you have previously returned.
            </p>

            <div className="mt-5 overflow-x-auto">
              <table className="w-full text-left border-collapse">
                <thead>
                  <tr className="border-b border-slate-200 text-xs font-semibold text-slate-600">
                    <th className="py-3 pr-4">Tx ID</th>
                    <th className="py-3 pr-4">Resource</th>
                    <th className="py-3 pr-4">Issued By</th>
                    <th className="py-3 pr-4">Issue Date</th>
                    <th className="py-3 pr-4">Due Date</th>
                    <th className="py-3 pr-4">Return Date</th>
                    <th className="py-3">Status</th>
                  </tr>
                </thead>
                <tbody className="divide-y divide-slate-100 text-sm">
                  {myTransactions.length === 0 ? (
                    <tr>
                      <td colSpan={7} className="py-8 text-center text-slate-500">
                        No borrowing transactions recorded yet.
                      </td>
                    </tr>
                  ) : (
                    myTransactions.map((tx) => {
                      const overdue =
                        tx.status === TransactionStatus.ISSUED && now > tx.dueDateEpochMs;
                      return (
                        <tr key={tx.transactionId} className="hover:bg-slate-50/70">
                          <td className="py-3 pr-4 font-mono-tabular font-medium">
                            {tx.transactionId}
                          </td>
                          <td className="py-3 pr-4 font-medium text-slate-900">
                            {tx.resourceTitle} ({tx.resourceId})
                          </td>
                          <td className="py-3 pr-4 text-slate-600">
                            {tx.memberName} ({tx.memberId})
                          </td>
                          <td className="py-3 pr-4 font-mono-tabular text-xs text-slate-600">
                            {formatDateTime(tx.issueDateEpochMs)}
                          </td>
                          <td className="py-3 pr-4 font-mono-tabular text-xs text-slate-600">
                            {formatDateTime(tx.dueDateEpochMs)}
                          </td>
                          <td className="py-3 pr-4 font-mono-tabular text-xs text-slate-600">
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
                    })
                  )}
                </tbody>
              </table>
            </div>
          </div>
        )}

        {activeTab === 'PROFILE' && (
          <div>
            <h2 className="text-2xl font-bold text-slate-900">My Profile</h2>
            <p className="text-sm text-slate-600 mt-1">
              Account information, currently reserved resources, and borrowing summary.
            </p>

            <div className="mt-5 grid grid-cols-1 md:grid-cols-2 gap-6">
              <div className="border border-slate-200 rounded-md p-5 bg-slate-50/70 space-y-2.5 text-sm">
                <div className="flex justify-between">
                  <span className="text-slate-500">User ID</span>
                  <span className="font-mono-tabular font-semibold text-slate-900">{user.userId}</span>
                </div>
                <div className="flex justify-between">
                  <span className="text-slate-500">Name</span>
                  <span className="font-semibold text-slate-900">{user.name}</span>
                </div>
                <div className="flex justify-between">
                  <span className="text-slate-500">Email</span>
                  <span className="text-slate-800">{user.email}</span>
                </div>
                <div className="flex justify-between">
                  <span className="text-slate-500">Phone</span>
                  <span className="font-mono-tabular text-slate-800">{user.phone}</span>
                </div>
              </div>

              <div className="border border-slate-200 rounded-md p-5 bg-slate-50/70 space-y-2.5 text-sm">
                <div className="flex justify-between">
                  <span className="text-slate-500">Currently Reserved</span>
                  <span className="font-mono-tabular font-semibold text-[#1D4D9F]">
                    {myActiveReservations.length}
                  </span>
                </div>
                <div className="flex justify-between">
                  <span className="text-slate-500">Currently Issued</span>
                  <span className="font-mono-tabular font-semibold text-amber-700">
                    {myTransactions.filter((t) => t.status === TransactionStatus.ISSUED).length}
                  </span>
                </div>
                <div className="flex justify-between">
                  <span className="text-slate-500">Returned Resources</span>
                  <span className="font-mono-tabular font-semibold text-emerald-700">
                    {myTransactions.filter((t) => t.status === TransactionStatus.RETURNED).length}
                  </span>
                </div>
              </div>
            </div>
          </div>
        )}
      </section>

      <div className="mt-5 flex justify-center">
        <button
          type="button"
          onClick={onOpenJavaSource}
          className="px-4 py-2 rounded bg-slate-600 hover:bg-slate-700 text-white text-xs font-semibold transition-colors cursor-pointer"
        >
          View Java Swing &amp; MVC Source Code
        </button>
      </div>

      {/* Resource Detail Modal */}
      {selectedResource && (
        <div className="fixed inset-0 z-50 bg-slate-900/50 flex items-center justify-center p-4">
          <div className="bg-white rounded-md border border-slate-200 shadow-lg max-w-lg w-full p-6">
            <div className="flex items-start justify-between gap-4">
              <div>
                <p className="text-xs font-semibold text-[#1D4D9F]">
                  {selectedResource.getTypeLabel()} · {selectedResource.resourceId}
                </p>
                <h3 className="text-lg font-bold text-slate-900 mt-0.5">{selectedResource.title}</h3>
              </div>
              <button
                type="button"
                onClick={() => setSelectedResource(null)}
                className="text-slate-400 hover:text-slate-700 cursor-pointer"
              >
                <X className="w-5 h-5" />
              </button>
            </div>
            <div className="mt-4 space-y-2 text-sm text-slate-700 border-t border-slate-100 pt-4">
              <p><strong>Author:</strong> {selectedResource.author}</p>
              <p><strong>Category:</strong> {selectedResource.category}</p>
              <p><strong>Publication Year:</strong> {selectedResource.publicationYear}</p>
              <p><strong>Subclass Metadata:</strong> {selectedResource.getCategoryDetails()}</p>
              <p><strong>Loan Period:</strong> {selectedResource.getLoanPeriodDays()} days</p>
              <p><strong>Overdue Fine Rate:</strong> ${selectedResource.getDailyFineRate().toFixed(2)} / day</p>
              <p><strong>Availability:</strong> {selectedResource.status}</p>
            </div>
            <div className="mt-5 flex justify-end gap-2">
              {selectedResource.status === ResourceStatus.AVAILABLE && (
                <button
                  type="button"
                  onClick={() => {
                    handleLock(selectedResource.resourceId);
                    setSelectedResource(null);
                  }}
                  className="px-4 py-2 rounded bg-[#D9822B] hover:bg-[#C7731E] text-slate-900 text-xs font-semibold cursor-pointer"
                >
                  Lock for 1 Hour
                </button>
              )}
              <button
                type="button"
                onClick={() => setSelectedResource(null)}
                className="px-4 py-2 rounded bg-[#1D4D9F] text-white text-xs font-semibold cursor-pointer"
              >
                Close
              </button>
            </div>
          </div>
        </div>
      )}
    </div>
  );
};
