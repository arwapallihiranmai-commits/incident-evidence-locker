import { useEffect, useMemo, useState } from 'react'
import {
  Bar,
  BarChart,
  CartesianGrid,
  Cell,
  Legend,
  Pie,
  PieChart,
  ResponsiveContainer,
  Tooltip,
  XAxis,
  YAxis,
} from 'recharts'
import StatCard from '../components/StatCard'
import AiResponseCard from '../components/AiResponseCard'
import { incidentsApi } from '../services/api'

const fallback = {
  total: 5,
  openCount: 2,
  inReviewCount: 1,
  resolvedCount: 1,
  archivedCount: 1,
  statusCounts: [
    { status: 'Open', count: 2 },
    { status: 'In Review', count: 1 },
    { status: 'Resolved', count: 1 },
    { status: 'Archived', count: 1 },
  ],
  recentIncidents: [],
}

const pieColors = ['#0f172a', '#334155', '#64748b', '#94a3b8']

export default function DashboardPage() {
  const [stats, setStats] = useState(fallback)
  const [loading, setLoading] = useState(true)

  useEffect(() => {
    let active = true
    incidentsApi.stats()
      .then((response) => {
        if (active && response.data) {
          setStats(response.data)
        }
      })
      .catch(() => setStats(fallback))
      .finally(() => active && setLoading(false))

    return () => {
      active = false
    }
  }, [])

  const barData = useMemo(() => stats.statusCounts || [], [stats])

  return (
    <div className="space-y-6">
      <div>
        <h1 className="text-3xl font-bold tracking-tight">Dashboard</h1>
        <p className="mt-1 text-slate-600">Overview of incidents, status distribution, and recent activity.</p>
      </div>

      <div className="grid gap-4 md:grid-cols-2 xl:grid-cols-4">
        <StatCard label="Total incidents" value={loading ? '...' : stats.total} hint="Active records only" />
        <StatCard label="Open" value={loading ? '...' : stats.openCount} hint="Needs attention" />
        <StatCard label="In Review" value={loading ? '...' : stats.inReviewCount} hint="Under investigation" />
        <StatCard label="Resolved" value={loading ? '...' : stats.resolvedCount} hint="Closed out" />
      </div>

      <div className="grid gap-6 xl:grid-cols-2">
        <div className="rounded-3xl border border-slate-200 bg-white p-5 shadow-sm">
          <div className="mb-4 flex items-center justify-between">
            <div>
              <h2 className="text-lg font-semibold">Status distribution</h2>
              <p className="text-sm text-slate-600">Chart for demo day and weekly reporting.</p>
            </div>
          </div>
          <div className="h-72">
            <ResponsiveContainer width="100%" height="100%">
              <BarChart data={barData}>
                <CartesianGrid strokeDasharray="3 3" />
                <XAxis dataKey="status" />
                <YAxis allowDecimals={false} />
                <Tooltip />
                <Bar dataKey="count" fill="#0f172a" radius={[8, 8, 0, 0]} />
              </BarChart>
            </ResponsiveContainer>
          </div>
        </div>

        <div className="rounded-3xl border border-slate-200 bg-white p-5 shadow-sm">
          <div className="mb-4">
            <h2 className="text-lg font-semibold">Incident mix</h2>
            <p className="text-sm text-slate-600">Quick visual for open vs closed records.</p>
          </div>
          <div className="h-72">
            <ResponsiveContainer width="100%" height="100%">
              <PieChart>
                <Pie data={barData} dataKey="count" nameKey="status" outerRadius={100} label>
                  {barData.map((entry, index) => (
                    <Cell key={`cell-${entry.status}`} fill={pieColors[index % pieColors.length]} />
                  ))}
                </Pie>
                <Tooltip />
                <Legend />
              </PieChart>
            </ResponsiveContainer>
          </div>
        </div>
      </div>

      <div className="grid gap-6 xl:grid-cols-[1.4fr_1fr]">
        <div className="rounded-3xl border border-slate-200 bg-white p-5 shadow-sm">
          <h2 className="text-lg font-semibold">Recent incidents</h2>
          <div className="mt-4 space-y-3">
            {(stats.recentIncidents || []).length ? stats.recentIncidents.map((incident) => (
              <div key={incident.id} className="rounded-2xl border border-slate-200 p-4">
                <div className="flex flex-wrap items-center justify-between gap-2">
                  <div className="font-medium">{incident.incidentNumber} — {incident.title}</div>
                  <div className="text-sm text-slate-500">{incident.status} · {incident.priority}</div>
                </div>
                <p className="mt-2 text-sm text-slate-600 line-clamp-2">{incident.description}</p>
              </div>
            )) : <div className="text-sm text-slate-500">No recent incidents yet.</div>}
          </div>
        </div>

        <AiResponseCard
          title="What the AI panel could show"
          data={{
            note: 'Connect this card to your Flask AI service later.',
            example: 'Generated summary, recommendations, and report output appear here.',
          }}
        />
      </div>
    </div>
  )
}
