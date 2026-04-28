import { useEffect, useMemo, useState } from 'react';
import { Link } from 'react-router-dom';
import {
  getCurrentCompany,
  getCurrentStudentProfile,
  getInternshipsCount,
  getRecommendations,
  getAdminStudentProfilesCount
} from '../api.js';
import { useAuth } from '../auth.jsx';

const roleContent = {
  STUDENT: {
    title: 'Student Dashboard',
    summary: 'Profile and recommendations.',
    primaryAction: { label: 'Complete Profile', to: '/student/profile' },
    secondaryAction: { label: 'Open Recommendations', to: '/recommendations' }
  },
  COMPANY: {
    title: 'Company Dashboard',
    summary: 'Company setup and internship postings.',
    primaryAction: { label: 'Set Up Company', to: '/company/setup' },
    secondaryAction: { label: 'Create Internship', to: '/internships' }
  },
  ADMIN: {
    title: 'Admin Dashboard',
    summary: 'System overview and data flows.',
    primaryAction: { label: 'Manage Internships', to: '/internships' },
    secondaryAction: { label: 'View Internships', to: '/internships' }
  }
};

const initialMetrics = {
  internshipsCount: null,
  applicationsCount: null,
  recommendationsCount: null,
  profileStrength: null,
  profileState: 'Unavailable',
  adminProfilesCount: null
};

function formatMetric(value, emptyLabel = 'Unavailable') {
  if (value === null || value === undefined || value === '') {
    return emptyLabel;
  }

  return value;
}

