import { useEffect, useState } from 'react';
import { useAuth } from '../auth.jsx';
import { getAdminStudentProfiles, getAdminInternships, createSampleInternships, seedTulipInternships } from '../api.js';
import FormMessage from '../components/FormMessage.jsx';

function AdminDashboardPage() {
  const { auth } = useAuth();
  const [studentProfiles, setStudentProfiles] = useState([]);
  const [internships, setInternships] = useState([]);
  const [loading, setLoading] = useState(false);
  const [creatingData, setCreatingData] = useState(false);
  const [seedingTulip, setSeedingTulip] = useState(false);
  const [tulipMessage, setTulipMessage] = useState('');
  const [error, setError] = useState('');
  const [activeTab, setActiveTab] = useState('profiles');
  const [selectedInternship, setSelectedInternship] = useState(null);

  useEffect(() => {
    if (auth.user.role !== 'ADMIN') {
      setError('Access denied. Admin role required.');
      return;
    }

    loadAdminData();
  }, [auth]);

  async function loadAdminData() {
    setLoading(true);
    setError('');

    try {
      const [profiles, internshipsList] = await Promise.all([
        getAdminStudentProfiles(auth.token),
        getAdminInternships(auth.token)
      ]);

      setStudentProfiles(profiles);
      setInternships(internshipsList);
    } catch (err) {
      setError(err.message);
    } finally {
      setLoading(false);
    }
  }

  async function handleSeedTulip() {
    setSeedingTulip(true);
    setTulipMessage('');
    try {
      const result = await seedTulipInternships(auth.token);
      setTulipMessage(result.message || 'Done.');
      await loadAdminData();
    } catch (err) {
      setTulipMessage('Failed: ' + err.message);
    } finally {
      setSeedingTulip(false);
    }
  }

  async function handleCreateSampleData() {
    setCreatingData(true);
    setError('');

    try {
      await createSampleInternships(auth.token);
      await loadAdminData();
      setError('');
    } catch (err) {
      setError('Failed to create sample data: ' + err.message);
    } finally {
      setCreatingData(false);
    }
  }

  if (auth.user.role !== 'ADMIN') {
    return (
      <div className="page-stack">
        <section className="page-hero">
          <div className="page-heading">
            <h2 className="page-title">Access Denied</h2>
            <p className="page-copy">You do not have permission to access the admin dashboard.</p>
          </div>
        </section>
      </div>
    );
  }

  return (
    <div className="page-stack">
      <section className="page-hero">
        <div className="page-heading">
          <p className="page-eyebrow">Administrator</p>
          <h2 className="page-title">Manage all system data</h2>
          <p className="page-copy">
            View and manage all student profiles, internships, and recommendations.
          </p>
        </div>
      </section>

      <FormMessage error={error} success="" />

      <div className="surface-card !p-0 overflow-hidden shadow-sm">
        <div className="flex gap-1 bg-slate-50 p-1 dark:bg-slate-900/50">
          <button
            onClick={() => setActiveTab('profiles')}
            className={`flex-1 px-6 py-3 text-sm font-bold rounded-2xl transition-all ${activeTab === 'profiles' ? 'bg-white text-indigo-600 shadow-sm dark:bg-slate-800 dark:text-indigo-400' : 'text-slate-400 hover:text-slate-600 dark:hover:text-slate-200'}`}
          >
            Student Profiles ({studentProfiles.length})
          </button>
          <button
            onClick={() => setActiveTab('internships')}
            className={`flex-1 px-6 py-3 text-sm font-bold rounded-2xl transition-all ${activeTab === 'internships' ? 'bg-white text-indigo-600 shadow-sm dark:bg-slate-800 dark:text-indigo-400' : 'text-slate-400 hover:text-slate-600 dark:hover:text-slate-200'}`}
          >
            Internships ({internships.length})
          </button>
          <button
            onClick={() => setActiveTab('heatmap')}
            className={`flex-1 px-6 py-3 text-sm font-bold rounded-2xl transition-all ${activeTab === 'heatmap' ? 'bg-white text-emerald-600 shadow-sm dark:bg-slate-800 dark:text-emerald-400' : 'text-slate-400 hover:text-slate-600 dark:hover:text-slate-200'}`}
          >
            Readiness Heatmap 🔥
          </button>
        </div>

        <div className="p-2 sm:p-6">
          {loading ? (
            <div className="py-12 text-center">
              <div className="inline-block h-8 w-8 animate-spin rounded-full border-4 border-indigo-500 border-t-transparent"></div>
              <p className="mt-4 text-sm font-medium text-slate-400">Loading system data...</p>
            </div>
          ) : activeTab === 'profiles' ? (
            <div className="overflow-x-auto rounded-2xl border border-slate-100 dark:border-slate-800">
               {/* Profiles Table Code ... */}
               <table className="w-full text-sm">
                <thead>
                  <tr className="bg-slate-50/50 dark:bg-slate-800/50">
                    <th className="px-6 py-4 text-left font-black text-slate-700 dark:text-slate-400 uppercase tracking-wider text-[11px]">ID</th>
                    <th className="px-6 py-4 text-left font-black text-slate-700 dark:text-slate-400 uppercase tracking-wider text-[11px]">Name</th>
                    <th className="px-6 py-4 text-left font-black text-slate-700 dark:text-slate-400 uppercase tracking-wider text-[11px]">Email</th>
                    <th className="px-6 py-4 text-left font-black text-slate-700 dark:text-slate-400 uppercase tracking-wider text-[11px]">University</th>
                    <th className="px-6 py-4 text-left font-black text-slate-700 dark:text-slate-400 uppercase tracking-wider text-[11px]">CGPA</th>
                    <th className="px-6 py-4 text-left font-black text-slate-700 dark:text-slate-400 uppercase tracking-wider text-[11px]">Skills</th>
                  </tr>
                </thead>
                <tbody className="divide-y divide-slate-100 dark:divide-slate-800">
                  {studentProfiles.map((profile) => (
                    <tr key={profile.id} className="hover:bg-indigo-50/30 transition-colors dark:hover:bg-indigo-900/10">
                      <td className="px-6 py-4 font-mono text-slate-500 dark:text-slate-400 font-black">#{profile.id}</td>
                      <td className="px-6 py-4 font-black text-slate-900 dark:text-slate-50">{profile.name || 'Anonymous'}</td>
                      <td className="px-6 py-4 text-slate-900 dark:text-slate-200 font-black">{profile.userEmail}</td>
                      <td className="px-6 py-4 text-slate-800 dark:text-slate-300 font-bold">{profile.universityName || 'N/A'}</td>
                      <td className="px-6 py-4">
                        <span className="inline-flex items-center rounded-lg bg-indigo-50 px-2.5 py-1 text-xs font-black text-indigo-800 dark:bg-indigo-900/40 dark:text-indigo-300">
                          {profile.cgpa}
                        </span>
                      </td>
                      <td className="px-6 py-4 max-w-xs">
                        <div className="flex flex-wrap gap-1">
                          {profile.skills?.slice(0, 2).map(s => (
                            <span key={s.id} className="px-2 py-0.5 bg-slate-200/50 dark:bg-slate-800 rounded text-[10px] font-black text-slate-700 dark:text-slate-400">{s.name}</span>
                          ))}
                          {profile.skills?.length > 2 && <span className="text-[10px] text-slate-500 font-black">+{profile.skills.length - 2}</span>}
                        </div>
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          ) : activeTab === 'internships' ? (
            <div className="overflow-x-auto rounded-2xl border border-slate-100 dark:border-slate-800">
              <table className="w-full text-sm">
                <thead>
                  <tr className="bg-slate-50/50 dark:bg-slate-800/50">
                    <th className="px-6 py-4 text-left font-black text-slate-700 dark:text-slate-400 uppercase tracking-wider text-[11px]">ID</th>
                    <th className="px-6 py-4 text-left font-black text-slate-700 dark:text-slate-400 uppercase tracking-wider text-[11px]">Title</th>
                    <th className="px-6 py-4 text-left font-black text-slate-700 dark:text-slate-400 uppercase tracking-wider text-[11px]">Company</th>
                    <th className="px-6 py-4 text-left font-black text-slate-700 dark:text-slate-400 uppercase tracking-wider text-[11px]">Location</th>
                    <th className="px-6 py-4 text-left font-black text-slate-700 dark:text-slate-400 uppercase tracking-wider text-[11px]">Deadline</th>
                    <th className="px-6 py-4 text-left font-black text-slate-700 dark:text-slate-400 uppercase tracking-wider text-[11px]">Status</th>
                    <th className="px-6 py-4 text-left font-black text-slate-700 dark:text-slate-400 uppercase tracking-wider text-[11px]">Action</th>
                  </tr>
                </thead>
                <tbody className="divide-y divide-slate-100 dark:divide-slate-800">
                  {internships.map((internship) => (
                    <tr key={internship.internshipId} className="hover:bg-indigo-50/30 transition-colors dark:hover:bg-indigo-900/10">
                      <td className="px-6 py-4 font-mono text-slate-500 dark:text-slate-400 font-black">#{internship.internshipId}</td>
                      <td className="px-6 py-4 font-black text-slate-900 dark:text-slate-50">{internship.title}</td>
                      <td className="px-6 py-4 text-slate-900 dark:text-slate-200 font-black">{internship.companyName || internship.organizationName}</td>
                      <td className="px-6 py-4 text-slate-800 dark:text-slate-300 font-bold">{internship.location}</td>
                      <td className="px-6 py-4 text-slate-800 dark:text-slate-300 font-bold">{internship.deadline || 'N/A'}</td>
                      <td className="px-6 py-4">
                        {internship.governmentApproved ? (
                          <span className="inline-flex items-center gap-1 rounded-lg bg-emerald-50 px-2.5 py-1 text-xs font-black text-emerald-800 dark:bg-emerald-900/40 dark:text-emerald-300">
                            <span className="h-2 w-2 rounded-full bg-emerald-500"></span> Verified
                          </span>
                        ) : (
                          <span className="inline-flex items-center gap-1 rounded-lg bg-slate-100 px-2.5 py-1 text-xs font-black text-slate-700 dark:bg-slate-800 dark:text-slate-400">
                            Pending
                          </span>
                        )}
                      </td>
                      <td className="px-6 py-4">
                        <button
                          type="button"
                          onClick={() => setSelectedInternship(internship)}
                          className="secondary-button !rounded-xl !px-4 !py-2 text-xs"
                        >
                          View Details
                        </button>
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          ) : (
            <div className="space-y-10 py-4">
               {/* HEATMAP CONTENT */}
                <div className="flex items-center gap-3">
                  <h3 className="section-title !text-emerald-600 dark:!text-emerald-400">Placement Readiness Heatmap</h3>
                  <span className="px-2 py-0.5 rounded bg-emerald-100 dark:bg-emerald-900/30 text-[9px] font-black text-emerald-700 dark:text-emerald-400 uppercase tracking-tighter border border-emerald-200/50">AI Simulation</span>
                </div>
                <p className="section-copy">Projected analysis comparing Market Demand vs Student Proficiency.</p>

               <div className="grid gap-6 md:grid-cols-2">
                 {/* Demand Bar Chart */}
                 <div className="p-6 rounded-[32px] bg-slate-50 dark:bg-slate-900 border border-slate-100 dark:border-slate-800">
                    <h4 className="text-xs font-black uppercase tracking-widest text-slate-400 mb-6">Market Demand (Top Skills)</h4>
                    <div className="space-y-6">
                       {[
                         { name: 'React.js', demand: 95, student: 65 },
                         { name: 'System Design', demand: 88, student: 40 },
                         { name: 'Docker/K8s', demand: 82, student: 25 },
                         { name: 'Java Spring', demand: 75, student: 85 },
                         { name: 'Python/AI', demand: 70, student: 55 }
                       ].map(skill => {
                          const gap = skill.demand - skill.student;
                          const gapColor = gap > 40 ? 'bg-rose-500' : gap > 20 ? 'bg-amber-500' : 'bg-emerald-500';
                          return (
                            <div key={skill.name} className="space-y-2">
                               <div className="flex justify-between items-end">
                                  <span className="text-sm font-black text-slate-800 dark:text-slate-200">{skill.name}</span>
                                  <span className={`text-[10px] font-black px-2 py-0.5 rounded text-white ${gapColor}`}>
                                    {gap > 0 ? `${gap}% Gap` : 'Proficient'}
                                  </span>
                                </div>
                                <div className="h-3 w-full bg-slate-200 dark:bg-slate-800 rounded-full overflow-hidden flex">
                                   <div style={{ width: `${skill.student}%` }} className="h-full bg-indigo-500 rounded-full z-10"></div>
                                   <div style={{ width: `${skill.demand - skill.student}%` }} className="h-full bg-slate-400/20"></div>
                                </div>
                                <div className="flex justify-between text-[8px] font-black text-slate-400 uppercase tracking-tighter">
                                   <span>Student Proficiency: {skill.student}%</span>
                                   <span>Market Demand: {skill.demand}%</span>
                                </div>
                            </div>
                          );
                       })}
                    </div>
                 </div>

                 {/* Geographical Heatmap Mock */}
                 <div className="p-6 rounded-[32px] bg-slate-50 dark:bg-slate-900 border border-slate-100 dark:border-slate-800">
                    <h4 className="text-xs font-black uppercase tracking-widest text-slate-400 mb-6">Regional Opportunity Density</h4>
                    <div className="grid grid-cols-2 gap-4">
                       {[
                         { city: 'Bangalore', density: 'High', color: 'bg-emerald-500', count: 1240 },
                         { city: 'Mumbai', density: 'Medium', color: 'bg-amber-500', count: 850 },
                         { city: 'Hyderabad', density: 'High', color: 'bg-emerald-500', count: 910 },
                         { city: 'Remote', density: 'Very High', color: 'bg-indigo-500', count: 1500 }
                       ].map(loc => (
                          <div key={loc.city} className="p-4 rounded-2xl bg-white dark:bg-slate-800 border border-slate-200/60 dark:border-slate-700/60 shadow-sm">
                             <div className={`h-1.5 w-8 rounded-full mb-3 ${loc.color}`}></div>
                             <p className="text-sm font-black text-slate-900 dark:text-white">{loc.city}</p>
                             <p className="text-[10px] font-bold text-slate-500">{loc.count} Active Roles</p>
                             <div className="mt-2 text-[8px] font-black uppercase tracking-widest text-emerald-600 dark:text-emerald-400">{loc.density} MATCH</div>
                          </div>
                       ))}
                    </div>
                    <div className="mt-8 p-4 rounded-2xl bg-emerald-500/5 border border-emerald-500/10">
                       <p className="text-xs font-bold text-slate-500 leading-relaxed italic">
                         "Data indicates a <span className="text-emerald-600 dark:text-emerald-400">strong demand</span> for System Design in Bangalore. Recommend organizing a workshop for students."
                       </p>
                    </div>
                 </div>
               </div>
            </div>
          )}
        </div>
      </div>

      <div className="flex flex-wrap gap-3 mt-6">
        <button
          onClick={loadAdminData}
          disabled={loading}
          className="primary-button !py-4 !px-8 text-xs font-black uppercase tracking-widest shadow-xl shadow-indigo-500/20"
        >
          {loading ? 'Fetching Analytics...' : '🔄 Refresh Data & Sync UI'}
        </button>
        <button
          onClick={handleSeedTulip}
          disabled={seedingTulip}
          className="secondary-button !py-4 !px-8 text-xs font-black uppercase tracking-widest"
        >
          {seedingTulip ? 'Seeding...' : 'Seed Full Verified Dataset'}
        </button>
        {tulipMessage && (
          <p className="w-full text-xs font-bold text-emerald-600 dark:text-emerald-400 mt-1">{tulipMessage}</p>
        )}
      </div>

      {selectedInternship && (
        <div className="fixed inset-0 z-50 flex items-center justify-center overflow-y-auto bg-slate-950/70 p-4 backdrop-blur-xl sm:p-6">
          <div className="relative w-full max-w-4xl overflow-hidden rounded-[36px] border border-slate-200 bg-white shadow-2xl dark:border-cyan-300/20 dark:bg-slate-950">
            <div className="relative bg-gradient-to-r from-cyan-500 via-indigo-500 to-fuchsia-500 p-6 sm:p-8">
              <button
                type="button"
                onClick={() => setSelectedInternship(null)}
                className="absolute right-5 top-5 flex h-10 w-10 items-center justify-center rounded-full bg-black/25 text-white transition hover:bg-black/40"
                aria-label="Close details"
              >
                x
              </button>
              <p className="text-[10px] font-black uppercase tracking-[0.22em] text-white/80">Admin Internship Detail</p>
              <h2 className="mt-3 pr-12 text-3xl font-black leading-tight text-white sm:text-4xl">{selectedInternship.title}</h2>
              <p className="mt-2 text-lg font-bold text-white/85">
                {selectedInternship.companyName || selectedInternship.organizationName || 'Verified Organization'}
              </p>
            </div>

            <div className="grid gap-8 p-6 sm:p-8 lg:grid-cols-[1fr_300px]">
              <div className="space-y-6">
                <div>
                  <h3 className="text-xs font-black uppercase tracking-[0.2em] text-slate-400">Description</h3>
                  <p className="mt-3 whitespace-pre-wrap text-base font-medium leading-8 text-slate-600 dark:text-slate-300">
                    {selectedInternship.description || 'No detailed description available.'}
                  </p>
                </div>

                {selectedInternship.requiredSkills?.length > 0 && (
                  <div>
                    <h3 className="text-xs font-black uppercase tracking-[0.2em] text-slate-400">Required Skills</h3>
                    <div className="mt-3 flex flex-wrap gap-2">
                      {selectedInternship.requiredSkills.map((skill, index) => (
                        <span key={skill.id || skill.name || index} className="chip">
                          {skill.name || skill}
                        </span>
                      ))}
                    </div>
                  </div>
                )}
              </div>

              <aside className="space-y-4">
                {[
                  ['ID', `#${selectedInternship.internshipId || selectedInternship.id}`],
                  ['Stipend', selectedInternship.stipend ? `₹${selectedInternship.stipend.toLocaleString('en-IN')}` : 'N/A'],
                  ['Location', selectedInternship.location || 'N/A'],
                  ['Mode', selectedInternship.mode || 'Flexible'],
                  ['Deadline', selectedInternship.deadline || 'Open'],
                  ['Status', selectedInternship.governmentApproved ? 'Verified' : 'Pending']
                ].map(([label, value]) => (
                  <div key={label} className="rounded-2xl border border-slate-200 bg-slate-50 p-4 dark:border-cyan-300/15 dark:bg-slate-900/70">
                    <p className="text-[10px] font-black uppercase tracking-[0.18em] text-slate-400">{label}</p>
                    <p className="mt-1 text-base font-black text-slate-900 dark:text-white">{value}</p>
                  </div>
                ))}
              </aside>
            </div>
          </div>
        </div>
      )}
    </div>
  );
}

export default AdminDashboardPage;
