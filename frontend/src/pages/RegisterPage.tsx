import { useState, type FormEvent } from 'react'
import { Link, Navigate, useNavigate } from 'react-router-dom'
import { useAuth } from '../auth/AuthContext'

export default function RegisterPage() {
  const { auth, register } = useAuth()
  const navigate = useNavigate()
  const [email, setEmail] = useState('')
  const [lozinka, setLozinka] = useState('')
  const [ime, setIme] = useState('')
  const [prezime, setPrezime] = useState('')
  const [sprat, setSprat] = useState('')
  const [error, setError] = useState<string | null>(null)
  const [loading, setLoading] = useState(false)

  if (auth) {
    return <Navigate to="/" replace />
  }

  async function handleSubmit(e: FormEvent) {
    e.preventDefault()
    setError(null)
    setLoading(true)
    try {
      await register({ email, lozinka, ime, prezime, sprat })
      navigate('/')
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Greška pri registraciji.')
    } finally {
      setLoading(false)
    }
  }

  return (
    <main className="flex min-h-dvh items-center justify-center bg-slate-50 px-6">
      <form onSubmit={handleSubmit} className="w-full max-w-sm space-y-4 rounded-lg bg-white p-6 shadow">
        <h1 className="text-2xl font-semibold text-teal-700">Registracija</h1>

        {error && <p className="text-sm text-red-600">{error}</p>}

        <div>
          <label className="block text-sm font-medium text-slate-700">Email</label>
          <input
            type="email"
            required
            value={email}
            onChange={(e) => setEmail(e.target.value)}
            className="mt-1 w-full rounded border border-slate-300 px-3 py-2"
          />
        </div>

        <div>
          <label className="block text-sm font-medium text-slate-700">Lozinka</label>
          <input
            type="password"
            required
            minLength={6}
            value={lozinka}
            onChange={(e) => setLozinka(e.target.value)}
            className="mt-1 w-full rounded border border-slate-300 px-3 py-2"
          />
        </div>

        <div>
          <label className="block text-sm font-medium text-slate-700">Ime</label>
          <input
            type="text"
            required
            value={ime}
            onChange={(e) => setIme(e.target.value)}
            className="mt-1 w-full rounded border border-slate-300 px-3 py-2"
          />
        </div>

        <div>
          <label className="block text-sm font-medium text-slate-700">Prezime</label>
          <input
            type="text"
            required
            value={prezime}
            onChange={(e) => setPrezime(e.target.value)}
            className="mt-1 w-full rounded border border-slate-300 px-3 py-2"
          />
        </div>

        <div>
          <label className="block text-sm font-medium text-slate-700">Sprat</label>
          <select
            required
            value={sprat}
            onChange={(e) => setSprat(e.target.value)}
            className="mt-1 w-full rounded border border-slate-300 px-3 py-2"
          >
            <option value="" disabled>
              Odaberi sprat
            </option>
            <option value="1. sprat">1. sprat</option>
            <option value="2. sprat">2. sprat</option>
            <option value="3. sprat">3. sprat</option>
          </select>
        </div>

        <button
          type="submit"
          disabled={loading}
          className="w-full rounded bg-teal-700 px-4 py-2 text-white disabled:opacity-50"
        >
          {loading ? 'Registrovanje...' : 'Registruj se'}
        </button>

        <p className="text-sm text-slate-500">
          Već imaš nalog?{' '}
          <Link to="/login" className="text-teal-700 underline">
            Prijavi se
          </Link>
        </p>
      </form>
    </main>
  )
}
