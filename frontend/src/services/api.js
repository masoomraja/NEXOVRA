const BASE_URL = 'http://localhost:8080/api';

const getHeaders = () => {
  const token = localStorage.getItem('token');
  const headers = {
    'Content-Type': 'application/json'
  };
  if (token) {
    headers['Authorization'] = `Bearer ${token}`;
  }
  return headers;
};

const handleResponse = async (response) => {
  if (response.status === 401) {
    localStorage.removeItem('token');
    localStorage.removeItem('user');
    window.location.reload();
    throw new Error('Unauthorized');
  }
  if (!response.ok) {
    const errorText = await response.text();
    throw new Error(errorText || 'API error');
  }
  
  const contentType = response.headers.get('content-type');
  if (contentType && contentType.includes('application/json')) {
    return response.json();
  }
  return response.text();
};

export const api = {
  // Authentication
  login: async (email, password) => {
    const res = await fetch(`${BASE_URL}/auth/login`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ email, password })
    });
    const data = await handleResponse(res);
    if (data.token) {
      localStorage.setItem('token', data.token);
      localStorage.setItem('user', JSON.stringify({
        name: data.name,
        email: data.email,
        role: data.role
      }));
    }
    return data;
  },

  register: async (name, email, password, role) => {
    const res = await fetch(`${BASE_URL}/auth/register`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ name, email, password, role })
    });
    return handleResponse(res);
  },

  logout: () => {
    localStorage.removeItem('token');
    localStorage.removeItem('user');
  },

  getCurrentUser: () => {
    const user = localStorage.getItem('user');
    return user ? JSON.parse(user) : null;
  },

  // Dashboard
  getSummary: async () => {
    const res = await fetch(`${BASE_URL}/dashboard/summary`, {
      headers: getHeaders()
    });
    return handleResponse(res);
  },

  getMetrics: async () => {
    const res = await fetch(`${BASE_URL}/dashboard/metrics`, {
      headers: getHeaders()
    });
    return handleResponse(res);
  },

  // Monitoring & Anomalies
  getMonitoringEvents: async () => {
    const res = await fetch(`${BASE_URL}/monitoring`, {
      headers: getHeaders()
    });
    return handleResponse(res);
  },

  getAnomalies: async () => {
    const res = await fetch(`${BASE_URL}/anomalies`, {
      headers: getHeaders()
    });
    return handleResponse(res);
  },

  triggerDemoAnomaly: async () => {
    const res = await fetch(`${BASE_URL}/anomalies/demo`, {
      method: 'POST',
      headers: getHeaders()
    });
    return handleResponse(res);
  },

  // Incidents
  getIncidents: async () => {
    const res = await fetch(`${BASE_URL}/incidents`, {
      headers: getHeaders()
    });
    return handleResponse(res);
  },

  acknowledgeIncident: async (id) => {
    const res = await fetch(`${BASE_URL}/incidents/${id}/acknowledge`, {
      method: 'POST',
      headers: getHeaders()
    });
    return handleResponse(res);
  },

  resolveIncident: async (id) => {
    const res = await fetch(`${BASE_URL}/incidents/${id}/resolve`, {
      method: 'POST',
      headers: getHeaders()
    });
    return handleResponse(res);
  },

  // Settings
  getSettings: async () => {
    const res = await fetch(`${BASE_URL}/settings`, {
      headers: getHeaders()
    });
    return handleResponse(res);
  },

  updateSettings: async (settings) => {
    const res = await fetch(`${BASE_URL}/settings`, {
      method: 'PUT',
      headers: getHeaders(),
      body: JSON.stringify(settings)
    });
    return handleResponse(res);
  }
};
