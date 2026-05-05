import React, { useState } from 'react';
import { Link } from 'react-router-dom';
import { forgotPassword } from '../services/api';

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
  tokenBox: { background: '#f8f9fa', border: '1px solid #e0e0e0', borderRadius: 8, padding: '12px 14px', marginBottom: 18, wordBreak: 'break-all', fontSize: 13, color: '#333' },
  link: { textAlign: 'center', marginTop: 18, fontSize: 13, color: '#888' },
};

const ForgotPassword = () => {
  const [email, setEmail] = useState('');
  const [token, setToken] = useState('');
  const [error, setError] = useState('');
  const [success, setSuccess] = useState('');
  const [loading, setLoading] = useState(false);

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError('');
    setSuccess('');
    setLoading(true);
    try {
      const { data } = await forgotPassword({ email });
      setToken(data.token);
      setSuccess(data.message);
    } catch (err) {
      setError(err.response?.data?.message || 'Failed to send reset request');
    } finally {
      setLoading(false);
    }
  };

  return (
    <div style={s.page}>
      <div style={s.card}>
        <h1 style={s.title}>Forgot Password</h1>
        <p style={s.sub}>Enter your email and we'll generate a reset token.</p>

        {error && <div style={s.err}>{error}</div>}
        {success && <div style={s.success}>{success}</div>}

        {token && (
          <div>
            <label style={s.label}>Your Reset Token</label>
            <div style={s.tokenBox}>{token}</div>
            <p style={{ fontSize: 12, color: '#aaa', marginBottom: 18 }}>
              Copy this token and use it on the Reset Password page. Valid for 30 minutes.
            </p>
          </div>
        )}

        {!token && (
          <form onSubmit={handleSubmit}>
            <label style={s.label}>Email Address</label>
            <input style={s.input} type="email" value={email}
              onChange={e => setEmail(e.target.value)} required
              placeholder="you@example.com" />
            <button style={{ ...s.btn, opacity: loading ? 0.7 : 1 }} type="submit" disabled={loading}>
              {loading ? 'Sending...' : 'Send Reset Token'}
            </button>
          </form>
        )}

        <div style={s.link}>
          <Link to="/reset-password">Have a token? Reset password</Link>
          <span style={{ margin: '0 8px' }}>·</span>
          <Link to="/login">Back to login</Link>
        </div>
      </div>
    </div>
  );
};

export default ForgotPassword;
