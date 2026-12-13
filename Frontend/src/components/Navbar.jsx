import { Link, useNavigate } from 'react-router-dom';
import { useAuth } from '../auth/AuthContext';

export default function Navbar() {
  const { user, logout } = useAuth();
  const navigate = useNavigate();

  async function handleLogout() {
    await logout();
    navigate('/login');
  }

  return (
    <nav className="nav">
      <div className="container nav-inner">
        <Link to="/" className="logo">
          <span className="logo-mark">🎬</span>
          <span className="logo-text">CineMatch</span>
        </Link>
        <div className="nav-right">
          {user ? (
            <>
              <div className="user-chip">
                <div className="avatar">{user.username[0].toUpperCase()}</div>
                <span>{user.username}</span>
              </div>
              {user.role === 'ADMIN' && <Link to="/admin" className="btn btn-ghost">Moderation</Link>}
              <button className="btn btn-ghost" onClick={handleLogout}>Logout</button>
            </>
          ) : (
            <>
              <Link to="/login" className="btn btn-ghost">Login</Link>
              <Link to="/register" className="btn btn-primary">Sign up</Link>
            </>
          )}
        </div>
      </div>
    </nav>
  );
}
