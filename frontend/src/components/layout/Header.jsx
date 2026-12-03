import { Menu } from 'lucide-react'
import { useQuery } from '@tanstack/react-query'
import { fetchHealth } from '../../api/health'

export default function Header({ onMenuClick }) {
  const health = useQuery({
    queryKey: ['health'],
    queryFn: fetchHealth,
    refetchInterval: 30000,
    retry: false,
  })

  const state = health.isSuccess
    ? 'online'
    : health.isError
      ? 'offline'
      : 'checking'

  const dot = {
    online: 'bg-emerald-500',
    offline: 'bg-red-500',
    checking: 'bg-slate-400',
  }[state]

  const text = {
    online: 'API online',
    offline: 'API offline',
    checking: 'Checking API…',
  }[state]

  return (
    <header className="sticky top-0 z-20 flex h-16 items-center justify-between border-b border-slate-200 bg-white px-4 sm:px-6">
      <button
        type="button"
        onClick={onMenuClick}
        className="rounded p-2 text-slate-600 hover:bg-slate-100 lg:hidden"
        aria-label="Open navigation"
      >
        <Menu className="h-5 w-5" />
      </button>

      <p className="hidden text-sm text-slate-500 lg:block">
        Accounts payable verification
      </p>

      <div className="flex items-center gap-2 text-xs text-slate-600" role="status">
        <span className={`h-2.5 w-2.5 rounded-full ${dot}`} aria-hidden="true" />
        {text}
      </div>
    </header>
  )
}