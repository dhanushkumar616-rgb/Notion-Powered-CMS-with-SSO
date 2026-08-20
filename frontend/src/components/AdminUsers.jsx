import { useEffect, useState } from 'react';
import { fetchAllUsers, updateUserRole } from '../services/api';
import { getUser } from '../services/auth';
import { ShieldCheck, ShieldAlert, CheckCircle2, User, RefreshCw } from 'lucide-react';

export default function AdminUsers() {
  const [users, setUsers] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);
  const [successMsg, setSuccessMsg] = useState(null);
  const [updatingId, setUpdatingId] = useState(null);
  const currentUser = getUser();

  useEffect(() => {
    loadUsers();
  }, []);

  const loadUsers = async () => {
    try {
      setLoading(true);
      setError(null);
      const res = await fetchAllUsers();
      setUsers(res.data || []);
    } catch (err) {
      setError(err.response?.data?.message || 'Failed to load user list from server');
    } finally {
      setLoading(false);
    }
  };

  const handleRoleChange = async (userId, newRole) => {
    try {
      setUpdatingId(userId);
      setSuccessMsg(null);
      await updateUserRole(userId, newRole);
      setUsers((prev) =>
        prev.map((u) => (u.id === userId ? { ...u, role: newRole } : u))
      );
      setSuccessMsg(`User role successfully updated to ${newRole}`);
      setTimeout(() => setSuccessMsg(null), 4000);
    } catch (err) {
      setError(err.response?.data?.message || 'Failed to update user role');
    } finally {
      setUpdatingId(null);
    }
  };

  const getRoleBadgeClass = (role) => {
    switch (role?.toUpperCase()) {
      case 'ADMIN': return 'badge-admin';
      case 'EDITOR': return 'badge-editor';
      case 'VIEWER': return 'badge-viewer';
      default: return 'badge-viewer';
    }
  };

  return (
    <div className="container">
      <div className="page-header">
        <div>
          <h1 className="page-title">User Role Management</h1>
          <p className="page-subtitle">
            Admin console for managing user role assignments and Notion access permissions.
          </p>
        </div>
        <button className="btn btn-outline btn-sm" onClick={loadUsers}>
          <RefreshCw size={15} />
          <span>Refresh</span>
        </button>
      </div>

      {error && (
        <div className="error-banner">
          <ShieldAlert size={20} />
          <span>{error}</span>
        </div>
      )}

      {successMsg && (
        <div className="error-banner" style={{ background: 'rgba(16, 185, 129, 0.15)', borderColor: 'rgba(16, 185, 129, 0.3)', color: '#34d399' }}>
          <CheckCircle2 size={20} />
          <span>{successMsg}</span>
        </div>
      )}

      {loading ? (
        <div className="loading">
          <div className="spinner"></div>
          <p>Loading users...</p>
        </div>
      ) : (
        <div className="admin-table-container">
          <table className="admin-table">
            <thead>
              <tr>
                <th>User</th>
                <th>Email</th>
                <th>Current Role</th>
                <th>Change Role</th>
              </tr>
            </thead>
            <tbody>
              {users.map((u) => (
                <tr key={u.id}>
                  <td>
                    <div className="user-cell">
                      <img
                        src={u.pictureUrl || `https://api.dicebear.com/7.x/bottts/svg?seed=${u.email || u.id}`}
                        alt={u.name}
                        className="avatar"
                        onError={(e) => {
                          e.target.onerror = null;
                          e.target.src = `https://api.dicebear.com/7.x/bottts/svg?seed=${u.email || u.id}`;
                        }}
                      />
                      <div>
                        <div style={{ fontWeight: 600 }}>{u.name}</div>
                        {currentUser?.id === u.id && (
                          <span style={{ fontSize: '0.75rem', color: 'var(--accent-primary)' }}>
                            (You)
                          </span>
                        )}
                      </div>
                    </div>
                  </td>
                  <td style={{ color: 'var(--text-muted)' }}>{u.email}</td>
                  <td>
                    <span className={`badge ${getRoleBadgeClass(u.role)}`}>
                      {u.role}
                    </span>
                  </td>
                  <td>
                    <select
                      className="role-select"
                      value={u.role}
                      disabled={updatingId === u.id}
                      onChange={(e) => handleRoleChange(u.id, e.target.value)}
                    >
                      <option value="VIEWER">VIEWER</option>
                      <option value="EDITOR">EDITOR</option>
                      <option value="ADMIN">ADMIN</option>
                    </select>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}
    </div>
  );
}
