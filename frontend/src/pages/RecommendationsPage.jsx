import { useEffect, useRef, useState } from 'react';
import { useLocation } from 'react-router-dom';
import { useAuth } from '../auth.jsx';
import {
  chatRecommendations, getCurrentStudentProfile, getMyProfiles,
  applyToInternship, getMyApplications, createSampleInternships, withdrawApplication
} from '../api.js';

// ─── Small UI Components ────────────────────────────────────────────────────

function MatchBadge({ score }) {
  const pct = Math.min(100, Math.max(0, Number(score) || 0));
  const colorClass = pct >= 85 ? 'text-emerald-500' : pct >= 70 ? 'text-indigo-500' : 'text-amber-500';
  const bgClass = pct >= 85 ? 'bg-emerald-500/10' : pct >= 70 ? 'bg-indigo-500/10' : 'bg-amber-500/10';

  return (
    <div className={`flex flex-col items-center justify-center p-3 rounded-2xl ${bgClass} border border-current/10 min-w-[80px]`}>
      <span className={`text-2xl font-black tracking-tighter ${colorClass}`}>
        {pct}%
      </span>
      <span className="text-[9px] font-black uppercase tracking-widest opacity-60">Match</span>
    </div>
  );
}

function InternshipCard({ rec, appliedIds, onApply, applyingId, onViewDetails }) {
  const isApplied = appliedIds.has(rec.internshipId);
  const isApplying = applyingId === rec.internshipId;
  const missingSkills = rec.missingSkills || [];
  const scoreBreakdown = rec.scoreBreakdown || [];

  return (
    <article className="result-card !p-0 overflow-hidden group border-l-4 border-indigo-500">
      <div className="p-6 sm:p-8 space-y-6">
        {/* Header with Score */}
        <div className="flex justify-between items-start gap-6">
          <div className="space-y-2 flex-1">
            <div className="flex items-center gap-2">
              <span className="flex h-1.5 w-1.5 rounded-full bg-indigo-500"></span>
              <p className="text-[10px] font-black uppercase tracking-[0.2em] text-slate-400 dark:text-slate-500">AI MATCHED OPPORTUNITY</p>
            </div>
            <h3 className="text-xl font-black text-slate-900 dark:text-white leading-tight">{rec.title}</h3>
            <p className="text-lg font-bold text-indigo-600 dark:text-indigo-400">
              {rec.companyName || rec.organizationName}
            </p>
          </div>
          <MatchBadge score={rec.score} />
        </div>

        {/* Dynamic Meta Grid */}
        <div className="grid grid-cols-2 sm:grid-cols-4 gap-3">
          <div className="flex flex-col gap-1 p-3 rounded-xl bg-slate-50 dark:bg-slate-800/50 border border-slate-100 dark:border-slate-700/50">
            <span className="text-[9px] font-black uppercase tracking-widest text-slate-400">Stipend</span>
            <span className="text-sm font-black text-slate-700 dark:text-slate-200">₹{rec.stipend?.toLocaleString('en-IN')}</span>
          </div>
          <div className="flex flex-col gap-1 p-3 rounded-xl bg-slate-50 dark:bg-slate-800/50 border border-slate-100 dark:border-slate-700/50">
            <span className="text-[9px] font-black uppercase tracking-widest text-slate-400">Location</span>
            <span className="text-sm font-black text-slate-700 dark:text-slate-200">{rec.location}</span>
          </div>
          <div className="flex flex-col gap-1 p-3 rounded-xl bg-slate-50 dark:bg-slate-800/50 border border-slate-100 dark:border-slate-700/50">
            <span className="text-[9px] font-black uppercase tracking-widest text-slate-400">Mode</span>
            <span className="text-sm font-black text-slate-700 dark:text-slate-200">{rec.mode}</span>
          </div>
          <div className="flex flex-col gap-1 p-3 rounded-xl bg-slate-50 dark:bg-slate-800/50 border border-slate-100 dark:border-slate-700/50">
            <span className="text-[9px] font-black uppercase tracking-widest text-slate-400">Deadline</span>
            <span className="text-sm font-black text-slate-700 dark:text-slate-200">{rec.deadline ? new Date(rec.deadline).toLocaleDateString('en-IN', { day: 'numeric', month: 'short' }) : 'N/A'}</span>
          </div>
        </div>

        {/* Skills & AI Reason */}
        <div className="space-y-4 pt-2">
          <div className="flex flex-wrap gap-2">
            {rec.matchedSkills?.map((s, i) => (
              <span key={i} className="px-3 py-1 bg-emerald-50 dark:bg-emerald-900/20 border border-emerald-100 dark:border-emerald-900/30 text-emerald-700 dark:text-emerald-400 rounded-lg text-xs font-black">
                ✓ {s}
              </span>
            ))}
          </div>
          
          {/* AI Skill Gap Analysis Section */}
          {missingSkills.length > 0 && (
            <div className="p-4 rounded-2xl bg-rose-50 dark:bg-rose-950/20 border border-rose-100 dark:border-rose-900/30">
               <div className="flex items-center gap-2 mb-3">
                  <span className="flex h-2 w-2 rounded-full bg-rose-500 animate-pulse"></span>
                  <span className="text-[10px] font-black uppercase tracking-widest text-rose-600 dark:text-rose-400">AI Skill-Gap Analysis</span>
               </div>
               <div className="flex flex-wrap gap-2">
                 {missingSkills.map(s => (
                   <div key={s} className="flex items-center gap-2 px-3 py-1 bg-white dark:bg-slate-900 rounded-lg border border-rose-200 dark:border-rose-800 shadow-sm">
                      <span className="text-xs font-black text-slate-700 dark:text-slate-300">{s}</span>
                      <span className="text-[9px] font-black uppercase bg-rose-500 text-white px-1.5 py-0.5 rounded leading-none">Missing</span>
                   </div>
                 ))}
               </div>
               <p className="mt-3 text-[11px] font-bold text-rose-500 dark:text-rose-400 italic">
                 {rec.skillGapAdvice || `Mastering these will increase your match score.`}
               </p>
            </div>
          )}

          {scoreBreakdown.length > 0 && (
            <div className="p-4 rounded-2xl bg-indigo-50 dark:bg-indigo-950/20 border border-indigo-100 dark:border-indigo-900/30">
              <div className="flex flex-wrap items-center justify-between gap-2 mb-3">
                <span className="text-[10px] font-black uppercase tracking-widest text-indigo-600 dark:text-indigo-400">Match Score Explanation</span>
                <span className="text-[10px] font-black uppercase tracking-widest text-slate-500">{rec.skillMatchPercent ?? 0}% skill fit</span>
              </div>
              <div className="grid gap-2">
                {scoreBreakdown.map((item, index) => (
                  <div key={index} className="flex items-start gap-2 text-xs font-bold text-slate-600 dark:text-slate-300">
                    <span className="mt-1 h-1.5 w-1.5 rounded-full bg-indigo-500"></span>
                    <span>{item}</span>
                  </div>
                ))}
              </div>
            </div>
          )}

          <p className="text-sm text-slate-500 dark:text-slate-400 font-bold italic leading-relaxed bg-slate-50 dark:bg-slate-900/40 p-4 rounded-2xl border-l-4 border-indigo-500">
            "{rec.reason}"
          </p>
        </div>

        {/* Apply Footer */}
        <div className="flex items-center justify-between pt-4 border-t border-slate-100 dark:border-slate-800">
          <div className="flex gap-4">
             <div className="flex flex-col">
                <span className="text-[8px] font-black uppercase tracking-tighter opacity-50">Application Fit</span>
                <div className="flex gap-1">
                   <div className="h-1 w-4 rounded-full bg-emerald-500"></div>
                   <div className={`h-1 w-4 rounded-full ${(rec.skillMatchPercent || 0) >= 50 ? 'bg-emerald-500' : 'bg-indigo-500/30'}`}></div>
                   <div className={`h-1 w-4 rounded-full ${missingSkills.length === 0 ? 'bg-emerald-500' : 'bg-indigo-500/30'}`}></div>
                </div>
             </div>
          </div>
          <div className="flex gap-3">
            <button
              onClick={() => onViewDetails(rec)}
              className="secondary-button !py-3 !px-6 text-sm flex items-center gap-2 hover:!bg-indigo-500/5 transition-all"
            >
              View Details
            </button>
            {rec.sourceUrl && (
              <a
                href={rec.sourceUrl}
                target="_blank"
                rel="noopener noreferrer"
                className="secondary-button !py-3 !px-6 text-sm flex items-center gap-2 hover:!bg-indigo-500/5 transition-all"
              >
                Visit Site ↗
              </a>
            )}
            <button
              onClick={() => onApply(rec.internshipId)}
              disabled={isApplied || isApplying}
              className={`primary-button !py-3 !px-8 text-sm flex items-center gap-2 transition-all ${isApplied ? '!bg-emerald-500 !shadow-emerald-500/20' : ''}`}
            >
              {isApplied ? '✓ Applied' : isApplying ? 'Applying...' : 'Quick Apply →'}
            </button>
          </div>
        </div>
      </div>
    </article>
  );
}

