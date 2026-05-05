import React, { useState } from 'react';
import { useNavigate, Link } from 'react-router-dom';
import { register } from '../services/api';
import { useAuth } from '../context/AuthContext';

const Register = () => {
  const [form, setForm] = useState({ name: '', email: '', password: '', role: 'MEMBER' });
  const [error, setError] = useState('');
  const [loading, setLoading] = useState(false);
  const { login: authLogin } = useAuth();
  const navigate = useNavigate();

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError('');
    setLoading(true);
    try {
      const { data } = await register(form);
      authLogin(data);
      navigate('/dashboard');
    } catch (err) {
      setError(err.response?.data?.message || 'Registration failed');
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
          <h1 style={styles.headline}>Join your team.<br />Start building.</h1>
          <p style={styles.tagline}>
            Create your account and get instant access to projects,
            tasks, and your team's workspace.
          </p>
          <div style={styles.steps}>
            {[
              { n: '01', t: 'Create your account' },
              { n: '02', t: 'Join or create a project' },
              { n: '03', t: 'Manage tasks & collaborate' },
            ].map(s => (
              <div key={s.n} style={styles.step}>
                <span style={styles.stepNum}>{s.n}</span>
                <span style={styles.stepText}>{s.t}</span>
              </div>
            ))}
          </div>
        </div>
        <div style={{ ...styles.circle, width: 300, height: 300, top: -60, right: -60, opacity: 0.08 }} />
        <div style={{ ...styles.circle, width: 180, height: 180, bottom: 80, left: -50, opacity: 0.06 }} />
      </div>

      {/* Right form panel */}
      <div style={styles.right}>
        <div style={styles.formCard}>
          <div style={styles.formHeader}>
            <h2 style={styles.formTitle}>Create account</h2>
            <p style={styles.formSub}>Fill in your details to get started</p>
          </div>

          {error && (
            <div style={styles.errorBox}>
              <span>⚠</span> {error}
            </div>
          )}

          <form onSubmit={handleSubmit}>
            <div style={styles.field}>
              <label style={styles.label}>Full Name</label>
              <input style={styles.input} placeholder="John Smith"
                value={form.name} onChange={e => setForm({ ...form, name: e.target.value })} required />
            </div>
            <div style={styles.field}>
              <label style={styles.label}>Email Address</label>
              <input style={styles.input} type="email" placeholder="you@company.com"
                value={form.email} onChange={e => setForm({ ...form, email: e.target.value })} required />
            </div>
            <div style={styles.field}>
              <label style={styles.label}>Password</label>
              <input style={styles.input} type="password" placeholder="Min. 6 characters"
                value={form.password} onChange={e => setForm({ ...form, password: e.target.value })} required />
            </div>

            <button style={{ ...styles.btn, opacity: loading ? 0.75 : 1 }} type="submit" disabled={loading}>
              {loading ? 'Creating account...' : 'Create Account →'}
            </button>
          </form>

          <p style={styles.loginText}>
            Already have an account?{' '}
            <Link to="/login" style={styles.loginLink}>Sign in</Link>
          </p>
        </div>
      </div>
    </div>
  );
};

const styles = {
  page: {
    display: 'flex', minHeight: '100vh',
    fontFamily: "'Segoe UI', system-ui, -apple-system, sans-serif",
  },
  left: {
    flex: '0 0 48%',
    background: 'linear-gradient(145deg, #0f0c29, #302b63, #24243e)',
    display: 'flex', alignItems: 'center', justifyContent: 'center',
    position: 'relative', overflow: 'hidden', padding: '60px 56px',
  },
  leftInner: { position: 'relative', zIndex: 1, maxWidth: 420 },
  logo: { display: 'flex', alignItems: 'center', gap: 10, marginBottom: 48 },
  logoIcon: { fontSize: 22, color: '#e94560' },
  logoText: { fontSize: 20, fontWeight: 700, color: '#fff', letterSpacing: 0.5 },
  headline: { fontSize: 42, fontWeight: 800, color: '#fff', lineHeight: 1.2, marginBottom: 20, letterSpacing: -0.5 },
  tagline: { fontSize: 15, color: 'rgba(255,255,255,0.6)', lineHeight: 1.7, marginBottom: 40 },
  steps: { display: 'flex', flexDirection: 'column', gap: 20 },
  step: { display: 'flex', alignItems: 'center', gap: 16 },
  stepNum: {
    width: 36, height: 36, borderRadius: 10,
    background: 'rgba(233,69,96,0.15)', border: '1px solid rgba(233,69,96,0.4)',
    display: 'inline-flex', alignItems: 'center', justifyContent: 'center',
    fontSize: 12, fontWeight: 700, color: '#e94560', flexShrink: 0,
  },
  stepText: { fontSize: 14, color: 'rgba(255,255,255,0.75)', fontWeight: 500 },
  circle: { position: 'absolute', borderRadius: '50%', background: 'rgba(233,69,96,1)' },

  right: {
    flex: 1, background: '#f7f8fc',
    display: 'flex', alignItems: 'center', justifyContent: 'center', padding: '40px 32px',
  },
  formCard: {
    background: '#fff', borderRadius: 20, padding: '48px 44px',
    width: '100%', maxWidth: 420,
    boxShadow: '0 8px 40px rgba(0,0,0,0.08)', border: '1px solid #eef0f5',
  },
  formHeader: { marginBottom: 32 },
  formTitle: { fontSize: 28, fontWeight: 800, color: '#0f0c29', marginBottom: 8 },
  formSub: { fontSize: 14, color: '#8a94a6' },
  errorBox: {
    background: '#fff5f6', border: '1px solid #ffd0d6', borderRadius: 10,
    padding: '12px 16px', fontSize: 13, color: '#c0392b',
    marginBottom: 24, display: 'flex', alignItems: 'center', gap: 8,
  },
  field: { marginBottom: 20 },
  label: { display: 'block', fontSize: 13, fontWeight: 600, color: '#374151', marginBottom: 8 },
  input: {
    width: '100%', padding: '13px 16px',
    border: '1.5px solid #e5e7eb', borderRadius: 10,
    fontSize: 14, color: '#111', outline: 'none',
    boxSizing: 'border-box', background: '#fafbfc',
  },
  btn: {
    width: '100%', padding: '14px',
    background: 'linear-gradient(135deg, #e94560, #c0392b)',
    color: '#fff', border: 'none', borderRadius: 10,
    fontSize: 15, fontWeight: 700, cursor: 'pointer',
    letterSpacing: 0.3, marginTop: 8,
    boxShadow: '0 4px 16px rgba(233,69,96,0.35)',
  },
  loginText: { textAlign: 'center', fontSize: 14, color: '#6b7280', marginTop: 24 },
  loginLink: { color: '#e94560', fontWeight: 600, textDecoration: 'none' },
};

export default Register;
