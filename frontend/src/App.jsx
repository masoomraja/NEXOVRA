import React, { useState, useEffect } from 'react';
import { api } from './services/api';
import Dashboard from './pages/Dashboard';
import Anomalies from './pages/Anomalies';
import Incidents from './pages/Incidents';
import Settings from './pages/Settings';
import Login from './pages/Login';
import { LayoutDashboard, ShieldAlert, AlertTriangle, Settings as SettingsIcon, LogOut, Terminal } from 'lucide-react';

export default function App() {
  const [user, setUser] = useState(null);
  const [activeTab, setActiveTab] = useState('dashboard');

  useEffect(() => {
    const currentUser = api.getCurrentUser();
    if (currentUser) {
      setUser(currentUser);
    }
  }, []);

  const handleLoginSuccess = (loginData) => {
    setUser({
      name: loginData.name,
      email: loginData.email,
      role: loginData.role
    });
    setActiveTab('dashboard');
  };

  const handleLogout = () => {
    api.logout();
    setUser(null);
  };

  if (!user) {
    return <Login onLoginSuccess={handleLoginSuccess} />;
  }

  const renderActiveView = () => {
    switch (activeTab) {
      case 'dashboard':
        return <Dashboard />;
      case 'anomalies':
        return <Anomalies />;
      case 'incidents':
        return <Incidents />;
      case 'settings':
        return <Settings />;
      default:
        return <Dashboard />;
    }
  };

  return (
    <div className="app-container">
      {/* Sidebar Navigation */}
      <aside className="sidebar">
        <div className="logo-container">
          <Terminal size={24} color="#3b82f6" />
          <span className="logo-text">NEXOVRA</span>
        </div>

        <nav style={{ flex: 1 }}>
          <ul className="sidebar-menu">
            <li>
              <div 
                className={`menu-item ${activeTab === 'dashboard' ? 'active' : ''}`}
                onClick={() => setActiveTab('dashboard')}
              >
                <LayoutDashboard size={18} />
                <span>Dashboard</span>
              </div>
            </li>
            <li>
              <div 
                className={`menu-item ${activeTab === 'anomalies' ? 'active' : ''}`}
                onClick={() => setActiveTab('anomalies')}
              >
                <ShieldAlert size={18} />
                <span>Anomalies</span>
              </div>
            </li>
            <li>
              <div 
                className={`menu-item ${activeTab === 'incidents' ? 'active' : ''}`}
                onClick={() => setActiveTab('incidents')}
              >
                <AlertTriangle size={18} />
                <span>Incident Queue</span>
              </div>
            </li>
            <li>
              <div 
                className={`menu-item ${activeTab === 'settings' ? 'active' : ''}`}
                onClick={() => setActiveTab('settings')}
              >
                <SettingsIcon size={18} />
                <span>Settings</span>
              </div>
            </li>
          </ul>
        </nav>

        {/* User Info and Logout */}
        <div className="user-profile">
          <div className="user-info">
            <div className="avatar">
              {user.name.charAt(0).toUpperCase()}
            </div>
            <div className="user-details">
              <span className="user-name">{user.name}</span>
              <span className="user-role">{user.role}</span>
            </div>
          </div>
          <button 
            className="btn btn-secondary" 
            style={{ width: '100%', marginTop: '10px', height: '36px', padding: '0px 12px', fontSize: '0.85rem' }}
            onClick={handleLogout}
          >
            <LogOut size={14} /> Log Out
          </button>
        </div>
      </aside>

      {/* Main Content Area */}
      <main className="main-content">
        {renderActiveView()}
      </main>
    </div>
  );
}
