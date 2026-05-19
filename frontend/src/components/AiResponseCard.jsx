export default function AiResponseCard({ title = 'AI Response', data }) {
  if (!data) return null

  return (
    <div className="rounded-2xl border border-slate-200 bg-white p-5 shadow-sm">
      <div className="font-semibold text-slate-900">{title}</div>
      <pre className="mt-3 overflow-auto whitespace-pre-wrap text-sm text-slate-700">
        {JSON.stringify(data, null, 2)}
      </pre>
    </div>
  )
}
