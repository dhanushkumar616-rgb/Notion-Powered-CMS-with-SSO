import { Link, useLocation } from 'react-router-dom';
import { getUser, logout } from '../services/auth';
import { Layers, ShieldCheck, LogOut, FileText, User } from 'lucide-react';

export default function Navbar() {
  const user = getUser();
  const location = useLocation();

  const getRoleBadgeClass = (role) => {
    switch (role?.toUpperCase()) {
      case 'ADMIN': return 'badge-admin';
      case 'EDITOR': return 'badge-editor';
      case 'VIEWER': return 'badge-viewer';
      default: return 'badge-viewer';
    }
  };

  return (
    <nav className="navbar">
      <Link to="/" className="navbar-brand">
        <div className="brand-icon">
          <Layers size={20} />
        </div>
        <span>Notion CMS</span>
      </Link>

      {user ? (
        <div className="navbar-nav">
          <Link
            to="/"
            className={`nav-link ${location.pathname === '/' ? 'active' : ''}`}
          >
            <FileText size={16} />
            <span>Library</span>
          </Link>

          {user.role === 'ADMIN' && (
            <Link
              to="/admin"
              className={`nav-link ${location.pathname === '/admin' ? 'active' : ''}`}
            >
              <ShieldCheck size={16} />
              <span>Admin Panel</span>
            </Link>
          )}

          <div className="navbar-user">
            <img
              src={user.pictureUrl || `https://api.dicebear.com/7.x/bottts/svg?seed=${user.email || 'user'}`}
              alt={user.name}
              className="avatar"
              onError={(e) => {
                e.target.onerror = null;
                e.target.src = `https://api.dicebear.com/7.x/bottts/svg?seed=${user.email || 'user'}`;
              }}
            />
            <div className="user-info">
              <span className="user-name">{user.name}</span>
            </div>
            <span className={`badge ${getRoleBadgeClass(user.role)}`}>
              {user.role}
            </span>
          </div>

          <button className="btn btn-outline btn-sm" onClick={logout} title="Sign out">
            <LogOut size={15} />
            <span>Logout</span>
          </button>
        </div>
      ) : (
        <div className="navbar-nav">
          <Link to="/login" className="btn btn-primary btn-sm">
            <User size={15} />
            <span>Login</span>
          </Link>
        </div>
      )}
    </nav>
  );
}
