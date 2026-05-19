import { useEffect, useMemo, useState } from 'react'
import { useNavigate, useParams } from 'react-router-dom'
import { incidentsApi } from '../services/api'

const emptyForm = {
  title: '',
  description: '',
  status: 'Open',
  priority: 'Medium',
  category: '',
  evidenceType: '',
  location: '',
  reporterName: '',
  assignedTo: '',
  incidentDate: new Date().toISOString().slice(0, 10),
}

export default function IncidentFormPage({ mode = 'create' }) {
  const { id } = useParams()
  const navigate = useNavigate()
  const [form, setForm] = useState(emptyForm)
  const [loading, setLoading] = useState(mode === 'edit')
  const [saving, setSaving] = useState(false)
  const [error, setError] = useState('')

  useEffect(() => {
    if (mode !== 'edit' || !id) return
    let active = true
    incidentsApi.get(id)
      .then((response) => {
        if (!active) return
        const incident = response.data
        setForm({
          title: incident.title || '',
          description: incident.description || '',
          status: incident.status || 'Open',
          priority: incident.priority || 'Medium',
          category: incident.category || '',
          evidenceType: incident.evidenceType || '',
          location: incident.location || '',
          reporterName: incident.reporterName || '',
          assignedTo: incident.assignedTo || '',
          incidentDate: incident.incidentDate || new Date().toISOString().slice(0, 10),
        })
      })
      .catch((err) => setError(err?.response?.data?.message || 'Unable to load incident'))
      .finally(() => active && setLoading(false))

    return () => {
      active = false
    }
  }, [id, mode])

  const handleChange = (event) => {
    const { name, value } = event.target
    setForm((current) => ({ ...current, [name]: value }))
  }

  const payload = useMemo(() => ({
    ...form,
    incidentDate: form.incidentDate || null,
  }), [form])

  const handleSubmit = async (event) => {
    event.preventDefault()
    setSaving(true)
    setError('')
    try {
      const response = mode === 'edit'
        ? await incidentsApi.update(id, payload)
        : await incidentsApi.create(payload)
      const nextId = response.data?.id || id
      navigate(`/incidents/${nextId}`)
    } catch (err) {
      setError(err?.response?.data?.message || 'Unable to save incident')
    } finally {
      setSaving(false)
    }
  }

  if (loading) {
    return <div className="rounded-2xl border border-slate-200 bg-white p-6 shadow-sm">Loading incident...</div>
  }

  return (
    <div className="mx-auto max-w-4xl space-y-6">
      <div>
        <h1 className="text-3xl font-bold tracking-tight">{mode === 'edit' ? 'Edit Incident' : 'Create Incident'}</h1>
        <p className="mt-1 text-slate-600">Fill the fields below to save a record.</p>
      </div>

      <form onSubmit={handleSubmit} className="space-y-5 rounded-3xl border border-slate-200 bg-white p-6 shadow-sm">
        <div className="grid gap-4 md:grid-cols-2">
          <label className="block space-y-1">
            <span className="text-sm font-medium text-slate-700">Title</span>
            <input name="title" required value={form.title} onChange={handleChange} className="w-full rounded-xl border border-slate-200 px-4 py-3" />
          </label>
          <label className="block space-y-1">
            <span className="text-sm font-medium text-slate-700">Status</span>
            <select name="status" value={form.status} onChange={handleChange} className="w-full rounded-xl border border-slate-200 px-4 py-3">
              <option value="Open">Open</option>
              <option value="In Review">In Review</option>
              <option value="Resolved">Resolved</option>
              <option value="Archived">Archived</option>
            </select>
          </label>
          <label className="block space-y-1">
            <span className="text-sm font-medium text-slate-700">Priority</span>
            <select name="priority" value={form.priority} onChange={handleChange} className="w-full rounded-xl border border-slate-200 px-4 py-3">
              <option value="Low">Low</option>
              <option value="Medium">Medium</option>
              <option value="High">High</option>
              <option value="Critical">Critical</option>
            </select>
          </label>
          <label className="block space-y-1">
            <span className="text-sm font-medium text-slate-700">Incident Date</span>
            <input type="date" name="incidentDate" value={form.incidentDate} onChange={handleChange} className="w-full rounded-xl border border-slate-200 px-4 py-3" />
          </label>
          <label className="block space-y-1 md:col-span-2">
            <span className="text-sm font-medium text-slate-700">Description</span>
            <textarea name="description" required value={form.description} onChange={handleChange} rows="5" className="w-full rounded-xl border border-slate-200 px-4 py-3" />
          </label>
          <label className="block space-y-1">
            <span className="text-sm font-medium text-slate-700">Category</span>
            <input name="category" value={form.category} onChange={handleChange} className="w-full rounded-xl border border-slate-200 px-4 py-3" />
          </label>
          <label className="block space-y-1">
            <span className="text-sm font-medium text-slate-700">Evidence Type</span>
            <input name="evidenceType" value={form.evidenceType} onChange={handleChange} className="w-full rounded-xl border border-slate-200 px-4 py-3" />
          </label>
          <label className="block space-y-1">
            <span className="text-sm font-medium text-slate-700">Location</span>
            <input name="location" value={form.location} onChange={handleChange} className="w-full rounded-xl border border-slate-200 px-4 py-3" />
          </label>
          <label className="block space-y-1">
            <span className="text-sm font-medium text-slate-700">Reporter</span>
            <input name="reporterName" value={form.reporterName} onChange={handleChange} className="w-full rounded-xl border border-slate-200 px-4 py-3" />
          </label>
          <label className="block space-y-1 md:col-span-2">
            <span className="text-sm font-medium text-slate-700">Assigned To</span>
            <input name="assignedTo" value={form.assignedTo} onChange={handleChange} className="w-full rounded-xl border border-slate-200 px-4 py-3" />
          </label>
        </div>

        {error ? <div className="rounded-xl border border-red-200 bg-red-50 px-4 py-3 text-sm text-red-700">{error}</div> : null}

        <div className="flex flex-wrap gap-3">
          <button type="submit" disabled={saving} className="rounded-xl bg-slate-900 px-5 py-3 font-semibold text-white hover:bg-slate-800 disabled:cursor-not-allowed disabled:opacity-60">
            {saving ? 'Saving...' : 'Save Incident'}
          </button>
        </div>
      </form>
    </div>
  )
}
