import axios from 'axios'

const api = axios.create({
  baseURL: import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080/api',
  timeout: 15000,
})

api.interceptors.request.use((config) => {
  const token = window.localStorage.getItem('iel_token')
  if (token) {
    config.headers = config.headers || {}
    config.headers.Authorization = `Bearer ${token}`
  }
  return config
})

export const incidentsApi = {
  list: ({ q = '', status = '', page = 0, size = 10 } = {}) =>
    api.get('/incidents', {
      params: {
        q,
        status,
        page,
        size,
      },
    }),
  search: ({ q = '', status = '', page = 0, size = 10 } = {}) =>
    api.get('/incidents/search', {
      params: {
        q,
        status,
        page,
        size,
      },
    }),
  get: (id) => api.get(`/incidents/${id}`),
  create: (payload) => api.post('/incidents', payload),
  update: (id, payload) => api.put(`/incidents/${id}`, payload),
  remove: (id) => api.delete(`/incidents/${id}`),
  stats: () => api.get('/incidents/stats'),
  recent: () => api.get('/incidents/recent'),
  exportCsv: () => api.get('/incidents/export', { responseType: 'blob' }),
  upload: (file) => {
    const formData = new FormData()
    formData.append('file', file)
    return api.post('/incidents/upload', formData, {
      headers: { 'Content-Type': 'multipart/form-data' },
    })
  },
}

export default api
