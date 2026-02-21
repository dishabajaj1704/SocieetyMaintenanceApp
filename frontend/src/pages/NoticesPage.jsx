import { useEffect, useState } from 'react';
import { apiRequest } from '../api/client';
import { useAuth } from '../context/AuthContext';

export default function NoticesPage() {
  const { token, user } = useAuth();
  const [notices, setNotices] = useState([]);
  const [q, setQ] = useState('');
  const [form, setForm] = useState({ title: '', content: '' });
  const [editingId, setEditingId] = useState(null);
  const [error, setError] = useState('');

  const load = async (search = '') => {
    try {
      const data = await apiRequest(`/notices${search ? `?q=${encodeURIComponent(search)}` : ''}`, { token });
      setNotices(data);
    } catch (err) {
      setError(err.message);
    }
  };

  useEffect(() => {
    load();
  }, []);

  const submitNotice = async (e) => {
    e.preventDefault();
    try {
      if (editingId) {
        await apiRequest(`/notices/${editingId}`, { method: 'PUT', token, body: form });
      } else {
        await apiRequest('/notices', { method: 'POST', token, body: form });
      }
      setEditingId(null);
      setForm({ title: '', content: '' });
      load(q);
    } catch (err) {
      setError(err.message);
    }
  };

  const removeNotice = async (id) => {
    await apiRequest(`/notices/${id}`, { method: 'DELETE', token });
    load(q);
  };

  const startEdit = (notice) => {
    setEditingId(notice.id);
    setForm({ title: notice.title, content: notice.content });
  };

  return (
    <div>
      <h2>Notice Board</h2>
      <div className="toolbar">
        <input placeholder="Search notices" value={q} onChange={(e) => setQ(e.target.value)} />
        <button onClick={() => load(q)}>Search</button>
      </div>

      {user.role === 'ADMIN' && (
        <form className="card form-card" onSubmit={submitNotice}>
          <h3>{editingId ? 'Edit Notice' : 'Create Notice'}</h3>
          <input placeholder="Title" value={form.title} onChange={(e) => setForm({ ...form, title: e.target.value })} required />
          <textarea placeholder="Content" value={form.content} onChange={(e) => setForm({ ...form, content: e.target.value })} required />
          <div className="toolbar">
            <button type="submit">{editingId ? 'Update Notice' : 'Publish Notice'}</button>
            {editingId && <button type="button" onClick={() => { setEditingId(null); setForm({ title: '', content: '' }); }}>Cancel</button>}
          </div>
        </form>
      )}

      {error && <p className="error">{error}</p>}

      <div className="cards-grid">
        {notices.map((n) => (
          <div className="card" key={n.id}>
            <h3>{n.title}</h3>
            <p>{n.content}</p>
            <small>{new Date(n.createdAt).toLocaleString()}</small>
            {user.role === 'ADMIN' && (
              <div className="toolbar">
                <button onClick={() => startEdit(n)}>Edit</button>
                <button onClick={() => removeNotice(n.id)}>Delete</button>
              </div>
            )}
          </div>
        ))}
      </div>
    </div>
  );
}
