import React, { useEffect, useState } from 'react';
import { api } from '../services/api';
import { 
  AreaChart, Area, XAxis, YAxis, CartesianGrid, Tooltip, ResponsiveContainer, 
  LineChart, Line, Legend 
} from 'recharts';
import { Play, ShieldAlert, Cpu, Database, Activity, RefreshCw } from 'lucide-react';

export default function Dashboard() {
  const [summary, setSummary] = useState({
    totalEvents: 0,
    anomaliesDetected: 0,
    anomalyRate: 0.0,
    systemHealth: 100.0
  });
  
  const [liveMetrics, setLiveMetrics] = useState({
    cpu: '0%',
    memory: '0%',
    requests: '0/sec',
    errorRate: '0%'
  });

  const [chartData, setChartData] = useState([]);
  const [loading, setLoading] = useState(true);
  const [simulating, setSimulating] = useState(false);
  const [simResult, setSimResult] = useState(null);

  const fetchDashboardData = async () => {
    try {
      const summaryData = await api.getSummary();
      if (summaryData && typeof summaryData === 'object') {
        setSummary(summaryData);
      }
      
      const metricsData = await api.getMetrics();
      if (metricsData && typeof metricsData === 'object') {
        setLiveMetrics(metricsData);
      }

      const events = await api.getMonitoringEvents();
      if (Array.isArray(events)) {
        // Map last 20 events for charting
        const formatted = events.slice(-20).map(e => ({
          time: new Date(e.timestamp).toLocaleTimeString([], { hour: '2-digit', minute: '2-digit', second: '2-digit' }),
          cpu: e.cpuUsage || 0,
          memory: e.memoryUsage || 0,
          errors: e.errorRate || 0
        }));
        setChartData(formatted);
      }
    } catch (err) {
      console.error('Failed to load dashboard metrics: ', err);
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    fetchDashboardData();
    // Poll every 8 seconds to fetch fresh background measurements
    const interval = setInterval(fetchDashboardData, 8000);
    return () => clearInterval(interval);
  }, []);

  const handleSimulate = async () => {
    setSimulating(true);
    setSimResult(null);
    try {
      const result = await api.triggerDemoAnomaly();
      setSimResult(result);
      fetchDashboardData(); // Reload stats immediately
    } catch (err) {
      console.error('Simulation failed: ', err);
    } finally {
      setSimulating(false);
    }
  };

  if (loading) {
    return (
      <div style={{ display: 'flex', alignItems: 'center', justifyContent: 'center', height: '80vh', gap: '10px' }}>
        <RefreshCw className="animate-spin" size={24} style={{ animation: 'spin 2s linear infinite' }} />
        <span>Synchronizing telemetry systems...</span>
      </div>
    );
  }

  return (
    <div>
      <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '30px' }}>
        <div>
          <h1 style={{ fontSize: '1.8rem', fontWeight: '700' }}>Operations Center</h1>
          <p style={{ color: 'var(--text-secondary)' }}>Real-time telemetry and anomaly analysis pipeline</p>
        </div>
        <div style={{ display: 'flex', gap: '10px' }}>
          <button className="btn btn-secondary" onClick={fetchDashboardData}>
            <RefreshCw size={16} /> Sync Data
          </button>
          <button className="btn btn-primary" onClick={handleSimulate} disabled={simulating}>
            <Play size={16} /> {simulating ? 'Running ML Pipeline...' : 'Trigger Simulation'}
          </button>
        </div>
      </div>

      {/* KPI Tiles */}
      <div className="stats-grid">
        <div className="glass-panel stat-card">
          <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
            <span className="stat-title">Ingested Telemetry</span>
            <Database size={18} color="var(--accent-primary)" />
          </div>
          <span className="stat-value">{summary.totalEvents}</span>
          <span className="stat-desc">Total monitoring packets parsed</span>
        </div>

        <div className="glass-panel stat-card">
          <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
            <span className="stat-title">Anomalies Tagged</span>
            <ShieldAlert size={18} color="var(--severity-critical)" />
          </div>
          <span className="stat-value" style={{ color: summary.anomaliesDetected > 0 ? 'var(--severity-critical)' : 'inherit' }}>
            {summary.anomaliesDetected}
          </span>
          <span className="stat-desc">Unsupervised Forest outliers detected</span>
        </div>

        <div className="glass-panel stat-card">
          <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
            <span className="stat-title">Anomaly Rate</span>
            <Activity size={18} color="var(--severity-medium)" />
          </div>
          <span className="stat-value">{summary.anomalyRate}%</span>
          <span className="stat-desc">Proportion of anomalies detected</span>
        </div>

        <div className="glass-panel stat-card">
          <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
            <span className="stat-title">Node Stability</span>
            <Cpu size={18} color="var(--severity-low)" />
          </div>
          <span className="stat-value" style={{ color: 'var(--severity-low)' }}>{summary.systemHealth}%</span>
          <span className="stat-desc">Operational stability score</span>
        </div>
      </div>

      {/* Live Metrics Quick view */}
      <div className="glass-panel" style={{ marginBottom: '30px', padding: '15px 25px' }}>
        <h3 style={{ fontSize: '0.9rem', color: 'var(--text-secondary)', marginBottom: '15px', textTransform: 'uppercase', letterSpacing: '0.5px' }}>
          Latest Node Telemetry
        </h3>
        <div style={{ display: 'flex', flexWrap: 'wrap', gap: '30px' }}>
          <div>
            <span style={{ fontSize: '0.8rem', color: 'var(--text-muted)' }}>CPU Utilization</span>
            <div style={{ fontSize: '1.2rem', fontWeight: '700', color: 'var(--text-primary)' }}>{liveMetrics.cpu || '0%'}</div>
          </div>
          <div style={{ borderLeft: '1px solid var(--border-glass)', paddingLeft: '30px' }}>
            <span style={{ fontSize: '0.8rem', color: 'var(--text-muted)' }}>Memory Buffer</span>
            <div style={{ fontSize: '1.2rem', fontWeight: '700', color: 'var(--text-primary)' }}>{liveMetrics.memory || '0%'}</div>
          </div>
          <div style={{ borderLeft: '1px solid var(--border-glass)', paddingLeft: '30px' }}>
            <span style={{ fontSize: '0.8rem', color: 'var(--text-muted)' }}>Ingress Requests</span>
            <div style={{ fontSize: '1.2rem', fontWeight: '700', color: 'var(--text-primary)' }}>{liveMetrics.requests || '0/sec'}</div>
          </div>
          <div style={{ borderLeft: '1px solid var(--border-glass)', paddingLeft: '30px' }}>
            <span style={{ fontSize: '0.8rem', color: 'var(--text-muted)' }}>HTTP Error Rate</span>
            <div style={{ fontSize: '1.2rem', fontWeight: '700', color: liveMetrics.errorRate && parseFloat(liveMetrics.errorRate) > 5 ? 'var(--severity-critical)' : 'var(--text-primary)' }}>
              {liveMetrics.errorRate || '0%'}
            </div>
          </div>
        </div>
      </div>

      {/* Simulation results popup indicator */}
      {simResult && (
        <div className="glass-panel" style={{
          marginBottom: '30px',
          borderLeft: `4px solid ${simResult.isAnomaly ? 'var(--severity-critical)' : 'var(--severity-low)'}`,
          padding: '15px 20px',
          background: 'rgba(17, 24, 39, 0.9)'
        }}>
          <h4 style={{ fontWeight: '700', marginBottom: '5px' }}>
            {simResult.isAnomaly ? '⚠️ Outlier Alert Triggered' : '✅ System Check Normal'}
          </h4>
          <p style={{ fontSize: '0.85rem', color: 'var(--text-secondary)' }}>
            Model processed event ID #{simResult.monitoringEventId}. 
            Score: <strong style={{ color: simResult.anomalyScore < 0 ? 'var(--severity-critical)' : 'var(--text-primary)' }}>{simResult.anomalyScore.toFixed(4)}</strong> | 
            Severity: <span className={`badge badge-${simResult.severity.toLowerCase()}`}>{simResult.severity}</span>
          </p>
        </div>
      )}

      {/* Charts section */}
      <div className="charts-grid">
        <div className="glass-panel" style={{ height: '380px' }}>
          <h3 style={{ fontSize: '1rem', fontWeight: '600', marginBottom: '20px' }}>Utilization Curves</h3>
          <ResponsiveContainer width="100%" height="85%">
            <AreaChart data={chartData} margin={{ top: 10, right: 10, left: -20, bottom: 0 }}>
              <defs>
                <linearGradient id="colorCpu" x1="0" y1="0" x2="0" y2="1">
                  <stop offset="5%" stopColor="#3b82f6" stopOpacity={0.4}/>
                  <stop offset="95%" stopColor="#3b82f6" stopOpacity={0}/>
                </linearGradient>
                <linearGradient id="colorMem" x1="0" y1="0" x2="0" y2="1">
                  <stop offset="5%" stopColor="#10b981" stopOpacity={0.4}/>
                  <stop offset="95%" stopColor="#10b981" stopOpacity={0}/>
                </linearGradient>
              </defs>
              <CartesianGrid strokeDasharray="3 3" stroke="rgba(255,255,255,0.05)" />
              <XAxis dataKey="time" stroke="var(--text-muted)" fontSize={11} />
              <YAxis stroke="var(--text-muted)" fontSize={11} domain={[0, 100]} />
              <Tooltip contentStyle={{ background: 'var(--bg-secondary)', border: '1px solid var(--border-glass)', borderRadius: '6px' }} />
              <Legend verticalAlign="top" height={36} iconType="circle" />
              <Area name="CPU %" type="monotone" dataKey="cpu" stroke="#3b82f6" fillOpacity={1} fill="url(#colorCpu)" />
              <Area name="Memory %" type="monotone" dataKey="memory" stroke="#10b981" fillOpacity={1} fill="url(#colorMem)" />
            </AreaChart>
          </ResponsiveContainer>
        </div>

        <div className="glass-panel" style={{ height: '380px' }}>
          <h3 style={{ fontSize: '1rem', fontWeight: '600', marginBottom: '20px' }}>Ingress Health Index</h3>
          <ResponsiveContainer width="100%" height="85%">
            <LineChart data={chartData} margin={{ top: 10, right: 10, left: -20, bottom: 0 }}>
              <CartesianGrid strokeDasharray="3 3" stroke="rgba(255,255,255,0.05)" />
              <XAxis dataKey="time" stroke="var(--text-muted)" fontSize={11} />
              <YAxis stroke="var(--text-muted)" fontSize={11} domain={[0, 'auto']} />
              <Tooltip contentStyle={{ background: 'var(--bg-secondary)', border: '1px solid var(--border-glass)', borderRadius: '6px' }} />
              <Legend verticalAlign="top" height={36} iconType="circle" />
              <Line name="Error Rate %" type="monotone" dataKey="errors" stroke="#ef4444" strokeWidth={2} activeDot={{ r: 8 }} />
            </LineChart>
          </ResponsiveContainer>
        </div>
      </div>
      
      {/* Keyframe animation styling for spinner */}
      <style>{`
        @keyframes spin {
          0% { transform: rotate(0deg); }
          100% { transform: rotate(360deg); }
        }
      `}</style>
    </div>
  );
}
