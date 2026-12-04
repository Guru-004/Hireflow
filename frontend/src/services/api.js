import axios from 'axios'

const api = axios.create({
  baseURL: import.meta.env.VITE_API_BASE_URL || 'http://localhost:8081/api',
  headers: {
    'Content-Type': 'application/json'
  }
})

export function getApiErrorMessage(error, fallback) {
  return (
    error.response?.data?.error ||
    error.response?.data?.message ||
    error.message ||
    fallback
  )
}

// Authentication
export const registerUser = (name, email, password) =>
  api.post('/auth/register', { name, email, password })

export const loginUser = (email, password) =>
  api.post('/auth/login', { email, password })

// Fetch one page of applications with search, filter and sorting
export const getApplications = (
  token,
  page = 0,
  size = 5,
  sortBy = 'applicationDate',
  direction = 'desc',
  search = '',
  status = ''
) =>
  api.get('/applications/page', {
    params: {
      page,
      size,
      sortBy,
      direction,
      search: search || undefined,
      status: status || undefined
    },
    headers: {
      Authorization: `Bearer ${token}`
    }
  })

// Fetch all applications for dashboard analytics
export const getAllApplications = token =>
  api.get('/applications', {
    headers: {
      Authorization: `Bearer ${token}`
    }
  })

// Create a new application
export const createApplication = (application, token) =>
  api.post('/applications', application, {
    headers: {
      Authorization: `Bearer ${token}`
    }
  })

// Update an existing application
export const updateApplication = (id, application, token) =>
  api.put(`/applications/${id}`, application, {
    headers: {
      Authorization: `Bearer ${token}`
    }
  })

// Delete an application
export const deleteApplication = (id, token) =>
  api.delete(`/applications/${id}`, {
    headers: {
      Authorization: `Bearer ${token}`
    }
  })

export default api

