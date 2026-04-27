import { useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { registerUser } from '../api.js';
import FormMessage from '../components/FormMessage.jsx';

const initialForm = {
  fullName: '',
  username: '',
  email: '',
  password: '',
  role: 'STUDENT'
};

function RegisterPage() {
  const navigate = useNavigate();
  const [form, setForm] = useState(initialForm);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');
  const [success, setSuccess] = useState('');

  async function handleSubmit(event) {
    event.preventDefault();
    setLoading(true);
    setError('');
    setSuccess('');

    try {
      const response = await registerUser({
        name: form.fullName,
        username: form.username,
        email: form.email,
        password: form.password,
        role: form.role
      });
      setSuccess(`Registered ${response.email}. Redirecting to login...`);
      setForm(initialForm);
      window.setTimeout(() => navigate('/login'), 900);
    } catch (err) {
      setError(err.message);
    } finally {
      setLoading(false);
    }
  }

  return (
    <div className="relative min-h-screen overflow-hidden bg-slate-50 text-slate-900 dark:bg-slate-950 dark:text-white transition-colors duration-500">
      {/* Dynamic theme-aware background gradients */}
      <div className="absolute inset-0 bg-[radial-gradient(circle_at_18%_18%,rgba(16,185,129,0.15),transparent_25%),radial-gradient(circle_at_82%_20%,rgba(59,130,246,0.1),transparent_25%),radial-gradient(circle_at_50%_78%,rgba(168,85,247,0.05),transparent_30%)] dark:bg-[radial-gradient(circle_at_18%_18%,rgba(16,185,129,0.2),transparent_22%),radial-gradient(circle_at_82%_14%,rgba(59,130,246,0.18),transparent_22%),radial-gradient(circle_at_55%_76%,rgba(168,85,247,0.14),transparent_28%),linear-gradient(160deg,#020617_0%,#0f172a_42%,#020617_100%)]" />
      
      <div className="auth-grid absolute inset-0 opacity-[0.03] dark:opacity-20 [background-image:linear-gradient(rgba(16,185,129,0.2)_1px,transparent_1px),linear-gradient(90deg,rgba(16,185,129,0.2)_1px,transparent_1px)] [background-size:72px_72px]" />
      
      <div className="auth-orb absolute left-[12%] top-[14%] h-56 w-56 rounded-full bg-emerald-400/20 blur-3xl dark:bg-emerald-400/18" />
      <div className="auth-orb-delay absolute right-[10%] top-[20%] h-64 w-64 rounded-full bg-sky-400/10 blur-3xl dark:bg-sky-400/14" />
      <div className="auth-orb-slow absolute bottom-[10%] left-[18%] h-72 w-72 rounded-full bg-violet-400/10 blur-3xl dark:bg-violet-600/12" />

      <div className="relative flex min-h-screen items-center justify-center px-4 py-8 sm:px-6">
        <div className="w-full max-w-3xl">
          <div className="space-y-12 text-center">
            <div className="space-y-4">
              <div className="inline-flex items-center gap-2 px-3 py-1 rounded-full bg-emerald-50 border border-emerald-100 dark:bg-emerald-900/20 dark:border-emerald-900/50">
                <span className="w-2 h-2 rounded-full bg-emerald-500 animate-pulse"></span>
                <span className="text-[10px] font-black uppercase tracking-widest text-emerald-600 dark:text-emerald-400">Join the Network</span>
              </div>
              <h1 className="mx-auto max-w-4xl font-display text-4xl leading-tight text-slate-900 dark:text-white sm:text-5xl lg:text-6xl font-extrabold tracking-tight">
                Create your Account
              </h1>
            </div>

            <section className="relative">
              <div className="auth-card-glow opacity-40 dark:opacity-100" />
              <form
                className="rounded-[40px] border border-white/40 bg-white/70 p-8 sm:p-12 shadow-2xl backdrop-blur-2xl dark:border-white/10 dark:bg-white/5 dark:shadow-none"
                onSubmit={handleSubmit}
              >
                <div className="mb-10 space-y-4 text-left">
                  <h2 className="text-3xl font-black text-slate-900 dark:text-white sm:text-4xl tracking-tight">Get started</h2>
                  <p className="text-lg font-medium text-slate-500 dark:text-slate-400">
                    Register to explore thousands of opportunities.
                  </p>
                </div>

                <FormMessage error={error} success={success} />

                <div className="mt-8 grid gap-6 text-left">
                  <div className="grid gap-6 sm:grid-cols-2">
                    <label className="block space-y-2">
                      <span className="text-xs font-bold uppercase tracking-widest text-slate-400 dark:text-slate-500 ml-1">Full Name</span>
                      <input
                        className="w-full rounded-2xl bg-slate-100/50 border border-slate-200 p-4 text-slate-900 outline-none transition-all focus:border-emerald-500 focus:ring-4 focus:ring-emerald-500/10 dark:bg-slate-900/50 dark:border-slate-800 dark:text-white"
                        type="text"
                        value={form.fullName}
                        onChange={(event) => setForm((current) => ({ ...current, fullName: event.target.value }))}
                        placeholder="John Doe"
                        required
                      />
                    </label>

                    <label className="block space-y-2">
                      <span className="text-xs font-bold uppercase tracking-widest text-slate-400 dark:text-slate-500 ml-1">Username</span>
                      <input
                        className="w-full rounded-2xl bg-slate-100/50 border border-slate-200 p-4 text-slate-900 outline-none transition-all focus:border-emerald-500 focus:ring-4 focus:ring-emerald-500/10 dark:bg-slate-900/50 dark:border-slate-800 dark:text-white"
                        type="text"
                        value={form.username}
                        onChange={(event) => setForm((current) => ({ ...current, username: event.target.value }))}
                        placeholder="john_doe"
                        required
                      />
                    </label>
                  </div>

                  <div className="grid gap-6 sm:grid-cols-2">
                    <label className="block space-y-2">
                      <span className="text-xs font-bold uppercase tracking-widest text-slate-400 dark:text-slate-500 ml-1">Email Address</span>
                      <input
                        className="w-full rounded-2xl bg-slate-100/50 border border-slate-200 p-4 text-slate-900 outline-none transition-all focus:border-emerald-500 focus:ring-4 focus:ring-emerald-500/10 dark:bg-slate-900/50 dark:border-slate-800 dark:text-white"
                        type="email"
                        value={form.email}
                        onChange={(event) => setForm((current) => ({ ...current, email: event.target.value }))}
                        placeholder="john@example.com"
                        required
                      />
                    </label>

                    <label className="block space-y-2">
                      <span className="text-xs font-bold uppercase tracking-widest text-slate-400 dark:text-slate-500 ml-1">Role</span>
                      <select
                        className="w-full rounded-2xl bg-slate-100/50 border border-slate-200 p-4 text-slate-900 outline-none transition-all focus:border-emerald-500 focus:ring-4 focus:ring-emerald-500/10 dark:bg-slate-900/50 dark:border-slate-800 dark:text-white appearance-none"
                        value={form.role}
                        onChange={(event) => setForm((current) => ({ ...current, role: event.target.value }))}
                      >
                        <option value="STUDENT">Student</option>
                        <option value="COMPANY">Company</option>
                        <option value="ADMIN">Admin</option>
                      </select>
                    </label>
                  </div>

                  <label className="block space-y-2">
                    <span className="text-xs font-bold uppercase tracking-widest text-slate-400 dark:text-slate-500 ml-1">Password</span>
                    <input
                      className="w-full rounded-2xl bg-slate-100/50 border border-slate-200 p-4 text-slate-900 outline-none transition-all focus:border-emerald-500 focus:ring-4 focus:ring-emerald-500/10 dark:bg-slate-900/50 dark:border-slate-800 dark:text-white"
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
                    className="group relative flex w-full items-center justify-center overflow-hidden rounded-2xl bg-emerald-600 px-6 py-4 text-lg font-bold text-white shadow-xl shadow-emerald-500/25 transition-all hover:scale-[1.02] hover:bg-emerald-700 active:scale-[0.98] disabled:opacity-50"
                    type="submit"
                    disabled={loading}
                  >
                    <span className="relative z-10">{loading ? 'Creating account...' : 'Create Account'}</span>
                    <div className="absolute inset-0 z-0 bg-gradient-to-r from-transparent via-white/10 to-transparent translate-x-[-100%] group-hover:translate-x-[100%] transition-transform duration-700"></div>
                  </button>

                  <Link className="block rounded-2xl bg-slate-50 border border-slate-100 p-4 text-sm font-bold text-slate-500 transition-colors hover:bg-slate-100 hover:text-emerald-600 dark:bg-slate-900/40 dark:border-slate-800 dark:text-slate-400 dark:hover:bg-slate-800 dark:hover:text-white" to="/login">
                    Already have an account? <span className="text-emerald-600 dark:text-emerald-400 ml-1">Sign in</span>
                  </Link>
                </div>
              </form>
            </section>
          </div>
        </div>
      </div>
    </div>
  );
}

export default RegisterPage;