function InternshipDetailModal({ internship, onClose, onApply, appliedIds, applyingId }) {
  if (!internship) return null;

  const internshipId = internship.internshipId || internship.id;
  const companyName = internship.companyName || internship.organizationName || internship.company?.companyName || 'Verified Organization';
  const requiredSkills = internship.requiredSkills || (internship.matchedSkills || []).map((name) => ({ name }));
  const isApplied = appliedIds?.has?.(internshipId);
  const isApplying = applyingId === internshipId;

  return (
    <div className="fixed inset-0 z-50 flex items-center justify-center overflow-y-auto bg-slate-950/70 p-4 backdrop-blur-xl sm:p-6">
      <div className="relative w-full max-w-4xl overflow-hidden rounded-[36px] border border-slate-200 bg-white shadow-2xl dark:border-cyan-300/20 dark:bg-slate-950">
        <div className="relative bg-gradient-to-r from-cyan-500 via-indigo-500 to-fuchsia-500 p-6 sm:p-8">
          <button
            type="button"
            onClick={onClose}
            className="absolute right-5 top-5 flex h-10 w-10 items-center justify-center rounded-full bg-black/25 text-white transition hover:bg-black/40"
            aria-label="Close details"
          >
            x
          </button>
          <p className="text-[10px] font-black uppercase tracking-[0.22em] text-white/80">Internship Details</p>
          <h2 className="mt-3 pr-12 text-3xl font-black leading-tight text-white sm:text-4xl">{internship.title}</h2>
          <p className="mt-2 text-lg font-bold text-white/85">{companyName}</p>
        </div>

        <div className="grid gap-8 p-6 sm:p-8 lg:grid-cols-[1fr_320px]">
          <div className="space-y-6">
            <div>
              <h3 className="text-xs font-black uppercase tracking-[0.2em] text-slate-400">About the role</h3>
              <p className="mt-3 whitespace-pre-wrap text-base font-medium leading-8 text-slate-600 dark:text-slate-300">
                {internship.description || 'No detailed description available.'}
              </p>
            </div>

            {requiredSkills.length > 0 && (
              <div>
                <h3 className="text-xs font-black uppercase tracking-[0.2em] text-slate-400">Skills</h3>
                <div className="mt-3 flex flex-wrap gap-2">
                  {requiredSkills.map((skill, index) => (
                    <span key={skill.id || skill.name || index} className="chip">
                      {skill.name || skill}
                    </span>
                  ))}
                </div>
              </div>
            )}

            {internship.reason && (
              <div className="rounded-2xl border border-indigo-500/20 bg-indigo-500/10 p-4">
                <h3 className="text-xs font-black uppercase tracking-[0.2em] text-indigo-500 dark:text-cyan-300">AI Match Reason</h3>
                <p className="mt-2 text-sm font-bold leading-7 text-slate-600 dark:text-slate-300">{internship.reason}</p>
              </div>
            )}
          </div>

          <aside className="space-y-4">
            {[
              ['Stipend', internship.stipend ? `₹${internship.stipend.toLocaleString('en-IN')}` : 'N/A'],
              ['Location', internship.location || 'N/A'],
              ['Mode', internship.mode || 'Flexible'],
              ['Deadline', internship.deadline ? new Date(internship.deadline).toLocaleDateString('en-IN', { day: 'numeric', month: 'short', year: 'numeric' }) : 'Open'],
              ['Match Score', internship.score != null ? `${Math.round(internship.score)}%` : 'N/A']
            ].map(([label, value]) => (
              <div key={label} className="rounded-2xl border border-slate-200 bg-slate-50 p-4 dark:border-cyan-300/15 dark:bg-slate-900/70">
                <p className="text-[10px] font-black uppercase tracking-[0.18em] text-slate-400">{label}</p>
                <p className="mt-1 text-base font-black text-slate-900 dark:text-white">{value}</p>
              </div>
            ))}

            <div className="grid gap-3 pt-2">
              {internship.sourceUrl && (
                <a href={internship.sourceUrl} target="_blank" rel="noopener noreferrer" className="secondary-button w-full">
                  Visit Site
                </a>
              )}
              {onApply && (
                <button
                  type="button"
                  onClick={() => onApply(internshipId)}
                  disabled={isApplied || isApplying}
                  className={`primary-button w-full ${isApplied ? '!bg-emerald-500' : ''}`}
                >
                  {isApplied ? 'Applied' : isApplying ? 'Applying...' : 'Quick Apply'}
                </button>
              )}
            </div>
          </aside>
        </div>
      </div>
    </div>
  );
}

