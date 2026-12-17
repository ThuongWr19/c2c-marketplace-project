import { Link } from 'react-router-dom'

const NotFoundPage = () => {
  return (
    <section className="space-y-4">
      <h1 className="text-2xl font-semibold">404 - Trang không tồn tại</h1>

      <p className="text-gray-600">
        Đường dẫn bạn truy cập không hợp lệ hoặc đã bị thay đổi.
      </p>

      <Link
        to="/"
        className="inline-block rounded bg-blue-600 px-4 py-2 text-white"
      >
        Về trang chủ
      </Link>
    </section>
  )
}

export default NotFoundPage
