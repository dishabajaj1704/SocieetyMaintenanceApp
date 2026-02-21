import { useEffect, useState } from 'react';
import { apiRequest } from '../api/client';
import { useAuth } from '../context/AuthContext';

const responses = ['YES', 'NO', 'MAYBE'];

export default function MeetingsPage() {
  const { token, user } = useAuth();
  const [meetings, setMeetings] = useState([]);
  const [form, setForm] = useState({ title: '', description: '', meetingDate: '', location: '' });
  const [error, setError] = useState('');

  const load = async () => {
    try {
      const data = await apiRequest('/meetings', { token });
      setMeetings(data);
    } catch (err) {
      setError(err.message);
    }
  };

  useEffect(() => {
    load();
  }, []);

  const createMeeting = async (e) => {
    e.preventDefault();
    try {
      await apiRequest('/meetings', { method: 'POST', token, body: form });
      setForm({ title: '', description: '', meetingDate: '', location: '' });
      load();
    } catch (err) {
      setError(err.message);
    }
  };

  const rsvp = async (meetingId, response) => {
    await apiRequest(`/meetings/${meetingId}/rsvp?response=${response}`, { method: 'POST', token });
  };

  return (
    <div>
      <h2>Meetings & Events</h2>
      {user.role === 'ADMIN' && (
        <form className="card form-card" onSubmit={createMeeting}>
          <h3>Create Meeting</h3>
          <input placeholder="Title" value={form.title} onChange={(e) => setForm({ ...form, title: e.target.value })} required />
          <textarea placeholder="Description" value={form.description} onChange={(e) => setForm({ ...form, description: e.target.value })} required />
          <input type="datetime-local" value={form.meetingDate} onChange={(e) => setForm({ ...form, meetingDate: e.target.value })} required />
          <input placeholder="Location" value={form.location} onChange={(e) => setForm({ ...form, location: e.target.value })} required />
          <button type="submit">Create</button>
        </form>
      )}

      {error && <p className="error">{error}</p>}

      <div className="cards-grid">
        {meetings.map((m) => (
          <div className="card" key={m.id}>
            <h3>{m.title}</h3>
            <p>{m.description}</p>
            <p><strong>When:</strong> {new Date(m.meetingDate).toLocaleString()}</p>
            <p><strong>Where:</strong> {m.location}</p>
            {user.role === 'RESIDENT' && (
              <div className="toolbar">
                {responses.map((r) => <button key={r} onClick={() => rsvp(m.id, r)}>{r}</button>)}
              </div>
            )}
          </div>
        ))}
      </div>
    </div>
  );
}
