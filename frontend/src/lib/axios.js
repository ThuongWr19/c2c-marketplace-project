import axios from 'axios'

const api = axios.create({
  baseURL: import.meta.env.VITE_API_BASE_URL || '/api/v1',
  timeout: 15000,
  headers: {
    'Content-Type': 'application/json',
  },
})

api.interceptors.request.use(
  (config) => {
    return config
  },
  (error) => Promise.reject(error)
)

api.interceptors.response.use(
  (response) => response,
  (error) => {
    const code = error.response?.data?.code || 'NETWORK_ERROR'
    const message =
      error.response?.data?.message ||
      error.message ||
      'Không thể kết nối hệ thống'

    return Promise.reject(new Error(`[${code}] ${message}`))
  }
)

export default api
