import React from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';

const styles = {
  nav: { background: '#1a1a2e', padding: '0 24px', display: 'flex', alignItems: 'center', justifyContent: 'space-between', height: 60 },
  brand: { color: '#e94560', fontWeight: 700, fontSize: 20, textDecoration: 'none' },
  links: { display: 'flex', gap: 24, alignItems: 'center' },
  link: { color: '#ccc', textDecoration: 'none', fontSize: 14 },
  badge: { background: '#e94560', color: '#fff', padding: '2px 8px', borderRadius: 12, fontSize: 11, marginLeft: 6 },
  btn: { background: 'transparent', border: '1px solid #e94560', color: '#e94560', padding: '6px 14px', borderRadius: 6, cursor: 'pointer', fontSize: 13 },
};

const Navbar = () => {
  const { user, logout, isAdmin } = useAuth();
  const navigate = useNavigate();

  const handleLogout = () => { logout(); navigate('/login'); };

  return (
    <nav style={styles.nav}>
      <Link to="/dashboard" style={styles.brand}>TaskManager</Link>
      {user && (
        <div style={styles.links}>
          <Link to="/dashboard" style={styles.link}>Dashboard</Link>
          <Link to="/projects" style={styles.link}>Projects</Link>
          <Link to="/tasks" style={styles.link}>My Tasks</Link>
          <span style={{ color: '#aaa', fontSize: 13 }}>
            {user.name}
            <span style={styles.badge}>{user.role}</span>
          </span>
          <button style={styles.btn} onClick={handleLogout}>Logout</button>
        </div>
      )}
    </nav>
  );
};

export default Navbar;
