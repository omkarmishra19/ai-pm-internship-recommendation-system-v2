import { NavLink, Outlet, useLocation, useNavigate } from 'react-router-dom';
import { useAuth } from '../auth.jsx';

const titles = {
  '/dashboard': 'Your Intelligence Workspace',
  '/admin/dashboard': 'Global System Management',
  '/internships': 'Opportunity Nexus',
  '/student/profile': 'Identity & Capabilities',
  '/recommendations': 'AI-Optimized Matches',
  '/company/setup': 'Enterprise Architecture'
};

const tickerItems = [
  'AI matching momentum: 12 students matched to PM roles in Bangalore',
  'Trending skill: System Design demand up by 45%',
  'New high-value internship: Google AI - Rs 45,000/mo',
  '4,500+ verified internships currently active',
  'Placement readiness score: 88% (+5% this week)',
  'Skill-gap analysis refreshed for 1,200 student profiles'
];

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
  const { auth, theme, toggleTheme, logout } = useAuth();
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
        <header className="page-hero relative overflow-hidden border-none !p-0 shadow-xl">
          <div className="relative z-20 w-full overflow-hidden border-b border-indigo-500/10 bg-indigo-600/10 py-1.5 backdrop-blur-md dark:border-cyan-300/20 dark:bg-slate-950/60">
            <div className="flex min-w-max animate-marquee items-center gap-12 whitespace-nowrap px-4">
              {[...tickerItems, ...tickerItems].map((text, index) => (
                <div key={`${text}-${index}`} className="flex items-center gap-2">
                  <span className="h-1.5 w-1.5 rounded-full bg-indigo-500 dark:bg-cyan-300" />
                  <span className="text-[10px] font-black uppercase italic tracking-widest text-indigo-700/90 dark:text-cyan-100">
                    {text}
                  </span>
                </div>
              ))}
            </div>
          </div>

          <div className="absolute inset-0 z-0 bg-gradient-to-br from-indigo-600 to-violet-700 opacity-[0.05] dark:opacity-100 dark:from-cyan-950 dark:via-slate-950 dark:to-fuchsia-950" />
          <div className="pointer-events-none absolute -left-24 -top-24 h-96 w-96 rounded-full bg-indigo-500/10 blur-3xl dark:bg-cyan-500/24" />
          <div className="pointer-events-none absolute -bottom-24 -right-24 h-96 w-96 rounded-full bg-rose-500/5 blur-3xl dark:bg-fuchsia-500/18" />

          <div className="relative z-10 flex flex-col gap-8 p-6 sm:p-10">
            <div className="flex flex-col gap-8 lg:flex-row lg:items-start lg:justify-between">
              <div className="max-w-2xl space-y-4">
                <div className="flex flex-col items-start gap-3 sm:flex-row sm:items-center">
                  <div className="flex items-center gap-2 rounded-full border border-emerald-500/20 bg-emerald-500/10 px-3 py-1">
                    <span className="flex h-2 w-2 animate-pulse rounded-full bg-emerald-500" />
                    <p className="text-[10px] font-black uppercase tracking-[0.1em] text-emerald-600 dark:text-emerald-400">
                      AI ENGINE ACTIVE
                    </p>
                  </div>
                  <p className="text-xs font-black uppercase tracking-[0.25em] text-indigo-600 dark:text-indigo-400">
                    INTERNSHIP SYSTEM {auth.user.role === 'ADMIN' ? '- ADMIN' : ''}
                  </p>
                </div>
                <h1 className="page-title text-slate-900 dark:text-white">
                  {titles[location.pathname] || 'Your Intelligence Workspace'}
                </h1>
                <p className="page-copy text-slate-600 dark:text-slate-400">
                  Everything is now split into focused pages, so you can manage your profile, explore
                  internships, and view recommendations without one crowded dashboard.
                </p>
              </div>

              <div className="flex flex-col items-start gap-6 lg:items-end">
                <div className="flex flex-wrap gap-3">
                  {auth.user.role === 'COMPANY' && (
                    <button
                      onClick={() => navigate('/internships')}
                      className="primary-button !px-5 !py-2.5 text-sm"
                    >
                      Add Internship
                    </button>
                  )}
                  {auth.user.role === 'STUDENT' && (
                    <button
                      onClick={() => navigate('/student/profile')}
                      className="primary-button !px-5 !py-2.5 text-sm"
                    >
                      Update Profile
                    </button>
                  )}
                  <button
                    type="button"
                    className="secondary-button !px-5 !py-2.5 text-sm"
                    onClick={toggleTheme}
                  >
                    {theme === 'dark' ? 'Light' : 'Dark'}
                  </button>
                  <button
                    type="button"
                    className="secondary-button !bg-rose-50 !px-5 !py-2.5 !text-rose-500 !border-rose-200 text-sm hover:!bg-rose-100 dark:!border-rose-900/30 dark:!bg-rose-900/10 dark:!text-rose-400 dark:hover:!bg-rose-900/20"
                    onClick={handleLogout}
                  >
                    Logout
                  </button>
                </div>

                <div className="flex w-full flex-col gap-3 rounded-2xl border border-slate-200/50 bg-white/60 px-5 py-3.5 text-xs backdrop-blur-md dark:border-cyan-300/20 dark:bg-cyan-950/30 dark:shadow-[inset_0_1px_0_rgba(255,255,255,0.06)] sm:w-auto sm:flex-row sm:gap-8">
                  <div className="flex items-center gap-3">
                    <span className="font-bold uppercase tracking-widest text-slate-400 dark:text-slate-500">
                      User
                    </span>
                    <span className="font-bold text-slate-700 dark:text-slate-200">
                      {auth.user.username}
                    </span>
                  </div>
                  <div className="hidden font-light text-slate-300 dark:text-slate-700 sm:block">|</div>
                  <div className="flex items-center gap-3">
                    <span className="font-bold uppercase tracking-widest text-slate-400 dark:text-slate-500">
                      Email
                    </span>
                    <span className="font-bold text-slate-700 dark:text-slate-200">
                      {auth.user.email}
                    </span>
                  </div>
                </div>
              </div>
            </div>

            <nav
              className="nav-scroller border-t border-slate-200/50 pt-6 dark:border-cyan-300/15"
              aria-label="Primary navigation"
            >
              {navItems.map((item) => (
                <NavLink
                  key={item.to}
                  to={item.to}
                  className={({ isActive }) =>
                    isActive
                      ? 'nav-pill nav-pill-active !px-6 !py-3'
                      : 'nav-pill !px-6 !py-3 bg-transparent border-transparent text-slate-500 hover:bg-slate-100 hover:text-slate-900 dark:text-cyan-100/70 dark:hover:text-white'
                  }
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
