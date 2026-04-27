import { useEffect, useState } from "react";
import { useNavigate } from "react-router-dom";
import { useAuth } from "../auth.jsx";
import { createStudentProfile, updateStudentProfile, deleteStudentProfile, getStudentProfileByIndex, getMyProfiles, API_BASE_URL } from "../api.js";
import FormMessage from "../components/FormMessage.jsx";

const initialForm = {
  cgpa: "", interests: "", name: "", universityName: "", resume: null, skills: ""
};

function parseReadinessBreakdown(value) {
  if (!value) return [];
  return value.split("|").map((item) => {
    const [label, score] = item.split(":");
    return { label, score: Number(score) || 0 };
  }).filter((item) => item.label);
}

function StudentProfilePage() {
  const { auth, workspace, updateWorkspace } = useAuth();
  const navigate = useNavigate();
  const [form, setForm] = useState(initialForm);
  const [profile, setProfile] = useState(null);
  const [lookupId, setLookupId] = useState(workspace.studentProfileIndex || "");
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState("");
  const [success, setSuccess] = useState("");
  const [myProfiles, setMyProfiles] = useState([]);
  const [isEditing, setIsEditing] = useState(false);

  useEffect(() => {
    if (!auth.token) return;
    getMyProfiles(auth.token).then((profiles) => {
      setMyProfiles(profiles);
      if (profiles.length > 0 && !lookupId && !workspace.studentProfileId) {
        setLookupId(profiles[0].profileIndex);
      }
    }).catch(() => {});
  }, [auth.token]);

  async function handleCreateOrUpdate(event) {
    event.preventDefault();
    setLoading(true); setError(""); setSuccess("");
    try {
      const payload = {
        cgpa: Number(form.cgpa), interests: form.interests, name: form.name,
        universityName: form.universityName, userEmail: auth.user.email,
        skillNames: form.skills.split(",").map((v) => v.trim()).filter(Boolean),
        resume: form.resume,
      };

      let response;
      if (isEditing && profile) {
        response = await updateStudentProfile(auth.token, profile.id, payload);
        setSuccess("Profile #" + response.profileIndex + " updated!");
        setIsEditing(false);
      } else {
        response = await createStudentProfile(auth.token, payload);
        setSuccess("Profile #" + response.profileIndex + " created! Go to the AI Chatbot to find matching internships.");
      }

      setProfile(response);
      setLookupId(response.profileIndex);
      updateWorkspace({ studentProfileId: response.id, studentProfileIndex: response.profileIndex });
      setForm(initialForm);
      getMyProfiles(auth.token).then(setMyProfiles).catch(() => {});
    } catch (err) {
      setError(err.status === 403 ? "Access denied. Please log out and sign in again." : err.message);
    } finally { setLoading(false); }
  }

  function startEditing() {
    if (!profile) return;
    setIsEditing(true);
    setForm({
      cgpa: profile.cgpa || "",
      interests: profile.interests || "",
      name: profile.name || "",
      universityName: profile.universityName || "",
      resume: null, // Don't prefill file input
      skills: profile.skills ? profile.skills.map((s) => s.name).join(", ") : ""
    });
    setSuccess("");
    setError("");
    window.scrollTo({ top: 0, behavior: "smooth" });
  }

  async function handleDelete() {
    if (!profile || !window.confirm("Are you sure you want to delete this profile? This cannot be undone.")) return;
    setLoading(true); setError(""); setSuccess("");
    try {
      await deleteStudentProfile(auth.token, profile.id);
      setSuccess("Profile deleted successfully.");
      setProfile(null);
      setLookupId("");
      setForm(initialForm);
      setIsEditing(false);
      if (workspace.studentProfileId === profile.id) {
        updateWorkspace({ studentProfileId: null, studentProfileIndex: null });
      }
      getMyProfiles(auth.token).then(setMyProfiles).catch(() => {});
    } catch (err) {
      setError(err.message);
    } finally {
      setLoading(false);
    }
  }

  async function handleLookup(event) {
    event.preventDefault();
    if (!lookupId) { setError("Enter a profile number first (e.g. 1)."); return; }
    setLoading(true); setError(""); setSuccess("");
    try {
      const response = await getStudentProfileByIndex(auth.token, lookupId);
      setProfile(response);
      setLookupId(response.profileIndex);
      updateWorkspace({ studentProfileId: response.id, studentProfileIndex: response.profileIndex });
      setSuccess("Profile #" + response.profileIndex + " loaded! Head to the AI Chatbot to find matching internships.");
    } catch (err) { setError(err.message); }
    finally { setLoading(false); }
  }

  return (
    <div className="page-stack">
      <section className="page-hero">
        <div className="page-heading">
          <p className="page-eyebrow">Student Profile</p>
          <h2 className="page-title">Build your profile - discover 1000+ internships.</h2>
          <p className="page-copy">
            Create your profile, fetch it, then ask the AI chatbot to find internships matched
            to your skills, location, stipend range, and interests.
          </p>
        </div>
      </section>

      <div className="page-grid">
        <form className="surface-card" onSubmit={handleCreateOrUpdate}>
          <div className="section-heading flex justify-between items-start">
            <div>
              <h3 className="section-title">{isEditing ? "Update profile" : "Create profile"}</h3>
              <p className="section-copy">{isEditing ? "Modify your details below." : "Fill in your details. Then use the AI chatbot to discover matching internships."}</p>
            </div>
            {isEditing && (
              <button type="button" className="text-sm text-slate-400 hover:text-white" onClick={() => { setIsEditing(false); setForm(initialForm); }}>
                Cancel Edit
              </button>
            )}
          </div>
          <FormMessage error={error} success={success} />
          <div className="form-grid">
            <div className="grid gap-5 sm:grid-cols-2">
              <label className="field-label">
                <span className="field-text">Name</span>
                <input className="field-control" type="text" value={form.name} onChange={(e) => setForm((c) => ({ ...c, name: e.target.value }))} placeholder="Priya Sharma" required />
              </label>
              <label className="field-label">
                <span className="field-text">University</span>
                <input className="field-control" type="text" value={form.universityName} onChange={(e) => setForm((c) => ({ ...c, universityName: e.target.value }))} placeholder="IIT Bombay" required />
              </label>
            </div>
            <div className="grid gap-5 sm:grid-cols-2">
              <label className="field-label">
                <span className="field-text">CGPA</span>
                <input className="field-control" type="number" step="0.01" value={form.cgpa} onChange={(e) => setForm((c) => ({ ...c, cgpa: e.target.value }))} placeholder="8.50" required />
              </label>
              <label className="field-label">
                <span className="field-text">Resume (PDF/DOC)</span>
                <input className="field-control" type="file" accept=".pdf,.doc,.docx" onChange={(e) => setForm((c) => ({ ...c, resume: e.target.files[0] }))} required={!isEditing} />
              </label>
            </div>
            <label className="field-label">
              <span className="field-text">Interests</span>
              <input className="field-control" type="text" value={form.interests} onChange={(e) => setForm((c) => ({ ...c, interests: e.target.value }))} placeholder="Product Management, AI tools, Bangalore roles" required />
            </label>
            <label className="field-label">
              <span className="field-text">Skills (comma-separated)</span>
              <input className="field-control" type="text" value={form.skills} onChange={(e) => setForm((c) => ({ ...c, skills: e.target.value }))} placeholder="Java, Spring Boot, MySQL, Product Thinking" required />
            </label>
            <div className="rounded-2xl border border-slate-200 bg-slate-50 p-4 dark:border-slate-700 dark:bg-slate-900/40">
              <span className="field-text">Automatic readiness assessment</span>
              <p className="m-0 mt-1 text-sm leading-6 text-slate-500 dark:text-slate-400">
                The system calculates coding, communication, analytics, project development/scaling, testing, management skills, CGPA, and the overall readiness score after you save the profile.
              </p>
            </div>
          </div>
          <button className="primary-button mt-7 w-full" type="submit" disabled={loading}>
            {loading ? "Saving..." : isEditing ? "Update profile" : "Create profile"}
          </button>
        </form>

        <section className="surface-card">
          <div className="section-heading">
            <h3 className="section-title">My Profiles ({myProfiles.length})</h3>
            <p className="section-copy">
              You have created {myProfiles.length} profile(s). Fetch by number (1, 2, 3...) then ask the AI chatbot to find matching internships.
            </p>
          </div>
          <form className="grid gap-4 sm:grid-cols-[1fr_auto]" onSubmit={handleLookup}>
            <label className="field-label">
              <span className="field-text">Profile Number</span>
              <input className="field-control" type="number" value={lookupId} onChange={(e) => setLookupId(e.target.value)} placeholder="1" required />
            </label>
            <button type="submit" className="secondary-button self-end" disabled={loading}>
              {loading ? "Loading..." : "Fetch profile"}
            </button>
          </form>

          {profile ? (
            <div className="result-card mt-6 grid gap-4">
              <div className="flex flex-wrap items-center justify-between gap-2">
                <strong className="text-lg">Profile #{profile.profileIndex}</strong>
                <span className="count-pill">CGPA: {profile.cgpa}</span>
              </div>
              <div className="grid gap-2">
                <span className="chip">Name: {profile.name}</span>
                <span className="chip">University: {profile.universityName}</span>
                <span className="chip">Interests: {profile.interests}</span>
                {profile.resumeFilePath && (
                  <span className="chip">Resume: <a href={API_BASE_URL + "/api/student/resume/" + profile.id} target="_blank" rel="noopener noreferrer">Download</a></span>
                )}
              </div>
              <div className="grid gap-2">
                <span className="block text-xs font-semibold uppercase tracking-[0.18em]">Skills</span>
                <p className="m-0 text-sm leading-7">{profile.skills?.map((s) => s.name).join(", ") || "None"}</p>
              </div>
              <div className="grid gap-3 rounded-2xl border border-indigo-500/20 bg-indigo-500/10 p-4">
                <div className="flex flex-wrap items-center justify-between gap-2">
                  <span className="text-xs font-semibold uppercase tracking-[0.18em] text-indigo-600 dark:text-indigo-300">PM readiness</span>
                  <span className="count-pill">{profile.pmReadinessScore ?? 0}%</span>
                </div>
                <p className="m-0 text-sm leading-6">{profile.pmReadinessSummary || "Complete the assessment to calculate readiness."}</p>
                {parseReadinessBreakdown(profile.pmReadinessBreakdown).length > 0 && (
                  <div className="grid gap-3 sm:grid-cols-2">
                    {parseReadinessBreakdown(profile.pmReadinessBreakdown).map((item) => (
                      <div key={item.label} className="rounded-xl border border-indigo-500/20 bg-white/60 p-3 dark:bg-slate-950/30">
                        <div className="flex items-center justify-between gap-3">
                          <span className="text-xs font-bold text-slate-600 dark:text-slate-300">{item.label}</span>
                          <span className="text-sm font-black text-indigo-600 dark:text-indigo-300">{item.score}%</span>
                        </div>
                        <div className="mt-2 h-2 overflow-hidden rounded-full bg-slate-200 dark:bg-slate-800">
                          <div className="h-full rounded-full bg-indigo-500" style={{ width: `${Math.min(100, Math.max(0, item.score))}%` }} />
                        </div>
                      </div>
                    ))}
                  </div>
                )}
                {profile.extractedResumeSkills && (
                  <p className="m-0 text-sm leading-6">
                    <strong>Normalized profile/resume skills:</strong> {profile.extractedResumeSkills}
                  </p>
                )}
              </div>
              <div style={{ marginTop: 8, padding: "16px 20px", borderRadius: 16, background: "linear-gradient(135deg, rgba(249,115,22,0.15), rgba(16,185,129,0.1))", border: "1px solid rgba(249,115,22,0.3)" }}>
                <p style={{ margin: "0 0 12px", fontSize: 14, fontWeight: 600 }}>Profile loaded! Ask the AI chatbot to find matching internships.</p>
                <button type="button" className="primary-button w-full mb-3" onClick={() => navigate("/recommendations", { state: { autoMatch: true } })}>
                  Open AI Chatbot and Find Internships
                </button>
                <div className="grid grid-cols-2 gap-3">
                  <button type="button" className="secondary-button" onClick={startEditing} disabled={loading}>
                    Edit Profile
                  </button>
                  <button type="button" className="secondary-button !border-red-500/30 !text-red-400 hover:!bg-red-500/10" onClick={handleDelete} disabled={loading}>
                    Delete Profile
                  </button>
                </div>
              </div>
            </div>
          ) : (
            <div className="empty-card mt-6">
              <strong className="block">No profile loaded yet</strong>
              <p className="mt-2 m-0 leading-7">Create or fetch your profile to get started.</p>
            </div>
          )}
        </section>
      </div>
    </div>
  );
}

export default StudentProfilePage;
