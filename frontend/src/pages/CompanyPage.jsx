import { useState } from 'react';
import { useAuth } from '../auth.jsx';
import { createCompany } from '../api.js';
import FormMessage from '../components/FormMessage.jsx';

const initialForm = {
  companyName: '',
  description: ''
};

function CompanyPage() {
  const { auth, workspace, updateWorkspace } = useAuth();
  const [form, setForm] = useState(initialForm);
  const [company, setCompany] = useState(null);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');
  const [success, setSuccess] = useState('');

  async function handleSubmit(event) {
    event.preventDefault();
    setLoading(true);
    setError('');
    setSuccess('');

    try {
      const response = await createCompany(auth.token, {
        companyName: form.companyName,
        description: form.description,
        user: {
          email: auth.user.email
        }
      });

      setCompany(response);
      updateWorkspace({ companyId: response.id });
      setSuccess(`Company created with ID ${response.id}.`);
      setForm(initialForm);
    } catch (err) {
      setError(`${err.message}. If your backend requires the full user object, wire that next.`);
    } finally {
      setLoading(false);
    }
  }

  return (
    <div className="page-stack">
      <section className="page-hero">
        <div className="page-heading">
          <p className="page-eyebrow">Company Setup</p>
          <h2 className="page-title">Create the company identity for your internship posts.</h2>
          <p className="page-copy">
            Save your company once and reuse the same company ID while publishing internships.
          </p>
        </div>
      </section>

      <div className="page-grid">
        <form className="surface-card" onSubmit={handleSubmit}>
          <div className="section-heading">
            <h3 className="section-title">Create company</h3>
            <p className="section-copy">
              Set up the company information that will be attached to your internship postings.
            </p>
          </div>

          <FormMessage error={error} success={success} />

          <div className="form-grid">
            <label className="field-label">
              <span className="field-text">Company Name</span>
              <input
                className="field-control"
                type="text"
                value={form.companyName}
                onChange={(event) =>
                  setForm((current) => ({ ...current, companyName: event.target.value }))
                }
                placeholder="Acme Labs"
                required
              />
            </label>

            <label className="field-label">
              <span className="field-text">Description</span>
              <textarea
                className="field-control min-h-36"
                value={form.description}
                onChange={(event) =>
                  setForm((current) => ({ ...current, description: event.target.value }))
                }
                rows="5"
                placeholder="Describe the company, domain, and what students can expect."
                required
              />
            </label>
          </div>

          <button className="primary-button mt-7 w-full" type="submit" disabled={loading}>
            {loading ? 'Saving...' : 'Create company'}
          </button>
        </form>

        <article className="surface-card">
          <div className="section-heading">
            <h3 className="section-title">Company preview</h3>
            <p className="section-copy">
              Review the saved company information and the ID attached to internship postings.
            </p>
          </div>

          {company ? (
            <div className="result-card grid gap-4">
              <div className="flex flex-wrap items-center justify-between gap-2">
                <strong className="text-lg">{company.companyName}</strong>
                <span className="count-pill">Company ID: {company.id}</span>
              </div>

              <div className="flex flex-wrap gap-2">
                <span className="chip">Workspace company ID: {workspace.companyId || company.id}</span>
              </div>

              <div className="grid gap-2">
                <span className="block text-xs font-semibold uppercase tracking-[0.18em]">Description</span>
                <p className="m-0 text-sm leading-7">{company.description}</p>
              </div>
            </div>
          ) : (
            <div className="empty-card">
              <strong className="block">No company created yet</strong>
              <p className="mt-2 m-0 leading-7">
                Current workspace company ID: {workspace.companyId || 'Not set yet'}.
              </p>
            </div>
          )}
        </article>
      </div>
    </div>
  );
}

export default CompanyPage;
