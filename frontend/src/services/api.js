import axios from 'axios';
import { getToken, logout } from './auth';

const API_URL = import.meta.env.VITE_API_URL || 'http://localhost:8080';

const api = axios.create({
  baseURL: API_URL,
  headers: {
    'Content-Type': 'application/json',
  },
});

api.interceptors.request.use((config) => {
  const token = getToken();
  if (token) {
    config.headers.Authorization = `Bearer ${token}`;
  }
  return config;
});

api.interceptors.response.use(
  (response) => response,
  (error) => {
    // Only auto-logout on unauthorized token errors if we actually have a token
    if ((error.response?.status === 401) && getToken()) {
      logout();
    }
    return Promise.reject(error);
  }
);

export const fetchCurrentUser = () => api.get('/api/auth/me');
export const fetchContent = () => api.get('/api/content');
export const fetchContentById = (id) => api.get(`/api/content/${id}`);
export const fetchAllUsers = () => api.get('/api/admin/users');
export const updateUserRole = (id, role) => api.put(`/api/admin/users/${id}/role?role=${role}`);
export const devLoginApi = (role) => api.post('/api/auth/dev-login', { role });

export default api;
