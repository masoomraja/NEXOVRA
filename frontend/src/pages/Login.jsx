import React, { useState } from 'react';
import { api } from '../services/api';

export default function Login({ onLoginSuccess }) {
  const [isRegistering, setIsRegistering] = useState(false);
  const [name, setName] = useState('');
  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');
  const [role, setRole] = useState('ANALYST');
  const [error, setError] = useState('');
  const [successMsg, setSuccessMsg] = useState('');
  const [loading, setLoading] = useState(false);

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError('');
    setSuccessMsg('');
    setLoading(true);

    try {
      if (isRegistering) {
        await api.register(name, email, password, role);
        setSuccessMsg('Account registered successfully! Please log in.');
        setIsRegistering(false);
        // Clear fields
        setName('');
        setPassword('');
      } else {
        const data = await api.login(email, password);
        onLoginSuccess(data);
      }
    } catch (err) {
      setError(err.message || 'Authentication failed. Please check inputs.');
    } finally {
      setLoading(false);
    }
  };

  return (
    <div style={{
      display: 'flex',
      alignItems: 'center',
      justifyContent: 'center',
      minHeight: '100vh',
      width: '100vw',
      background: 'radial-gradient(circle at center, #1e293b 0%, #0a0e17 100%)',
      padding: '20px'
    }}>
      <div className="glass-panel" style={{ width: '100%', maxWidth: '420px', padding: '35px' }}>
        <div style={{ textAlign: 'center', marginBottom: '30px' }}>
          <h1 style={{ 
            fontSize: '2rem', 
            fontWeight: '800', 
            letterSpacing: '3px',
            background: 'linear-gradient(to right, #3b82f6, #60a5fa)',
            WebkitBackgroundClip: 'text',
            WebkitTextFillColor: 'transparent',
            marginBottom: '10px'
          }}>
            NEXOVRA
          </h1>
          <p style={{ color: 'var(--text-secondary)', fontSize: '0.85rem' }}>
            AI-POWERED ANOMALY DETECTION PLATFORM
          </p>
        </div>

        <h2 style={{ fontSize: '1.2rem', marginBottom: '20px', fontWeight: '600' }}>
          {isRegistering ? 'Create Analyst Account' : 'Security Portal Sign In'}
        </h2>

        {error && (
          <div style={{
            background: 'rgba(239, 68, 68, 0.1)',
            border: '1px solid rgba(239, 68, 68, 0.3)',
            borderRadius: '6px',
            padding: '10px 14px',
            color: 'var(--severity-critical)',
            fontSize: '0.85rem',
            marginBottom: '18px'
          }}>
            {error}
          </div>
        )}

        {successMsg && (
          <div style={{
            background: 'rgba(16, 185, 129, 0.1)',
            border: '1px solid rgba(16, 185, 129, 0.3)',
            borderRadius: '6px',
            padding: '10px 14px',
            color: 'var(--severity-low)',
            fontSize: '0.85rem',
            marginBottom: '18px'
          }}>
            {successMsg}
          </div>
        )}

        <form onSubmit={handleSubmit}>
          {isRegistering && (
            <div className="form-group">
              <label className="form-label">Full Name</label>
              <input
                type="text"
                className="form-input"
                required
                value={name}
                onChange={(e) => setName(e.target.value)}
                placeholder="e.g. Alex Morgan"
              />
            </div>
          )}

          <div className="form-group">
            <label className="form-label">Email Address</label>
            <input
              type="email"
              className="form-input"
              required
              value={email}
              onChange={(e) => setEmail(e.target.value)}
              placeholder="e.g. alex@nexovra.com"
            />
          </div>

          <div className="form-group">
            <label className="form-label">Password</label>
            <input
              type="password"
              className="form-input"
              required
              value={password}
              onChange={(e) => setPassword(e.target.value)}
              placeholder="••••••••"
            />
          </div>

          {isRegistering && (
            <div className="form-group">
              <label className="form-label">Default Access Role</label>
              <select
                className="form-input"
                style={{ background: 'var(--bg-secondary)', border: '1px solid var(--border-glass)' }}
                value={role}
                onChange={(e) => setRole(e.target.value)}
              >
                <option value="ANALYST">ANALYST</option>
                <option value="ADMIN">ADMIN</option>
                <option value="VIEWER">VIEWER</option>
              </select>
            </div>
          )}

          <button
            type="submit"
            className="btn btn-primary"
            style={{ width: '100%', marginTop: '10px', height: '45px' }}
            disabled={loading}
          >
            {loading ? 'Authenticating...' : isRegistering ? 'Register Analyst' : 'Sign In'}
          </button>
        </form>

        <div style={{ marginTop: '20px', textAlign: 'center', fontSize: '0.85rem' }}>
          <span style={{ color: 'var(--text-secondary)' }}>
            {isRegistering ? 'Already have an account? ' : "New analyst on the team? "}
          </span>
          <span
            style={{ color: 'var(--accent-primary)', cursor: 'pointer', fontWeight: '600' }}
            onClick={() => {
              setIsRegistering(!isRegistering);
              setError('');
              setSuccessMsg('');
            }}
          >
            {isRegistering ? 'Sign In Here' : 'Create Account'}
          </span>
        </div>
        
        {!isRegistering && (
          <div style={{ 
            marginTop: '25px', 
            borderTop: '1px solid var(--border-glass)', 
            paddingTop: '15px', 
            textAlign: 'center', 
            fontSize: '0.8rem',
            color: 'var(--text-muted)'
          }}>
            <p>Demo Admin: <strong>admin@nexovra.com</strong></p>
            <p>Demo Password: <strong>admin123</strong></p>
          </div>
        )}
      </div>
    </div>
  );
}
