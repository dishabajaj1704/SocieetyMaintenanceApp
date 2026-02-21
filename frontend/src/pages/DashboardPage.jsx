import { useEffect, useState } from 'react';
import { apiRequest } from '../api/client';
import { useAuth } from '../context/AuthContext';

export default function DashboardPage() {
  const { token, user } = useAuth();
  const [summary, setSummary] = useState(null);
  const [error, setError] = useState('');

  useEffect(() => {
    apiRequest('/dashboard/summary', { token })
      .then(setSummary)
      .catch((err) => setError(err.message));
  }, [token]);

  if (error) return <p className="error">{error}</p>;
  if (!summary) return <p>Loading dashboard...</p>;

  const dues = summary.dues || [];
  const dueCount = user.role === 'ADMIN' ? summary.dueCount : dues.filter((d) => d.status === 'DUE').length;
  const paidCount = user.role === 'ADMIN' ? summary.paidCount : dues.filter((d) => d.status === 'PAID').length;

  return (
    <div>
      <h2>Dashboard</h2>
      <div className="cards-grid">
        <div className="card status-due"><h3>Maintenance Due</h3><p>{dueCount}</p></div>
        <div className="card status-paid"><h3>Payments Completed</h3><p>{paidCount}</p></div>
        <div className="card status-progress"><h3>Complaints In Progress</h3><p>{summary.inProgressComplaints || 0}</p></div>
      </div>

      <div className="cards-grid two-col">
        <div className="card">
          <h3>Recent Notices</h3>
          {(summary.recentNotices || []).map((n) => (
            <div key={n.id} className="list-item">
              <strong>{n.title}</strong>
              <span>{new Date(n.createdAt).toLocaleString()}</span>
            </div>
          ))}
        </div>

        <div className="card">
          <h3>Upcoming Meetings</h3>
          {(summary.upcomingMeetings || []).map((m) => (
            <div key={m.id} className="list-item">
              <strong>{m.title}</strong>
              <span>{new Date(m.meetingDate).toLocaleString()}</span>
            </div>
          ))}
        </div>
      </div>
    </div>
  );
}
