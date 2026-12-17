import { useQuery } from '@tanstack/react-query'

import api from '../lib/axios'

const fetchAggregateHealth = async () => {
  const response = await api.get('/health')
  return response.data
}

const StatusCard = ({ title, value }) => {
  const isUp = value === 'UP'

  return (
    <div className="rounded border border-gray-200 p-4">
      <div className="text-sm text-gray-500">{title}</div>
      <div
        className={
          isUp
            ? 'mt-1 text-lg font-semibold text-green-600'
            : 'mt-1 text-lg font-semibold text-red-600'
        }
      >
        {value}
      </div>
    </div>
  )
}

const HomePage = () => {
  const { data, isPending, isError, error } = useQuery({
    queryKey: ['system-health'],
    queryFn: fetchAggregateHealth,
    retry: false,
    refetchOnWindowFocus: false,
  })

  return (
    <section className="space-y-6">
      <div className="space-y-2">
        <h1 className="text-2xl font-semibold">C2C Marketplace - Phase 0</h1>
        <p className="text-gray-600">
          Trang này kiểm tra kết nối giữa Frontend, Backend, MySQL và Redis.
        </p>
      </div>

      {isPending && (
        <div className="rounded border border-gray-200 p-4 text-gray-600">
          Đang kiểm tra hệ thống...
        </div>
      )}

      {isError && (
        <div className="rounded border border-red-200 bg-red-50 p-4 text-red-700">
          <div className="font-semibold">Không thể kiểm tra hệ thống</div>
          <div className="mt-1 text-sm">{error.message}</div>
          <div className="mt-2 text-sm">
            Hãy đảm bảo backend, MySQL và Redis đang chạy.
          </div>
        </div>
      )}

      {data && (
        <div className="space-y-4">
          <div className="grid gap-4 md:grid-cols-3">
            <StatusCard title="Backend" value="UP" />
            <StatusCard title="MySQL" value={data.db} />
            <StatusCard title="Redis" value={data.redis} />
          </div>

          <div className="rounded border border-gray-200 p-4 text-sm text-gray-600">
            Nguồn dữ liệu: <code>GET /api/v1/health</code>
          </div>
        </div>
      )}
    </section>
  )
}

export default HomePage
