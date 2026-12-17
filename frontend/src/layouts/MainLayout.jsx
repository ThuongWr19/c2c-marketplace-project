import { Link, Outlet } from 'react-router-dom'

const MainLayout = () => {
  return (
    <div className="flex min-h-screen flex-col bg-white text-gray-900">
      <header className="border-b border-gray-200 px-4 py-3">
        <Link to="/" className="text-lg font-semibold">
          C2C Marketplace
        </Link>
      </header>

      <main className="mx-auto w-full max-w-5xl flex-1 px-4 py-6">
        <Outlet />
      </main>

      <footer className="border-t border-gray-200 px-4 py-3 text-sm text-gray-500">
        Phase 0 - Foundation Setup
      </footer>
    </div>
  )
}

export default MainLayout
