import { useState } from 'react';
import { Link, NavLink, Outlet, useNavigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';

const navItems = [
  { to: '/dashboard', label: 'Dashboard' },
  { to: '/notices', label: 'Notices' },
  { to: '/complaints', label: 'Complaints' },
  { to: '/payments', label: 'Payments' },
  { to: '/meetings', label: 'Meetings' },
];

export default function AppLayout() {
  const [collapsed, setCollapsed] = useState(false);
  const [open, setOpen] = useState(false);
  const { user, logout } = useAuth();
  const navigate = useNavigate();

  const onLogout = () => {
    logout();
    navigate('/login');
  };

  return (
    <div className="app-shell">
      <button className="mobile-menu" onClick={() => setOpen(!open)}>Menu</button>
      <aside className={`sidebar ${collapsed ? 'collapsed' : ''} ${open ? 'open' : ''}`}>
        <div className="sidebar-top">
          <Link className="brand" to="/dashboard">Society Hub</Link>
          <button className="collapse-btn" onClick={() => setCollapsed(!collapsed)}>{collapsed ? '>' : '<'}</button>
        </div>
        <nav>
          {navItems.map((item) => (
            <NavLink key={item.to} to={item.to} onClick={() => setOpen(false)}>
              {item.label}
            </NavLink>
          ))}
        </nav>
      </aside>
      <main className="main-content">
        <header className="top-bar">
          <div>
            <strong>{user?.name}</strong>
            <span>{user?.role} {user?.flatNumber ? `| Flat ${user.flatNumber}` : ''}</span>
          </div>
          <button onClick={onLogout}>Logout</button>
        </header>
        <section className="page-content">
          <Outlet />
        </section>
      </main>
    </div>
  );
}
