import { useState } from 'react';
import { Link } from 'react-router-dom';
import FormMessage from '../components/FormMessage.jsx';

function ForgotPasswordPage() {
  const [form, setForm] = useState({
    email: '',
    newPassword: '',
    confirmPassword: ''
  });
  const [loading, setLoading] = useState(false);
  const [message, setMessage] = useState('');
  const [error, setError] = useState('');

  async function handleSubmit(event) {
    event.preventDefault();
    setLoading(true);
    setError('');
    setMessage('');

    if (form.newPassword !== form.confirmPassword) {
      setError('Passwords do not match.');
      setLoading(false);
      return;
    }

    // Mock API call for direct reset
    setTimeout(() => {
      setMessage(`Success! Password for ${form.email} has been updated.`);
      setLoading(false);
      setForm({ email: '', newPassword: '', confirmPassword: '' });
    }, 1000);
  }

  return (
    <div className="relative min-h-screen overflow-hidden bg-slate-50 text-slate-900 dark:bg-slate-950 dark:text-white transition-colors duration-500">
      {/* Dynamic theme-aware background gradients */}
      <div className="absolute inset-0 bg-[radial-gradient(circle_at_18%_18%,rgba(79,70,229,0.15),transparent_25%),radial-gradient(circle_at_82%_20%,rgba(244,63,94,0.1),transparent_25%),radial-gradient(circle_at_50%_78%,rgba(99,102,241,0.05),transparent_30%)] dark:bg-[radial-gradient(circle_at_18%_18%,rgba(79,70,229,0.25),transparent_24%),radial-gradient(circle_at_82%_20%,rgba(244,63,94,0.18),transparent_22%),radial-gradient(circle_at_50%_78%,rgba(99,102,241,0.16),transparent_28%),linear-gradient(145deg,#020617_0%,#0f172a_38%,#020617_100%)]" />
      
      <div className="auth-grid absolute inset-0 opacity-[0.03] dark:opacity-20 [background-image:linear-gradient(rgba(79,70,229,0.2)_1px,transparent_1px),linear-gradient(90deg,rgba(79,70,229,0.2)_1px,transparent_1px)] [background-size:72px_72px]" />
      
      <div className="relative flex min-h-screen items-center justify-center px-4 py-8 sm:px-6">
        <div className="w-full max-w-2xl">
          <div className="space-y-12 text-center">
            <div className="space-y-4">
              <h1 className="mx-auto max-w-4xl font-display text-4xl leading-tight text-slate-900 dark:text-white sm:text-5xl lg:text-6xl font-extrabold tracking-tight">
                Reset Account
              </h1>
            </div>

            <section className="relative">
              <div className="auth-card-glow opacity-50 dark:opacity-100" />
              <form
                className="rounded-[40px] border border-white/40 bg-white/70 p-8 sm:p-12 shadow-2xl backdrop-blur-2xl dark:border-white/10 dark:bg-white/5 dark:shadow-none"
                onSubmit={handleSubmit}
              >
                <div className="mb-10 space-y-4 text-left">
                  <h2 className="text-3xl font-black text-slate-900 dark:text-white sm:text-4xl tracking-tight">Direct Reset</h2>
                  <p className="text-lg font-medium text-slate-500 dark:text-slate-400">
                    Enter your registered email and your new desired password.
                  </p>
                </div>

                <FormMessage error={error} success={message} />

                <div className="mt-8 space-y-6 text-left">
                  <label className="block space-y-2">
                    <span className="text-xs font-bold uppercase tracking-widest text-slate-400 dark:text-slate-500 ml-1">Email Address</span>
                    <input
                      className="w-full rounded-2xl bg-slate-100/50 border border-slate-200 p-4 text-slate-900 outline-none transition-all focus:border-indigo-500 focus:ring-4 focus:ring-indigo-500/10 dark:bg-slate-900/50 dark:border-slate-800 dark:text-white dark:focus:border-indigo-500"
                      type="email"
                      value={form.email}
                      onChange={(event) => setForm(c => ({...c, email: event.target.value}))}
                      placeholder="you@example.com"
                      required
                    />
                  </label>

                  <label className="block space-y-2">
                    <span className="text-xs font-bold uppercase tracking-widest text-slate-400 dark:text-slate-500 ml-1">New Password</span>
                    <input
                      className="w-full rounded-2xl bg-slate-100/50 border border-slate-200 p-4 text-slate-900 outline-none transition-all focus:border-indigo-500 focus:ring-4 focus:ring-indigo-500/10 dark:bg-slate-900/50 dark:border-slate-800 dark:text-white dark:focus:border-indigo-500"
                      type="password"
                      value={form.newPassword}
                      onChange={(event) => setForm(c => ({...c, newPassword: event.target.value}))}
                      placeholder="••••••••"
                      required
                    />
                  </label>

                  <label className="block space-y-2">
                    <span className="text-xs font-bold uppercase tracking-widest text-slate-400 dark:text-slate-500 ml-1">Confirm Password</span>
                    <input
                      className="w-full rounded-2xl bg-slate-100/50 border border-slate-200 p-4 text-slate-900 outline-none transition-all focus:border-indigo-500 focus:ring-4 focus:ring-indigo-500/10 dark:bg-slate-900/50 dark:border-slate-800 dark:text-white dark:focus:border-indigo-500"
                      type="password"
                      value={form.confirmPassword}
                      onChange={(event) => setForm(c => ({...c, confirmPassword: event.target.value}))}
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
                    <span className="relative z-10">{loading ? 'Updating...' : 'Update Password Now'}</span>
                    <div className="absolute inset-0 z-0 bg-gradient-to-r from-transparent via-white/10 to-transparent translate-x-[-100%] group-hover:translate-x-[100%] transition-transform duration-700"></div>
                  </button>

                  <Link className="block rounded-2xl bg-slate-50 border border-slate-100 p-4 text-sm font-bold text-slate-500 transition-colors hover:bg-slate-100 hover:text-indigo-600 dark:bg-slate-900/40 dark:border-slate-800 dark:text-slate-400 dark:hover:bg-slate-800 dark:hover:text-white" to="/login">
                    Return to <span className="text-indigo-600 dark:text-indigo-400 ml-1">Login Screen</span>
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

export default ForgotPasswordPage;
