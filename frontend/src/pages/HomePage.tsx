import { useAuth } from '../auth/AuthContext'

export default function HomePage() {
  const { auth, logout } = useAuth()

  return (
    <main className="flex min-h-dvh flex-col items-center justify-center gap-4 bg-slate-50 px-6 text-center">
      <h1 className="text-3xl font-semibold text-teal-700">RezijeApp</h1>
      <p className="text-slate-600">Ulogovan si kao {auth?.ime}.</p>
      <button onClick={logout} className="rounded bg-slate-700 px-4 py-2 text-white">
        Odjava
      </button>
    </main>
  )
}
