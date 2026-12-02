import React from 'react';

interface HeaderBannerProps {
  sessionLabel?: string;
  onLogout?: () => void;
}

export const HeaderBanner: React.FC<HeaderBannerProps> = ({ sessionLabel, onLogout }) => {
  return (
    <header className="w-full bg-[#1B4388] text-white py-5 px-6 shadow-sm">
      <div className="max-w-6xl mx-auto flex flex-col items-center text-center">
        <h1 className="text-2xl sm:text-3xl font-bold tracking-tight">
          Digital Library Management System
        </h1>
        <p className="text-sm text-blue-100 mt-1">
          Built with OOP and MVC: Model, View, Controller
        </p>
        {sessionLabel && onLogout && (
          <div className="mt-3 flex flex-wrap items-center justify-center gap-3 text-sm">
            <span className="text-blue-50">
              Logged in as <strong className="font-semibold text-white">{sessionLabel}</strong>
            </span>
            <button
              type="button"
              onClick={onLogout}
              className="px-3 py-1 rounded bg-[#4E6FA8] hover:bg-[#5E7FB8] text-white text-xs font-medium transition-colors cursor-pointer whitespace-nowrap shrink-0"
            >
              Log out
            </button>
          </div>
        )}
      </div>
    </header>
  );
};