const pillStyle = {
  background: 'var(--muted-surface)', color: 'var(--muted-text)',
  padding: '3px 10px', borderRadius: 99, fontSize: 12, fontWeight: 500
};

function ApplicationCard({ app, onWithdraw }) {
  const statusColor = {
    APPLIED: '#F59E0B', UNDER_REVIEW: '#6366F1',
    ACCEPTED: '#10B981', REJECTED: '#EF4444'
  }[app.status] || '#94A3B8';

  const [withdrawing, setWithdrawing] = useState(false);

  return (
    <div style={{
      background: 'var(--surface)', border: '1px solid var(--border)',
      borderRadius: 14, padding: '16px 20px', display: 'flex',
      justifyContent: 'space-between', alignItems: 'center', flexWrap: 'wrap', gap: 10
    }}>
      <div>
        <p style={{ margin: 0, fontWeight: 700, fontSize: 15, color: 'var(--text)' }}>{app.internshipTitle}</p>
        <p style={{ margin: '2px 0 0', fontSize: 13, color: 'var(--muted-text)' }}>
          {app.companyName} · {app.location} · {app.mode} · ₹{app.stipend?.toLocaleString('en-IN')}/mo
        </p>
        <p style={{ margin: '4px 0 0', fontSize: 12, color: 'var(--muted-text)' }}>
          Applied on {new Date(app.appliedAt).toLocaleDateString('en-IN', { day: 'numeric', month: 'short', year: 'numeric' })}
          {app.studentProfileName && ` · Profile: ${app.studentProfileName}`}
        </p>
      </div>
      <div style={{ display: 'flex', alignItems: 'center', gap: 12 }}>
        <span style={{
          background: `${statusColor}20`, color: statusColor,
          padding: '4px 14px', borderRadius: 99, fontWeight: 700, fontSize: 12
        }}>
          {app.status.replace('_', ' ')}
        </span>
        <button
          onClick={async () => {
            setWithdrawing(true);
            await onWithdraw(app.applicationId);
            setWithdrawing(false);
          }}
          disabled={withdrawing}
          style={{
            padding: '6px 12px', borderRadius: 8, border: '1px solid #EF4444',
            background: 'transparent', color: '#EF4444', fontWeight: 600, fontSize: 12,
            cursor: withdrawing ? 'not-allowed' : 'pointer', opacity: withdrawing ? 0.5 : 1
          }}
        >
          {withdrawing ? 'Deleting...' : 'Delete'}
        </button>
      </div>
    </div>
  );
}

