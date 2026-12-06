import axios from 'axios';

const api = axios.create({
  baseURL: import.meta.env.VITE_API_BASE_URL || '/api',
  timeout: 120000,
  headers: { 'Content-Type': 'application/json' },
});

let coldStartNotified = false;

api.interceptors.request.use((config) => {
  const token = localStorage.getItem('token');
  if (token) {
    config.headers.Authorization = `Bearer ${token}`;
  }
  return config;
});

api.interceptors.response.use(
  (response) => {
    coldStartNotified = false;
    return response;
  },
  async (error) => {
    if (error.response?.status === 401) {
      localStorage.removeItem('token');
      localStorage.removeItem('user');
      if (window.location.pathname !== '/login') {
        window.location.href = '/login';
      }
    }

    if (
      !error.response &&
      (error.code === 'ERR_NETWORK' || error.code === 'ECONNABORTED') &&
      !coldStartNotified
    ) {
      coldStartNotified = true;
      window.dispatchEvent(new CustomEvent('api:cold-start'));
    }

    return Promise.reject(error);
  }
);

export default api;
