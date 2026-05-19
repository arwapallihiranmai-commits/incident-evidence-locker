import { Link } from 'react-router-dom'

function formatDate(value) {
  if (!value) return '—'
  try {
    return new Date(value).toLocaleDateString()
  } catch {
    return value
  }
}

export default function IncidentTable({ incidents, onDelete, loading = false }) {
  if (loading) {
    return <div className="rounded-2xl border border-slate-200 bg-white p-6 text-slate-500 shadow-sm">Loading incidents...</div>
  }

  if (!incidents?.length) {
    return <div className="rounded-2xl border border-slate-200 bg-white p-6 text-slate-500 shadow-sm">No incidents found.</div>
  }

  return (
    <div className="overflow-hidden rounded-2xl border border-slate-200 bg-white shadow-sm">
      <div className="overflow-x-auto">
        <table className="min-w-full divide-y divide-slate-200 text-left text-sm">
          <thead className="bg-slate-50 text-slate-600">
            <tr>
              <th className="px-4 py-3">Number</th>
              <th className="px-4 py-3">Title</th>
              <th className="px-4 py-3">Status</th>
              <th className="px-4 py-3">Priority</th>
              <th className="px-4 py-3">Date</th>
              <th className="px-4 py-3">Actions</th>
            </tr>
          </thead>
          <tbody className="divide-y divide-slate-100">
            {incidents.map((incident) => (
              <tr key={incident.id} className="align-top">
                <td className="px-4 py-3 font-medium text-slate-900">{incident.incidentNumber}</td>
                <td className="px-4 py-3">{incident.title}</td>
                <td className="px-4 py-3">{incident.status}</td>
                <td className="px-4 py-3">{incident.priority}</td>
                <td className="px-4 py-3">{formatDate(incident.incidentDate)}</td>
                <td className="px-4 py-3">
                  <div className="flex flex-wrap gap-3">
                    <Link className="text-blue-600 hover:text-blue-800" to={`/incidents/${incident.id}`}>View</Link>
                    <Link className="text-blue-600 hover:text-blue-800" to={`/incidents/${incident.id}/edit`}>Edit</Link>
                    <button className="text-red-600 hover:text-red-800" onClick={() => onDelete?.(incident.id)}>Delete</button>
                  </div>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
    </div>
  )
}
