import { useQuery } from '@tanstack/react-query'
import { fetchHealth } from '../../api/health'

export default function BackendStatus() {
  const { data, isLoading, isError } = useQuery({
    queryKey: ['backend-health'],
    queryFn: fetchHealth,
    refetchInterval: 30000,
    retry: 1,
  })

  if (isLoading) {
    return <span className="text-sm text-slate-500">Checking backend...</span>
  }

  if (isError) {
    return <span className="text-sm text-red-600">Backend disconnected</span>
  }

  return (
    <span className="text-sm text-emerald-700">
      ● {data.service} — {data.status}
    </span>
  )
}