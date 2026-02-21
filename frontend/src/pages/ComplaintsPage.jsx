import { useEffect, useState } from 'react';
import { apiRequest } from '../api/client';
import { useAuth } from '../context/AuthContext';

const statuses = ['OPEN', 'IN_PROGRESS', 'RESOLVED'];

export default function ComplaintsPage() {
  const { token, user } = useAuth();
  const [complaints, setComplaints] = useState([]);
  const [form, setForm] = useState({ category: '', description: '', imageUrl: '' });
  const [error, setError] = useState('');

  const load = async () => {
    try {
      const data = await apiRequest('/complaints', { token });
      setComplaints(data);
    } catch (err) {
      setError(err.message);
    }
  };

  useEffect(() => {
    load();
  }, []);

  const submitComplaint = async (e) => {
    e.preventDefault();
    try {
      await apiRequest('/complaints', { method: 'POST', token, body: form });
      setForm({ category: '', description: '', imageUrl: '' });
      load();
    } catch (err) {
      setError(err.message);
    }
  };

  const updateStatus = async (id, status) => {
    await apiRequest(`/complaints/${id}/status`, { method: 'PUT', token, body: { status } });
    load();
  };

  return (
    <div>
      <h2>Complaint Management</h2>
      {user.role === 'RESIDENT' && (
        <form className="card form-card" onSubmit={submitComplaint}>
          <h3>Raise Complaint</h3>
          <input placeholder="Category" value={form.category} onChange={(e) => setForm({ ...form, category: e.target.value })} required />
          <textarea placeholder="Description" value={form.description} onChange={(e) => setForm({ ...form, description: e.target.value })} required />
          <input placeholder="Image URL (optional)" value={form.imageUrl} onChange={(e) => setForm({ ...form, imageUrl: e.target.value })} />
          <button type="submit">Submit Complaint</button>
        </form>
      )}

      {error && <p className="error">{error}</p>}

      <div className="cards-grid">
        {complaints.map((c) => (
          <div className="card" key={c.id}>
            <h3>{c.category}</h3>
            <p>{c.description}</p>
            {c.imageUrl && <a href={c.imageUrl} target="_blank" rel="noreferrer">View Image</a>}
            <p className={`pill ${c.status === 'RESOLVED' ? 'status-paid' : c.status === 'IN_PROGRESS' ? 'status-progress' : 'status-due'}`}>{c.status}</p>
            {user.role === 'ADMIN' && (
              <div className="toolbar">
                {statuses.map((s) => <button key={s} onClick={() => updateStatus(c.id, s)}>{s}</button>)}
              </div>
            )}
          </div>
        ))}
      </div>
    </div>
  );
}