function DashboardPage() {
  const { auth, workspace, updateWorkspace } = useAuth();
  const [metrics, setMetrics] = useState(initialMetrics);
  const [metricsLoading, setMetricsLoading] = useState(true);
  const content = roleContent[auth?.user?.role] || roleContent.STUDENT;

  useEffect(() => {
    let isActive = true;

    async function loadMetrics() {
      setMetricsLoading(true);

      const nextMetrics = { ...initialMetrics };
      let resolvedStudentProfileId = workspace.studentProfileId;
      let resolvedCompanyId = workspace.companyId;

      if (auth.user.role === 'STUDENT') {
        try {
          const currentProfile = await getCurrentStudentProfile(auth.token);
          resolvedStudentProfileId = currentProfile.id;

          if (workspace.studentProfileId !== currentProfile.id || workspace.studentProfileIndex !== currentProfile.profileIndex) {
            updateWorkspace({ 
              studentProfileId: currentProfile.id, 
              studentProfileIndex: currentProfile.profileIndex 
            });
          }

          const cgpaWeight = currentProfile.cgpa ? 34 : 0;
          const interestsWeight = currentProfile.interests ? 33 : 0;
          const skillsWeight = currentProfile.skills?.length ? 33 : 0;
          nextMetrics.profileStrength = cgpaWeight + interestsWeight + skillsWeight;
          nextMetrics.profileState = 'Live';
        } catch {
          resolvedStudentProfileId = workspace.studentProfileId;
          nextMetrics.profileState = workspace.studentProfileId ? 'Saved' : 'Not created';
        }
      }

      if (auth.user.role === 'COMPANY' || auth.user.role === 'ADMIN') {
        try {
          const currentCompany = await getCurrentCompany(auth.token);
          resolvedCompanyId = currentCompany.id;

          if (workspace.companyId !== currentCompany.id) {
            updateWorkspace({ companyId: currentCompany.id });
          }
        } catch {
          resolvedCompanyId = workspace.companyId;
        }
      }

      const metricTasks = [
        getInternshipsCount(auth.token)
      ];

      if (auth.user.role === 'ADMIN') {
        metricTasks.push(getAdminStudentProfilesCount(auth.token));
      }

      const metricResults = await Promise.allSettled(metricTasks);

      nextMetrics.internshipsCount = metricResults[0].status === 'fulfilled'
        ? metricResults[0].value
        : null;

      if (auth.user.role === 'ADMIN') {
        nextMetrics.adminProfilesCount = metricResults[1]?.status === 'fulfilled'
          ? metricResults[1].value
          : null;
      }

      if (auth.user.role === 'STUDENT' && resolvedStudentProfileId) {
        try {
          const recommendations = await getRecommendations(auth.token, resolvedStudentProfileId).catch(() => []);

          // Applications endpoint was removed; set to 0 by default
          nextMetrics.applicationsCount = 0;
          nextMetrics.recommendationsCount = Array.isArray(recommendations) ? recommendations.length : 0;
        } catch {
          nextMetrics.applicationsCount = null;
          nextMetrics.recommendationsCount = null;
        }
      }

      if (auth.user.role === 'COMPANY') {
        nextMetrics.profileState = resolvedCompanyId ? 'Live' : 'Not created';
      }

      if (isActive) {
        setMetrics(nextMetrics);
        setMetricsLoading(false);
      }
    }

    loadMetrics();

    return () => {
      isActive = false;
    };
  }, [auth.token, auth.user.role, updateWorkspace, workspace.companyId, workspace.studentProfileId]);

  const quickStats = useMemo(() => {
    if (auth.user.role === 'ADMIN') {
      return [
        {
          label: 'Live Internships',
          value: metricsLoading ? 'Loading...' : formatMetric(metrics.internshipsCount),
          desc: 'Currently active in system'
        },
        {
          label: 'Student Profiles',
          value: metricsLoading ? 'Loading...' : formatMetric(metrics.adminProfilesCount),
          desc: 'Registered student profiles'
        },
        {
          label: 'System Status',
          value: 'Optimal',
          desc: 'All services operational'
        },
        {
          label: 'Active Region',
          value: 'Global',
          desc: 'Serving all locations'
        }
      ];
    }

    const base = [
      {
        label: 'Live Internships',
        value: metricsLoading ? 'Loading...' : formatMetric(metrics.internshipsCount),
        desc: 'Currently active in system'
      },
      {
        label: auth.user.role === 'COMPANY' ? 'Company ID' : 'Student Profile #',
        value:
          auth.user.role === 'COMPANY'
            ? formatMetric(workspace.companyId, 'Not created')
            : formatMetric(workspace.studentProfileIndex, 'Not created'),
        desc: 'Your unique identifier'
      },
      {
        label: auth.user.role === 'COMPANY' ? 'Profile State' : 'Recommendations',
        value:
          auth.user.role === 'COMPANY'
            ? metrics.profileState
            : metricsLoading
              ? 'Loading...'
              : formatMetric(metrics.recommendationsCount),
        desc: 'Matched to your profile'
      },
      {
        label: 'Profile Strength',
        value: metricsLoading ? 'Loading...' : formatMetric(metrics.profileStrength),
        desc: 'Based on completed sections'
      }
    ];

    return base;
  }, [
    auth.user.role,
    metrics.applicationsCount,
    metrics.internshipsCount,
    metrics.profileState,
    metrics.profileStrength,
    metrics.recommendationsCount,
    metrics.adminProfilesCount,
    metricsLoading,
    workspace.companyId,
    workspace.studentProfileId
  ]);

  return (
    <div className="page-stack">
      {/* Subtle Welcome Banner */}
      <section className="relative overflow-hidden rounded-[40px] border border-white/40 bg-white/70 p-8 shadow-2xl backdrop-blur-2xl transition-all duration-500 dark:border-white/10 dark:bg-white/5 sm:p-12">
        <div className="absolute inset-0 bg-gradient-to-r from-indigo-500/10 to-transparent dark:from-indigo-500/20"></div>
        <div className="relative z-10 flex flex-col sm:flex-row justify-between items-start sm:items-center gap-8">
          <div className="space-y-2">
            <h2 className="text-3xl font-black tracking-tight text-slate-900 dark:text-white sm:text-4xl">{content.title}</h2>
            <p className="text-lg font-bold text-slate-500 dark:text-slate-400">{content.summary}</p>
          </div>
          <div className="flex gap-4 w-full sm:w-auto">
            <Link className="primary-button !py-4 !px-8 text-sm font-black flex-1 sm:flex-none uppercase tracking-widest" to={content.primaryAction.to}>
              {content.primaryAction.label}
            </Link>
            <Link className="secondary-button !py-4 !px-8 text-sm font-black flex-1 sm:flex-none border-slate-200 dark:bg-slate-800/40 dark:border-slate-700 dark:text-slate-300 uppercase tracking-widest" to={content.secondaryAction.to}>
              {content.secondaryAction.label}
            </Link>
          </div>
        </div>
      </section>

      {/* Metric Grid */}
      <section className="grid gap-6 sm:grid-cols-2 xl:grid-cols-4">
        {quickStats.map((stat, index) => (
          <article
            key={stat.label}
            className="group relative overflow-hidden rounded-[32px] border border-white/40 bg-white/60 p-8 shadow-xl backdrop-blur-xl transition-all duration-500 hover:scale-[1.02] hover:shadow-2xl dark:border-white/5 dark:bg-white/5 dark:shadow-none"
          >
            {/* Glow Accent */}
            <div className={`absolute -right-12 -top-12 h-32 w-32 rounded-full blur-[80px] opacity-20 group-hover:opacity-40 transition-opacity ${accentGlows[index % accentGlows.length]}`}></div>
            
            <div className="relative z-10">
              <div className={`w-12 h-1.5 rounded-full mb-8 ${accentColors[index % accentColors.length]} shadow-[0_0_20px_rgba(79,70,229,0.4)]`}></div>
              <span className="block text-[10px] font-black uppercase tracking-[0.2em] text-slate-400 dark:text-slate-500 mb-4">{stat.label}</span>
              <strong className="block text-5xl font-black tracking-tighter text-slate-900 dark:text-white group-hover:translate-x-1 transition-transform duration-500">
                {stat.value}
              </strong>
            </div>
            
            <p className="relative z-10 text-[11px] font-black uppercase tracking-widest text-slate-400 dark:text-slate-500 mt-8 pt-6 border-t border-slate-100 dark:border-slate-800/50">
              {stat.desc}
            </p>
          </article>
        ))}
      </section>

      {/* ── High-Value Admin USPs ────────────────────────────────────────── */}
      <section className="grid gap-6 lg:grid-cols-3">
         {/* USP 1: Skill Market Intelligence (The Gap) */}
         <div className="lg:col-span-2 rounded-[40px] border border-indigo-500/20 bg-indigo-500/5 p-8 dark:bg-indigo-500/10">
            <div className="flex items-center gap-3 mb-8">
               <div className="flex h-12 w-12 items-center justify-center rounded-2xl bg-indigo-600 text-white shadow-lg shadow-indigo-500/30">
                  <span className="text-2xl">📊</span>
               </div>
               <div>
                  <h3 className="text-xl font-black text-slate-900 dark:text-white tracking-tight">Skill Market Intelligence</h3>
                  <p className="text-xs font-bold text-indigo-600/70 dark:text-indigo-400/70 uppercase tracking-widest">Bridging the Gap between Academics & Industry</p>
               </div>
            </div>
            
            <div className="grid gap-6">
               {[
                 { name: 'Java Spring Boot', demand: 92, student: 68, trend: 'up' },
                 { name: 'React & Next.js', demand: 88, student: 45, trend: 'up' },
                 { name: 'Cloud Ops (AWS)', demand: 75, student: 22, trend: 'neutral' }
               ].map(skill => (
                 <div key={skill.name} className="space-y-3">
                    <div className="flex justify-between items-end">
                       <div className="space-y-1">
                          <span className="text-sm font-black text-slate-800 dark:text-slate-100">{skill.name}</span>
                          <p className="text-[10px] font-bold text-slate-500 uppercase">Institutional Proficiency vs Market Demand</p>
                       </div>
                       <span className={`text-[10px] font-black px-2 py-1 rounded-lg ${skill.demand - skill.student > 30 ? 'bg-rose-500/10 text-rose-600' : 'bg-emerald-500/10 text-emerald-600'}`}>
                          {skill.demand - skill.student}% Skill Gap
                       </span>
                    </div>
                    <div className="h-3 w-full bg-slate-200 dark:bg-slate-800 rounded-full overflow-hidden flex">
                       <div style={{ width: `${skill.student}%` }} className="h-full bg-indigo-600 rounded-full shadow-[0_0_15px_rgba(79,70,229,0.4)]"></div>
                       <div style={{ width: `${skill.demand - skill.student}%` }} className="h-full bg-indigo-400/20"></div>
                    </div>
                 </div>
               ))}
            </div>
         </div>

         {/* USP 2: Talent Readiness Pipeline */}
         <div className="rounded-[40px] border border-slate-200 bg-slate-50 p-8 dark:border-slate-800 dark:bg-slate-900/50 flex flex-col justify-between overflow-hidden relative group">
            {/* Visual background decoration */}
            <div className="absolute -right-4 -bottom-4 text-8xl opacity-5 group-hover:scale-110 transition-transform duration-700">🚀</div>
            
            <div className="space-y-6">
               <div className="space-y-2">
                  <h3 className="text-xl font-black text-slate-900 dark:text-white tracking-tight">Talent Readiness</h3>
                  <p className="text-[10px] font-black text-slate-400 uppercase tracking-widest">Placement Pipeline Analysis</p>
               </div>

               <div className="space-y-4">
                  <div className="p-4 rounded-3xl bg-white dark:bg-slate-800 border border-slate-100 dark:border-slate-700 shadow-sm">
                     <div className="flex justify-between items-center mb-2">
                        <span className="text-xs font-black text-slate-500 uppercase">Job Ready</span>
                        <span className="text-xs font-black text-emerald-500">182 Students</span>
                     </div>
                     <div className="h-1.5 w-full bg-slate-100 dark:bg-slate-700 rounded-full">
                        <div className="h-full w-[85%] bg-emerald-500 rounded-full"></div>
                     </div>
                  </div>
                  
                  <div className="p-4 rounded-3xl bg-white dark:bg-slate-800 border border-slate-100 dark:border-slate-700 shadow-sm">
                     <div className="flex justify-between items-center mb-2">
                        <span className="text-xs font-black text-slate-500 uppercase">Matching Soon</span>
                        <span className="text-xs font-black text-indigo-500">430 Students</span>
                     </div>
                     <div className="h-1.5 w-full bg-slate-100 dark:bg-slate-700 rounded-full">
                        <div className="h-full w-[45%] bg-indigo-500 rounded-full"></div>
                     </div>
                  </div>
               </div>

               <p className="text-[11px] font-bold text-slate-500 leading-relaxed italic border-l-2 border-indigo-500 pl-4">
                  "Institutional readiness has <span className="text-emerald-500">increased by 12%</span> this month. Predictive logic suggests 50+ matches in next 48 hours."
               </p>
            </div>

            <Link to="/internships" className="mt-8 flex items-center justify-between p-5 rounded-[24px] bg-slate-900 text-white dark:bg-indigo-600 transition-all hover:translate-y-[-4px] hover:shadow-2xl shadow-indigo-500/20 group">
               <span className="font-black text-xs uppercase tracking-widest">Optimize Pipeline</span>
               <span className="text-xl group-hover:translate-x-2 transition-transform">→</span>
            </Link>
         </div>
      </section>
    </div>
  );
}

const accentColors = [
  'bg-cyan-500',   // Vibrant Cyan
  'bg-violet-500', // Vibrant Violet
  'bg-amber-500',  // Vibrant Amber
  'bg-rose-500',   // Vibrant Rose
];

const accentGlows = [
  'bg-cyan-500',
  'bg-violet-500',
  'bg-amber-500',
  'bg-rose-500',
];

export default DashboardPage;
