import { Navigate, useLocation } from 'react-router-dom';
import { useAuth } from '../auth.jsx';

function ProtectedRoute({ children }) {
  const { auth } = useAuth();
  const location = useLocation();

  if (!auth?.user?.email || !auth?.user?.role || !auth?.token) {
    return <Navigate to="/login" replace state={{ from: location.pathname }} />;
  }

  return children;
}

export default ProtectedRoute;
