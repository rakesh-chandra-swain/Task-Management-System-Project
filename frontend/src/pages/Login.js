import React, { useState } from 'react';
import { useNavigate, Link } from 'react-router-dom';
import { login } from '../services/api';
import { useAuth } from '../context/AuthContext';

const Login = () => {
  const [form, setForm] = useState({ email: '', password: '' });
  const [error, setError] = useState('');
  const [loading, setLoading] = useState(false);
  const { login: authLogin } = useAuth();
  const navigate = useNavigate();

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError('');
    setLoading(true);
    try {
      const { data } = await login(form);
      authLogin(data);
      navigate('/dashboard');
    } catch (err) {
      setError(err.response?.data?.message || 'Invalid email or password');
    } finally {
      setLoading(false);
    }
  };

  return (
    <div style={styles.page}>
      {/* Left branding panel */}
      <div style={styles.left}>
        <div style={styles.leftInner}>
          <div style={styles.logo}>
            <span style={styles.logoIcon}>✦</span>
            <span style={styles.logoText}>TaskManager</span>
          </div>
          <h1 style={styles.headline}>Manage your team.<br />Ship faster.</h1>
          <p style={styles.tagline}>
            A unified workspace for projects, tasks, and team collaboration —
            built for modern engineering teams.
          </p>
          <div style={styles.features}>
            {['Role-based access control', 'Real-time task tracking', 'Project & member management', 'JWT-secured REST API'].map(f => (
              <div key={f} style={styles.featureItem}>
                <span style={styles.check}>✓</span> {f}
              </div>
            ))}
          </div>
        </div>
        {/* Decorative circles */}
        <div style={{ ...styles.circle, width: 320, height: 320, top: -80, right: -80, opacity: 0.08 }} />
        <div style={{ ...styles.circle, width: 200, height: 200, bottom: 60, left: -60, opacity: 0.06 }} />
      </div>

      {/* Right form panel */}
      <div style={styles.right}>
        <div style={styles.formCard}>
          <div style={styles.formHeader}>
            <h2 style={styles.formTitle}>Welcome back</h2>
            <p style={styles.formSub}>Sign in to your account to continue</p>
          </div>

          {error && (
            <div style={styles.errorBox}>
              <span style={styles.errorIcon}>⚠</span> {error}
            </div>
          )}

          <form onSubmit={handleSubmit}>
            <div style={styles.field}>
              <label style={styles.label}>Email address</label>
              <input
                style={styles.input}
                type="email"
                placeholder="you@company.com"
                value={form.email}
                onChange={e => setForm({ ...form, email: e.target.value })}
                required
              />
            </div>
            <div style={styles.field}>
              <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: 8 }}>
                <label style={styles.label}>Password</label>
                <Link to="/forgot-password" style={styles.forgotLink}>Forgot password?</Link>
              </div>
              <input
                style={styles.input}
                type="password"
                placeholder="Enter your password"
                value={form.password}
                onChange={e => setForm({ ...form, password: e.target.value })}
                required
              />
            </div>

            <button style={{ ...styles.btn, opacity: loading ? 0.75 : 1 }} type="submit" disabled={loading}>
              {loading ? (
                <span>Signing in<span style={styles.dots}>...</span></span>
              ) : 'Sign In →'}
            </button>
          </form>

          <div style={styles.divider}><span style={styles.dividerText}>or</span></div>

          <p style={styles.registerText}>
            Don't have an account?{' '}
            <Link to="/register" style={styles.registerLink}>Create one free</Link>
          </p>
        </div>
      </div>
    </div>
  );
};

