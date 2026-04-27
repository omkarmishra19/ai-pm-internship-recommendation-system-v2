import { NavLink, Outlet, useNavigate, useLocation } from 'react-router-dom';
import { useAuth } from '../auth.jsx';

const titles = {
  '/dashboard': 'Your Intelligence Workspace',
  '/admin/dashboard': 'Global System Management',
  '/internships': 'Opportunity Nexus',
  '/student/profile': 'Identity & Capabilities',
  '/recommendations': 'AI-Optimized Matches',
  '/company/setup': 'Enterprise Architecture'
};

const getNavItems = (role) => {
  const baseItems = [{ to: '/dashboard', label: 'Dashboard' }];

  if (role === 'ADMIN') {
    return [
      ...baseItems,
      { to: '/admin/dashboard', label: 'Admin Management' },
      { to: '/internships', label: 'Internships' }
    ];
  }

  if (role === 'STUDENT') {
    return [
      ...baseItems,
      { to: '/student/profile', label: 'Student Profile' },
      { to: '/recommendations', label: 'Recommendations' }
    ];
  }

  if (role === 'COMPANY') {
    return [
      ...baseItems,
      { to: '/company/setup', label: 'Company Setup' },
      { to: '/internships', label: 'Internships' }
    ];
  }

  return baseItems;
};