function ApplicationPipeline({ applications }) {
  const stages = ['APPLIED', 'UNDER_REVIEW', 'ACCEPTED', 'REJECTED'];
  const labels = {
    APPLIED: 'Applied',
    UNDER_REVIEW: 'Under review',
    ACCEPTED: 'Accepted',
    REJECTED: 'Rejected'
  };
  const counts = applications.reduce((acc, app) => {
    acc[app.status] = (acc[app.status] || 0) + 1;
    return acc;
  }, {});

  return (
    <div className="grid gap-3 sm:grid-cols-4">
      {stages.map(stage => (
        <div key={stage} className="rounded-2xl border border-slate-200 bg-white p-4 dark:border-slate-700 dark:bg-slate-900/40">
          <span className="text-[10px] font-black uppercase tracking-widest text-slate-400">{labels[stage]}</span>
          <p className="m-0 mt-2 text-2xl font-black text-slate-900 dark:text-white">{counts[stage] || 0}</p>
        </div>
      ))}
    </div>
  );
}

// ─── Suggested Prompts ──────────────────────────────────────────────────────

const SUGGESTED_PROMPTS = [
  'Show me internships matching my profile',
  'Show only remote internships',
  'Show product manager internships in Bangalore',
  'Show internships with stipend above ₹20,000',
  'Show government approved internships',
  'Show data science internships',
  'Show internships between ₹15,000 and ₹30,000',
  'Show software engineer internships in Mumbai',
];

// ─── Main Page ──────────────────────────────────────────────────────────────

