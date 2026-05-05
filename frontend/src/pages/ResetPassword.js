import React, { useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { resetPassword } from '../services/api';

const s = {
  page: { minHeight: '100vh', display: 'flex', alignItems: 'center', justifyContent: 'center', background: '#f0f2f5' },
  card: { background: '#fff', padding: 40, borderRadius: 12, boxShadow: '0 4px 20px rgba(0,0,0,0.1)', width: 400 },
  title: { fontSize: 24, fontWeight: 700, marginBottom: 8, color: '#1a1a2e' },
  sub: { color: '#888', marginBottom: 28, fontSize: 14 },
  label: { display: 'block', marginBottom: 6, fontSize: 13, fontWeight: 600, color: '#444' },
  input: { width: '100%', padding: '10px 14px', border: '1px solid #ddd', borderRadius: 8, fontSize: 14, marginBottom: 18, outline: 'none', boxSizing: 'border-box' },
  btn: { width: '100%', padding: '12px', background: '#e94560', color: '#fff', border: 'none', borderRadius: 8, fontSize: 15, fontWeight: 600, cursor: 'pointer' },
  err: { color: '#e94560', fontSize: 13, marginBottom: 14, padding: '10px 14px', background: '#fff0f3', borderRadius: 8 },
  success: { color: '#2ec4b6', fontSize: 13, marginBottom: 14, padding: '10px 14px', background: '#e8faf9', borderRadius: 8 },
  link: { textAlign: 'center', marginTop: 18, fontSize: 13, color: '#888' },
};

const ResetPassword = () => {
  const [form, setForm] = useState({ token: '', newPassword: '', confirm: '' });
  const [error, setError] = useState('');
  const [success, setSuccess] = useState('');
  const [loading, setLoading] = useState(false);
  const navigate = useNavigate();

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError('');

    if (form.newPassword !== form.confirm) {
      setError('Passwords do not match');
      return;
    }
    if (form.newPassword.length < 6) {
      setError('Password must be at least 6 characters');
      return;
    }

    setLoading(true);
    try {
      const { data } = await resetPassword({ token: form.token, newPassword: form.newPassword });
      setSuccess(data.message);
      setTimeout(() => navigate('/login'), 2000);
    } catch (err) {
      setError(err.response?.data?.message || 'Failed to reset password');
    } finally {
      setLoading(false);
    }
  };

  return (
    <div style={s.page}>
      <div style={s.card}>
        <h1 style={s.title}>Reset Password</h1>
        <p style={s.sub}>Enter your reset token and choose a new password.</p>

        {error && <div style={s.err}>{error}</div>}
        {success && <div style={s.success}>{success} Redirecting to login...</div>}

        {!success && (
          <form onSubmit={handleSubmit}>
            <label style={s.label}>Reset Token</label>
            <input style={s.input} value={form.token}
              onChange={e => setForm({ ...form, token: e.target.value })}
              placeholder="Paste your reset token" required />

            <label style={s.label}>New Password</label>
            <input style={s.input} type="password" value={form.newPassword}
              onChange={e => setForm({ ...form, newPassword: e.target.value })}
              placeholder="Min. 6 characters" required />

            <label style={s.label}>Confirm Password</label>
            <input style={s.input} type="password" value={form.confirm}
              onChange={e => setForm({ ...form, confirm: e.target.value })}
              placeholder="Repeat new password" required />

            <button style={{ ...s.btn, opacity: loading ? 0.7 : 1 }} type="submit" disabled={loading}>
              {loading ? 'Resetting...' : 'Reset Password'}
            </button>
          </form>
        )}

        <div style={s.link}>
          <Link to="/forgot-password">Request a new token</Link>
          <span style={{ margin: '0 8px' }}>·</span>
          <Link to="/login">Back to login</Link>
        </div>
      </div>
    </div>
  );
};

export default ResetPassword;
