import { useState } from 'react'
import { Link, useNavigate } from 'react-router-dom'

import RegisterForm from '../features/auth/RegisterForm'
import api from '../lib/axios'

const RegisterPage = () => {
  const navigate = useNavigate()
  const [isSubmitting, setIsSubmitting] = useState(false)
  const [serverError, setServerError] = useState(null)
  const [serverFieldErrors, setServerFieldErrors] = useState([])

  const handleRegister = async (data) => {
    setIsSubmitting(true)
    setServerError(null)
    setServerFieldErrors([])
    try {
      await api.post('/auth/register', {
        email: data.email,
        password: data.password,
        displayName: data.displayName,
      })

      navigate('/', {
        state: {
          message: 'Đăng ký thành công! Vui lòng kiểm tra email để xác thực',
        },
      })
    } catch (error) {
      setServerError(error.message || 'Có lỗi xảy ra. Vui lòng thử lại')
      setServerFieldErrors(error.fieldErrors || [])
    } finally {
      setIsSubmitting(false)
    }
  }
  return (
    <div>
      <h1 className="mb-1 text-xl font-semibold text-gray-900">
        Tạo tài khoản mới
      </h1>
      <p className="mb-6 text-sm text-gray-500">
        Đăng ký để bắt đầu mua và bán đồ cũ
      </p>

      <RegisterForm
        onSubmit={handleRegister}
        isSubmitting={isSubmitting}
        serverError={serverError}
        serverFieldErrors={serverFieldErrors}
      />

      <p className="mt-4 text-center text-sm text-gray-600">
        Đã có tài khoản?{' '}
        <Link to="/login" className="font-medium text-blue-600 hover:underline">
          Đăng nhập
        </Link>
      </p>
    </div>
  )
}
export default RegisterPage
