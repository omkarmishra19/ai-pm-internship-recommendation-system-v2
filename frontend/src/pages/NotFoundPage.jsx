import { Link } from 'react-router-dom';

function NotFoundPage() {
  return (
    <div className="app-frame px-4 py-6 sm:px-6 lg:px-8">
      <div className="mx-auto flex min-h-[calc(100vh-3rem)] max-w-5xl items-center justify-center">
        <section className="surface-card w-full">
          <div className="grid gap-6 lg:grid-cols-[0.9fr_1.1fr] lg:items-center">
            <div className="result-card">
              <p className="m-0 text-xs font-semibold uppercase tracking-[0.2em]">Lost route</p>
              <h1 className="mt-4 font-display text-6xl leading-none sm:text-7xl">404</h1>
              <p className="mt-4 m-0 text-base leading-7">
                The page you tried to open is not available.
              </p>
            </div>

            <div className="space-y-4">
              <div className="space-y-2">
                <p className="page-eyebrow">Page not found</p>
                <h2 className="font-display text-4xl leading-tight">This route does not exist.</h2>
                <p className="page-copy">
                  Head back to the dashboard to continue using the workspace.
                </p>
              </div>

              <div className="flex flex-col gap-3 sm:flex-row">
                <Link className="primary-button" to="/dashboard">
                  Go to dashboard
                </Link>
                <Link className="secondary-button" to="/login">
                  Back to login
                </Link>
              </div>
            </div>
          </div>
        </section>
      </div>
    </div>
  );
}

export default NotFoundPage;
