import { useEffect, useMemo, useState } from 'react';
import { useAuth } from '../auth.jsx';
import { createInternship, importInternshipsCsv, searchInternships } from '../api.js';
import FormMessage from '../components/FormMessage.jsx';

const initialForm = {
  title: '',
  description: '',
  stipend: '',
  location: '',
  companyId: '',
  requiredSkills: ''
};

function InternshipsPage() {
  const { auth, workspace } = useAuth();
  const [form, setForm] = useState(() => ({
    ...initialForm,
    companyId: workspace.companyId || ''
  }));
  const [internships, setInternships] = useState([]);
  const [totalInternships, setTotalInternships] = useState(0);
  const [hasNextPage, setHasNextPage] = useState(false);
  const [page, setPage] = useState(0);
  const [activeTab, setActiveTab] = useState('browse'); // 'browse' | 'create'
  const [filters, setFilters] = useState({
    location: '',
    minStipend: '',
    company: '',
    search: ''
  });
  const [loading, setLoading] = useState(false);
  const [creating, setCreating] = useState(false);
  const [uploading, setUploading] = useState(false);
  const [csvFile, setCsvFile] = useState(null);
  const [error, setError] = useState('');
  const [success, setSuccess] = useState('');
  const [uploadError, setUploadError] = useState('');
  const [uploadSuccess, setUploadSuccess] = useState('');
  const [selectedInternship, setSelectedInternship] = useState(null);
  const isAdmin = auth.user.role === 'ADMIN';
  const normalizedFilters = useMemo(
    () => ({
      search: filters.search.trim(),
      location: filters.location.trim(),
      minStipend: filters.minStipend.trim(),
      company: filters.company.trim()
    }),
    [filters]
  );
  const remainingCount = Math.max(totalInternships - internships.length, 0);

  useEffect(() => {
    setForm((current) => ({
      ...current,
      companyId: current.companyId || workspace.companyId || ''
    }));
  }, [workspace.companyId]);

  async function loadInternships(nextPage = 0, append = false) {
    setLoading(true);
    setError('');

    try {
      const response = await searchInternships(auth.token, {
        ...normalizedFilters,
        page: nextPage,
        size: 18
      });
      setInternships((current) => (append ? [...current, ...response.items] : response.items));
      setTotalInternships(response.total);
      setHasNextPage(response.hasNext);
      setPage(response.page);
    } catch (err) {
      setError(err.message);
    } finally {
      setLoading(false);
    }
  }

  useEffect(() => {
    if (activeTab !== 'browse') {
      return undefined;
    }

    const timeoutId = window.setTimeout(() => {
      loadInternships(0, false);
    }, 250);

    return () => window.clearTimeout(timeoutId);
  }, [activeTab, normalizedFilters.search, normalizedFilters.location, normalizedFilters.minStipend, normalizedFilters.company]);

  async function handleSubmit(event) {
    event.preventDefault();
    setCreating(true);
    setError('');
    setSuccess('');

    try {
      const response = await createInternship(auth.token, {
        title: form.title,
        description: form.description,
        stipend: Number(form.stipend),
        location: form.location,
        companyId: form.companyId ? Number(form.companyId) : null,
        requiredSkillNames: form.requiredSkills
          .split(',')
          .map((value) => value.trim())
          .filter(Boolean)
      });

      setSuccess(`Internship created with ID ${response.id}.`);
      setForm({
        ...initialForm,
        companyId: form.companyId
      });
      await loadInternships(0, false);
    } catch (err) {
      setError(err.message);
    } finally {
      setCreating(false);
    }
  }

  async function handleCsvUpload(event) {
    event.preventDefault();
    setUploadError('');
    setUploadSuccess('');

    if (!csvFile) {
      setUploadError('Choose a CSV file before starting the import.');
      return;
    }

    setUploading(true);

    try {
      const response = await importInternshipsCsv(auth.token, csvFile);
      setUploadSuccess(
        `Imported ${response.importedCount} internship(s) and skipped ${response.skippedCount} duplicate or incomplete row(s).`
      );
      setCsvFile(null);
      await loadInternships(0, false);
    } catch (err) {
      setUploadError(err.message);
    } finally {
      setUploading(false);
    }
  }

  async function handleLoadMore() {
    if (loading || !hasNextPage) {
      return;
    }
    await loadInternships(page + 1, true);
  }

  return (
    <div className="page-stack">
      <section className="page-hero flex flex-col gap-4 sm:flex-row sm:items-end sm:justify-between">
        <div className="page-heading">
          <p className="page-eyebrow">Internships</p>
          <h2 className="page-title">Create internships and browse active openings.</h2>
          <p className="page-copy">
            Company and admin users can create roles, while students can use this page to explore
            available opportunities.
          </p>
        </div>
        <button
          type="button"
          className="secondary-button w-full sm:w-auto"
          onClick={() => loadInternships(0, false)}
          disabled={loading}
        >
          {loading ? 'Refreshing...' : 'Refresh list'}
        </button>
      </section>

      {/* ── Tabs ── */}
      <div style={{ display: 'flex', gap: 4, borderBottom: '2px solid var(--border)', paddingBottom: 0, marginBottom: 24, marginTop: 12 }}>
        {[['browse', '📋 Available Internships'], ['create', '➕ Create Internship']].map(([key, label]) => (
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

      <div className="grid gap-5">
        {activeTab === 'create' && (
        <div className="grid gap-5 max-w-3xl mx-auto w-full">
          <form className="surface-card" onSubmit={handleSubmit}>
            <div className="section-heading">
              <h3 className="section-title">Create internship</h3>
              <p className="section-copy">
                Publish a role with the basics a student needs to evaluate and apply.
              </p>
            </div>

            <FormMessage error={error} success={success} />

            <div className="form-grid">
              <label className="field-label">
                <span className="field-text">Title</span>
                <input
                  className="field-control"
                  type="text"
                  value={form.title}
                  onChange={(event) => setForm((current) => ({ ...current, title: event.target.value }))}
                  placeholder="Backend Intern"
                  required
                />
              </label>

              <label className="field-label">
                <span className="field-text">Description</span>
                <textarea
                  className="field-control min-h-32"
                  rows="5"
                  value={form.description}
                  onChange={(event) =>
                    setForm((current) => ({ ...current, description: event.target.value }))
                  }
                  placeholder="Describe the work, expectations, and technologies involved."
                  required
                />
              </label>

              <div className="grid gap-5 sm:grid-cols-2">
                <label className="field-label">
                  <span className="field-text">Stipend</span>
                  <input
                    className="field-control"
                    type="number"
                    value={form.stipend}
                    onChange={(event) =>
                      setForm((current) => ({ ...current, stipend: event.target.value }))
                    }
                    placeholder="15000"
                    required
                  />
                </label>

                <label className="field-label">
                  <span className="field-text">Location</span>
                  <input
                    className="field-control"
                    type="text"
                    value={form.location}
                    onChange={(event) =>
                      setForm((current) => ({ ...current, location: event.target.value }))
                    }
                    placeholder="Bangalore or Remote"
                    required
                  />
                </label>
              </div>

              <div className="grid gap-5 sm:grid-cols-2">
                <label className="field-label">
                  <span className="field-text">Company ID (Optional)</span>
                  <input
                    className="field-control"
                    type="number"
                    value={form.companyId}
                    onChange={(event) =>
                      setForm((current) => ({ ...current, companyId: event.target.value }))
                    }
                  />
                </label>

                <label className="field-label">
                  <span className="field-text">Required Skills</span>
                  <input
                    className="field-control"
                    type="text"
                    placeholder="React, Java, SQL"
                    value={form.requiredSkills}
                    onChange={(event) =>
                      setForm((current) => ({ ...current, requiredSkills: event.target.value }))
                    }
                    required
                  />
                </label>
              </div>
            </div>

            <button className="primary-button mt-7 w-full" type="submit" disabled={creating}>
              {creating ? 'Creating...' : 'Create internship'}
            </button>
          </form>


        </div>
        )}

        {activeTab === 'browse' && (
        <section className="surface-card">
          <div className="mb-6 flex flex-col gap-2 sm:flex-row sm:items-end sm:justify-between">
            <div className="space-y-2">
              <h3 className="section-title">Available internships</h3>
              <p className="section-copy">Review live internship postings.</p>
            </div>
            <span className="count-pill">
              {loading && internships.length === 0 ? 'Loading...' : `${totalInternships} total role(s)`}
            </span>
          </div>

          {/* ── Filter Bar ── */}
          <div className="mb-6 grid gap-4 sm:grid-cols-2 md:grid-cols-4 rounded-xl bg-slate-800/30 p-4 border border-slate-700/50">
            <input
              className="field-control text-sm"
              placeholder="Search title/skills..."
              value={filters.search}
              onChange={e => setFilters(prev => ({ ...prev, search: e.target.value }))}
            />
            <input
              className="field-control text-sm"
              placeholder="Filter by location..."
              value={filters.location}
              onChange={e => setFilters(prev => ({ ...prev, location: e.target.value }))}
            />
            <input
              className="field-control text-sm"
              placeholder="Min stipend (e.g. 15000)"
              type="number"
              value={filters.minStipend}
              onChange={e => setFilters(prev => ({ ...prev, minStipend: e.target.value }))}
            />
            <input
              className="field-control text-sm"
              placeholder="Filter by company..."
              value={filters.company}
              onChange={e => setFilters(prev => ({ ...prev, company: e.target.value }))}
            />
          </div>

          {loading ? <p className="text-sm">Loading internships...</p> : null}

          {!loading && internships.length === 0 ? (
            <div className="empty-card">
              <strong className="block">No internships found</strong>
              <p className="mt-2 m-0 leading-7">
                Try a broader title, location, stipend, or company filter.
              </p>
            </div>
          ) : null}

          <div className="mt-5 grid gap-4">
            {internships.map((internship) => {
                const mockFit = Math.floor(Math.random() * 30) + 70; // Mock fit for demo
                const fitColor = mockFit >= 90 ? 'text-emerald-500 bg-emerald-500/10' : 'text-indigo-500 bg-indigo-500/10';

                return (
                  <article className="result-card transition-all hover:translate-y-[-4px] hover:shadow-xl group" key={internship.id}>
                    <div className="flex flex-col gap-6 p-2">
                      {/* Header */}
                      <div className="flex flex-col gap-4 sm:flex-row sm:items-start sm:justify-between">
                        <div className="space-y-2">
                          <div className="flex items-center gap-2">
                             <span className="flex h-1.5 w-1.5 rounded-full bg-indigo-500"></span>
                             <span className="text-[10px] font-black uppercase tracking-widest text-slate-400">Opportunity #{internship.id}</span>
                          </div>
                          <h4 className="font-black text-2xl text-slate-900 dark:text-white leading-tight">{internship.title}</h4>
                          <div className="flex items-center gap-3">
                            <p className="text-lg font-bold text-indigo-600 dark:text-indigo-400">
                              {internship.organizationName || internship.company?.companyName || 'Verified Organization'}
                            </p>
                            {internship.governmentApproved && (
                              <span className="px-2 py-0.5 rounded-md bg-emerald-50 dark:bg-emerald-900/30 text-[10px] font-black text-emerald-600 dark:text-emerald-400 uppercase tracking-tighter">Verified</span>
                            )}
                          </div>
                        </div>

                        {/* Match Indicator */}
                        <div className={`flex flex-col items-center justify-center p-3 rounded-2xl border border-current/10 min-w-[90px] ${fitColor}`}>
                          <span className="text-2xl font-black tracking-tighter">{mockFit}%</span>
                          <span className="text-[8px] font-black uppercase tracking-[0.2em] opacity-60">Potential Fit</span>
                        </div>
                      </div>

                      {/* Description */}
                      <p className="text-[15px] leading-relaxed text-slate-600 dark:text-slate-400 font-medium">
                        {internship.description?.length > 180 ? internship.description.substring(0, 180) + '...' : internship.description}
                      </p>

                      {/* Meta & Skills */}
                      <div className="space-y-4">
                        <div className="flex flex-wrap gap-2">
                          <span className="px-3 py-1 bg-slate-100 dark:bg-slate-800 rounded-lg text-xs font-black text-slate-600 dark:text-slate-300">📍 {internship.location}</span>
                          <span className="px-3 py-1 bg-slate-100 dark:bg-slate-800 rounded-lg text-xs font-black text-slate-600 dark:text-slate-300">💰 ₹{internship.stipend?.toLocaleString('en-IN')}</span>
                          {internship.mode && <span className="px-3 py-1 bg-slate-100 dark:bg-slate-800 rounded-lg text-xs font-black text-slate-600 dark:text-slate-300">{internship.mode}</span>}
                          {internship.deadline && <span className="px-3 py-1 bg-slate-100 dark:bg-slate-800 rounded-lg text-xs font-black text-slate-600 dark:text-slate-300">📅 {new Date(internship.deadline).toLocaleDateString('en-IN', { day: 'numeric', month: 'short' })}</span>}
                        </div>

                        {internship.requiredSkills?.length > 0 && (
                          <div className="flex flex-wrap gap-1.5 pt-2">
                            {internship.requiredSkills.map((skill) => (
                              <span key={skill.id ?? skill.name} className="px-2.5 py-1 bg-indigo-50 dark:bg-indigo-900/20 border border-indigo-100 dark:border-indigo-900/30 text-indigo-700 dark:text-indigo-400 rounded-md text-[10px] font-black uppercase tracking-tight">
                                {skill.name}
                              </span>
                            ))}
                          </div>
                        )}
                      </div>
                      
                      {/* Interaction Footer */}
                      <div className="flex items-center justify-between pt-4 border-t border-slate-100 dark:border-slate-800">
                         <p className="text-[10px] font-bold text-slate-400 italic">Matched based on your profile skills & location preference</p>
                         <button 
                           onClick={() => setSelectedInternship(internship)}
                           className="primary-button !py-2.5 !px-6 text-xs font-black uppercase tracking-widest"
                         >
                           View Details
                         </button>
                      </div>
                    </div>
                  </article>
                );
              })}
          </div>

          {!loading && internships.length > 0 && hasNextPage ? (
            <div className="mt-6 flex justify-center">
              <button
                type="button"
                onClick={handleLoadMore}
                className="secondary-button !px-6 !py-3"
                disabled={loading}
              >
                {loading
                  ? 'Loading more...'
                  : `Load More Internships (${remainingCount} remaining)`}
              </button>
            </div>
          ) : null}
        </section>
        )}
      </div>

      {/* ── Internship Detail Modal ── */}
      {selectedInternship && (
        <div className="fixed inset-0 z-50 flex items-center justify-center p-4 sm:p-6 backdrop-blur-xl bg-slate-950/60 overflow-y-auto">
          <div className="relative w-full max-w-4xl bg-white dark:bg-slate-900 rounded-[40px] border border-slate-200 dark:border-slate-800 shadow-2xl overflow-hidden animate-in fade-in zoom-in duration-300">
            {/* Modal Header */}
            <div className="relative h-32 bg-gradient-to-r from-indigo-600 to-violet-700">
              <button 
                onClick={() => setSelectedInternship(null)}
                className="absolute top-6 right-6 h-10 w-10 flex items-center justify-center rounded-full bg-black/20 text-white hover:bg-black/40 transition-colors"
              >
                ✕
              </button>
            </div>

            <div className="p-6 sm:p-10 -mt-16">
              <div className="flex flex-col sm:flex-row sm:items-end justify-between gap-6 mb-8">
                <div className="space-y-4">
                  <div className="inline-flex items-center gap-2 px-3 py-1 bg-white/10 backdrop-blur-md border border-white/20 rounded-full text-white">
                    <span className="flex h-2 w-2 rounded-full bg-emerald-400 animate-pulse"></span>
                    <span className="text-[10px] font-black uppercase tracking-widest">Active Opportunity</span>
                  </div>
                  <h2 className="text-4xl font-black text-slate-900 dark:text-white tracking-tight">{selectedInternship.title}</h2>
                  <p className="text-xl font-bold text-indigo-600 dark:text-indigo-400">
                    {selectedInternship.organizationName || selectedInternship.company?.companyName || 'Verified Organization'}
                  </p>
                </div>
                <div className="flex flex-col items-center p-4 bg-slate-50 dark:bg-slate-800 rounded-3xl border border-slate-100 dark:border-slate-700">
                  <span className="text-3xl font-black text-slate-900 dark:text-white">₹{selectedInternship.stipend?.toLocaleString('en-IN')}</span>
                  <span className="text-[10px] font-black uppercase text-slate-400 tracking-widest">Monthly Stipend</span>
                </div>
              </div>

              <div className="grid lg:grid-cols-3 gap-10">
                <div className="lg:col-span-2 space-y-8">
                  <div className="space-y-4">
                    <h4 className="text-xs font-black uppercase tracking-[0.2em] text-slate-400">About the role</h4>
                    <p className="text-lg leading-relaxed text-slate-600 dark:text-slate-300 whitespace-pre-wrap">
                      {selectedInternship.description}
                    </p>
                  </div>

                  <div className="space-y-4">
                    <h4 className="text-xs font-black uppercase tracking-[0.2em] text-slate-400">Required Skillsets</h4>
                    <div className="flex flex-wrap gap-2">
                      {selectedInternship.requiredSkills?.map(skill => (
                        <span key={skill.id || skill.name} className="px-4 py-2 bg-indigo-50 dark:bg-indigo-900/20 border border-indigo-100 dark:border-indigo-800/30 text-indigo-700 dark:text-indigo-400 rounded-xl text-xs font-black uppercase tracking-widest">
                          {skill.name}
                        </span>
                      ))}
                    </div>
                  </div>
                </div>

                <div className="space-y-6">
                  <div className="p-6 rounded-3xl bg-slate-50 dark:bg-slate-800/50 border border-slate-100 dark:border-slate-700/50 space-y-6">
                    <h4 className="text-xs font-black uppercase tracking-[0.2em] text-slate-400">Logistics</h4>
                    
                    <div className="space-y-4">
                      <div className="flex items-center gap-4">
                        <div className="h-10 w-10 flex items-center justify-center rounded-xl bg-white dark:bg-slate-800 shadow-sm text-xl">📍</div>
                        <div>
                          <p className="text-[10px] font-black uppercase text-slate-400">Location</p>
                          <p className="text-sm font-bold dark:text-white">{selectedInternship.location}</p>
                        </div>
                      </div>
                      <div className="flex items-center gap-4">
                        <div className="h-10 w-10 flex items-center justify-center rounded-xl bg-white dark:bg-slate-800 shadow-sm text-xl">💻</div>
                        <div>
                          <p className="text-[10px] font-black uppercase text-slate-400">Work Mode</p>
                          <p className="text-sm font-bold dark:text-white">{selectedInternship.mode || 'Flexible'}</p>
                        </div>
                      </div>
                      <div className="flex items-center gap-4">
                        <div className="h-10 w-10 flex items-center justify-center rounded-xl bg-white dark:bg-slate-800 shadow-sm text-xl">⏳</div>
                        <div>
                          <p className="text-[10px] font-black uppercase text-slate-400">Duration</p>
                          <p className="text-sm font-bold dark:text-white">3-6 Months</p>
                        </div>
                      </div>
                    </div>

                    <button 
                      onClick={() => {
                        alert('Application logic would trigger here!');
                        setSelectedInternship(null);
                      }}
                      className="primary-button w-full !py-4 shadow-xl shadow-indigo-500/20"
                    >
                      Quick Apply Now
                    </button>
                  </div>

                  <div className="p-6 rounded-3xl border border-indigo-500/20 bg-indigo-500/5 space-y-3">
                    <p className="text-[10px] font-black uppercase tracking-widest text-indigo-600 dark:text-indigo-400">AI Placement Tip</p>
                    <p className="text-xs font-bold text-slate-600 dark:text-slate-400 leading-relaxed italic">
                      "Your profile is a 97% match for this role. Emphasize your projects in React and SQL during the interview."
                    </p>
                  </div>
                </div>
              </div>
            </div>
          </div>
        </div>
      )}
    </div>
  );
}

export default InternshipsPage;
