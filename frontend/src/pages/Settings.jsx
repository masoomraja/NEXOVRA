import React, { useEffect, useState } from 'react';
import { api } from '../services/api';
import { Save, AlertTriangle, ShieldCheck } from 'lucide-react';

export default function Settings() {
  const [emailAlertsEnabled, setEmailAlertsEnabled] = useState(true);
  const [slackAlertsEnabled, setSlackAlertsEnabled] = useState(true);
  const [anomalyThreshold, setAnomalyThreshold] = useState(-0.5);
  const [criticalThreshold, setCriticalThreshold] = useState(-0.8);
  const [loading, setLoading] = useState(true);
  const [saving, setSaving] = useState(false);
  const [message, setMessage] = useState(null);

  const fetchSettings = async () => {
    try {
      const data = await api.getSettings();
      if (data) {
        setEmailAlertsEnabled(data.emailAlertsEnabled);
        setSlackAlertsEnabled(data.slackAlertsEnabled);
        setAnomalyThreshold(data.anomalyThreshold);
        setCriticalThreshold(data.criticalThreshold);
      }
    } catch (err) {
      console.error('Failed to load settings: ', err);
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    fetchSettings();
  }, []);

  const handleSave = async (e) => {
    e.preventDefault();
    setSaving(true);
    setMessage(null);

    // Basic threshold validations
    if (anomalyThreshold > 0 || criticalThreshold > 0) {
      setMessage({ type: 'error', text: 'Outlier thresholds must be negative numbers in the range [-1.0, 0.0].' });
      setSaving(false);
      return;
    }

    if (criticalThreshold >= anomalyThreshold) {
      setMessage({ type: 'error', text: 'Critical threshold must be strictly more negative than the anomaly threshold.' });
      setSaving(false);
      return;
    }

    try {
      await api.updateSettings({
        emailAlertsEnabled,
        slackAlertsEnabled,
        anomalyThreshold,
        criticalThreshold
      });
      setMessage({ type: 'success', text: 'Operational settings saved successfully.' });
    } catch (err) {
      setMessage({ type: 'error', text: 'Save failed: ' + err.message });
    } finally {
      setSaving(false);
    }
  };

  if (loading) {
    return <div style={{ textAlign: 'center', padding: '50px' }}>Loading settings profile...</div>;
  }

  return (
    <div style={{ maxWidth: '720px' }}>
      <div style={{ marginBottom: '30px' }}>
        <h1 style={{ fontSize: '1.8rem', fontWeight: '700' }}>System Parameters</h1>
        <p style={{ color: 'var(--text-secondary)' }}>Tweak anomaly boundaries and notification routing rules</p>
      </div>

      {message && (
        <div style={{
          background: message.type === 'success' ? 'rgba(16, 185, 129, 0.1)' : 'rgba(239, 68, 68, 0.1)',
          border: `1px solid ${message.type === 'success' ? 'rgba(16, 185, 129, 0.3)' : 'rgba(239, 68, 68, 0.3)'}`,
          borderRadius: '8px',
          padding: '12px 18px',
          color: message.type === 'success' ? 'var(--severity-low)' : 'var(--severity-critical)',
          fontSize: '0.9rem',
          marginBottom: '25px',
          display: 'flex',
          alignItems: 'center',
          gap: '8px'
        }}>
          {message.type === 'success' ? <ShieldCheck size={18} /> : <AlertTriangle size={18} />}
          {message.text}
        </div>
      )}

      <form onSubmit={handleSave} className="glass-panel" style={{ display: 'flex', flexDirection: 'column', gap: '25px', padding: '30px' }}>
        <h3 style={{ fontSize: '1.1rem', fontWeight: '600', borderBottom: '1px solid var(--border-glass)', paddingBottom: '12px' }}>
          Alert Integrations
        </h3>

        <div style={{ display: 'flex', flexDirection: 'column', gap: '15px' }}>
          <label style={{ display: 'flex', alignItems: 'center', gap: '12px', cursor: 'pointer' }}>
            <input 
              type="checkbox" 
              checked={emailAlertsEnabled}
              onChange={(e) => setEmailAlertsEnabled(e.target.checked)}
              style={{ width: '18px', height: '18px', cursor: 'pointer' }}
            />
            <div>
              <div style={{ fontWeight: '600', fontSize: '0.95rem' }}>SMTP Email Alerts</div>
              <div style={{ fontSize: '0.8rem', color: 'var(--text-secondary)' }}>Auto-routes messages to administrator on high-severity events</div>
            </div>
          </label>

          <label style={{ display: 'flex', alignItems: 'center', gap: '12px', cursor: 'pointer', marginTop: '10px' }}>
            <input 
              type="checkbox" 
              checked={slackAlertsEnabled}
              onChange={(e) => setSlackAlertsEnabled(e.target.checked)}
              style={{ width: '18px', height: '18px', cursor: 'pointer' }}
            />
            <div>
              <div style={{ fontWeight: '600', fontSize: '0.95rem' }}>Slack Webhook Channels</div>
              <div style={{ fontSize: '0.8rem', color: 'var(--text-secondary)' }}>Streams warning events to operations channels via configured webhooks</div>
            </div>
          </label>
        </div>

        <h3 style={{ fontSize: '1.1rem', fontWeight: '600', borderBottom: '1px solid var(--border-glass)', paddingBottom: '12px', marginTop: '10px' }}>
          Anomaly Score Limits
        </h3>

        <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: '20px' }}>
          <div className="form-group">
            <label className="form-label">Warning/High Threshold</label>
            <input 
              type="number" 
              step="0.05"
              min="-1.0"
              max="0.0"
              className="form-input"
              required
              value={anomalyThreshold}
              onChange={(e) => setAnomalyThreshold(parseFloat(e.target.value))}
            />
            <span style={{ fontSize: '0.75rem', color: 'var(--text-muted)' }}>
              Scores below this are flagged as HIGH. Default: <code>-0.5</code>
            </span>
          </div>

          <div className="form-group">
            <label className="form-label">Critical Threshold</label>
            <input 
              type="number" 
              step="0.05"
              min="-1.0"
              max="0.0"
              className="form-input"
              required
              value={criticalThreshold}
              onChange={(e) => setCriticalThreshold(parseFloat(e.target.value))}
            />
            <span style={{ fontSize: '0.75rem', color: 'var(--text-muted)' }}>
              Scores below this generate CRITICAL incidents. Default: <code>-0.8</code>
            </span>
          </div>
        </div>

        <div style={{ borderTop: '1px solid var(--border-glass)', paddingTop: '20px', display: 'flex', justifyContent: 'flex-end' }}>
          <button type="submit" className="btn btn-primary" disabled={saving}>
            <Save size={16} /> {saving ? 'Applying...' : 'Save Settings'}
          </button>
        </div>
      </form>
    </div>
  );
}
