import { Link, Outlet } from 'react-router-dom'

const AuthLayout = () => {
  return (
    <div className="flex min-h-screen flex-col items-center justify-center bg-gray-50 px-4 text-gray-900">
      <Link
        to="/"
        className="mb-6 text-xl font-bold text-gray-900 hover:text-blue-600"
      >
        C2C Marketplace
      </Link>

      <div className="w-full max-w-md rounded-lg border border-gray-200 bg-white p-6 shadow-sm">
        <Outlet />
      </div>

      <p className="mt-4 text-xs text-gray-500">
        Bằng việc tiếp tục, bạn đồng ý với{' '}
        <Link to="/terms" className="underline">
          Điều khoản
        </Link>{' '}
        và{' '}
        <Link to="/privacy" className="underline">
          Chính sách bảo mật
        </Link>
      </p>
    </div>
  )
}
export default AuthLayout
