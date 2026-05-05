import React, { useEffect, useState } from 'react';
import { getDashboard } from '../services/api';
import { useAuth } from '../context/AuthContext';

const s = {
  page: { padding: 32 },
  heading: { fontSize: 24, fontWeight: 700, color: '#1a1a2e', marginBottom: 8 },
  sub: { color: '#888', marginBottom: 32, fontSize: 14 },
  grid: { display: 'grid', gridTemplateColumns: 'repeat(auto-fit, minmax(180px, 1fr))', gap: 20 },
  card: { background: '#fff', borderRadius: 12, padding: 24, boxShadow: '0 2px 12px rgba(0,0,0,0.07)', borderLeft: '4px solid' },
  num: { fontSize: 36, fontWeight: 800, marginBottom: 6 },
  label: { fontSize: 13, color: '#888', fontWeight: 500 },
};

const statConfig = [
  { key: 'total', label: 'Total Tasks', color: '#4361ee', bg: '#eef0ff' },
  { key: 'completed', label: 'Completed', color: '#2ec4b6', bg: '#e8faf9' },
  { key: 'inProgress', label: 'In Progress', color: '#f77f00', bg: '#fff4e6' },
  { key: 'todo', label: 'To Do', color: '#6c757d', bg: '#f8f9fa' },
  { key: 'overdue', label: 'Overdue', color: '#e94560', bg: '#fff0f3' },
];

const Dashboard = () => {
  const { user } = useAuth();
  const [stats, setStats] = useState({});

  useEffect(() => {
    getDashboard().then(r => setStats(r.data)).catch(() => {});
  }, []);

  return (
    <div style={s.page}>
      <h1 style={s.heading}>Dashboard</h1>
      <p style={s.sub}>Welcome back, {user?.name}. Here's your task overview.</p>
      <div style={s.grid}>
        {statConfig.map(({ key, label, color, bg }) => (
          <div key={key} style={{ ...s.card, borderLeftColor: color, background: bg }}>
            <div style={{ ...s.num, color }}>{stats[key] ?? 0}</div>
            <div style={s.label}>{label}</div>
          </div>
        ))}
      </div>
    </div>
  );
};

export default Dashboard;
