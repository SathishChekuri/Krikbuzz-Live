import axios from 'axios';

const BASE_HOST = import.meta.env.VITE_API_URL || 'http://localhost:8080';
const API_BASE = `${BASE_HOST}/api`;

const api = axios.create({
  baseURL: API_BASE,
});

api.interceptors.request.use((config) => {
  const token = localStorage.getItem('token');
  if (token) {
    config.headers.Authorization = `Bearer ${token}`;
  }
  return config;
});

export const authApi = {
  signup: (data) => api.post('/auth/signup', data),
  login: (data) => api.post('/auth/login', data),
};

export const matchApi = {
  getMatches: () => api.get('/matches'),
  getMatch: (id) => api.get(`/matches/${id}`),
  getBallsSince: (id, since = 0) => api.get(`/matches/${id}/balls?since=${since}`),
  simulateBall: (id) => api.post(`/matches/${id}/simulate`),
  predictOver: (id, data) => api.post(`/matches/${id}/predictions`, data),
  getLeaderboard: (id) => api.get(`/matches/${id}/leaderboard`),
  getChat: (id) => api.get(`/matches/${id}/chat`),
  sendChat: (id, text) => api.post(`/matches/${id}/chat`, { text }),
  askMatch: (id, question) => api.post(`/matches/${id}/ask`, { question }),
};

export default api;
