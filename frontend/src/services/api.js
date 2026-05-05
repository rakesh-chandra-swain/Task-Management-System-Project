import axios from 'axios';

// Docker: nginx proxies /api → backend:8080 (set REACT_APP_API_URL="" in docker build)
// Local dev: hits localhost:8080 directly
const BASE_URL = process.env.REACT_APP_API_URL !== undefined
  ? (process.env.REACT_APP_API_URL || '/api')
  : 'http://localhost:8080/api';

const API = axios.create({ baseURL: BASE_URL });

// Attach JWT token to every request
API.interceptors.request.use((config) => {
  const token = localStorage.getItem('token');
  if (token) config.headers.Authorization = `Bearer ${token}`;
  return config;
});

// Auth
export const register = (data) => API.post('/auth/register', data);
export const login = (data) => API.post('/auth/login', data);
export const forgotPassword = (data) => API.post('/auth/forgot-password', data);
export const resetPassword = (data) => API.post('/auth/reset-password', data);

// Users
export const getMe = () => API.get('/users/me');
export const getAllUsers = () => API.get('/users');

// Projects
export const getProjects = () => API.get('/projects');
export const getProject = (id) => API.get(`/projects/${id}`);
export const createProject = (data) => API.post('/projects', data);
export const updateProject = (id, data) => API.put(`/projects/${id}`, data);
export const deleteProject = (id) => API.delete(`/projects/${id}`);
export const addMember = (projectId, userId) => API.post(`/projects/${projectId}/members/${userId}`);
export const removeMember = (projectId, userId) => API.delete(`/projects/${projectId}/members/${userId}`);

// Tasks
export const getTasks = (projectId) => API.get(`/tasks/project/${projectId}`);
export const getMyTasks = () => API.get('/tasks/my');
export const createTask = (data) => API.post('/tasks', data);
export const updateTask = (id, data) => API.put(`/tasks/${id}`, data);
export const updateTaskStatus = (id, status) => API.patch(`/tasks/${id}/status?status=${status}`);
export const deleteTask = (id) => API.delete(`/tasks/${id}`);
export const getDashboard = () => API.get('/tasks/dashboard');
