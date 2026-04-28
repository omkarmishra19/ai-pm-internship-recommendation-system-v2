const API_BASE_URL = import.meta.env.VITE_API_BASE_URL || '';
const TOKEN_KEY = 'internship_app_token';
const USER_KEY = 'internship_app_user';
const WORKSPACE_KEY = 'internship_app_workspace';
const AUTH_VERSION_KEY = 'internship_app_auth_version';
const AUTH_VERSION = '3';
const AUTH_EXPIRED_EVENT = 'internship-auth-expired';

export function getStoredAuth() {
  const authVersion = localStorage.getItem(AUTH_VERSION_KEY);
  const token = localStorage.getItem(TOKEN_KEY);
  const rawUser = localStorage.getItem(USER_KEY);

  if (authVersion !== AUTH_VERSION || !token || !rawUser) {
    clearStoredAuth();
    return null;
  }

  try {
    const user = JSON.parse(rawUser);

    if (!user || typeof user !== 'object' || !user.email || !user.role || !user.username || !user.name) {
      clearStoredAuth();
      return null;
    }

    return {
      token,
      user
    };
  } catch {
    clearStoredAuth();
    return null;
  }
}

export function getProfileData() {
  return {
    studentProfileId: '',
    companyId: ''
  };
}

export function getStoredWorkspace() {
  const rawValue = localStorage.getItem(WORKSPACE_KEY);

  if (!rawValue) {
    return getProfileData();
  }

  try {
    return {
      ...getProfileData(),
      ...JSON.parse(rawValue)
    };
  } catch {
    localStorage.removeItem(WORKSPACE_KEY);
    return getProfileData();
  }
}

export function mergeWorkspaceData(patch) {
  const nextValue = {
    ...getStoredWorkspace(),
    ...patch
  };

  localStorage.setItem(WORKSPACE_KEY, JSON.stringify(nextValue));
  return nextValue;
}

export function storeAuth(authResponse) {
  const user = {
    name: authResponse.name,
    username: authResponse.username,
    email: authResponse.email,
    role: authResponse.role
  };

  localStorage.setItem(AUTH_VERSION_KEY, AUTH_VERSION);
  localStorage.setItem(TOKEN_KEY, authResponse.token);
  localStorage.setItem(USER_KEY, JSON.stringify(user));

  return { token: authResponse.token, user };
}

export function clearStoredAuth() {
  localStorage.removeItem(AUTH_VERSION_KEY);
  localStorage.removeItem(TOKEN_KEY);
  localStorage.removeItem(USER_KEY);
  localStorage.removeItem(WORKSPACE_KEY);
}

export function notifyAuthExpired() {
  window.dispatchEvent(new CustomEvent(AUTH_EXPIRED_EVENT));
}

export function onAuthExpired(callback) {
  window.addEventListener(AUTH_EXPIRED_EVENT, callback);
  return () => window.removeEventListener(AUTH_EXPIRED_EVENT, callback);
}

async function request(path, options = {}) {
  const { headers: optionHeaders = {}, body, ...restOptions } = options;

  const headers = {
    ...optionHeaders
  };

  if (!(body instanceof FormData)) {
    headers['Content-Type'] = 'application/json';
  }

  const response = await fetch(`${API_BASE_URL}${path}`, {
    ...restOptions,
    headers,
    body
  });

  const text = await response.text();
  const data = text ? JSON.parse(text) : null;

  if (!response.ok) {
    const message = data?.message || data?.error || `Request failed with status ${response.status}`;
    const error = new Error(message);
    error.status = response.status;

    if (response.status === 401 || response.status === 403) {
      clearStoredAuth();
      notifyAuthExpired();
    }

    throw error;
  }

  return data;
}

function authHeaders(token) {
  return {
    Authorization: `Bearer ${token}`
  };
}

export async function registerUser(payload) {
  return request('/api/auth/register', {
    method: 'POST',
    body: JSON.stringify(payload)
  });
}

export async function loginUser(payload) {
  return request('/api/auth/login', {
    method: 'POST',
    body: JSON.stringify(payload)
  });
}

export async function requestPasswordReset(payload) {
  return request('/api/auth/forgot-password', {
    method: 'POST',
    body: JSON.stringify(payload)
  });
}

export async function resetPassword(payload) {
  return request('/api/auth/reset-password', {
    method: 'POST',
    body: JSON.stringify(payload)
  });
}

export async function createStudentProfile(token, payload) {
  const formData = new FormData();
  formData.append('cgpa', payload.cgpa);
  formData.append('interests', payload.interests);
  formData.append('name', payload.name);
  formData.append('universityName', payload.universityName);
  formData.append('userEmail', payload.userEmail);
  formData.append('skillNames', payload.skillNames);
  if (payload.resume) {
    formData.append('resume', payload.resume);
  }

  return request('/api/student/profile', {
    method: 'POST',
    headers: {
      'Authorization': `Bearer ${token}`
    },
    body: formData
  });
}

