export default function SearchFilter({ query, status, onQueryChange, onStatusChange }) {
  return (
    <div className="grid gap-3 md:grid-cols-[1fr_220px]">
      <input
        value={query}
        onChange={(e) => onQueryChange(e.target.value)}
        placeholder="Search incidents by title, number, or location..."
        className="w-full rounded-xl border border-slate-200 bg-white px-4 py-3 outline-none transition focus:border-slate-400"
      />
      <select
        value={status}
        onChange={(e) => onStatusChange(e.target.value)}
        className="w-full rounded-xl border border-slate-200 bg-white px-4 py-3 outline-none transition focus:border-slate-400"
      >
        <option value="">All statuses</option>
        <option value="Open">Open</option>
        <option value="In Review">In Review</option>
        <option value="Resolved">Resolved</option>
        <option value="Archived">Archived</option>
      </select>
    </div>
  )
}