function RecommendationsPage() {
  const { auth, workspace } = useAuth();
  const bottomRef = useRef(null);

  const [activeTab, setActiveTab] = useState('chat'); // 'chat' | 'applications'
  const [profile, setProfile] = useState(null);
  const [allProfiles, setAllProfiles] = useState([]);
  const [studentId, setStudentId] = useState(workspace.studentProfileId || '');
  const [chatHistory, setChatHistory] = useState([]);
  const [message, setMessage] = useState('');
  const [sending, setSending] = useState(false);
  const [loadingProfile, setLoadingProfile] = useState(false);
  const [profileError, setProfileError] = useState('');

  // Apply state
  const [appliedIds, setAppliedIds] = useState(new Set());
  const [applyingId, setApplyingId] = useState(null);
  const [applyError, setApplyError] = useState('');

  // My Applications
  const [applications, setApplications] = useState([]);
  const [loadingApps, setLoadingApps] = useState(false);
  const [selectedInternship, setSelectedInternship] = useState(null);

  // Seed internships
  const [seeding, setSeeding] = useState(false);
  const [seedMsg, setSeedMsg] = useState('');

  async function handleSeedInternships() {
    setSeeding(true); setSeedMsg('');
    try {
      await createSampleInternships(auth.token);
      setSeedMsg('1000 internships generated! Now ask the chatbot to find matches.');
    } catch (e) {
      setSeedMsg('Error: ' + e.message);
    } finally { setSeeding(false); }
  }

  // ── Load ALL profiles on mount ─────────────────────────────────────────
  useEffect(() => {
    async function loadProfiles() {
      setLoadingProfile(true);
      try {
        const profiles = await getMyProfiles(auth.token);
        setAllProfiles(profiles || []);
        if (profiles && profiles.length > 0) {
          // Default to the first profile
          const defaultProfile = profiles[0];
          setProfile(defaultProfile);
          setStudentId(defaultProfile.id);
        } else {
          setProfileError('No student profile found. Please create your profile first.');
        }
      } catch {
        // Fallback: try getting current profile
        try {
          const p = await getCurrentStudentProfile(auth.token);
          setProfile(p);
          setStudentId(p.id);
          setAllProfiles([p]);
        } catch {
          setProfileError('No student profile found. Please create and fetch your profile first.');
        }
      } finally {
        setLoadingProfile(false);
      }
    }
    if (auth.token) loadProfiles();
  }, [auth.token]);

  // ── Switch profile handler ─────────────────────────────────────────────
  function handleProfileSwitch(profileId) {
    const selected = allProfiles.find(p => String(p.id) === String(profileId));
    if (selected) {
      setProfile(selected);
      setStudentId(selected.id);
      setChatHistory([]); // Clear chat when switching profiles
    }
  }

  // ── Load applications when tab changes ───────────────────────────────
  useEffect(() => {
    if (activeTab === 'applications') loadApplications();
  }, [activeTab]);

  async function loadApplications() {
    setLoadingApps(true);
    try {
      const apps = await getMyApplications(auth.token);
      setApplications(apps);
      setAppliedIds(new Set(apps.map(a => a.internshipId)));
    } catch { /* ok */ }
    finally { setLoadingApps(false); }
  }

  const location = useLocation();
  const autoTriggered = useRef(false);

  // ── Auto-trigger match on load if coming from Profile ───────────────────
  useEffect(() => {
    if (location.state?.autoMatch && studentId && !autoTriggered.current) {
      autoTriggered.current = true;
      handleSend(null, "Find the best internships for my profile!");
    }
  }, [studentId, location.state]);

  // ── Withdraw application ───────────────────────────────────────────────
  async function handleWithdraw(applicationId) {
    try {
      await withdrawApplication(auth.token, applicationId);
      // Remove from state immediately for responsive UI
      setApplications(prev => prev.filter(a => a.applicationId !== applicationId));
      // Remove from appliedIds so the user can re-apply in the chat tab
      setAppliedIds(prev => {
        const next = new Set(prev);
        const app = applications.find(a => a.applicationId === applicationId);
        if (app) next.delete(app.internshipId);
        return next;
      });
    } catch (e) {
      alert('Failed to delete application: ' + e.message);
    }
  }

  // ── Scroll to bottom on new message ──────────────────────────────────
  useEffect(() => {
    bottomRef.current?.scrollIntoView({ behavior: 'smooth' });
  }, [chatHistory]);

  // ── Send chat message ─────────────────────────────────────────────────
  async function handleSend(e, customMsg = null) {
    e?.preventDefault();
    const userMsg = (customMsg || message).trim();
    if (!userMsg || !studentId) return;
    
    setMessage('');
    setSending(true);
    setApplyError('');

    // Optimistic: add user bubble
    const tempId = Date.now().toString();
    setChatHistory(h => [...h, { id: tempId, type: 'user', text: userMsg }]);

    try {
      const res = await chatRecommendations(auth.token, studentId, userMsg);
      setChatHistory(h => [...h, {
        id: `${tempId}-reply`,
        type: 'bot',
        text: res.answer,
        matches: res.topMatches || [],
        total: res.totalMatches
      }]);
    } catch (err) {
      setChatHistory(h => [...h, {
        id: `${tempId}-err`,
        type: 'bot',
        text: 'Sorry, I could not fetch recommendations right now. Please try again.',
        matches: [],
      }]);
    } finally {
      setSending(false);
    }
  }

  // ── Apply to internship ────────────────────────────────────────────────
  async function handleApply(internshipId) {
    setApplyingId(internshipId);
    setApplyError('');
    try {
      await applyToInternship(auth.token, internshipId);
      setAppliedIds(prev => new Set([...prev, internshipId]));
    } catch (err) {
      setApplyError(err.message || 'Failed to apply. Please try again.');
    } finally {
      setApplyingId(null);
    }
  }

  // ── Suggested prompt click ─────────────────────────────────────────────
  function sendSuggestion(prompt) {
    setMessage(prompt);
    setTimeout(() => {
      document.getElementById('chat-input')?.focus();
    }, 50);
  }

  // ─── Render ───────────────────────────────────────────────────────────────
  return (
    <div style={{ maxWidth: 900, margin: '0 auto', padding: '24px 16px', display: 'flex', flexDirection: 'column', gap: 24 }}>

      {/* ── Hero ── */}
      <div>
        <p style={{ margin: '0 0 4px', fontSize: 11, fontWeight: 700, letterSpacing: '0.2em', textTransform: 'uppercase', color: 'var(--brand)' }}>
          AI Internship Assistant
        </p>
        <h1 style={{ margin: 0, fontSize: 28, fontWeight: 800, color: 'var(--text)' }}>
          Find Your Perfect Internship
        </h1>
        <p style={{ margin: '8px 0 0', color: 'var(--muted-text)', fontSize: 15 }}>
          Chat with AI to discover from 1000+ internships matched to your profile — filter by location, stipend, role, and more.
        </p>
        {auth.user.role === 'ADMIN' && (
          <div style={{ marginTop: 12, display: 'flex', gap: 10, alignItems: 'center', flexWrap: 'wrap' }}>
            <button
              onClick={handleSeedInternships}
              disabled={seeding}
              style={{ padding: '8px 18px', borderRadius: 10, border: 'none', fontWeight: 700, fontSize: 13, cursor: seeding ? 'not-allowed' : 'pointer', background: 'var(--brand)', color: '#fff' }}
            >
              {seeding ? 'Generating...' : 'Generate 1000 Internships'}
            </button>
            {seedMsg && <span style={{ fontSize: 13, color: '#10B981', fontWeight: 600 }}>{seedMsg}</span>}
          </div>
        )}
      </div>

      {/* ── Profile Status Banner ── */}
      {loadingProfile ? (
        <div style={bannerStyle('#F59E0B')}>⏳ Loading your profiles…</div>
      ) : profileError ? (
        <div style={bannerStyle('#EF4444')}>⚠️ {profileError}</div>
      ) : profile ? (
        <div style={{ ...bannerStyle('#10B981'), display: 'flex', justifyContent: 'space-between', flexWrap: 'wrap', gap: 8, alignItems: 'center' }}>
          <span>✅ Profile loaded: <strong>{profile.name}</strong> · CGPA {profile.cgpa} · {profile.skills?.map(s => s.name).slice(0, 3).join(', ')}</span>
          <div style={{ display: 'flex', alignItems: 'center', gap: 8 }}>
            {allProfiles.length > 1 && (
              <select
                value={studentId}
                onChange={e => handleProfileSwitch(e.target.value)}
                style={{
                  padding: '4px 10px', borderRadius: 8, fontSize: 13, fontWeight: 600,
                  background: 'rgba(0,0,0,0.3)', color: '#fff', border: '1px solid rgba(255,255,255,0.2)',
                  cursor: 'pointer', outline: 'none'
                }}
              >
                {allProfiles.map(p => (
                  <option key={p.id} value={p.id}>
                    Profile #{p.profileIndex} — {p.name}
                  </option>
                ))}
              </select>
            )}
            <span style={{ opacity: 0.8, fontSize: 12 }}>Profile #{profile.profileIndex}</span>
          </div>
        </div>
      ) : null}

      {/* ── Tabs ── */}
      <div style={{ display: 'flex', gap: 4, borderBottom: '2px solid var(--border)', paddingBottom: 0 }}>
        {[['chat', '💬 AI Chatbot'], ['applications', '📋 My Applications']].map(([key, label]) => (
          <button
            key={key}
            onClick={() => setActiveTab(key)}
            style={{
              padding: '10px 20px', border: 'none', background: 'none',
              fontWeight: 700, fontSize: 14, cursor: 'pointer',
              color: activeTab === key ? 'var(--brand)' : 'var(--muted-text)',
              borderBottom: activeTab === key ? '2px solid var(--brand)' : '2px solid transparent',
              marginBottom: -2, transition: 'all 0.15s',
            }}
          >
            {label}
          </button>
        ))}
      </div>

      {/* ══════════ CHAT TAB ══════════ */}
      {activeTab === 'chat' && (
        <div style={{ display: 'flex', flexDirection: 'column', gap: 16 }}>

          {/* ── Suggested Prompts ── */}
          {chatHistory.length === 0 && (
            <div>
              <p style={{ margin: '0 0 10px', fontSize: 13, fontWeight: 600, color: 'var(--muted-text)' }}>
                💡 Try asking:
              </p>
              <div style={{ display: 'flex', flexWrap: 'wrap', gap: 8 }}>
                {SUGGESTED_PROMPTS.map((p, i) => (
                  <button
                    key={i}
                    onClick={() => sendSuggestion(p)}
                    style={{
                      padding: '6px 14px', borderRadius: 99,
                      border: '1px solid var(--border)', background: 'var(--surface)',
                      color: 'var(--text)', fontSize: 13, cursor: 'pointer',
                      transition: 'all 0.15s',
                    }}
                    onMouseEnter={e => { e.target.style.borderColor = 'var(--brand)'; e.target.style.color = 'var(--brand)'; }}
                    onMouseLeave={e => { e.target.style.borderColor = 'var(--border)'; e.target.style.color = 'var(--text)'; }}
                  >
                    {p}
                  </button>
                ))}
              </div>
            </div>
          )}

          {/* ── Chat History ── */}
          <div style={{ display: 'flex', flexDirection: 'column', gap: 20 }}>
            {chatHistory.map((entry) => (
              <div key={entry.id}>
                {entry.type === 'user' ? (
                  <div style={{ display: 'flex', justifyContent: 'flex-end' }}>
                    <div style={{
                      background: 'var(--brand)', color: '#fff',
                      padding: '10px 16px', borderRadius: '16px 16px 4px 16px',
                      maxWidth: '75%', fontSize: 14, lineHeight: 1.6
                    }}>
                      {entry.text}
                    </div>
                  </div>
                ) : (
                  <div style={{ display: 'flex', flexDirection: 'column', gap: 12 }}>
                    {/* Bot text bubble */}
                    <div style={{
                      background: 'var(--surface)', border: '1px solid var(--border)',
                      padding: '12px 16px', borderRadius: '4px 16px 16px 16px',
                      maxWidth: '90%', fontSize: 14, lineHeight: 1.7,
                      color: 'var(--text)', whiteSpace: 'pre-wrap'
                    }}>
                      {entry.text}
                      {entry.total != null && (
                        <p style={{ margin: '8px 0 0', fontSize: 12, color: 'var(--muted-text)' }}>
                          Showing top {entry.matches?.length} of {entry.total} matched internships
                        </p>
                      )}
                    </div>

                    {/* Apply error */}
                    {applyError && (
                      <div style={{ color: '#EF4444', fontSize: 13, padding: '6px 12px', background: '#EF444415', borderRadius: 8 }}>
                        {applyError}
                      </div>
                    )}

                    {/* Internship cards with Lazy Loading */}
                    {entry.matches?.length > 0 && (
                      <div style={{ display: 'flex', flexDirection: 'column', gap: 20 }}>
                        {entry.matches.slice(0, entry.visibleCount || 10).map((rec, i) => (
                          <InternshipCard
                            key={`${entry.id}-${rec.internshipId}-${i}`}
                            rec={rec}
                            appliedIds={appliedIds}
                            onApply={handleApply}
                            applyingId={applyingId}
                            onViewDetails={setSelectedInternship}
                          />
                        ))}
                        
                        {entry.matches.length > (entry.visibleCount || 10) && (
                          <button 
                            onClick={() => {
                              setChatHistory(prev => prev.map(h => 
                                h.id === entry.id ? { ...h, visibleCount: (h.visibleCount || 10) + 20 } : h
                              ));
                            }}
                            className="secondary-button !w-full !py-4 flex items-center justify-center gap-2 hover:!bg-indigo-500/10"
                          >
                            Show more results ({entry.matches.length - (entry.visibleCount || 10)} remaining) ↓
                          </button>
                        )}
                      </div>
                    )}
                  </div>
                )}
              </div>
            ))}

            {/* Typing indicator */}
            {sending && (
              <div style={{ display: 'flex', gap: 6, alignItems: 'center', padding: '10px 16px' }}>
                {[0, 1, 2].map(i => (
                  <div key={i} style={{
                    width: 8, height: 8, borderRadius: '50%', background: 'var(--brand)',
                    animation: `bounce 1s ${i * 0.15}s infinite`
                  }} />
                ))}
                <style>{`@keyframes bounce{0%,100%{opacity:0.3;transform:scale(0.8)}50%{opacity:1;transform:scale(1)}}`}</style>
              </div>
            )}
            <div ref={bottomRef} />
          </div>

          {/* ── Input Area ── */}
          <form onSubmit={handleSend} style={{
            display: 'flex', gap: 10, position: 'sticky', bottom: 16,
            background: 'var(--page-bg)', paddingTop: 8
          }}>
            <input
              id="chat-input"
              value={message}
              onChange={e => setMessage(e.target.value)}
              placeholder={profile
                ? 'Ask: "Show me PM internships in Bangalore above ₹20k"…'
                : 'Please create and fetch your student profile first…'}
              disabled={!profile || sending}
              style={{
                flex: 1, padding: '12px 16px', borderRadius: 12,
                border: '2px solid var(--border)', background: 'var(--surface)',
                color: 'var(--text)', fontSize: 15, outline: 'none',
                transition: 'border-color 0.15s',
              }}
              onFocus={e => e.target.style.borderColor = 'var(--brand)'}
              onBlur={e => e.target.style.borderColor = 'var(--border)'}
            />
            <button
              type="submit"
              disabled={!profile || sending || !message.trim()}
              style={{
                padding: '12px 24px', borderRadius: 12, border: 'none',
                background: 'var(--brand)', color: '#fff', fontWeight: 700,
                fontSize: 14, cursor: 'pointer', opacity: (!profile || sending || !message.trim()) ? 0.5 : 1,
                transition: 'all 0.15s',
              }}
            >
              {sending ? '…' : 'Send →'}
            </button>
          </form>
        </div>
      )}

      {/* ══════════ MY APPLICATIONS TAB ══════════ */}
      {activeTab === 'applications' && (
        <div style={{ display: 'flex', flexDirection: 'column', gap: 12 }}>
          {loadingApps ? (
            <p style={{ color: 'var(--muted-text)', textAlign: 'center', padding: 24 }}>Loading your applications…</p>
          ) : applications.length === 0 ? (
            <div style={{
              textAlign: 'center', padding: '48px 24px',
              background: 'var(--surface)', border: '1px solid var(--border)', borderRadius: 16
            }}>
              <p style={{ fontSize: 32, margin: '0 0 8px' }}>📭</p>
              <p style={{ fontWeight: 700, color: 'var(--text)', margin: '0 0 8px' }}>No applications yet</p>
              <p style={{ color: 'var(--muted-text)', fontSize: 14, margin: 0 }}>
                Go to the AI Chatbot tab and click "Apply Now" on any internship to track it here.
              </p>
            </div>
          ) : (
            <>
              <p style={{ margin: 0, color: 'var(--muted-text)', fontSize: 14 }}>
                You have applied to <strong>{applications.length}</strong> internship{applications.length !== 1 ? 's' : ''}.
              </p>
              <ApplicationPipeline applications={applications} />
              {applications.map(app => (
                <ApplicationCard key={app.applicationId} app={app} onWithdraw={handleWithdraw} />
              ))}
            </>
          )}
        </div>
      )}

      <InternshipDetailModal
        internship={selectedInternship}
        onClose={() => setSelectedInternship(null)}
        onApply={handleApply}
        appliedIds={appliedIds}
        applyingId={applyingId}
      />
    </div>
  );
}

function bannerStyle(color) {
  return {
    background: `${color}15`, border: `1px solid ${color}40`,
    borderRadius: 10, padding: '10px 16px', color: 'var(--text)', fontSize: 14
  };
}

export default RecommendationsPage;
