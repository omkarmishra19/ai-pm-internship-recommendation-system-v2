import { createContext, useContext, useEffect, useMemo, useState } from 'react';
import {
  clearStoredAuth,
  getProfileData,
  getStoredAuth,
  getStoredWorkspace,
  mergeWorkspaceData,
  onAuthExpired,
  storeAuth
} from './api.js';

const AuthContext = createContext(null);
const THEME_KEY = 'internship_app_theme';
const DEFAULT_THEME = 'dark';

function getStoredTheme() {
  const value = localStorage.getItem(THEME_KEY);
  return value === 'light' || value === 'dark' ? value : DEFAULT_THEME;
}

function applyTheme(theme) {
  document.documentElement.dataset.theme = theme;
}

export function AuthProvider({ children }) {
  const [auth, setAuthState] = useState(() => getStoredAuth());
  const [workspace, setWorkspaceState] = useState(() => getStoredWorkspace());
  const [theme, setThemeState] = useState(() => {
    const storedTheme = getStoredTheme();
    applyTheme(storedTheme);
    return storedTheme;
  });

  useEffect(() => {
    return onAuthExpired(() => {
      setAuthState(null);
      setWorkspaceState(getProfileData());
    });
  }, []);

  useEffect(() => {
    applyTheme(theme);
    localStorage.setItem(THEME_KEY, theme);
  }, [theme]);

  const value = useMemo(
    () => ({
      auth,
      workspace,
      theme,
      setAuth(authResponse) {
        setAuthState(storeAuth(authResponse));
      },
      logout() {
        clearStoredAuth();
        setAuthState(null);
        setWorkspaceState(getProfileData());
      },
      updateWorkspace(patch) {
        const nextWorkspace = mergeWorkspaceData(patch);
        setWorkspaceState(nextWorkspace);
        return nextWorkspace;
      },
      setTheme(nextTheme) {
        setThemeState(nextTheme === 'light' ? 'light' : 'dark');
      },
      toggleTheme() {
        setThemeState((current) => (current === 'dark' ? 'light' : 'dark'));
      }
    }),
    [auth, theme, workspace]
  );

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>;
}

export function useAuth() {
  const context = useContext(AuthContext);

  if (!context) {
    throw new Error('useAuth must be used inside AuthProvider');
  }

  return context;
}
