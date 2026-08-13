import React, { useEffect, useState } from 'react';
import { api } from '../services/api';
import { ShieldAlert, Info, SlidersHorizontal } from 'lucide-react';

export default function Anomalies() {
  const [anomalies, setAnomalies] = useState([]);
  const [filteredAnomalies, setFilteredAnomalies] = useState([]);
  const [loading, setLoading] = useState(true);
  const [severityFilter, setSeverityFilter] = useState('ALL');
  const [anomalyOnly, setAnomalyOnly] = useState(true);

  const fetchAnomalies = async () => {
    try {
      const data = await api.getAnomalies();
      if (Array.isArray(data)) {
        // Sort descending by date
        const sorted = data.sort((a, b) => new Date(b.detectedAt) - new Date(a.detectedAt));
        setAnomalies(sorted);
      }
    } catch (err) {
      console.error('Failed to fetch anomalies log: ', err);
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    fetchAnomalies();
  }, []);

  useEffect(() => {
    let result = anomalies;

    if (anomalyOnly) {
      result = result.filter(a => a.isAnomaly === true);
    }

    if (severityFilter !== 'ALL') {
      result = result.filter(a => a.severity === severityFilter);
    }

    setFilteredAnomalies(result);
  }, [anomalies, severityFilter, anomalyOnly]);

  if (loading) {
    return <div style={{ textAlign: 'center', padding: '50px' }}>Loading anomaly detection indices...</div>;
  }

  return (
    <div>
      <div style={{ marginBottom: '30px' }}>
        <h1 style={{ fontSize: '1.8rem', fontWeight: '700' }}>Anomaly Logs</h1>
        <p style={{ color: 'var(--text-secondary)' }}>Historic output vector records from scikit-learn model</p>
      </div>

      {/* Filters Bar */}
      <div className="glass-panel" style={{ display: 'flex', gap: '20px', alignItems: 'center', flexWrap: 'wrap', marginBottom: '25px', padding: '15px 20px' }}>
        <div style={{ display: 'flex', alignItems: 'center', gap: '8px', color: 'var(--text-secondary)', fontSize: '0.9rem' }}>
          <SlidersHorizontal size={16} /> Filters:
        </div>

        <div style={{ display: 'flex', alignItems: 'center', gap: '10px' }}>
          <span style={{ fontSize: '0.85rem' }}>Severity Level:</span>
          <select 
            className="form-input" 
            style={{ padding: '6px 12px', fontSize: '0.85rem', background: 'var(--bg-secondary)', border: '1px solid var(--border-glass)' }}
            value={severityFilter}
            onChange={(e) => setSeverityFilter(e.target.value)}
          >
            <option value="ALL">ALL LEVELS</option>
            <option value="CRITICAL">CRITICAL</option>
            <option value="HIGH">HIGH</option>
            <option value="MEDIUM">MEDIUM</option>
            <option value="LOW">LOW</option>
          </select>
        </div>

        <div style={{ display: 'flex', alignItems: 'center', gap: '10px', marginLeft: 'auto' }}>
          <label style={{ display: 'flex', alignItems: 'center', gap: '8px', fontSize: '0.85rem', cursor: 'pointer' }}>
            <input 
              type="checkbox" 
              checked={anomalyOnly} 
              onChange={(e) => setAnomalyOnly(e.target.checked)} 
              style={{ width: '16px', height: '16px', cursor: 'pointer' }}
            />
            Show Isolation Outliers Only
          </label>
        </div>
      </div>

      {/* Anomalies Table */}
      <div className="glass-panel" style={{ padding: '0px' }}>
        {filteredAnomalies.length === 0 ? (
          <div style={{ padding: '50px', textAlign: 'center', color: 'var(--text-muted)' }}>
            <ShieldAlert size={40} style={{ marginBottom: '15px', stroke: 'var(--text-muted)' }} />
            <p>No telemetry anomaly records found matching current criteria.</p>
          </div>
        ) : (
          <div className="table-container">
            <table className="custom-table">
              <thead>
                <tr>
                  <th>Event ID</th>
                  <th>Detection Time</th>
                  <th>Anomaly Score</th>
                  <th>Confidence</th>
                  <th>Outlier Status</th>
                  <th>Severity Level</th>
                  <th>Metric Details</th>
                </tr>
              </thead>
              <tbody>
                {filteredAnomalies.map((anomaly) => (
                  <tr key={anomaly.id}>
                    <td style={{ fontWeight: '600' }}>#{anomaly.monitoringEventId}</td>
                    <td>{new Date(anomaly.detectedAt).toLocaleString()}</td>
                    <td style={{ fontWeight: '700', color: anomaly.anomalyScore < 0 ? 'var(--severity-critical)' : 'var(--text-primary)' }}>
                      {anomaly.anomalyScore.toFixed(4)}
                    </td>
                    <td>{(anomaly.confidence * 100).toFixed(1)}%</td>
                    <td>
                      <span className={`badge badge-${anomaly.isAnomaly ? 'critical' : 'low'}`}>
                        {anomaly.isAnomaly ? 'OUTLIER' : 'NORMAL'}
                      </span>
                    </td>
                    <td>
                      <span className={`badge badge-${anomaly.severity.toLowerCase()}`}>
                        {anomaly.severity}
                      </span>
                    </td>
                    <td style={{ whiteSpace: 'pre-line', fontSize: '0.8rem', color: 'var(--text-secondary)', lineHeight: '1.4' }}>
                      {anomaly.description}
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
      </div>
    </div>
  );
}