function AppShell() {
  const { auth, theme, toggleTheme, workspace, logout } = useAuth();
  const navigate = useNavigate();
  const location = useLocation();

  if (!auth?.user) {
    return null;
  }

  const navItems = getNavItems(auth.user.role);

  function handleLogout() {
    logout();
    navigate('/login', { replace: true });
  }

  return (
    <div className="app-frame px-4 py-4 sm:px-6">
      <div className="mx-auto flex min-h-screen max-w-7xl flex-col gap-6">
        <header className="page-hero relative overflow-hidden !p-0 border-none shadow-xl">
          {/* AI Intelligence Ticker */}
          <div className="w-full bg-indigo-600/10 backdrop-blur-md border-b border-indigo-500/10 py-1.5 overflow-hidden dark:bg-cyan-400/10 dark:border-cyan-300/15">
            <div className="flex animate-marquee whitespace-nowrap gap-12 items-center">
              {[
                "🚀 AI just matched 12 students to PM roles in Bangalore",
                "🔥 Trending Skill: 'System Design' demand up by 45%",
                "💼 New High-Value Internship: Google AI - ₹45,000/mo",
                "🛡️ 4,500+ Verified Internships currently active",
                "🎓 Placement Readiness Score: 88% (+5% this week)",
                "✨ AI Skill-Gap Analysis: Updated for 1,200 student profiles"
              ].map((text, i) => (
                <div key={i} className="flex items-center gap-2">
                  <span className="h-1 w-1 rounded-full bg-indigo-500 dark:bg-cyan-300"></span>
                  <span className="text-[10px] font-black uppercase tracking-widest text-indigo-600/80 dark:text-cyan-200/90 italic">{text}</span>
                </div>
              ))}
              {/* Duplicate for seamless loop */}
              {[
                "🚀 AI just matched 12 students to PM roles in Bangalore",
                "🔥 Trending Skill: 'System Design' demand up by 45%",
                "💼 New High-Value Internship: Google AI - ₹45,000/mo",
                "🛡️ 4,500+ Verified Internships currently active"
              ].map((text, i) => (
                <div key={`d-${i}`} className="flex items-center gap-2">
                  <span className="h-1 w-1 rounded-full bg-indigo-500 dark:bg-cyan-300"></span>
                  <span className="text-[10px] font-black uppercase tracking-widest text-indigo-600/80 dark:text-cyan-200/90 italic">{text}</span>
                </div>
              ))}
            </div>
          </div>

          {/* Dynamic background based on theme */}
          <div className="absolute inset-0 z-0 bg-gradient-to-br from-indigo-600 to-violet-700 opacity-[0.05] dark:opacity-100 dark:from-cyan-950 dark:via-slate-950 dark:to-fuchsia-950"></div>
          
          {/* Subtle accent orbs for depth */}
          <div className="absolute -top-24 -left-24 w-96 h-96 bg-indigo-500/10 rounded-full blur-3xl pointer-events-none dark:bg-cyan-500/24"></div>
          <div className="absolute -bottom-24 -right-24 w-96 h-96 bg-rose-500/5 rounded-full blur-3xl pointer-events-none dark:bg-fuchsia-500/18"></div>

          <div className="relative z-10 flex flex-col gap-8 p-6 sm:p-10">
            <div className="flex flex-col gap-8 lg:flex-row lg:items-start lg:justify-between">
              
              {/* Left side: Titles */}
              <div className="space-y-4 max-w-2xl">
                <div className="flex flex-col sm:flex-row items-start sm:items-center gap-3">
                  <div className="flex items-center gap-2 px-3 py-1 bg-emerald-500/10 border border-emerald-500/20 rounded-full">
                    <span className="flex h-2 w-2 rounded-full bg-emerald-500 animate-pulse"></span>
                    <p className="text-[10px] font-black tracking-[0.1em] text-emerald-600 dark:text-emerald-400 uppercase">
                      AI ENGINE ACTIVE
                    </p>
                  </div>
                  <p className="text-xs font-black tracking-[0.25em] text-indigo-600 uppercase dark:text-indigo-400">
                    INTERNSHIP SYSTEM {auth.user.role === 'ADMIN' ? '· ADMIN' : ''}
                  </p>
                </div>
                <h1 className="page-title text-slate-900 dark:text-white">
                  {titles[location.pathname] || 'Your Intelligence Workspace'}
                </h1>
                <p className="page-copy text-slate-600 dark:text-slate-400">
                  Everything is now split into focused pages, so you can manage your profile, explore internships, and view recommendations without one crowded dashboard.
                </p>
              </div>

              {/* Right side: Actions and User Info */}
              <div className="flex flex-col gap-6 items-start lg:items-end">
                <div className="flex flex-wrap gap-3">
                  {auth.user.role === 'COMPANY' && (
                    <button onClick={() => navigate('/internships')} className="primary-button !py-2.5 !px-5 text-sm">
                      Add Internship
                    </button>
                  )}
                  {auth.user.role === 'STUDENT' && (
                    <button onClick={() => navigate('/student/profile')} className="primary-button !py-2.5 !px-5 text-sm">
                      Update Profile
                    </button>
                  )}
                  <button type="button" className="secondary-button !py-2.5 !px-5 text-sm" onClick={toggleTheme}>
                    {theme === 'dark' ? '☀️ Light' : '🌙 Dark'}
                  </button>
                  <button type="button" className="secondary-button !py-2.5 !px-5 text-sm !text-rose-500 !border-rose-200 !bg-rose-50 hover:!bg-rose-100 dark:!bg-rose-900/10 dark:!border-rose-900/30 dark:!text-rose-400 dark:hover:!bg-rose-900/20" onClick={handleLogout}>
                    Logout
                  </button>
                </div>

                <div className="rounded-2xl bg-white/60 border border-slate-200/50 px-5 py-3.5 text-xs flex flex-col sm:flex-row gap-3 sm:gap-8 w-full sm:w-auto backdrop-blur-md dark:bg-cyan-950/30 dark:border-cyan-300/20 dark:shadow-[inset_0_1px_0_rgba(255,255,255,0.06)]">
                  <div className="flex items-center gap-3">
                    <span className="font-bold text-slate-400 dark:text-slate-500 uppercase tracking-widest">User</span>
                    <span className="text-slate-700 font-bold dark:text-slate-200">{auth.user.username}</span>
                  </div>
                  <div className="hidden sm:block text-slate-300 dark:text-slate-700 font-light">|</div>
                  <div className="flex items-center gap-3">
                    <span className="font-bold text-slate-400 dark:text-slate-500 uppercase tracking-widest">Email</span>
                    <span className="text-slate-700 font-bold dark:text-slate-200">{auth.user.email}</span>
                  </div>
                </div>
              </div>
            </div>

            {/* Navigation Tabs */}
            <nav className="nav-scroller border-t border-slate-200/50 pt-6 dark:border-cyan-300/15" aria-label="Primary navigation">
              {navItems.map((item) => (
                <NavLink
                  key={item.to}
                  to={item.to}
                  className={({ isActive }) => (isActive ? 'nav-pill nav-pill-active !px-6 !py-3' : 'nav-pill !px-6 !py-3 bg-transparent border-transparent text-slate-500 hover:text-slate-900 hover:bg-slate-100 dark:text-cyan-100/70 dark:hover:text-white')}
                >
                  {item.label}
                </NavLink>
              ))}
            </nav>
          </div>
        </header>

        <main className="flex-1">
          <Outlet />
        </main>
      </div>
    </div>
  );
}

export default AppShell;
