import { useEffect, useState } from 'react';
import { apiRequest } from '../api/client';
import { useAuth } from '../context/AuthContext';

export default function PaymentsPage() {
  const { token, user } = useAuth();
  const [dues, setDues] = useState([]);
  const [generateForm, setGenerateForm] = useState({ month: '', year: '', amount: '' });
  const [error, setError] = useState('');

  const load = async () => {
    try {
      const path = user.role === 'ADMIN' ? '/maintenance/all' : '/maintenance/my';
      const data = await apiRequest(path, { token });
      setDues(data);
    } catch (err) {
      setError(err.message);
    }
  };

  useEffect(() => {
    load();
  }, [user.role]);

  const generateDues = async (e) => {
    e.preventDefault();
    await apiRequest('/maintenance/generate', {
      method: 'POST',
      token,
      body: {
        month: Number(generateForm.month),
        year: Number(generateForm.year),
        amount: Number(generateForm.amount),
      },
    });
    setGenerateForm({ month: '', year: '', amount: '' });
    load();
  };

  const updateDue = async (id, status) => {
    await apiRequest(`/maintenance/${id}/status`, { method: 'PUT', token, body: { status } });
    load();
  };

  return (
    <div>
      <h2>Maintenance Tracking</h2>

      {user.role === 'ADMIN' && (
        <form className="card form-card" onSubmit={generateDues}>
          <h3>Generate Monthly Dues</h3>
          <div className="toolbar">
            <input type="number" min="1" max="12" placeholder="Month" value={generateForm.month} onChange={(e) => setGenerateForm({ ...generateForm, month: e.target.value })} required />
            <input type="number" min="2024" placeholder="Year" value={generateForm.year} onChange={(e) => setGenerateForm({ ...generateForm, year: e.target.value })} required />
            <input type="number" min="1" step="0.01" placeholder="Amount" value={generateForm.amount} onChange={(e) => setGenerateForm({ ...generateForm, amount: e.target.value })} required />
          </div>
          <button type="submit">Generate</button>
        </form>
      )}

      {error && <p className="error">{error}</p>}

      <div className="cards-grid">
        {dues.map((d) => (
          <div className="card" key={d.id}>
            <h3>{d.dueMonth}/{d.dueYear} - Rs {d.amount}</h3>
            {user.role === 'ADMIN' && <p>Flat: {d.resident?.flatNumber}</p>}
            <p className={`pill ${d.status === 'PAID' ? 'status-paid' : 'status-due'}`}>{d.status}</p>
            <small>Due date: {new Date(d.dueDate).toLocaleDateString()}</small>
            {user.role === 'ADMIN' && (
              <div className="toolbar">
                <button onClick={() => updateDue(d.id, 'PAID')}>Mark Paid</button>
                <button onClick={() => updateDue(d.id, 'DUE')}>Mark Due</button>
              </div>
            )}
          </div>
        ))}
      </div>
    </div>
  );
}
