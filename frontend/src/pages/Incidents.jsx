import React, { useEffect, useState } from 'react';
import { api } from '../services/api';
import { AlertCircle, CheckCircle, Clock } from 'lucide-react';

export default function Incidents() {
  const [incidents, setIncidents] = useState([]);
  const [loading, setLoading] = useState(true);
  const [updatingId, setUpdatingId] = useState(null);

  const fetchIncidents = async () => {
    try {
      const data = await api.getIncidents();
      if (Array.isArray(data)) {
        // Sort: OPEN first, then ACKNOWLEDGED, then RESOLVED. Sub-sort by date descending
        const sorted = data.sort((a, b) => {
          const statusOrder = { 'OPEN': 0, 'ACKNOWLEDGED': 1, 'RESOLVED': 2 };
          if (statusOrder[a.status] !== statusOrder[b.status]) {
            return statusOrder[a.status] - statusOrder[b.status];
          }
          return new Date(b.createdAt) - new Date(a.createdAt);
        });
        setIncidents(sorted);
      }
    } catch (err) {
      console.error('Failed to load incident log: ', err);
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    fetchIncidents();
  }, []);

  const handleAcknowledge = async (id) => {
    setUpdatingId(id);
    try {
      await api.acknowledgeIncident(id);
      fetchIncidents();
    } catch (err) {
      alert('Acknowledge failed: ' + err.message);
    } finally {
      setUpdatingId(null);
    }
  };

  const handleResolve = async (id) => {
    setUpdatingId(id);
    try {
      await api.resolveIncident(id);
      fetchIncidents();
    } catch (err) {
      alert('Resolve failed: ' + err.message);
    } finally {
      setUpdatingId(null);
    }
  };

  if (loading) {
    return <div style={{ textAlign: 'center', padding: '50px' }}>Loading Operations incident queue...</div>;
  }

  return (
    <div>
      <div style={{ marginBottom: '30px' }}>
        <h1 style={{ fontSize: '1.8rem', fontWeight: '700' }}>Incident Queue</h1>
        <p style={{ color: 'var(--text-secondary)' }}>Lifecycle track for HIGH and CRITICAL alerts</p>
      </div>

      <div className="glass-panel" style={{ padding: '0px' }}>
        {incidents.length === 0 ? (
          <div style={{ padding: '50px', textAlign: 'center', color: 'var(--text-muted)' }}>
            <CheckCircle size={40} style={{ marginBottom: '15px', stroke: 'var(--severity-low)' }} />
            <p>All clear! There are no outstanding system incidents active.</p>
          </div>
        ) : (
          <div className="table-container">
            <table className="custom-table">
              <thead>
                <tr>
                  <th>ID</th>
                  <th>Title</th>
                  <th>Severity</th>
                  <th>Status</th>
                  <th>Timeline</th>
                  <th>Actions</th>
                </tr>
              </thead>
              <tbody>
                {incidents.map((incident) => (
                  <tr key={incident.id}>
                    <td style={{ fontWeight: '600' }}>INC-{incident.id}</td>
                    <td>
                      <div style={{ fontWeight: '600' }}>{incident.title}</div>
                      <div style={{ fontSize: '0.8rem', color: 'var(--text-secondary)', marginTop: '4px', whiteSpace: 'pre-line' }}>
                        {incident.description}
                      </div>
                    </td>
                    <td>
                      <span className={`badge badge-${incident.severity.toLowerCase()}`}>
                        {incident.severity}
                      </span>
                    </td>
                    <td>
                      <span className={`badge badge-${incident.status.toLowerCase()}`}>
                        {incident.status}
                      </span>
                    </td>
                    <td style={{ fontSize: '0.8rem', color: 'var(--text-secondary)' }}>
                      <div style={{ display: 'flex', alignItems: 'center', gap: '5px' }}>
                        <Clock size={12} /> Triggered: {new Date(incident.createdAt).toLocaleString()}
                      </div>
                      {incident.acknowledgedAt && (
                        <div style={{ display: 'flex', alignItems: 'center', gap: '5px', marginTop: '4px' }}>
                          <CheckCircle size={12} color="var(--severity-medium)" /> Acked: {new Date(incident.acknowledgedAt).toLocaleString()}
                        </div>
                      )}
                      {incident.resolvedAt && (
                        <div style={{ display: 'flex', alignItems: 'center', gap: '5px', marginTop: '4px' }}>
                          <CheckCircle size={12} color="var(--severity-low)" /> Resolved: {new Date(incident.resolvedAt).toLocaleString()}
                        </div>
                      )}
                    </td>
                    <td>
                      <div style={{ display: 'flex', gap: '8px' }}>
                        {incident.status === 'OPEN' && (
                          <button 
                            className="btn btn-secondary" 
                            style={{ padding: '6px 12px', fontSize: '0.8rem' }}
                            onClick={() => handleAcknowledge(incident.id)}
                            disabled={updatingId !== null}
                          >
                            Acknowledge
                          </button>
                        )}
                        {incident.status !== 'RESOLVED' && (
                          <button 
                            className="btn btn-primary" 
                            style={{ padding: '6px 12px', fontSize: '0.8rem', background: 'var(--severity-low)', boxShadow: 'none' }}
                            onClick={() => handleResolve(incident.id)}
                            disabled={updatingId !== null}
                          >
                            Resolve
                          </button>
                        )}
                        {incident.status === 'RESOLVED' && (
                          <span style={{ fontSize: '0.8rem', color: 'var(--text-muted)', fontStyle: 'italic' }}>
                            Completed
                          </span>
                        )}
                      </div>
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
