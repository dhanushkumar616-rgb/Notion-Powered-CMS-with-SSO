import { useEffect, useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { fetchContent } from '../services/api';
import { getUser } from '../services/auth';
import { Search, FileText, Calendar, ExternalLink, ShieldAlert, Sparkles } from 'lucide-react';

export default function ContentViewer() {
  const [content, setContent] = useState([]);
  const [searchQuery, setSearchQuery] = useState('');
  const [selectedTag, setSelectedTag] = useState('ALL');
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);
  const navigate = useNavigate();
  const user = getUser();

  useEffect(() => {
    loadContent();
  }, []);

  const loadContent = async () => {
    try {
      setLoading(true);
      const res = await fetchContent();
      setContent(res.data || []);
    } catch (err) {
      setError(err.response?.data?.message || err.response?.data || 'Failed to load content from Notion API');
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

  // Collect all unique tags
  const allTags = ['ALL', ...new Set(content.flatMap((item) => item.tags || []))];

  // Filter content by search query and selected tag
  const filteredContent = content.filter((item) => {
    const matchesSearch = item.title?.toLowerCase().includes(searchQuery.toLowerCase()) ||
      item.tags?.some((t) => t.toLowerCase().includes(searchQuery.toLowerCase()));
    const matchesTag = selectedTag === 'ALL' || item.tags?.includes(selectedTag);
    return matchesSearch && matchesTag;
  });

  const formatDate = (dateStr) => {
    if (!dateStr) return '';
    try {
      const d = new Date(dateStr);
      return d.toLocaleDateString('en-US', { month: 'short', day: 'numeric', year: 'numeric' });
    } catch (e) {
      return dateStr;
    }
  };

  if (loading) {
    return (
      <div className="container">
        <div className="loading">
          <div className="spinner"></div>
          <p>Connecting to Notion CMS & fetching role-scoped records...</p>
        </div>
      </div>
    );
  }

  return (
    <div className="container">
      <div className="page-header">
        <div>
          <h1 className="page-title">Content Library</h1>
          <p className="page-subtitle">
            Showing records permitted for your role: <span className={`badge ${getRoleBadgeClass(user?.role)}`}>{user?.role || 'VIEWER'}</span>
          </p>
        </div>
      </div>

      {error && (
        <div className="error-banner">
          <ShieldAlert size={20} />
          <span>{error}</span>
        </div>
      )}

      <div className="filters-bar">
        <div className="search-input-wrapper">
          <Search size={18} className="search-icon" />
          <input
            type="text"
            className="search-input"
            placeholder="Search documents by title or topic..."
            value={searchQuery}
            onChange={(e) => setSearchQuery(e.target.value)}
          />
        </div>

        {allTags.length > 1 && (
          <div style={{ display: 'flex', gap: '0.4rem', flexWrap: 'wrap' }}>
            {allTags.map((tag) => (
              <button
                key={tag}
                className={`btn btn-sm ${selectedTag === tag ? 'btn-primary' : 'btn-outline'}`}
                onClick={() => setSelectedTag(tag)}
              >
                {tag}
              </button>
            ))}
          </div>
        )}
      </div>

      {filteredContent.length === 0 ? (
        <div className="empty-state">
          <FileText size={48} style={{ opacity: 0.4, marginBottom: '1rem' }} />
          <h3>No accessible content found</h3>
          <p>There are no published Notion documents matching your filters for role {user?.role}.</p>
        </div>
      ) : (
        <div className="content-grid">
          {filteredContent.map((item) => (
            <div
              key={item.id}
              className="content-card"
              onClick={() => navigate(`/content/${item.id}`)}
            >
              <div>
                <div className="card-top">
                  <div style={{ display: 'flex', gap: '0.35rem', flexWrap: 'wrap' }}>
                    {item.visibility?.map((role) => (
                      <span key={role} className={`badge ${getRoleBadgeClass(role)}`}>
                        {role}
                      </span>
                    ))}
                  </div>
                  {item.status && (
                    <span className={`badge ${item.status.toLowerCase() === 'published' ? 'badge-published' : 'badge-draft'}`}>
                      {item.status}
                    </span>
                  )}
                </div>

                <h3 className="card-title">{item.title}</h3>

                {item.tags?.length > 0 && (
                  <div className="card-meta">
                    {item.tags.map((tag) => (
                      <span key={tag} className="tag-chip">
                        #{tag}
                      </span>
                    ))}
                  </div>
                )}
              </div>

              <div className="card-footer">
                <span style={{ display: 'flex', alignContent: 'center', gap: '4px' }}>
                  <Calendar size={14} style={{ display: 'inline', verticalAlign: 'middle' }} />
                  {formatDate(item.lastEditedTime || item.createdTime)}
                </span>
                <span style={{ color: 'var(--accent-primary)', fontWeight: 600, display: 'flex', alignItems: 'center', gap: '2px' }}>
                  Read page &rarr;
                </span>
              </div>
            </div>
          ))}
        </div>
      )}
    </div>
  );
}
