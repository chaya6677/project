import React, { useState } from 'react';
import { Code2 } from 'lucide-react';
import { LibraryMember, User } from '../models/types';

interface LoginViewProps {
  onLoginUser: (idOrName: string, password: string) => string | null;
  onLoginMember: (idOrName: string, password: string) => string | null;
  onRegisterUser: (name: string, email: string, phone: string, password: string) => User;
  onRegisterMember: (name: string, role: string, shift: string, password: string) => LibraryMember;
  onOpenJavaSource: () => void;
}

export const LoginView: React.FC<LoginViewProps> = ({
  onLoginUser,
  onLoginMember,
  onRegisterUser,
  onRegisterMember,
  onOpenJavaSource,
}) => {
  // User login / register state
  const [userIdInput, setUserIdInput] = useState('');
  const [userPassInput, setUserPassInput] = useState('');
  const [userError, setUserError] = useState<string | null>(null);
  const [showUserReg, setShowUserReg] = useState(false);
  const [regUserName, setRegUserName] = useState('');
  const [regUserEmail, setRegUserEmail] = useState('');
  const [regUserPhone, setRegUserPhone] = useState('');
  const [regUserPass, setRegUserPass] = useState('');
  const [userSuccess, setUserSuccess] = useState<string | null>(null);

  // Library Member login / register state
  const [memberIdInput, setMemberIdInput] = useState('');
  const [memberPassInput, setMemberPassInput] = useState('');
  const [memberError, setMemberError] = useState<string | null>(null);
  const [showMemberReg, setShowMemberReg] = useState(false);
  const [regMemberName, setRegMemberName] = useState('');
  const [regMemberRole, setRegMemberRole] = useState('Librarian');
  const [regMemberShift, setRegMemberShift] = useState('Morning (08:00 - 16:00)');
  const [regMemberPass, setRegMemberPass] = useState('');
  const [memberSuccess, setMemberSuccess] = useState<string | null>(null);

  const handleUserSubmit = (e: React.FormEvent) => {
    e.preventDefault();
    setUserSuccess(null);
    const err = onLoginUser(userIdInput, userPassInput);
    setUserError(err);
  };

  const handleMemberSubmit = (e: React.FormEvent) => {
    e.preventDefault();
    setMemberSuccess(null);
    const err = onLoginMember(memberIdInput, memberPassInput);
    setMemberError(err);
  };

  const handleCreateUser = (e: React.FormEvent) => {
    e.preventDefault();
    if (!regUserName.trim() || !regUserPass.trim()) {
      setUserError('Name and password are required.');
      return;
    }
    const created = onRegisterUser(regUserName.trim(), regUserEmail.trim(), regUserPhone.trim(), regUserPass);
    setShowUserReg(false);
    setUserIdInput(created.userId);
    setUserPassInput(created.password);
    setUserError(null);
    setUserSuccess(`Registered! Your User ID is ${created.userId}.`);
  };

  const handleCreateMember = (e: React.FormEvent) => {
    e.preventDefault();
    if (!regMemberName.trim() || !regMemberPass.trim()) {
      setMemberError('Name and password are required.');
      return;
    }
    const created = onRegisterMember(regMemberName.trim(), regMemberRole.trim(), regMemberShift.trim(), regMemberPass);
    setShowMemberReg(false);
    setMemberIdInput(created.memberId);
    setMemberPassInput(created.password);
    setMemberError(null);
    setMemberSuccess(`Registered! Your Member ID is ${created.memberId}.`);
  };

  return (
    <main className="max-w-5xl mx-auto px-6 py-10">
      <div className="grid grid-cols-1 md:grid-cols-2 gap-6 items-stretch">
        {/* Regular User Login Card */}
        <section className="bg-white rounded-md border border-slate-200 p-7 flex flex-col justify-between shadow-xs">
          <div>
            <h2 className="text-xl font-bold text-slate-900">User Login</h2>
            <p className="text-sm text-slate-600 mt-1">
              Browse books, journals, and magazines, inspect details, and lock resources for 60 minutes.
            </p>

            {userError && (
              <div className="mt-4 px-3 py-2 rounded bg-red-50 border border-red-200 text-xs text-red-700">
                {userError}
              </div>
            )}
            {userSuccess && (
              <div className="mt-4 px-3 py-2 rounded bg-emerald-50 border border-emerald-200 text-xs text-emerald-700">
                {userSuccess}
              </div>
            )}

            {!showUserReg ? (
              <form onSubmit={handleUserSubmit} className="mt-5 space-y-4">
                <div>
                  <label className="block text-xs font-semibold text-slate-700 mb-1">
                    User ID or Name
                  </label>
                  <input
                    type="text"
                    value={userIdInput}
                    onChange={(e) => setUserIdInput(e.target.value)}
                    placeholder="e.g. U101 or Aarav Mehta"
                    className="w-full px-3 py-2 rounded bg-[#DCE5F2] border border-slate-300 text-sm text-slate-900 focus:outline-none focus:ring-2 focus:ring-[#1D4D9F]"
                  />
                </div>
                <div>
                  <label className="block text-xs font-semibold text-slate-700 mb-1">
                    Password
                  </label>
                  <input
                    type="password"
                    value={userPassInput}
                    onChange={(e) => setUserPassInput(e.target.value)}
                    placeholder="Enter password"
                    className="w-full px-3 py-2 rounded bg-[#DCE5F2] border border-slate-300 text-sm text-slate-900 focus:outline-none focus:ring-2 focus:ring-[#1D4D9F]"
                  />
                </div>
                <div className="flex flex-wrap items-center gap-2.5 pt-1">
                  <button
                    type="submit"
                    className="px-4 py-2 rounded bg-[#1D4D9F] hover:bg-[#173E82] text-white text-sm font-semibold transition-colors cursor-pointer whitespace-nowrap shrink-0"
                  >
                    Log In as User
                  </button>
                  <button
                    type="button"
                    onClick={() => {
                      setUserIdInput('U101');
                      setUserPassInput('user123');
                      setUserError(null);
                    }}
                    className="px-3.5 py-2 rounded bg-slate-500 hover:bg-slate-600 text-white text-sm font-medium transition-colors cursor-pointer whitespace-nowrap shrink-0"
                  >
                    Fill Demo (U101)
                  </button>
                  <button
                    type="button"
                    onClick={() => {
                      setShowUserReg(true);
                      setUserError(null);
                    }}
                    className="px-3.5 py-2 rounded bg-[#D9822B] hover:bg-[#C7731E] text-slate-900 text-sm font-semibold transition-colors cursor-pointer whitespace-nowrap shrink-0"
                  >
                    Register User
                  </button>
                </div>
              </form>
            ) : (
              <form onSubmit={handleCreateUser} className="mt-5 space-y-3">
                <input
                  type="text"
                  value={regUserName}
                  onChange={(e) => setRegUserName(e.target.value)}
                  placeholder="Full Name"
                  className="w-full px-3 py-2 rounded bg-[#DCE5F2] border border-slate-300 text-sm"
                />
                <input
                  type="email"
                  value={regUserEmail}
                  onChange={(e) => setRegUserEmail(e.target.value)}
                  placeholder="Email Address"
                  className="w-full px-3 py-2 rounded bg-[#DCE5F2] border border-slate-300 text-sm"
                />
                <input
                  type="text"
                  value={regUserPhone}
                  onChange={(e) => setRegUserPhone(e.target.value)}
                  placeholder="Phone Number"
                  className="w-full px-3 py-2 rounded bg-[#DCE5F2] border border-slate-300 text-sm"
                />
                <input
                  type="password"
                  value={regUserPass}
                  onChange={(e) => setRegUserPass(e.target.value)}
                  placeholder="Password"
                  className="w-full px-3 py-2 rounded bg-[#DCE5F2] border border-slate-300 text-sm"
                />
                <div className="flex items-center gap-2 pt-1">
                  <button
                    type="submit"
                    className="px-4 py-2 rounded bg-[#1D4D9F] hover:bg-[#173E82] text-white text-sm font-semibold cursor-pointer"
                  >
                    Create Account
                  </button>
                  <button
                    type="button"
                    onClick={() => setShowUserReg(false)}
                    className="px-3.5 py-2 rounded bg-slate-200 hover:bg-slate-300 text-slate-800 text-sm font-medium cursor-pointer"
                  >
                    Cancel
                  </button>
                </div>
              </form>
            )}
          </div>

          <p className="mt-6 pt-4 border-t border-slate-100 text-xs text-slate-500 font-mono-tabular">
            Sample credentials: U101 / user123 · U102 / user123 · U103 / user123
          </p>
        </section>

        {/* Library Member (Staff) Login Card */}
        <section className="bg-white rounded-md border border-slate-200 p-7 flex flex-col justify-between shadow-xs">
          <div>
            <h2 className="text-xl font-bold text-slate-900">Library Member Login</h2>
            <p className="text-sm text-slate-600 mt-1">
              Staff portal to manage catalog resources, members, locked requests, issues, returns, fines, and records.
            </p>

            {memberError && (
              <div className="mt-4 px-3 py-2 rounded bg-red-50 border border-red-200 text-xs text-red-700">
                {memberError}
              </div>
            )}
            {memberSuccess && (
              <div className="mt-4 px-3 py-2 rounded bg-emerald-50 border border-emerald-200 text-xs text-emerald-700">
                {memberSuccess}
              </div>
            )}

            {!showMemberReg ? (
              <form onSubmit={handleMemberSubmit} className="mt-5 space-y-4">
                <div>
                  <label className="block text-xs font-semibold text-slate-700 mb-1">
                    Member ID or Name
                  </label>
                  <input
                    type="text"
                    value={memberIdInput}
                    onChange={(e) => setMemberIdInput(e.target.value)}
                    placeholder="e.g. S1 or chaya"
                    className="w-full px-3 py-2 rounded bg-[#DCE5F2] border border-slate-300 text-sm text-slate-900 focus:outline-none focus:ring-2 focus:ring-[#1D4D9F]"
                  />
                </div>
                <div>
                  <label className="block text-xs font-semibold text-slate-700 mb-1">
                    Password
                  </label>
                  <input
                    type="password"
                    value={memberPassInput}
                    onChange={(e) => setMemberPassInput(e.target.value)}
                    placeholder="Enter password"
                    className="w-full px-3 py-2 rounded bg-[#DCE5F2] border border-slate-300 text-sm text-slate-900 focus:outline-none focus:ring-2 focus:ring-[#1D4D9F]"
                  />
                </div>
                <div className="flex flex-wrap items-center gap-2.5 pt-1">
                  <button
                    type="submit"
                    className="px-4 py-2 rounded bg-[#1D4D9F] hover:bg-[#173E82] text-white text-sm font-semibold transition-colors cursor-pointer whitespace-nowrap shrink-0"
                  >
                    Log In as Staff
                  </button>
                  <button
                    type="button"
                    onClick={() => {
                      setMemberIdInput('S1');
                      setMemberPassInput('staff123');
                      setMemberError(null);
                    }}
                    className="px-3.5 py-2 rounded bg-slate-500 hover:bg-slate-600 text-white text-sm font-medium transition-colors cursor-pointer whitespace-nowrap shrink-0"
                  >
                    Fill Demo (S1 chaya)
                  </button>
                  <button
                    type="button"
                    onClick={() => {
                      setShowMemberReg(true);
                      setMemberError(null);
                    }}
                    className="px-3.5 py-2 rounded bg-[#D9822B] hover:bg-[#C7731E] text-slate-900 text-sm font-semibold transition-colors cursor-pointer whitespace-nowrap shrink-0"
                  >
                    Register Staff
                  </button>
                </div>
              </form>
            ) : (
              <form onSubmit={handleCreateMember} className="mt-5 space-y-3">
                <input
                  type="text"
                  value={regMemberName}
                  onChange={(e) => setRegMemberName(e.target.value)}
                  placeholder="Staff Member Name"
                  className="w-full px-3 py-2 rounded bg-[#DCE5F2] border border-slate-300 text-sm"
                />
                <input
                  type="text"
                  value={regMemberRole}
                  onChange={(e) => setRegMemberRole(e.target.value)}
                  placeholder="Role (e.g. Librarian)"
                  className="w-full px-3 py-2 rounded bg-[#DCE5F2] border border-slate-300 text-sm"
                />
                <input
                  type="text"
                  value={regMemberShift}
                  onChange={(e) => setRegMemberShift(e.target.value)}
                  placeholder="Shift Schedule"
                  className="w-full px-3 py-2 rounded bg-[#DCE5F2] border border-slate-300 text-sm"
                />
                <input
                  type="password"
                  value={regMemberPass}
                  onChange={(e) => setRegMemberPass(e.target.value)}
                  placeholder="Password"
                  className="w-full px-3 py-2 rounded bg-[#DCE5F2] border border-slate-300 text-sm"
                />
                <div className="flex items-center gap-2 pt-1">
                  <button
                    type="submit"
                    className="px-4 py-2 rounded bg-[#1D4D9F] hover:bg-[#173E82] text-white text-sm font-semibold cursor-pointer"
                  >
                    Create Staff Account
                  </button>
                  <button
                    type="button"
                    onClick={() => setShowMemberReg(false)}
                    className="px-3.5 py-2 rounded bg-slate-200 hover:bg-slate-300 text-slate-800 text-sm font-medium cursor-pointer"
                  >
                    Cancel
                  </button>
                </div>
              </form>
            )}
          </div>

          <p className="mt-6 pt-4 border-t border-slate-100 text-xs text-slate-500 font-mono-tabular">
            Sample credentials: S1 (chaya) / staff123 · S2 (arjun) / staff123
          </p>
        </section>
      </div>

      <div className="mt-6 flex justify-center">
        <button
          type="button"
          onClick={onOpenJavaSource}
          className="inline-flex items-center gap-2 px-4 py-2 rounded bg-slate-600 hover:bg-slate-700 text-white text-sm font-medium transition-colors cursor-pointer"
        >
          <Code2 className="w-4 h-4" />
          View Java Swing &amp; MVC Source Code (Main.java)
        </button>
      </div>
    </main>
  );
};
