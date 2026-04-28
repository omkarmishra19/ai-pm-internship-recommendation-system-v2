import { useState } from 'react';
import { Link, useLocation, useNavigate } from 'react-router-dom';
import { useAuth } from '../auth.jsx';
import { loginUser } from '../api.js';
import FormMessage from '../components/FormMessage.jsx';

function LoginPage() {
  const { setAuth } = useAuth();
  const navigate = useNavigate();
  const location = useLocation();
  const [form, setForm] = useState({ email: '', password: '' });
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');

  async function handleSubmit(event) {
    event.preventDefault();
    setLoading(true);
    setError('');

    try {
      const response = await loginUser(form);
      setAuth(response);
      const redirectTo = location.state?.from || '/dashboard';
      navigate(redirectTo, { replace: true });
    } catch (err) {
      setError(err.message);
    } finally {
      setLoading(false);
    }
  }

  return (
    <div className="relative min-h-screen overflow-hidden bg-slate-50 text-slate-900 dark:bg-slate-950 dark:text-white transition-colors duration-500">
      {/* Dynamic theme-aware background gradients */}
      <div className="absolute inset-0 bg-[radial-gradient(circle_at_18%_18%,rgba(79,70,229,0.15),transparent_25%),radial-gradient(circle_at_82%_20%,rgba(244,63,94,0.1),transparent_25%),radial-gradient(circle_at_50%_78%,rgba(99,102,241,0.05),transparent_30%)] dark:bg-[radial-gradient(circle_at_18%_18%,rgba(79,70,229,0.25),transparent_24%),radial-gradient(circle_at_82%_20%,rgba(244,63,94,0.18),transparent_22%),radial-gradient(circle_at_50%_78%,rgba(99,102,241,0.16),transparent_28%),linear-gradient(145deg,#020617_0%,#0f172a_38%,#020617_100%)]" />
      
      <div className="auth-grid absolute inset-0 opacity-[0.03] dark:opacity-20 [background-image:linear-gradient(rgba(79,70,229,0.2)_1px,transparent_1px),linear-gradient(90deg,rgba(79,70,229,0.2)_1px,transparent_1px)] [background-size:72px_72px]" />
      
      <div className="auth-orb absolute left-[10%] top-[14%] h-56 w-56 rounded-full bg-indigo-400/20 blur-3xl dark:bg-indigo-600/18" />
      <div className="auth-orb-delay absolute right-[10%] top-[18%] h-64 w-64 rounded-full bg-rose-300/10 blur-3xl dark:bg-rose-400/14" />
      <div className="auth-orb-slow absolute bottom-[10%] left-[18%] h-72 w-72 rounded-full bg-violet-400/10 blur-3xl dark:bg-violet-600/12" />

      <div className="relative flex min-h-screen items-center justify-center px-4 py-8 sm:px-6">
        <div className="w-full max-w-6xl">
          <div className="space-y-12 text-center">
            <div className="space-y-4">
              <div className="inline-flex items-center gap-2 px-3 py-1 rounded-full bg-indigo-50 border border-indigo-100 dark:bg-indigo-900/20 dark:border-indigo-900/50">
                <span className="w-2 h-2 rounded-full bg-indigo-500 animate-pulse"></span>
                <span className="text-[10px] font-black uppercase tracking-widest text-indigo-600 dark:text-indigo-400">System Live</span>
              </div>
              <h1 className="mx-auto max-w-6xl text-center font-display text-3xl leading-tight text-slate-900 dark:text-white sm:text-4xl lg:text-6xl font-extrabold tracking-tight">
                <span className="block whitespace-nowrap text-center">AI-Based Internship Recommendation</span>
                <span className="block whitespace-nowrap text-center">Engine for PM Internship</span>
              </h1>
            </div>

            <section className="relative mx-auto w-full max-w-2xl">
              <div className="auth-card-glow opacity-50 dark:opacity-100" />
              <form
                className="rounded-[40px] border border-white/40 bg-white/70 p-8 sm:p-12 shadow-2xl backdrop-blur-2xl dark:border-white/10 dark:bg-white/5 dark:shadow-none"
                onSubmit={handleSubmit}
              >
                <div className="mb-10 space-y-4 text-left">
                  <h2 className="text-3xl font-black text-slate-900 dark:text-white sm:text-4xl tracking-tight">Welcome back</h2>
                  <p className="text-lg font-medium text-slate-500 dark:text-slate-400">
                    Sign in to manage your workspace.
                  </p>
                </div>

                <FormMessage error={error} success="" />

                <div className="mt-8 space-y-6">
                  <label className="block space-y-2 text-left">
                    <span className="text-xs font-bold uppercase tracking-widest text-slate-400 dark:text-slate-500 ml-1">Email Address</span>
                    <input
                      className="w-full rounded-2xl bg-slate-100/50 border border-slate-200 p-4 text-slate-900 outline-none transition-all focus:border-indigo-500 focus:ring-4 focus:ring-indigo-500/10 dark:bg-slate-900/50 dark:border-slate-800 dark:text-white dark:focus:border-indigo-500"
                      type="email"
                      value={form.email}
                      onChange={(event) => setForm((current) => ({ ...current, email: event.target.value }))}
                      placeholder="you@example.com"
                      required
                    />
                  </label>

                  <label className="block space-y-2 text-left">
                    <span className="text-xs font-bold uppercase tracking-widest text-slate-400 dark:text-slate-500 ml-1">Password</span>
                    <input
                      className="w-full rounded-2xl bg-slate-100/50 border border-slate-200 p-4 text-slate-900 outline-none transition-all focus:border-indigo-500 focus:ring-4 focus:ring-indigo-500/10 dark:bg-slate-900/50 dark:border-slate-800 dark:text-white dark:focus:border-indigo-500"
                      type="password"
                      value={form.password}
                      onChange={(event) =>
                        setForm((current) => ({ ...current, password: event.target.value }))
                      }
                      placeholder="••••••••"
                      required
                    />
                  </label>
                </div>

                <div className="mt-10 space-y-6">
                  <button
                    className="group relative flex w-full items-center justify-center overflow-hidden rounded-2xl bg-indigo-600 px-6 py-4 text-lg font-bold text-white shadow-xl shadow-indigo-500/25 transition-all hover:scale-[1.02] hover:bg-indigo-700 active:scale-[0.98] disabled:opacity-50"
                    type="submit"
                    disabled={loading}
                  >
                    <span className="relative z-10">{loading ? 'Logging in...' : 'Sign In'}</span>
                    <div className="absolute inset-0 z-0 bg-gradient-to-r from-transparent via-white/10 to-transparent translate-x-[-100%] group-hover:translate-x-[100%] transition-transform duration-700"></div>
                  </button>

                  <div className="flex flex-col gap-4">
                    <Link className="flex items-center justify-center rounded-2xl bg-slate-50 border border-slate-100 p-4 text-sm font-black text-slate-600 transition-all hover:bg-indigo-50 hover:text-indigo-600 dark:bg-slate-900/40 dark:border-slate-800 dark:text-slate-400 dark:hover:bg-indigo-900/20 dark:hover:text-indigo-300" to="/forgot-password">
                      Reset Your Password
                    </Link>
                    <Link className="flex items-center justify-center rounded-2xl bg-slate-50 border border-slate-100 p-4 text-sm font-black text-slate-600 transition-all hover:bg-indigo-50 hover:text-indigo-600 dark:bg-slate-900/40 dark:border-slate-800 dark:text-slate-400 dark:hover:bg-indigo-900/20 dark:hover:text-indigo-300" to="/register">
                      Create New Account
                    </Link>
                  </div>
                </div>
              </form>
            </section>
          </div>
        </div>
      </div>
    </div>
  );
}

export default LoginPage;
