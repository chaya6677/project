import React, { useState } from 'react';
import { Check, Copy, Terminal, X } from 'lucide-react';

import mainJava from '../../java-src/Main.java?raw';
import readmeMd from '../../java-src/README.md?raw';
import resourceStatusJava from '../../java-src/model/ResourceStatus.java?raw';
import resourceTypeJava from '../../java-src/model/ResourceType.java?raw';
import libraryResourceJava from '../../java-src/model/LibraryResource.java?raw';
import bookJava from '../../java-src/model/Book.java?raw';
import journalJava from '../../java-src/model/Journal.java?raw';
import magazineJava from '../../java-src/model/Magazine.java?raw';
import personJava from '../../java-src/model/Person.java?raw';
import userJava from '../../java-src/model/User.java?raw';
import libraryMemberJava from '../../java-src/model/LibraryMember.java?raw';
import reservationJava from '../../java-src/model/Reservation.java?raw';
import transactionJava from '../../java-src/model/Transaction.java?raw';
import fineJava from '../../java-src/model/Fine.java?raw';
import libraryManagerJava from '../../java-src/model/LibraryManager.java?raw';
import fileManagerJava from '../../java-src/util/FileManager.java?raw';
import libraryControllerJava from '../../java-src/controller/LibraryController.java?raw';
import themeConstantsJava from '../../java-src/view/ThemeConstants.java?raw';
import loginFrameJava from '../../java-src/view/LoginFrame.java?raw';
import userDashboardJava from '../../java-src/view/UserDashboardFrame.java?raw';
import memberDashboardJava from '../../java-src/view/LibraryMemberDashboardFrame.java?raw';

interface JavaFileEntry {
  path: string;
  layer: string;
  content: string;
}

const JAVA_FILES: JavaFileEntry[] = [
  { path: 'Main.java', layer: 'Entry', content: mainJava },
  { path: 'README.md', layer: 'Guide', content: readmeMd },
  { path: 'model/LibraryResource.java', layer: 'Model', content: libraryResourceJava },
  { path: 'model/Book.java', layer: 'Model', content: bookJava },
  { path: 'model/Journal.java', layer: 'Model', content: journalJava },
  { path: 'model/Magazine.java', layer: 'Model', content: magazineJava },
  { path: 'model/ResourceStatus.java', layer: 'Model', content: resourceStatusJava },
  { path: 'model/ResourceType.java', layer: 'Model', content: resourceTypeJava },
  { path: 'model/Person.java', layer: 'Model', content: personJava },
  { path: 'model/User.java', layer: 'Model', content: userJava },
  { path: 'model/LibraryMember.java', layer: 'Model', content: libraryMemberJava },
  { path: 'model/Reservation.java', layer: 'Model', content: reservationJava },
  { path: 'model/Transaction.java', layer: 'Model', content: transactionJava },
  { path: 'model/Fine.java', layer: 'Model', content: fineJava },
  { path: 'model/LibraryManager.java', layer: 'Model', content: libraryManagerJava },
  { path: 'util/FileManager.java', layer: 'Util', content: fileManagerJava },
  { path: 'controller/LibraryController.java', layer: 'Controller', content: libraryControllerJava },
  { path: 'view/ThemeConstants.java', layer: 'View', content: themeConstantsJava },
  { path: 'view/LoginFrame.java', layer: 'View', content: loginFrameJava },
  { path: 'view/UserDashboardFrame.java', layer: 'View', content: userDashboardJava },
  { path: 'view/LibraryMemberDashboardFrame.java', layer: 'View', content: memberDashboardJava },
];

interface JavaSourceModalProps {
  onClose: () => void;
}

export const JavaSourceModal: React.FC<JavaSourceModalProps> = ({ onClose }) => {
  const [selectedPath, setSelectedPath] = useState<string>(JAVA_FILES[0].path);
  const [copied, setCopied] = useState(false);

  const selectedFile = JAVA_FILES.find((f) => f.path === selectedPath) ?? JAVA_FILES[0];

  const handleCopy = async () => {
    try {
      await navigator.clipboard.writeText(selectedFile.content);
      setCopied(true);
      setTimeout(() => setCopied(false), 1800);
    } catch {
      // Ignore clipboard failure
    }
  };

  return (
    <div className="fixed inset-0 z-50 bg-slate-900/60 flex items-center justify-center p-4">
      <div className="bg-white rounded-lg shadow-xl border border-slate-200 w-full max-w-6xl h-[85vh] flex flex-col overflow-hidden">
        <div className="px-6 py-4 bg-[#1B4388] text-white flex items-center justify-between gap-4">
          <div>
            <h2 className="text-lg font-bold">Java Swing & MVC Source Code (java-src/)</h2>
            <p className="text-xs text-blue-100 mt-0.5">
              Complete desktop Java implementation using OOP, Swing GUI, and local file handling
            </p>
          </div>
          <button
            type="button"
            onClick={onClose}
            className="p-1.5 rounded bg-[#4E6FA8] hover:bg-[#5E7FB8] text-white cursor-pointer"
            aria-label="Close Java source viewer"
          >
            <X className="w-5 h-5" />
          </button>
        </div>

        <div className="px-6 py-3 bg-slate-50 border-b border-slate-200 flex flex-wrap items-center justify-between gap-3 text-xs">
          <div className="flex items-center gap-2 text-slate-700 font-mono-tabular">
            <Terminal className="w-4 h-4 text-[#1D4D9F]" />
            <span>
              cd java-src &amp;&amp; mkdir -p out &amp;&amp; javac -d out Main.java model/*.java util/*.java controller/*.java view/*.java &amp;&amp; java -cp out Main
            </span>
          </div>
          <button
            type="button"
            onClick={handleCopy}
            className="inline-flex items-center gap-1.5 px-3 py-1.5 rounded bg-[#1D4D9F] hover:bg-[#173E82] text-white font-medium cursor-pointer"
          >
            {copied ? <Check className="w-3.5 h-3.5" /> : <Copy className="w-3.5 h-3.5" />}
            {copied ? 'Copied' : 'Copy File'}
          </button>
        </div>

        <div className="flex-1 flex min-h-0">
          <aside className="w-64 border-r border-slate-200 bg-slate-50 overflow-y-auto p-3 space-y-1 shrink-0">
            {JAVA_FILES.map((file) => {
              const active = file.path === selectedPath;
              return (
                <button
                  key={file.path}
                  type="button"
                  onClick={() => setSelectedPath(file.path)}
                  className={`w-full text-left px-3 py-2 rounded text-xs transition-colors cursor-pointer flex items-center justify-between gap-2 ${
                    active
                      ? 'bg-[#D9822B] text-slate-900 font-semibold'
                      : 'text-slate-700 hover:bg-slate-200/70'
                  }`}
                >
                  <span className="truncate font-mono-tabular">{file.path}</span>
                  <span className={`text-[11px] shrink-0 ${active ? 'text-slate-800' : 'text-slate-400'}`}>
                    {file.layer}
                  </span>
                </button>
              );
            })}
          </aside>

          <div className="flex-1 overflow-auto bg-slate-950 text-slate-100 p-5">
            <pre className="text-xs leading-relaxed font-mono-tabular whitespace-pre">
              <code>{selectedFile.content}</code>
            </pre>
          </div>
        </div>
      </div>
    </div>
  );
};
