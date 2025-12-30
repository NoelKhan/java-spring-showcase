import api from './axios';
import type {
  ApiResponse,
  AuthResponse,
  LoginRequest,
  RegisterRequest,
  User,
  Project,
  ProjectRequest,
  Task,
  TaskRequest,
  Comment,
} from '../types';

// Auth API
export const authAPI = {
  login: async (data: LoginRequest) => {
    const response = await api.post<ApiResponse<AuthResponse>>('/auth/login', data);
    return response.data;
  },
  
  register: async (data: RegisterRequest) => {
    const response = await api.post<ApiResponse<AuthResponse>>('/auth/register', data);
    return response.data;
  },
};

// User API
export const userAPI = {
  getCurrentUser: async () => {
    const response = await api.get<ApiResponse<User>>('/users/me');
    return response.data;
  },
  
  getAllUsers: async () => {
    const response = await api.get<ApiResponse<User[]>>('/users');
    return response.data;
  },
  
  searchUsers: async (query: string) => {
    const response = await api.get<ApiResponse<User[]>>(`/users/search?query=${query}`);
    return response.data;
  },
};

// Project API
export const projectAPI = {
  getAll: async () => {
    const response = await api.get<ApiResponse<Project[]>>('/projects');
    return response.data;
  },
  
  getById: async (id: number) => {
    const response = await api.get<ApiResponse<Project>>(`/projects/${id}`);
    return response.data;
  },
  
  getMyProjects: async () => {
    const response = await api.get<ApiResponse<Project[]>>('/projects/my-projects');
    return response.data;
  },
  
  create: async (data: ProjectRequest) => {
    const response = await api.post<ApiResponse<Project>>('/projects', data);
    return response.data;
  },
  
  update: async (id: number, data: ProjectRequest) => {
    const response = await api.put<ApiResponse<Project>>(`/projects/${id}`, data);
    return response.data;
  },
  
  delete: async (id: number) => {
    const response = await api.delete<ApiResponse<void>>(`/projects/${id}`);
    return response.data;
  },
};

// Task API
export const taskAPI = {
  getAll: async () => {
    const response = await api.get<ApiResponse<Task[]>>('/tasks');
    return response.data;
  },
  
  getById: async (id: number) => {
    const response = await api.get<ApiResponse<Task>>(`/tasks/${id}`);
    return response.data;
  },
  
  getByProject: async (projectId: number) => {
    const response = await api.get<ApiResponse<Task[]>>(`/tasks/project/${projectId}`);
    return response.data;
  },
  
  getMyTasks: async () => {
    const response = await api.get<ApiResponse<Task[]>>('/tasks/my-tasks');
    return response.data;
  },
  
  create: async (data: TaskRequest) => {
    const response = await api.post<ApiResponse<Task>>('/tasks', data);
    return response.data;
  },
  
  update: async (id: number, data: TaskRequest) => {
    const response = await api.put<ApiResponse<Task>>(`/tasks/${id}`, data);
    return response.data;
  },
  
  updateStatus: async (id: number, status: Task['status']) => {
    const response = await api.patch<ApiResponse<Task>>(`/tasks/${id}/status?status=${status}`);
    return response.data;
  },
  
  delete: async (id: number) => {
    const response = await api.delete<ApiResponse<void>>(`/tasks/${id}`);
    return response.data;
  },
};

// Comment API
export const commentAPI = {
  getByTask: async (taskId: number) => {
    const response = await api.get<ApiResponse<Comment[]>>(`/comments/task/${taskId}`);
    return response.data;
  },
  
  create: async (taskId: number, content: string) => {
    const response = await api.post<ApiResponse<Comment>>('/comments', { taskId, content });
    return response.data;
  },
  
  update: async (id: number, content: string) => {
    const response = await api.put<ApiResponse<Comment>>(`/comments/${id}?content=${encodeURIComponent(content)}`);
    return response.data;
  },
  
  delete: async (id: number) => {
    const response = await api.delete<ApiResponse<void>>(`/comments/${id}`);
    return response.data;
  },
};