const styles = {
  page: {
    display: 'flex',
    minHeight: '100vh',
    fontFamily: "'Segoe UI', system-ui, -apple-system, sans-serif",
  },

  /* ── Left panel ── */
  left: {
    flex: '0 0 48%',
    background: 'linear-gradient(145deg, #0f0c29, #302b63, #24243e)',
    display: 'flex',
    alignItems: 'center',
    justifyContent: 'center',
    position: 'relative',
    overflow: 'hidden',
    padding: '60px 56px',
  },
  leftInner: { position: 'relative', zIndex: 1, maxWidth: 420 },
  logo: { display: 'flex', alignItems: 'center', gap: 10, marginBottom: 48 },
  logoIcon: { fontSize: 22, color: '#e94560' },
  logoText: { fontSize: 20, fontWeight: 700, color: '#fff', letterSpacing: 0.5 },
  headline: {
    fontSize: 42, fontWeight: 800, color: '#fff',
    lineHeight: 1.2, marginBottom: 20, letterSpacing: -0.5,
  },
  tagline: { fontSize: 15, color: 'rgba(255,255,255,0.6)', lineHeight: 1.7, marginBottom: 40 },
  features: { display: 'flex', flexDirection: 'column', gap: 14 },
  featureItem: { fontSize: 14, color: 'rgba(255,255,255,0.75)', display: 'flex', alignItems: 'center', gap: 10 },
  check: {
    width: 22, height: 22, borderRadius: '50%',
    background: 'rgba(233,69,96,0.2)', border: '1px solid rgba(233,69,96,0.5)',
    display: 'inline-flex', alignItems: 'center', justifyContent: 'center',
    fontSize: 11, color: '#e94560', flexShrink: 0,
  },
  circle: {
    position: 'absolute', borderRadius: '50%',
    background: 'rgba(233,69,96,1)',
  },

  /* ── Right panel ── */
  right: {
    flex: 1,
    background: '#f7f8fc',
    display: 'flex',
    alignItems: 'center',
    justifyContent: 'center',
    padding: '40px 32px',
  },
  formCard: {
    background: '#fff',
    borderRadius: 20,
    padding: '48px 44px',
    width: '100%',
    maxWidth: 420,
    boxShadow: '0 8px 40px rgba(0,0,0,0.08)',
    border: '1px solid #eef0f5',
  },
  formHeader: { marginBottom: 32 },
  formTitle: { fontSize: 28, fontWeight: 800, color: '#0f0c29', marginBottom: 8 },
  formSub: { fontSize: 14, color: '#8a94a6' },

  errorBox: {
    background: '#fff5f6', border: '1px solid #ffd0d6',
    borderRadius: 10, padding: '12px 16px',
    fontSize: 13, color: '#c0392b',
    marginBottom: 24, display: 'flex', alignItems: 'center', gap: 8,
  },
  errorIcon: { fontSize: 15 },

  field: { marginBottom: 22 },
  label: { display: 'block', fontSize: 13, fontWeight: 600, color: '#374151', marginBottom: 8 },
  input: {
    width: '100%', padding: '13px 16px',
    border: '1.5px solid #e5e7eb', borderRadius: 10,
    fontSize: 14, color: '#111', outline: 'none',
    transition: 'border-color 0.2s',
    boxSizing: 'border-box',
    background: '#fafbfc',
  },
  forgotLink: { fontSize: 12, color: '#e94560', textDecoration: 'none', fontWeight: 500 },

  btn: {
    width: '100%', padding: '14px',
    background: 'linear-gradient(135deg, #e94560, #c0392b)',
    color: '#fff', border: 'none', borderRadius: 10,
    fontSize: 15, fontWeight: 700, cursor: 'pointer',
    letterSpacing: 0.3, marginTop: 8,
    boxShadow: '0 4px 16px rgba(233,69,96,0.35)',
    transition: 'opacity 0.2s',
  },
  dots: { letterSpacing: 2 },

  divider: {
    display: 'flex', alignItems: 'center',
    margin: '28px 0', gap: 12,
  },
  dividerText: {
    fontSize: 12, color: '#c4c9d4', padding: '0 8px',
    background: '#fff', position: 'relative',
    flex: 1, textAlign: 'center',
    borderTop: '1px solid #eef0f5',
    lineHeight: 0,
  },

  registerText: { textAlign: 'center', fontSize: 14, color: '#6b7280' },
  registerLink: { color: '#e94560', fontWeight: 600, textDecoration: 'none' },
};

export default Login;
