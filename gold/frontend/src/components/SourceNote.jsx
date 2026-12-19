// Shows which random source produced the result, handy when you demo the Random.org integration.
export default function SourceNote({ source }) {
  if (!source) return null
  return (
    <p className="muted small">
      Random numbers from: {source === 'RANDOM_ORG' ? 'Random.org ✔' : 'local SecureRandom (fallback)'}
    </p>
  )
}