export async function updateStudentProfile(token, id, payload) {
  const formData = new FormData();
  formData.append('cgpa', payload.cgpa);
  formData.append('interests', payload.interests);
  formData.append('name', payload.name);
  formData.append('universityName', payload.universityName);
  formData.append('userEmail', payload.userEmail);
  formData.append('skillNames', payload.skillNames);
  if (payload.resume) {
    formData.append('resume', payload.resume);
  }

  return request(`/api/student/profile/${id}`, {
    method: 'PUT',
    headers: {
      'Authorization': `Bearer ${token}`
    },
    body: formData
  });
}

export async function deleteStudentProfile(token, id) {
  return request(`/api/student/profile/${id}`, {
    method: 'DELETE',
    headers: authHeaders(token)
  });
}

export async function getStudentProfile(token, id) {
  return request(`/api/student/${id}`, {
    method: 'GET',
    headers: authHeaders(token)
  });
}

export async function getCurrentStudentProfile(token) {
  return request('/api/student/profile/current', {
    method: 'GET',
    headers: authHeaders(token)
  });
}

export async function createCompany(token, payload) {
  return request('/api/company/create', {
    method: 'POST',
    headers: authHeaders(token),
    body: JSON.stringify(payload)
  });
}

export async function getCurrentCompany(token) {
  return request('/api/company/current', {
    method: 'GET',
    headers: authHeaders(token)
  });
}

export async function getInternships(token) {
  return request('/api/internships', {
    method: 'GET',
    headers: authHeaders(token)
  });
}

export async function getInternshipsCount(token) {
  return request('/api/internships/count', {
    method: 'GET',
    headers: authHeaders(token)
  });
}

export async function searchInternships(token, filters = {}) {
  const params = new URLSearchParams();

  Object.entries(filters).forEach(([key, value]) => {
    if (value !== undefined && value !== null && value !== '') {
      params.set(key, String(value));
    }
  });

  const query = params.toString();
  return request(`/api/internships/search${query ? `?${query}` : ''}`, {
    method: 'GET',
    headers: authHeaders(token)
  });
}

export async function createInternship(token, payload) {
  return request('/api/internships', {
    method: 'POST',
    headers: authHeaders(token),
    body: JSON.stringify(payload)
  });
}

export async function importInternshipsCsv(token, file) {
  const formData = new FormData();
  formData.append('file', file);

  const response = await fetch(`${API_BASE_URL}/api/internships/import/csv`, {
    method: 'POST',
    headers: authHeaders(token),
    body: formData
  });

  const text = await response.text();
  const data = text ? JSON.parse(text) : null;

  if (!response.ok) {
    const message = data?.message || data?.error || `Request failed with status ${response.status}`;
    const error = new Error(message);
    error.status = response.status;

    if (response.status === 401 || response.status === 403) {
      clearStoredAuth();
      notifyAuthExpired();
    }

    throw error;
  }

  return data;
}


export async function getRecommendations(token, studentId) {
  return request(`/api/recommendations/${studentId}`, {
    method: 'GET',
    headers: authHeaders(token)
  });
}

export async function getAutoRecommendations(token) {
  return request('/api/recommendations/auto', {
    method: 'GET',
    headers: authHeaders(token)
  });
}

export async function getAIGeneratedRecommendations(token) {
  return request('/api/recommendations/ai-generated', {
    method: 'GET',
    headers: authHeaders(token)
  });
}

export async function chatRecommendations(token, studentId, message) {
  return request(`/api/recommendations/chat/${studentId}`, {
    method: 'POST',
    headers: authHeaders(token),
    body: JSON.stringify({ message })
  });
}

export async function getAdminStudentProfiles(token) {
  return request('/api/admin/student-profiles', {
    method: 'GET',
    headers: authHeaders(token)
  });
}

export async function getAdminStudentProfilesCount(token) {
  return request('/api/admin/student-profiles/count', {
    method: 'GET',
    headers: authHeaders(token)
  });
}

export async function getAdminInternships(token) {
  return request('/api/admin/internships', {
    method: 'GET',
    headers: authHeaders(token)
  });
}

export async function getMyProfiles(token) {
  return request('/api/student/profile/my-profiles', {
    method: 'GET',
    headers: authHeaders(token)
  });
}

export async function getStudentProfileByIndex(token, index) {
  return request(`/api/student/profile/index/${index}`, {
    method: 'GET',
    headers: authHeaders(token)
  });
}

export async function applyToInternship(token, internshipId) {
  return request(`/api/student/apply/${internshipId}`, {
    method: 'POST',
    headers: authHeaders(token)
  });
}

export async function getMyApplications(token) {
  return request('/api/student/my-applications', {
    method: 'GET',
    headers: authHeaders(token)
  });
}

export async function createSampleInternships(token, count = 1000) {
  return request(`/api/dev/create-sample-internships?count=${count}`, {
    method: 'POST',
    headers: authHeaders(token)
  });
}

export async function seedTulipInternships(token) {
  return request('/api/dev/seed-tulip-internships', {
    method: 'POST',
    headers: authHeaders(token)
  });
}

export async function withdrawApplication(token, applicationId) {
  return request(`/api/student/application/${applicationId}`, {
    method: 'DELETE',
    headers: authHeaders(token)
  });
}

export { API_BASE_URL };
