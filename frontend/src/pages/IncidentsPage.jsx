import { useEffect, useMemo, useState } from 'react'
import { Link } from 'react-router-dom'
import IncidentTable from '../components/IncidentTable'
import SearchFilter from '../components/SearchFilter'
import { incidentsApi } from '../services/api'

const fallbackData = [
  {
    id: 1,
    incidentNumber: 'INC-2026-0001',
    title: 'Broken seal on shipment',
    status: 'Open',
    priority: 'High',
    incidentDate: new Date().toISOString(),
  },
  {
    id: 2,
    incidentNumber: 'INC-2026-0002',
    title: 'Camera footage request',
    status: 'In Review',
    priority: 'Medium',
    incidentDate: new Date().toISOString(),
  },
]

export default function IncidentsPage() {
  const [query, setQuery] = useState('')
  const [status, setStatus] = useState('')
  const [page, setPage] = useState(0)
  const [size] = useState(10)
  const [payload, setPayload] = useState({ content: fallbackData, totalElements: fallbackData.length, totalPages: 1 })
  const [loading, setLoading] = useState(true)
  const [uploadFile, setUploadFile] = useState(null)
  const [message, setMessage] = useState('')

  useEffect(() => {
    let active = true
    setLoading(true)
    incidentsApi.list({ q: query, status, page, size })
      .then((response) => {
        if (!active) return
        const data = response.data
        setPayload({
          content: data.content || data || [],
          totalElements: data.totalElements ?? (data.content ? data.content.length : 0),
          totalPages: data.totalPages ?? 1,
        })
      })
      .catch(() => {
        if (active) {
          setPayload({ content: fallbackData, totalElements: fallbackData.length, totalPages: 1 })
        }
      })
      .finally(() => active && setLoading(false))

    return () => {
      active = false
    }
  }, [query, status, page, size])

  const incidents = useMemo(() => payload.content || [], [payload])

  const handleDelete = async (id) => {
    if (!window.confirm('Delete this incident?')) return
    try {
      await incidentsApi.remove(id)
      setMessage('Incident deleted successfully.')
      setPage(0)
      const response = await incidentsApi.list({ q: query, status, page: 0, size })
      const data = response.data
      setPayload({
        content: data.content || data || [],
        totalElements: data.totalElements ?? (data.content ? data.content.length : 0),
        totalPages: data.totalPages ?? 1,
      })
    } catch (error) {
      setMessage(error?.response?.data?.message || 'Unable to delete incident')
    }
  }

  const handleExport = async () => {
    try {
      const response = await incidentsApi.exportCsv()
      const blob = new Blob([response.data], { type: 'text/csv' })
      const url = window.URL.createObjectURL(blob)
      const link = document.createElement('a')
      link.href = url
      link.download = 'incidents.csv'
      link.click()
      window.URL.revokeObjectURL(url)
      setMessage('CSV export downloaded.')
    } catch (error) {
      setMessage(error?.response?.data?.message || 'Unable to export CSV')
    }
  }

  const handleUpload = async () => {
    if (!uploadFile) {
      setMessage('Choose a file first.')
      return
    }
    try {
      const response = await incidentsApi.upload(uploadFile)
      setMessage(response.data?.message || 'File uploaded successfully.')
    } catch (error) {
      setMessage(error?.response?.data?.message || 'Unable to upload file')
    }
  }

  return (
    <div className="space-y-6">
      <div className="flex flex-col gap-4 lg:flex-row lg:items-end lg:justify-between">
        <div>
          <h1 className="text-3xl font-bold tracking-tight">Incidents</h1>
          <p className="mt-1 text-slate-600">Search, filter, export, and manage incident records.</p>
        </div>
        <div className="flex flex-wrap gap-2">
          <button onClick={handleExport} className="rounded-xl bg-slate-100 px-4 py-2 font-medium text-slate-700 hover:bg-slate-200">
            Export CSV
          </button>
          <Link to="/incidents/new" className="rounded-xl bg-slate-900 px-4 py-2 font-medium text-white hover:bg-slate-800">
            Create Incident
          </Link>
        </div>
      </div>

      <SearchFilter
        query={query}
        status={status}
        onQueryChange={(value) => {
          setPage(0)
          setQuery(value)
        }}
        onStatusChange={(value) => {
          setPage(0)
          setStatus(value)
        }}
      />

      <div className="grid gap-4 rounded-2xl border border-slate-200 bg-white p-4 shadow-sm md:grid-cols-[1fr_auto_auto] md:items-center">
        <input
          type="file"
          className="w-full text-sm"
          onChange={(event) => setUploadFile(event.target.files?.[0] || null)}
        />
        <button onClick={handleUpload} className="rounded-xl bg-slate-900 px-4 py-2 font-medium text-white hover:bg-slate-800">
          Validate Upload
        </button>
        <button onClick={() => setPage(0)} className="rounded-xl bg-slate-100 px-4 py-2 font-medium text-slate-700 hover:bg-slate-200">
          Refresh
        </button>
      </div>

      {message ? <div className="rounded-2xl border border-slate-200 bg-white px-4 py-3 text-sm text-slate-700 shadow-sm">{message}</div> : null}

      <IncidentTable incidents={incidents} onDelete={handleDelete} loading={loading} />

      <div className="flex flex-wrap items-center justify-between gap-3 text-sm text-slate-600">
        <div>
          Showing {incidents.length} of {payload.totalElements || 0} incidents
        </div>
        <div className="flex gap-2">
          <button
            disabled={page === 0}
            onClick={() => setPage((current) => Math.max(current - 1, 0))}
            className="rounded-xl border border-slate-200 bg-white px-4 py-2 font-medium disabled:cursor-not-allowed disabled:opacity-50"
          >
            Previous
          </button>
          <button
            disabled={page + 1 >= (payload.totalPages || 1)}
            onClick={() => setPage((current) => current + 1)}
            className="rounded-xl border border-slate-200 bg-white px-4 py-2 font-medium disabled:cursor-not-allowed disabled:opacity-50"
          >
            Next
          </button>
        </div>
      </div>
    </div>
  )
}
