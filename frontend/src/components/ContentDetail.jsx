import { useEffect, useState } from 'react';
import { useParams, useNavigate } from 'react-router-dom';
import { fetchContentById } from '../services/api';
import { ArrowLeft, ExternalLink, Calendar, Clock, ShieldAlert, FileText } from 'lucide-react';

export default function ContentDetail() {
  const { id } = useParams();
  const navigate = useNavigate();
  const [content, setContent] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);

  useEffect(() => {
    loadDetail();
  }, [id]);

  const loadDetail = async () => {
    try {
      setLoading(true);
      const res = await fetchContentById(id);
      setContent(res.data);
    } catch (err) {
      setError(err.response?.data?.message || err.response?.data || 'Failed to load content or permission denied');
    } finally {
      setLoading(false);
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

  const formatDate = (dateStr) => {
    if (!dateStr) return '';
    try {
      const d = new Date(dateStr);
      return d.toLocaleString('en-US', {
        month: 'short',
        day: 'numeric',
        year: 'numeric',
        hour: '2-digit',
        minute: '2-digit'
      });
    } catch (e) {
      return dateStr;
    }
  };

  if (loading) {
    return (
      <div className="container">
        <div className="loading">
          <div className="spinner"></div>
          <p>Retrieving Notion page blocks & verifying RBAC permissions...</p>
        </div>
      </div>
    );
  }

  if (error) {
    return (
      <div className="container">
        <button className="btn btn-outline" onClick={() => navigate('/')}>
          <ArrowLeft size={16} />
          <span>Back to Library</span>
        </button>
        <div className="error-banner" style={{ marginTop: '1.5rem' }}>
          <ShieldAlert size={20} />
          <span>{error}</span>
        </div>
      </div>
    );
  }

  if (!content) {
    return (
      <div className="container">
        <button className="btn btn-outline" onClick={() => navigate('/')}>
          <ArrowLeft size={16} />
          <span>Back to Library</span>
        </button>
        <div className="empty-state" style={{ marginTop: '1.5rem' }}>
          <FileText size={48} style={{ opacity: 0.4, marginBottom: '1rem' }} />
          <h3>Content Not Found</h3>
          <p>The requested page could not be located or you lack permissions to view it.</p>
        </div>
      </div>
    );
  }

  return (
    <div className="container">
      <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
        <button className="btn btn-outline" onClick={() => navigate('/')}>
          <ArrowLeft size={16} />
          <span>Back to Library</span>
        </button>

        {content.url && (
          <a
            href={content.url}
            target="_blank"
            rel="noopener noreferrer"
            className="btn btn-outline btn-sm"
          >
            <span>Open in Notion</span>
            <ExternalLink size={14} />
          </a>
        )}
      </div>

      <div className="detail-view">
        <div className="detail-header">
          <h1 className="detail-title">{content.title}</h1>

          <div className="detail-meta-row">
            <div style={{ display: 'flex', gap: '0.4rem', flexWrap: 'wrap' }}>
              {content.visibility?.map((role) => (
                <span key={role} className={`badge ${getRoleBadgeClass(role)}`}>
                  {role}
                </span>
              ))}
            </div>

            {content.status && (
              <span className={`badge ${content.status.toLowerCase() === 'published' ? 'badge-published' : 'badge-draft'}`}>
                {content.status}
              </span>
            )}

            {content.lastEditedTime && (
              <span style={{ fontSize: '0.85rem', color: 'var(--text-dim)', display: 'flex', alignItems: 'center', gap: '4px' }}>
                <Clock size={14} />
                Updated {formatDate(content.lastEditedTime)}
              </span>
            )}
          </div>

          {content.tags?.length > 0 && (
            <div style={{ display: 'flex', gap: '0.4rem', marginTop: '1rem', flexWrap: 'wrap' }}>
              {content.tags.map((tag) => (
                <span key={tag} className="tag-chip">
                  #{tag}
                </span>
              ))}
            </div>
          )}
        </div>

        <div className="detail-content">
          {content.content || 'This page has no text block body content in Notion.'}
        </div>
      </div>
    </div>
  );
}
