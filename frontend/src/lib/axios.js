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
    const data = error.response?.data

    const apiError = {
      status: error.response?.status ?? 0,
      code: data?.code ?? 'NETWORK_ERROR',
      message:
        data?.message ??
        'Không thể kết nối hệ thống. Vui lòng kiểm tra mạng và thử lại.',
      fieldErrors: Array.isArray(data?.fieldErrors) ? data.fieldErrors : [],
      traceId: data?.traceId,
    }

    return Promise.reject(apiError)
  }
)

export default api
