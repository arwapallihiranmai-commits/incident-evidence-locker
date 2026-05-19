import { useEffect, useState } from 'react'
import { Link, useNavigate, useParams } from 'react-router-dom'
import AiResponseCard from '../components/AiResponseCard'
import { incidentsApi } from '../services/api'

function formatDate(value) {
  if (!value) return '—'
  try {
    return new Date(value).toLocaleString()
  } catch {
    return value
  }
}

export default function IncidentDetailPage() {
  const { id } = useParams()
  const navigate = useNavigate()
  const [incident, setIncident] = useState(null)
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')

  useEffect(() => {
    let active = true
    incidentsApi.get(id)
      .then((response) => {
        if (active) setIncident(response.data)
      })
      .catch((err) => setError(err?.response?.data?.message || 'Unable to load incident'))
      .finally(() => active && setLoading(false))

    return () => {
      active = false
    }
  }, [id])

  const handleDelete = async () => {
    if (!window.confirm('Delete this incident?')) return
    try {
      await incidentsApi.remove(id)
      navigate('/incidents')
    } catch (err) {
      setError(err?.response?.data?.message || 'Unable to delete incident')
    }
  }

  if (loading) {
    return <div className="rounded-2xl border border-slate-200 bg-white p-6 shadow-sm">Loading incident...</div>
  }

  if (error) {
    return <div className="rounded-2xl border border-red-200 bg-white p-6 text-red-700 shadow-sm">{error}</div>
  }

  if (!incident) return null

  const rows = [
    ['Incident number', incident.incidentNumber],
    ['Title', incident.title],
    ['Description', incident.description],
    ['Status', incident.status],
    ['Priority', incident.priority],
    ['Category', incident.category],
    ['Evidence type', incident.evidenceType],
    ['Location', incident.location],
    ['Reporter', incident.reporterName],
    ['Assigned to', incident.assignedTo],
    ['Incident date', formatDate(incident.incidentDate)],
    ['Created at', formatDate(incident.createdAt)],
    ['Updated at', formatDate(incident.updatedAt)],
  ]

  return (
    <div className="space-y-6">
      <div className="flex flex-wrap items-center justify-between gap-3">
        <div>
          <h1 className="text-3xl font-bold tracking-tight">Incident Detail</h1>
          <p className="mt-1 text-slate-600">Review the full record and make edits if needed.</p>
        </div>
        <div className="flex flex-wrap gap-2">
          <Link to={`/incidents/${id}/edit`} className="rounded-xl bg-slate-900 px-4 py-2 font-medium text-white hover:bg-slate-800">
            Edit
          </Link>
          <button onClick={handleDelete} className="rounded-xl bg-red-600 px-4 py-2 font-medium text-white hover:bg-red-700">
            Delete
          </button>
        </div>
      </div>

      <div className="grid gap-6 xl:grid-cols-[1.4fr_1fr]">
        <div className="rounded-3xl border border-slate-200 bg-white p-6 shadow-sm">
          <div className="grid gap-4 md:grid-cols-2">
            {rows.map(([label, value]) => (
              <div key={label} className="rounded-2xl border border-slate-200 p-4">
                <div className="text-sm text-slate-500">{label}</div>
                <div className="mt-1 font-medium text-slate-900 whitespace-pre-wrap">{value || '—'}</div>
              </div>
            ))}
          </div>
        </div>
        <AiResponseCard
          title="AI output placeholder"
          data={{
            message: 'Connect this card to your AI service later.',
            incidentNumber: incident.incidentNumber,
          }}
        />
      </div>
    </div>
  )
}
